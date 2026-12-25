package app.nivra.ui.people

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.nivra.core.qr.IouQrCodec
import app.nivra.core.qr.QrPayload
import app.nivra.data.repository.IouRepository
import app.nivra.domain.model.IouDirection
import app.nivra.domain.model.IouStatus
import app.nivra.domain.model.IouWithDetails
import app.nivra.domain.model.Person
import app.nivra.domain.usecase.ValidateInputsUseCase
import app.nivra.domain.usecase.ValidationResult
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

data class PeopleUiState(
    val filter: PeopleFilter = PeopleFilter.ALL,
    val totalOwedToMePaise: Long = 0L,
    val totalIOwePaise: Long = 0L,
    val theyOweList: List<IouWithDetails> = emptyList(),
    val iOweList: List<IouWithDetails> = emptyList(),
    val paidList: List<IouWithDetails> = emptyList(),
    val knownPeople: List<Person> = emptyList(),
    val totalCount: Int = 0
)

class PeopleViewModel(
    private val repository: IouRepository,
    private val validator: ValidateInputsUseCase
) : ViewModel() {

    private val filter = MutableStateFlow(PeopleFilter.ALL)

    val uiState: StateFlow<PeopleUiState> = combine(
        repository.observeIous(),
        repository.observePeople(),
        filter
    ) { all, people, activeFilter ->
        val activeTheyOwe = all
            .filter { it.iou.direction == IouDirection.THEY_OWE_ME && it.status != IouStatus.PAID }
            .sortedWith(compareBy<IouWithDetails> { it.status != IouStatus.OVERDUE }.thenBy { it.iou.dueEpochDay ?: Long.MAX_VALUE })
        val activeIOwe = all
            .filter { it.iou.direction == IouDirection.I_OWE_THEM && it.status != IouStatus.PAID }
            .sortedWith(compareBy<IouWithDetails> { it.status != IouStatus.OVERDUE }.thenBy { it.iou.dueEpochDay ?: Long.MAX_VALUE })
        val paid = all.filter { it.status == IouStatus.PAID }

        PeopleUiState(
            filter = activeFilter,
            totalOwedToMePaise = activeTheyOwe.sumOf { it.remainingPaise },
            totalIOwePaise = activeIOwe.sumOf { it.remainingPaise },
            theyOweList = activeTheyOwe,
            iOweList = activeIOwe,
            paidList = paid,
            knownPeople = people,
            totalCount = all.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PeopleUiState()
    )

    fun setFilter(value: PeopleFilter) {
        filter.update { value }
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

    fun recordPayment(
        iou: IouWithDetails,
        amountInput: String,
        note: String,
        onError: (String) -> Unit,
        onSuccess: () -> Unit
    ) {
        when (val res = validator.validatePayment(amountInput, iou.remainingPaise)) {
            is ValidationResult.Invalid -> onError(res.message)
            is ValidationResult.Valid -> {
                viewModelScope.launch {
                    val result = repository.recordPayment(
                        iouId = iou.iou.id,
                        amountPaise = res.value,
                        note = note
                    )
                    if (result.isSuccess) {
                        onSuccess()
                    } else {
                        onError(result.exceptionOrNull()?.message ?: "Could not record payment")
                    }
                }
            }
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

    fun applyQrPayment(payload: QrPayload.PaymentRequest, matched: IouWithDetails, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.recordPayment(
                iouId = matched.iou.id,
                amountPaise = payload.amountPaise,
                note = "QR settlement",
                nonce = payload.nonce
            )
            onDone()
        }
    }

    class Factory(
        private val repository: IouRepository,
        private val validator: ValidateInputsUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            PeopleViewModel(repository, validator) as T
    }
}
