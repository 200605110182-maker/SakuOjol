package com.example.sakuojol.model

enum class TransactionType(val label: String) {
    INCOME("Pemasukan"),
    EXPENSE("Pengeluaran")
}

enum class PaymentMethod(val label: String) {
    CASH("Tunai"),
    EWALLET("E-Wallet"),
    EBANKING("E-Banking")
}

enum class PeriodFilter(val label: String) {
    DAILY("Harian"),
    WEEKLY("Mingguan"),
    MONTHLY("Bulanan")
}

enum class AppScreen(val label: String, val symbol: String) {
    BERANDA("Beranda", "H"),
    CATAT("Catat", "+"),
    SERVIS("Servis", "S"),
    RIWAYAT("Riwayat", "R")
}

data class OjolTransaction(
    val id: String,
    val type: TransactionType,
    val amount: Long,
    val method: PaymentMethod,
    val category: String,
    val note: String,
    val timestampMillis: Long
)

data class ServiceDeposit(
    val id: String,
    val amount: Long,
    val dateLabel: String,
    val timestampMillis: Long
)

data class SakuOjolUiState(
    val transactions: List<OjolTransaction> = emptyList(),
    val serviceDeposits: List<ServiceDeposit> = emptyList(),
    val serviceTarget: Long = 300_000L,
    val dailyAutoAllocation: Long = 15_000L,
    val autoAllocationEnabled: Boolean = true,
    val selectedPeriod: PeriodFilter = PeriodFilter.DAILY,
    val currentScreen: AppScreen = AppScreen.BERANDA,
    val feedbackMessage: String? = null
)

object FinanceCalculator {
    const val DAY_MILLIS = 86_400_000L

    fun filterByPeriod(
        transactions: List<OjolTransaction>,
        period: PeriodFilter,
        nowMillis: Long
    ): List<OjolTransaction> {
        val windowMillis = when (period) {
            PeriodFilter.DAILY -> DAY_MILLIS
            PeriodFilter.WEEKLY -> 7L * DAY_MILLIS
            PeriodFilter.MONTHLY -> 30L * DAY_MILLIS
        }
        return transactions.filter { (nowMillis - it.timestampMillis) <= windowMillis }
            .sortedByDescending { it.timestampMillis }
    }

    fun totalIncome(transactions: List<OjolTransaction>): Long =
        transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }

    fun totalExpense(transactions: List<OjolTransaction>): Long =
        transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }

    fun netProfit(transactions: List<OjolTransaction>): Long =
        totalIncome(transactions) - totalExpense(transactions)

    fun totalServiceSaved(deposits: List<ServiceDeposit>): Long =
        deposits.sumOf { it.amount }

    fun serviceProgress(saved: Long, target: Long): Float {
        if (target <= 0L) return 0f
        return (saved.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    }

    fun parsePositiveRupiah(raw: String): Long? {
        val digitsOnly = raw.filter { it.isDigit() }
        val value = digitsOnly.toLongOrNull() ?: return null
        return if (value > 0L) value else null
    }
}

fun formatRupiah(amount: Long): String {
    val isNegative = amount < 0L
    val absStr = kotlin.math.abs(amount).toString()
    val grouped = absStr.reversed().chunked(3).joinToString(".").reversed()
    return if (isNegative) "-Rp $grouped" else "Rp $grouped"
}
