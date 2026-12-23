package com.example.sakuojol

import com.example.sakuojol.model.FinanceCalculator
import com.example.sakuojol.model.OjolTransaction
import com.example.sakuojol.model.PaymentMethod
import com.example.sakuojol.model.PeriodFilter
import com.example.sakuojol.model.ServiceDeposit
import com.example.sakuojol.model.TransactionType
import com.example.sakuojol.model.formatRupiah
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SakuOjolLogicTest {

    @Test
    fun netProfit_calculatesIncomeMinusExpense() {
        val list = listOf(
            OjolTransaction("1", TransactionType.INCOME, 150_000L, PaymentMethod.EWALLET, "Orderan", "", 1000L),
            OjolTransaction("2", TransactionType.INCOME, 35_000L, PaymentMethod.CASH, "Tips", "", 1000L),
            OjolTransaction("3", TransactionType.EXPENSE, 40_000L, PaymentMethod.CASH, "Bensin", "", 1000L)
        )
        assertEquals(185_000L, FinanceCalculator.totalIncome(list))
        assertEquals(40_000L, FinanceCalculator.totalExpense(list))
        assertEquals(145_000L, FinanceCalculator.netProfit(list))
    }

    @Test
    fun serviceProgress_clampsBetweenZeroAndOne() {
        assertEquals(0.5f, FinanceCalculator.serviceProgress(150_000L, 300_000L), 0.001f)
        assertEquals(1.0f, FinanceCalculator.serviceProgress(450_000L, 300_000L), 0.001f)
        assertEquals(0.0f, FinanceCalculator.serviceProgress(50_000L, 0L), 0.001f)
    }

    @Test
    fun parsePositiveRupiah_handlesValidAndInvalidInputs() {
        assertEquals(25_000L, FinanceCalculator.parsePositiveRupiah("25.000"))
        assertNull(FinanceCalculator.parsePositiveRupiah("0"))
        assertNull(FinanceCalculator.parsePositiveRupiah("abc"))
        assertNull(FinanceCalculator.parsePositiveRupiah(""))
    }

    @Test
    fun filterByPeriod_filtersDailyVsWeekly() {
        val now = 10L * FinanceCalculator.DAY_MILLIS
        val list = listOf(
            OjolTransaction("1", TransactionType.INCOME, 10_000L, PaymentMethod.CASH, "Orderan", "", now - 1000L),
            OjolTransaction("2", TransactionType.INCOME, 20_000L, PaymentMethod.CASH, "Orderan", "", now - 3L * FinanceCalculator.DAY_MILLIS)
        )
        assertEquals(1, FinanceCalculator.filterByPeriod(list, PeriodFilter.DAILY, now).size)
        assertEquals(2, FinanceCalculator.filterByPeriod(list, PeriodFilter.WEEKLY, now).size)
    }

    @Test
    fun totalServiceSaved_andFormatRupiah() {
        val deposits = listOf(
            ServiceDeposit("1", 15_000L, "Hari ini", 1000L),
            ServiceDeposit("2", 20_000L, "Kemarin", 2000L)
        )
        assertEquals(35_000L, FinanceCalculator.totalServiceSaved(deposits))
        assertEquals("Rp 145.000", formatRupiah(145_000L))
        assertEquals("-Rp 10.000", formatRupiah(-10_000L))
    }
}
