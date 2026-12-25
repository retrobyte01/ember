package app.nivra.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.nivra.core.date.DateUtils
import app.nivra.data.prefs.UserPreferencesRepository
import app.nivra.data.repository.IouRepository
import app.nivra.data.repository.TransactionRepository
import app.nivra.domain.model.FinanceSummary
import app.nivra.domain.model.Transaction
import app.nivra.domain.usecase.CalculateBalanceUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardUiState(
    val greeting: String = DateUtils.greetingForHour(),
    val monthLabel: String = DateUtils.formatMonthUpper(DateUtils.currentYearMonth()),
    val summary: FinanceSummary = FinanceSummary(),
    val recentTransactions: List<Transaction> = emptyList(),
    val isLoading: Boolean = true
)

class DashboardViewModel(
    prefsRepository: UserPreferencesRepository,
    transactionRepository: TransactionRepository,
    iouRepository: IouRepository,
    calculateBalance: CalculateBalanceUseCase
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        prefsRepository.preferences,
        transactionRepository.observeTransactions(),
        iouRepository.observeIous()
    ) { prefs, transactions, ious ->
        val summary = calculateBalance(
            openingBalancePaise = prefs.openingBalancePaise,
            transactions = transactions,
            ious = ious
        )
        DashboardUiState(
            greeting = DateUtils.greetingForHour(),
            monthLabel = DateUtils.formatMonthUpper(DateUtils.currentYearMonth()),
            summary = summary,
            recentTransactions = transactions.take(5),
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    class Factory(
        private val prefsRepository: UserPreferencesRepository,
        private val transactionRepository: TransactionRepository,
        private val iouRepository: IouRepository,
        private val calculateBalance: CalculateBalanceUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            DashboardViewModel(prefsRepository, transactionRepository, iouRepository, calculateBalance) as T
    }
}
