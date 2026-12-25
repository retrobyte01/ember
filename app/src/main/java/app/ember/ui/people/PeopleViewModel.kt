package app.ember.ui.people

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.ember.core.qr.IouQrCodec
import app.ember.core.qr.QrPayload
import app.ember.data.prefs.UserPreferencesRepository
import app.ember.data.repository.IouRepository
import app.ember.data.repository.TransactionRepository
import app.ember.domain.model.AppCurrency
import app.ember.domain.model.CategoryId
import app.ember.domain.model.IouDirection
import app.ember.domain.model.IouStatus
import app.ember.domain.model.IouWithDetails
import app.ember.domain.model.Person
import app.ember.domain.model.Transaction
import app.ember.domain.model.TransactionType
import app.ember.domain.usecase.ValidateInputsUseCase
import app.ember.domain.usecase.ValidationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PeopleFilter(val label: String) {
    ALL("Active"),
    THEY_OWE_ME("They owe"),
    I_OWE_THEM("You owe"),
    PAID("Paid")
}

enum class PeopleSort(val label: String) {
    DUE_SOONEST("Due soon"),
    HIGHEST("Highest"),
    RECENT("Recent")
}

data class PeopleUiState(
    val filter: PeopleFilter = PeopleFilter.ALL,
    val sort: PeopleSort = PeopleSort.DUE_SOONEST,
    val searchQuery: String = "",
    val totalOwedToMePaise: Long = 0L,
    val totalIOwePaise: Long = 0L,
    val theyOweList: List<IouWithDetails> = emptyList(),
    val iOweList: List<IouWithDetails> = emptyList(),
    val paidList: List<IouWithDetails> = emptyList(),
    val knownPeople: List<Person> = emptyList(),
    val displayName: String = "",
    val currency: AppCurrency = AppCurrency.INR,
    val totalCount: Int = 0
)

private data class PeopleFilters(
    val filter: PeopleFilter = PeopleFilter.ALL,
    val sort: PeopleSort = PeopleSort.DUE_SOONEST,
    val query: String = ""
)

