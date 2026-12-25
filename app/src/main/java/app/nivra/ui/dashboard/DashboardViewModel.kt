package app.nivra.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.nivra.core.date.DateUtils
import app.nivra.data.prefs.UserPreferencesRepository
import app.nivra.data.repository.BudgetRepository
import app.nivra.data.repository.IouRepository
import app.nivra.data.repository.RecurringRepository
import app.nivra.data.repository.TransactionRepository
import app.nivra.domain.model.FinanceSummary
import app.nivra.domain.model.RecurringRule
import app.nivra.domain.model.Transaction
import app.nivra.domain.model.TransactionType
import app.nivra.domain.usecase.CalculateBalanceUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class DashboardUiState(
    val greeting: String = DateUtils.greetingForHour(),
    val monthLabel: String = DateUtils.formatMonthUpper(DateUtils.currentYearMonth()),
    val summary: FinanceSummary = FinanceSummary(),
    val monthlyBudgetPaise: Long = 0L,
    val daysRemainingInMonth: Int = 1,
    val hideBalances: Boolean = false,
    val recentTransactions: List<Transaction> = emptyList(),
    val upcomingRecurring: List<RecurringRule> = emptyList(),
    val overBudgetCategoryCount: Int = 0,
    val isLoading: Boolean = true
)

class DashboardViewModel(
    private val prefsRepository: UserPreferencesRepository,
    transactionRepository: TransactionRepository,
    iouRepository: IouRepository,
    recurringRepository: RecurringRepository,
    budgetRepository: BudgetRepository,
    calculateBalance: CalculateBalanceUseCase,
    clockTick: Flow<Long> = flowOf(0L)
) : ViewModel() {

    private val sourcesFlow = combine(
        prefsRepository.preferences,
        transactionRepository.observeTransactions(),
        iouRepository.observeIous(),
        recurringRepository.observeAll()
    ) { prefs, transactions, ious, recurring ->
        listOf(prefs, transactions, ious, recurring)
    }

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<DashboardUiState> = combine(
        sourcesFlow,
        budgetRepository.observeBudgets(),
        clockTick
    ) { tuple, catBudgets, _ ->
        val prefs = tuple[0] as app.nivra.data.prefs.UserPreferences
        val transactions = tuple[1] as List<Transaction>
        val ious = tuple[2] as List<app.nivra.domain.model.IouWithDetails>
        val recurring = tuple[3] as List<RecurringRule>

        val ym = DateUtils.currentYearMonth()
        val summary = calculateBalance(
            openingBalancePaise = prefs.openingBalancePaise,
            transactions = transactions,
            ious = ious,
            yearMonth = ym
        )
        val today = LocalDate.now()
        val todayEpoch = today.toEpochDay()
        val daysLeft = (today.lengthOfMonth() - today.dayOfMonth + 1).coerceAtLeast(1)

        val upcoming = recurring
            .filter { it.active && it.nextDueEpochDay <= todayEpoch + 7L }
            .sortedBy { it.nextDueEpochDay }

        var overCount = 0
        if (catBudgets.isNotEmpty()) {
            val (start, endEx) = DateUtils.monthRangeMillis(ym)
            val spentByCat = HashMap<app.nivra.domain.model.CategoryId, Long>()
            for (tx in transactions) {
                if (tx.type == TransactionType.EXPENSE && tx.timestampMillis in start until endEx) {
                    spentByCat[tx.category] = (spentByCat[tx.category] ?: 0L) + tx.amountPaise
                }
            }
            for ((cat, limit) in catBudgets) {
                if (limit > 0L && (spentByCat[cat] ?: 0L) > limit) {
                    overCount++
                }
            }
        }

        DashboardUiState(
            greeting = DateUtils.greetingForHour(),
            monthLabel = DateUtils.formatMonthUpper(ym),
            summary = summary,
            monthlyBudgetPaise = prefs.monthlyBudgetPaise,
            daysRemainingInMonth = daysLeft,
            hideBalances = prefs.hideBalances,
            recentTransactions = transactions.take(5),
            upcomingRecurring = upcoming,
            overBudgetCategoryCount = overCount,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    fun toggleHideBalances() {
        val current = uiState.value.hideBalances
        viewModelScope.launch {
            prefsRepository.setHideBalances(!current)
        }
    }

    class Factory(
        private val prefsRepository: UserPreferencesRepository,
        private val transactionRepository: TransactionRepository,
        private val iouRepository: IouRepository,
        private val recurringRepository: RecurringRepository,
        private val budgetRepository: BudgetRepository,
        private val calculateBalance: CalculateBalanceUseCase,
        private val clockTick: Flow<Long>
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            DashboardViewModel(
                prefsRepository,
                transactionRepository,
                iouRepository,
                recurringRepository,
                budgetRepository,
                calculateBalance,
                clockTick
            ) as T
    }
}
