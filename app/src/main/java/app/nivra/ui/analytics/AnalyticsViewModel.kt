package app.nivra.ui.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.nivra.core.date.DateUtils
import app.nivra.data.repository.BudgetRepository
import app.nivra.data.repository.TransactionRepository
import app.nivra.domain.model.CategoryId
import app.nivra.domain.model.MonthTrendPoint
import app.nivra.domain.model.MonthlyAnalytics
import app.nivra.domain.model.Transaction
import app.nivra.domain.model.TransactionType
import app.nivra.domain.usecase.CalculateAnalyticsUseCase
import app.nivra.domain.usecase.ValidateInputsUseCase
import app.nivra.domain.usecase.ValidationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class AnalyticsUiState(
    val selectedMonth: YearMonth = DateUtils.currentYearMonth(),
    val monthLabel: String = DateUtils.formatMonthUpper(DateUtils.currentYearMonth()),
    val canGoNext: Boolean = false,
    val analytics: MonthlyAnalytics = MonthlyAnalytics(0, 0, 0, emptyList(), emptyList(), 0),
    val prevMonthExpensePaise: Long = 0L,
    val dailyTotalsPaise: List<Long> = emptyList(),
    val sixMonthTrend: List<MonthTrendPoint> = emptyList(),
    val categoryBudgets: Map<CategoryId, Long> = emptyMap(),
    val avgDailyExpensePaise: Long = 0L,
    val largestExpense: Transaction? = null,
    val activeType: TransactionType = TransactionType.EXPENSE
)

class AnalyticsViewModel(
    transactionRepository: TransactionRepository,
    private val budgetRepository: BudgetRepository,
    private val calculateAnalytics: CalculateAnalyticsUseCase,
    private val validator: ValidateInputsUseCase,
    clockTick: Flow<Long> = flowOf(0L)
) : ViewModel() {

    private val selectedMonth = MutableStateFlow(DateUtils.currentYearMonth())
    private val activeType = MutableStateFlow(TransactionType.EXPENSE)

    val uiState: StateFlow<AnalyticsUiState> = combine(
        transactionRepository.observeTransactions(),
        budgetRepository.observeBudgets(),
        selectedMonth,
        activeType,
        clockTick
    ) { transactions, budgets, month, type, _ ->
        val currentMonth = DateUtils.currentYearMonth()
        val analytics = calculateAnalytics(transactions, month)
        val prevAnalytics = calculateAnalytics(transactions, month.minusMonths(1))
        val trend = calculateAnalytics.buildTrend(transactions, month, months = 6)

        val daysInMonth = month.lengthOfMonth()
        val daily = LongArray(daysInMonth)
        val (start, endExclusive) = DateUtils.monthRangeMillis(month)
        var biggestExpense: Transaction? = null
        for (tx in transactions) {
            if (tx.timestampMillis in start until endExclusive) {
                if (tx.type == type) {
                    val day = DateUtils.millisToLocalDate(tx.timestampMillis).dayOfMonth
                    if (day in 1..daysInMonth) {
                        daily[day - 1] += tx.amountPaise
                    }
                }
                if (tx.type == TransactionType.EXPENSE &&
                    (biggestExpense == null || tx.amountPaise > biggestExpense.amountPaise)
                ) {
                    biggestExpense = tx
                }
            }
        }

        val elapsedDays = if (month == currentMonth) {
            LocalDate.now().dayOfMonth.coerceAtLeast(1)
        } else {
            daysInMonth.coerceAtLeast(1)
        }
        val avgDaily = analytics.totalExpensePaise / elapsedDays

        AnalyticsUiState(
            selectedMonth = month,
            monthLabel = DateUtils.formatMonthUpper(month) + " " + month.year,
            canGoNext = month < currentMonth,
            analytics = analytics,
            prevMonthExpensePaise = prevAnalytics.totalExpensePaise,
            dailyTotalsPaise = daily.toList(),
            sixMonthTrend = trend,
            categoryBudgets = budgets,
            avgDailyExpensePaise = avgDaily,
            largestExpense = biggestExpense,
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

    fun setCategoryBudget(
        category: CategoryId,
        input: String,
        onError: (String) -> Unit,
        onSuccess: () -> Unit
    ) {
        when (val res = validator.validateOpeningBalance(input)) {
            is ValidationResult.Invalid -> onError(res.message)
            is ValidationResult.Valid -> {
                viewModelScope.launch {
                    budgetRepository.setCategoryBudget(category, res.value)
                    onSuccess()
                }
            }
        }
    }

    class Factory(
        private val transactionRepository: TransactionRepository,
        private val budgetRepository: BudgetRepository,
        private val calculateAnalytics: CalculateAnalyticsUseCase,
        private val validator: ValidateInputsUseCase,
        private val clockTick: Flow<Long>
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AnalyticsViewModel(
                transactionRepository,
                budgetRepository,
                calculateAnalytics,
                validator,
                clockTick
            ) as T
    }
}
