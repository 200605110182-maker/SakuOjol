package com.example.sakuojol.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.sakuojol.data.LocalRepository
import com.example.sakuojol.model.AppScreen
import com.example.sakuojol.model.FinanceCalculator
import com.example.sakuojol.model.OjolTransaction
import com.example.sakuojol.model.PaymentMethod
import com.example.sakuojol.model.PeriodFilter
import com.example.sakuojol.model.SakuOjolUiState
import com.example.sakuojol.model.ServiceDeposit
import com.example.sakuojol.model.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class SakuOjolViewModel(private val repository: LocalRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SakuOjolUiState(
            transactions = repository.loadTransactions(),
            serviceDeposits = repository.loadServiceDeposits(),
            serviceTarget = repository.loadServiceTarget(),
            dailyAutoAllocation = repository.loadDailyAutoAllocation(),
            autoAllocationEnabled = repository.loadAutoAllocationEnabled()
        )
    )
    val uiState: StateFlow<SakuOjolUiState> = _uiState.asStateFlow()

    fun navigateTo(screen: AppScreen) {
        _uiState.update { it.copy(currentScreen = screen, feedbackMessage = null) }
    }

    fun selectPeriod(period: PeriodFilter) {
        _uiState.update { it.copy(selectedPeriod = period) }
    }

    fun addTransaction(
        type: TransactionType,
        rawAmount: String,
        method: PaymentMethod,
        category: String,
        note: String
    ): Boolean {
        val amount = FinanceCalculator.parsePositiveRupiah(rawAmount)
        if (amount == null) {
            _uiState.update { it.copy(feedbackMessage = "Nominal harus lebih dari 0.") }
            return false
        }
        val newTx = OjolTransaction(
            id = UUID.randomUUID().toString(),
            type = type,
            amount = amount,
            method = method,
            category = category.ifBlank { "Lainnya" },
            note = note.trim(),
            timestampMillis = System.currentTimeMillis()
        )
        val updated = listOf(newTx) + _uiState.value.transactions
        repository.saveTransactions(updated)
        _uiState.update {
            it.copy(
                transactions = updated,
                feedbackMessage = "Transaksi berhasil disimpan."
            )
        }
        return true
    }

    fun deleteTransaction(id: String) {
        val updated = _uiState.value.transactions.filterNot { it.id == id }
        repository.saveTransactions(updated)
        _uiState.update {
            it.copy(transactions = updated, feedbackMessage = "Transaksi dihapus.")
        }
    }

    fun addServiceDeposit(rawAmount: String): Boolean {
        val amount = FinanceCalculator.parsePositiveRupiah(rawAmount)
        if (amount == null) {
            _uiState.update { it.copy(feedbackMessage = "Nominal setoran harus lebih dari 0.") }
            return false
        }
        val now = System.currentTimeMillis()
        val label = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date(now))
        val newDep = ServiceDeposit(
            id = UUID.randomUUID().toString(),
            amount = amount,
            dateLabel = label,
            timestampMillis = now
        )
        val updated = listOf(newDep) + _uiState.value.serviceDeposits
        repository.saveServiceDeposits(updated)
        _uiState.update {
            it.copy(
                serviceDeposits = updated,
                feedbackMessage = "Setoran tabungan servis ditambahkan."
            )
        }
        return true
    }

    fun updateServiceTarget(rawTarget: String): Boolean {
        val target = FinanceCalculator.parsePositiveRupiah(rawTarget)
        if (target == null) {
            _uiState.update { it.copy(feedbackMessage = "Target servis harus lebih dari 0.") }
            return false
        }
        repository.saveServiceTarget(target)
        _uiState.update {
            it.copy(serviceTarget = target, feedbackMessage = "Target servis diperbarui.")
        }
        return true
    }

    fun toggleAutoAllocation(enabled: Boolean) {
        repository.saveAutoAllocationEnabled(enabled)
        _uiState.update { it.copy(autoAllocationEnabled = enabled) }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    class Factory(private val repository: LocalRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SakuOjolViewModel(repository) as T
        }
    }
}
