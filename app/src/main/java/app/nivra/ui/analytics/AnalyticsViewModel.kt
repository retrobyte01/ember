package app.nivra.ui.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.nivra.core.date.DateUtils
import app.nivra.data.repository.TransactionRepository
import app.nivra.domain.model.MonthlyAnalytics
import app.nivra.domain.usecase.CalculateAnalyticsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.YearMonth

data class AnalyticsUiState(
    val selectedMonth: YearMonth = DateUtils.currentYearMonth(),
    val monthLabel: String = DateUtils.formatMonthUpper(DateUtils.currentYearMonth()),
    val canGoNext: Boolean = false,
    val analytics: MonthlyAnalytics = MonthlyAnalytics(0, 0, 0, emptyList(), emptyList(), 0)
)

class AnalyticsViewModel(
    transactionRepository: TransactionRepository,
    calculateAnalytics: CalculateAnalyticsUseCase
) : ViewModel() {

    private val selectedMonth = MutableStateFlow(DateUtils.currentYearMonth())

    val uiState: StateFlow<AnalyticsUiState> = combine(
        transactionRepository.observeTransactions(),
        selectedMonth
    ) { transactions, month ->
        val analytics = calculateAnalytics(transactions, month)
        AnalyticsUiState(
            selectedMonth = month,
            monthLabel = DateUtils.formatMonthUpper(month) + " " + month.year,
            canGoNext = month < DateUtils.currentYearMonth(),
            analytics = analytics
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AnalyticsUiState()
    )

    fun previousMonth() {
        selectedMonth.update { it.minusMonths(1) }
    }

    fun nextMonth() {
        val current = DateUtils.currentYearMonth()
        selectedMonth.update { if (it < current) it.plusMonths(1) else it }
    }

    class Factory(
        private val transactionRepository: TransactionRepository,
        private val calculateAnalytics: CalculateAnalyticsUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AnalyticsViewModel(transactionRepository, calculateAnalytics) as T
    }
}
