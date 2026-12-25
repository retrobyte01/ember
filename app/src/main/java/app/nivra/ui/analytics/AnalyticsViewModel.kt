package app.nivra.ui.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.nivra.core.date.DateUtils
import app.nivra.data.repository.TransactionRepository
import app.nivra.domain.model.MonthlyAnalytics
import app.nivra.domain.model.TransactionType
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
    val analytics: MonthlyAnalytics = MonthlyAnalytics(0, 0, 0, emptyList(), emptyList(), 0),
    val prevMonthExpensePaise: Long = 0L,
    val dailyTotalsPaise: List<Long> = emptyList(),
    val activeType: TransactionType = TransactionType.EXPENSE
)

class AnalyticsViewModel(
    transactionRepository: TransactionRepository,
    calculateAnalytics: CalculateAnalyticsUseCase
) : ViewModel() {

    private val selectedMonth = MutableStateFlow(DateUtils.currentYearMonth())
    private val activeType = MutableStateFlow(TransactionType.EXPENSE)

    val uiState: StateFlow<AnalyticsUiState> = combine(
        transactionRepository.observeTransactions(),
        selectedMonth,
        activeType
    ) { transactions, month, type ->
        val analytics = calculateAnalytics(transactions, month)
        val prevAnalytics = calculateAnalytics(transactions, month.minusMonths(1))

        val daysInMonth = month.lengthOfMonth()
        val daily = LongArray(daysInMonth)
        val (start, endExclusive) = DateUtils.monthRangeMillis(month)
        for (tx in transactions) {
            if (tx.timestampMillis in start until endExclusive && tx.type == type) {
                val day = DateUtils.millisToLocalDate(tx.timestampMillis).dayOfMonth
                if (day in 1..daysInMonth) {
                    daily[day - 1] += tx.amountPaise
                }
            }
        }

        AnalyticsUiState(
            selectedMonth = month,
            monthLabel = DateUtils.formatMonthUpper(month) + " " + month.year,
            canGoNext = month < DateUtils.currentYearMonth(),
            analytics = analytics,
            prevMonthExpensePaise = prevAnalytics.totalExpensePaise,
            dailyTotalsPaise = daily.toList(),
            activeType = type
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AnalyticsUiState()
    )

    fun setActiveType(type: TransactionType) {
        activeType.update { type }
    }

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