class PeopleViewModel(
    private val repository: IouRepository,
    private val transactionRepository: TransactionRepository,
    private val prefsRepository: UserPreferencesRepository,
    private val validator: ValidateInputsUseCase
) : ViewModel() {

    private val filters = MutableStateFlow(PeopleFilters())

    val uiState: StateFlow<PeopleUiState> = combine(
        repository.observeIous(),
        repository.observePeople(),
        prefsRepository.preferences,
        filters
    ) { all, people, prefs, f ->
        val q = f.query.trim().lowercase()
        val matching = if (q.isEmpty()) all else {
            all.filter {
                it.person.name.lowercase().contains(q) ||
                    it.iou.reason.lowercase().contains(q) ||
                    it.iou.note.lowercase().contains(q)
            }
        }

        val comparator = when (f.sort) {
            PeopleSort.DUE_SOONEST -> compareBy<IouWithDetails> { it.status != IouStatus.OVERDUE }
                .thenBy { it.iou.dueEpochDay ?: Long.MAX_VALUE }
                .thenByDescending { it.iou.createdAtMillis }
            PeopleSort.HIGHEST -> compareByDescending<IouWithDetails> { it.remainingPaise }
                .thenByDescending { it.iou.originalAmountPaise }
            PeopleSort.RECENT -> compareByDescending<IouWithDetails> { it.iou.createdAtMillis }
                .thenByDescending { it.iou.id }
        }

        val activeTheyOwe = matching
            .filter { it.iou.direction == IouDirection.THEY_OWE_ME && it.status != IouStatus.PAID }
            .sortedWith(comparator)
        val activeIOwe = matching
            .filter { it.iou.direction == IouDirection.I_OWE_THEM && it.status != IouStatus.PAID }
            .sortedWith(comparator)
        val paid = matching
            .filter { it.status == IouStatus.PAID }
            .sortedByDescending { it.iou.createdAtMillis }

        val allActiveTheyOwe = all.filter { it.iou.direction == IouDirection.THEY_OWE_ME && it.status != IouStatus.PAID }
        val allActiveIOwe = all.filter { it.iou.direction == IouDirection.I_OWE_THEM && it.status != IouStatus.PAID }

        PeopleUiState(
            filter = f.filter,
            sort = f.sort,
            searchQuery = f.query,
            totalOwedToMePaise = allActiveTheyOwe.sumOf { it.remainingPaise },
            totalIOwePaise = allActiveIOwe.sumOf { it.remainingPaise },
            theyOweList = activeTheyOwe,
            iOweList = activeIOwe,
            paidList = paid,
            knownPeople = people,
            displayName = prefs.displayName,
            currency = prefs.selectedCurrency,
            totalCount = all.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PeopleUiState()
    )

    fun setFilter(value: PeopleFilter) {
        filters.update { it.copy(filter = value) }
    }

    fun setSearchQuery(query: String) {
        filters.update { it.copy(query = query) }
    }

    fun cycleSort() {
        filters.update {
            val entries = PeopleSort.entries
            val next = entries[(entries.indexOf(it.sort) + 1) % entries.size]
            it.copy(sort = next)
        }
    }

    fun createIou(
        personName: String,
        direction: IouDirection,
        amountInput: String,
        reason: String,
        createdEpochDay: Long,
        dueEpochDay: Long?,
        note: String,
        onError: (String) -> Unit,
        onSuccess: () -> Unit
    ) {
        val nameRes = validator.validatePersonName(personName)
        if (nameRes is ValidationResult.Invalid) { onError(nameRes.message); return }
        val amountRes = validator.validatePositiveAmount(amountInput)
        if (amountRes is ValidationResult.Invalid) { onError(amountRes.message); return }
        val reasonRes = validator.validateReason(reason)
        if (reasonRes is ValidationResult.Invalid) { onError(reasonRes.message); return }
        val dueRes = validator.validateDueDate(createdEpochDay, dueEpochDay)
        if (dueRes is ValidationResult.Invalid) { onError(dueRes.message); return }

        viewModelScope.launch {
            repository.createIou(
                personName = (nameRes as ValidationResult.Valid).value,
                direction = direction,
                amountPaise = (amountRes as ValidationResult.Valid).value,
                reason = (reasonRes as ValidationResult.Valid).value,
                createdEpochDay = createdEpochDay,
                dueEpochDay = (dueRes as ValidationResult.Valid).value,
                note = note
            )
            onSuccess()
        }
    }

    fun updateIou(
        iou: IouWithDetails,
        personName: String,
        direction: IouDirection,
        amountInput: String,
        reason: String,
        createdEpochDay: Long,
        dueEpochDay: Long?,
        note: String,
        onError: (String) -> Unit,
        onSuccess: () -> Unit
    ) {
        val nameRes = validator.validatePersonName(personName)
        if (nameRes is ValidationResult.Invalid) { onError(nameRes.message); return }
        val amountRes = validator.validatePositiveAmount(amountInput)
        if (amountRes is ValidationResult.Invalid) { onError(amountRes.message); return }
        val newAmount = (amountRes as ValidationResult.Valid).value
        if (newAmount < iou.paidPaise) {
            onError("Amount cannot be below already paid balance")
            return
        }
        val reasonRes = validator.validateReason(reason)
        if (reasonRes is ValidationResult.Invalid) { onError(reasonRes.message); return }
        val dueRes = validator.validateDueDate(createdEpochDay, dueEpochDay)
        if (dueRes is ValidationResult.Invalid) { onError(dueRes.message); return }

        viewModelScope.launch {
            val res = repository.updateIou(
                iouId = iou.iou.id,
                personName = (nameRes as ValidationResult.Valid).value,
                direction = direction,
                amountPaise = newAmount,
                reason = (reasonRes as ValidationResult.Valid).value,
                createdEpochDay = createdEpochDay,
                dueEpochDay = (dueRes as ValidationResult.Valid).value,
                note = note
            )
            if (res.isSuccess) onSuccess()
            else onError(res.exceptionOrNull()?.message ?: "Could not update IOU")
        }
    }

    fun recordPayment(
        iou: IouWithDetails,
        amountInput: String,
        note: String,
        alsoRecordTransaction: Boolean,
        onError: (String) -> Unit,
        onSuccess: () -> Unit
    ) {
        when (val res = validator.validatePayment(amountInput, iou.remainingPaise, uiState.value.currency)) {
            is ValidationResult.Invalid -> onError(res.message)
            is ValidationResult.Valid -> {
                viewModelScope.launch {
                    val now = System.currentTimeMillis()
                    val result = repository.recordPayment(
                        iouId = iou.iou.id,
                        amountPaise = res.value,
                        paidAtMillis = now,
                        note = note
                    )
                    if (result.isSuccess) {
                        if (alsoRecordTransaction) {
                            addLinkedTransaction(iou, res.value, now)
                        }
                        onSuccess()
                    } else {
                        onError(result.exceptionOrNull()?.message ?: "Could not record payment")
                    }
                }
            }
        }
    }

    private suspend fun addLinkedTransaction(iou: IouWithDetails, amountPaise: Long, now: Long) {
        val txType = if (iou.iou.direction == IouDirection.THEY_OWE_ME) {
            TransactionType.INCOME
        } else {
            TransactionType.EXPENSE
        }
        val category = if (txType == TransactionType.INCOME) CategoryId.REFUND else CategoryId.OTHER
        val label = if (txType == TransactionType.INCOME) {
            "Repaid by ${iou.person.name}: ${iou.iou.reason}"
        } else {
            "Paid ${iou.person.name}: ${iou.iou.reason}"
        }
        transactionRepository.addTransaction(
            Transaction(
                type = txType,
                amountPaise = amountPaise,
                category = category,
                timestampMillis = now,
                note = label.take(120)
            )
        )
    }

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            prefsRepository.setDisplayName(name)
        }
    }

    fun deletePayment(paymentId: Long) {
        viewModelScope.launch {
            repository.deletePayment(paymentId)
        }
    }

    fun deleteIou(iouId: Long, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.deleteIou(iouId)
            onDone()
        }
    }

    suspend fun ensureExternalRef(iouId: Long): String = repository.ensureExternalRef(iouId)

    fun processScannedQr(raw: String, onResult: (PendingQrAction) -> Unit) {
        val decoded = IouQrCodec.decode(raw)
        if (decoded.isFailure) {
            onResult(PendingQrAction.Error(decoded.exceptionOrNull()?.message ?: "Unrecognized QR code"))
            return
        }
        viewModelScope.launch {
            when (val payload = decoded.getOrThrow()) {
                is QrPayload.NewIouRequest -> {
                    val exists = repository.findByExternalRef(payload.ref) != null
                    onResult(PendingQrAction.AddIou(payload, alreadyExists = exists))
                }
                is QrPayload.PaymentRequest -> {
                    val matched = repository.findByExternalRef(payload.ref)
                    val alreadyApplied = repository.hasPaymentNonce(payload.nonce)
                    onResult(PendingQrAction.ApplyPayment(payload, matched, alreadyApplied))
                }
            }
        }
    }

    fun applyQrNewIou(payload: QrPayload.NewIouRequest, personName: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.createIou(
                personName = personName,
                direction = payload.receiverDirection,
                amountPaise = payload.amountPaise,
                reason = payload.reason,
                createdEpochDay = payload.createdEpochDay,
                dueEpochDay = payload.dueEpochDay,
                note = payload.note,
                externalRef = payload.ref
            )
            onDone()
        }
    }

    fun applyQrPayment(
        payload: QrPayload.PaymentRequest,
        matched: IouWithDetails,
        alsoRecordTransaction: Boolean,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val result = repository.recordPayment(
                iouId = matched.iou.id,
                amountPaise = payload.amountPaise,
                paidAtMillis = now,
                note = "QR settlement",
                nonce = payload.nonce
            )
            if (result.isSuccess && alsoRecordTransaction) {
                addLinkedTransaction(matched, payload.amountPaise, now)
            }
            onDone()
        }
    }

    class Factory(
        private val repository: IouRepository,
        private val transactionRepository: TransactionRepository,
        private val prefsRepository: UserPreferencesRepository,
        private val validator: ValidateInputsUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            PeopleViewModel(repository, transactionRepository, prefsRepository, validator) as T
    }
}
