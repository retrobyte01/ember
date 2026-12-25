package app.nivra.ui.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.nivra.core.date.DateUtils
import app.nivra.data.repository.RecurringRepository
import app.nivra.data.repository.TransactionRepository
import app.nivra.domain.model.CategoryId
import app.nivra.domain.model.RecurringFrequency
import app.nivra.domain.model.RecurringRule
import app.nivra.domain.model.Transaction
import app.nivra.domain.model.TransactionType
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

enum class TypeFilter(val label: String) {
    ALL("All"),
    EXPENSE("Expenses"),
    INCOME("Income")
}

data class DayTransactionGroup(
    val header: String,
    val items: List<Transaction>
)

data class TransactionsUiState(
    val searchQuery: String = "",
    val typeFilter: TypeFilter = TypeFilter.ALL,
    val categoryFilter: CategoryId? = null,
    val newestFirst: Boolean = true,
    val groups: List<DayTransactionGroup> = emptyList(),
    val totalCount: Int = 0
)

private data class FilterState(
    val query: String = "",
    val typeFilter: TypeFilter = TypeFilter.ALL,
    val categoryFilter: CategoryId? = null,
    val newestFirst: Boolean = true
)

class TransactionsViewModel(
    private val repository: TransactionRepository,
    private val recurringRepository: RecurringRepository,
    val validator: ValidateInputsUseCase,
    clockTick: Flow<Long> = flowOf(0L)
) : ViewModel() {

    private val filters = MutableStateFlow(FilterState())

    val recurringRules: StateFlow<List<RecurringRule>> = recurringRepository.observeAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val uiState: StateFlow<TransactionsUiState> = combine(
        repository.observeTransactions(),
        filters,
        clockTick
    ) { all, f, _ ->
        val q = f.query.trim().lowercase()
        val filtered = all.filter { tx ->
            val matchesType = when (f.typeFilter) {
                TypeFilter.ALL -> true
                TypeFilter.EXPENSE -> tx.type == TransactionType.EXPENSE
                TypeFilter.INCOME -> tx.type == TransactionType.INCOME
            }
            val matchesCat = f.categoryFilter == null || tx.category == f.categoryFilter
            val matchesQuery = q.isEmpty() ||
                tx.category.label.lowercase().contains(q) ||
                tx.note.lowercase().contains(q) ||
                (tx.amountPaise / 100L).toString().contains(q)
            matchesType && matchesCat && matchesQuery
        }

        val sorted = if (f.newestFirst) {
            filtered.sortedWith(compareByDescending<Transaction> { it.timestampMillis }.thenByDescending { it.id })
        } else {
            filtered.sortedWith(compareBy<Transaction> { it.timestampMillis }.thenBy { it.id })
        }

        val today = LocalDate.now()
        val groups = sorted
            .groupBy { DateUtils.millisToLocalDate(it.timestampMillis) }
            .entries
            .let { entries ->
                if (f.newestFirst) entries.sortedByDescending { it.key }
                else entries.sortedBy { it.key }
            }
            .map { (date, items) ->
                DayTransactionGroup(
                    header = DateUtils.formatDayHeader(date, today),
                    items = items
                )
            }

        TransactionsUiState(
            searchQuery = f.query,
            typeFilter = f.typeFilter,
            categoryFilter = f.categoryFilter,
            newestFirst = f.newestFirst,
            groups = groups,
            totalCount = all.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionsUiState()
    )

    fun setSearchQuery(query: String) {
        filters.update { it.copy(query = query) }
    }

    fun setTypeFilter(typeFilter: TypeFilter) {
        filters.update { it.copy(typeFilter = typeFilter, categoryFilter = null) }
    }

    fun setCategoryFilter(category: CategoryId?) {
        filters.update { it.copy(categoryFilter = if (it.categoryFilter == category) null else category) }
    }

    fun toggleSortOrder() {
        filters.update { it.copy(newestFirst = !it.newestFirst) }
    }

    fun saveTransaction(
        existingId: Long,
        type: TransactionType,
        amountInput: String,
        category: CategoryId,
        timestampMillis: Long,
        note: String,
        recurringFrequency: RecurringFrequency? = null,
        onError: (String) -> Unit,
        onSuccess: () -> Unit
    ) {
        when (val res = validator.validatePositiveAmount(amountInput)) {
            is ValidationResult.Invalid -> onError(res.message)
            is ValidationResult.Valid -> {
                viewModelScope.launch {
                    val tx = Transaction(
                        id = existingId,
                        type = type,
                        amountPaise = res.value,
                        category = category,
                        timestampMillis = timestampMillis,
                        note = note.trim()
                    )
                    if (existingId == 0L) {
                        repository.addTransaction(tx)
                        if (recurringFrequency != null) {
                            val startDay = DateUtils.millisToLocalDate(timestampMillis).toEpochDay()
                            recurringRepository.addRule(
                                RecurringRule(
                                    type = type,
                                    amountPaise = res.value,
                                    category = category,
                                    note = note.trim(),
                                    frequency = recurringFrequency,
                                    nextDueEpochDay = recurringFrequency.advance(startDay),
                                    active = true
                                )
                            )
                        }
                    } else {
                        repository.updateTransaction(tx)
                    }
                    onSuccess()
                }
            }
        }
    }

    fun duplicateToday(tx: Transaction, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            repository.addTransaction(
                tx.copy(
                    id = 0L,
                    timestampMillis = now,
                    createdAtMillis = now
                )
            )
            onDone()
        }
    }

    fun addRecurringRule(
        type: TransactionType,
        amountInput: String,
        category: CategoryId,
        frequency: RecurringFrequency,
        startEpochDay: Long,
        note: String,
        onError: (String) -> Unit,
        onSuccess: () -> Unit
    ) {
        when (val res = validator.validatePositiveAmount(amountInput)) {
            is ValidationResult.Invalid -> onError(res.message)
            is ValidationResult.Valid -> {
                viewModelScope.launch {
                    recurringRepository.addRule(
                        RecurringRule(
                            type = type,
                            amountPaise = res.value,
                            category = category,
                            note = note.trim(),
                            frequency = frequency,
                            nextDueEpochDay = startEpochDay,
                            active = true
                        )
                    )
                    recurringRepository.processDueRules()
                    onSuccess()
                }
            }
        }
    }

    fun toggleRecurringRule(rule: RecurringRule) {
        viewModelScope.launch {
            recurringRepository.setActive(rule, !rule.active)
        }
    }

    fun deleteRecurringRule(id: Long) {
        viewModelScope.launch {
            recurringRepository.deleteRule(id)
        }
    }

    fun runDueRecurringNow() {
        viewModelScope.launch {
            recurringRepository.processDueRules()
        }
    }

    fun deleteTransaction(id: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
            onDone()
        }
    }

    class Factory(
        private val repository: TransactionRepository,
        private val recurringRepository: RecurringRepository,
        private val validator: ValidateInputsUseCase,
        private val clockTick: Flow<Long>
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            TransactionsViewModel(repository, recurringRepository, validator, clockTick) as T
    }
}
