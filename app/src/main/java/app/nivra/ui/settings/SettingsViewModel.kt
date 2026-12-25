package app.nivra.ui.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.nivra.core.security.PinHasher
import app.nivra.data.backup.BackupManager
import app.nivra.data.backup.BackupPayload
import app.nivra.data.prefs.UserPreferences
import app.nivra.data.prefs.UserPreferencesRepository
import app.nivra.data.repository.IouRepository
import app.nivra.data.repository.TransactionRepository
import app.nivra.domain.model.AppCurrency
import app.nivra.domain.model.AppTheme
import app.nivra.domain.usecase.ValidateInputsUseCase
import app.nivra.domain.usecase.ValidationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SettingsMessage(
    val text: String,
    val isError: Boolean = false
)

class SettingsViewModel(
    private val prefsRepository: UserPreferencesRepository,
    private val transactionRepository: TransactionRepository,
    private val iouRepository: IouRepository,
    private val backupManager: BackupManager,
    private val validator: ValidateInputsUseCase
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = prefsRepository.preferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences()
        )

    private val _pendingImport = MutableStateFlow<BackupPayload?>(null)
    val pendingImport: StateFlow<BackupPayload?> = _pendingImport.asStateFlow()

    private val _statusMessage = MutableStateFlow<SettingsMessage?>(null)
    val statusMessage: StateFlow<SettingsMessage?> = _statusMessage.asStateFlow()

    fun showMessage(text: String, isError: Boolean = false) {
        _statusMessage.value = SettingsMessage(text, isError)
    }

    fun clearMessage() {
        _statusMessage.value = null
    }

    fun selectTheme(theme: AppTheme) {
        viewModelScope.launch {
            prefsRepository.setTheme(theme)
        }
    }

    fun selectCurrency(currency: AppCurrency) {
        viewModelScope.launch {
            prefsRepository.setCurrency(currency)
        }
    }

    fun updateOpeningBalance(
        input: String,
        onError: (String) -> Unit,
        onSuccess: () -> Unit
    ) {
        when (val res = validator.validateOpeningBalance(input)) {
            is ValidationResult.Invalid -> onError(res.message)
            is ValidationResult.Valid -> {
                viewModelScope.launch {
                    prefsRepository.updateOpeningBalance(res.value)
                    onSuccess()
                }
            }
        }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            val res = backupManager.exportToUri(uri)
            _statusMessage.value = if (res.isSuccess) {
                val p = res.getOrThrow()
                SettingsMessage(
                    "Backup exported: ${p.transactions.size} transactions, ${p.ious.size} IOUs."
                )
            } else {
                SettingsMessage(
                    res.exceptionOrNull()?.message ?: "Export failed",
                    isError = true
                )
            }
        }
    }

    fun previewImport(uri: Uri) {
        viewModelScope.launch {
            val res = backupManager.readFromUri(uri)
            if (res.isSuccess) {
                _pendingImport.value = res.getOrThrow()
            } else {
                _statusMessage.value = SettingsMessage(
                    res.exceptionOrNull()?.message ?: "Invalid backup file",
                    isError = true
                )
            }
        }
    }

    fun cancelImport() {
        _pendingImport.value = null
    }

    fun confirmImport() {
        val payload = _pendingImport.value ?: return
        _pendingImport.value = null
        viewModelScope.launch {
            val res = backupManager.restorePayload(payload)
            _statusMessage.value = if (res.isSuccess) {
                SettingsMessage(
                    "Restored ${payload.transactions.size} transactions and ${payload.ious.size} IOUs."
                )
            } else {
                SettingsMessage(
                    res.exceptionOrNull()?.message ?: "Restore failed",
                    isError = true
                )
            }
        }
    }

    fun disableLock() {
        viewModelScope.launch {
            prefsRepository.disableLock()
            _statusMessage.value = SettingsMessage("App lock turned off.")
        }
    }

    fun enableDeviceCredentialLock() {
        viewModelScope.launch {
            prefsRepository.enableDeviceCredentialLock()
            _statusMessage.value = SettingsMessage("Device lock screen protection enabled.")
        }
    }

    fun enableCustomPinLock(pin: String, allowBiometric: Boolean) {
        viewModelScope.launch {
            val hashed = withContext(Dispatchers.Default) { PinHasher.hashPin(pin) }
            prefsRepository.enableCustomPinLock(
                pinHash = hashed.hashBase64,
                pinSalt = hashed.saltBase64,
                allowBiometric = allowBiometric
            )
            _statusMessage.value = SettingsMessage("Separate Nivra PIN enabled.")
        }
    }

    fun setAllowBiometricWithPin(allow: Boolean) {
        viewModelScope.launch {
            prefsRepository.setAllowBiometricWithPin(allow)
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            transactionRepository.deleteAll()
            iouRepository.deleteAll()
            prefsRepository.resetOnboarding()
        }
    }

    class Factory(
        private val prefsRepository: UserPreferencesRepository,
        private val transactionRepository: TransactionRepository,
        private val iouRepository: IouRepository,
        private val backupManager: BackupManager,
        private val validator: ValidateInputsUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SettingsViewModel(
                prefsRepository,
                transactionRepository,
                iouRepository,
                backupManager,
                validator
            ) as T
    }
}
