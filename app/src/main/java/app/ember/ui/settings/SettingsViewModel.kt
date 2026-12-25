package app.ember.ui.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.ember.core.launcher.LauncherIconManager
import app.ember.core.security.PinHasher
import app.ember.data.backup.BackupManager
import app.ember.data.backup.BackupPayload
import app.ember.data.prefs.UserPreferences
import app.ember.data.prefs.UserPreferencesRepository
import app.ember.data.repository.BudgetRepository
import app.ember.data.repository.IouRepository
import app.ember.data.repository.RecurringRepository
import app.ember.data.repository.TransactionRepository
import app.ember.domain.model.AppCurrency
import app.ember.domain.model.AppLauncherIcon
import app.ember.domain.model.AppTheme
import app.ember.domain.usecase.ValidateInputsUseCase
import app.ember.domain.usecase.ValidationResult
import java.time.YearMonth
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
    private val recurringRepository: RecurringRepository,
    private val budgetRepository: BudgetRepository,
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

    private val _selectedLauncherIcon = MutableStateFlow<AppLauncherIcon?>(null)
    val selectedLauncherIcon: StateFlow<AppLauncherIcon?> = _selectedLauncherIcon.asStateFlow()

    fun loadCurrentIcon(context: Context) {
        if (_selectedLauncherIcon.value == null) {
            _selectedLauncherIcon.value = LauncherIconManager.currentIcon(context)
        }
    }

    fun selectLauncherIcon(context: Context, icon: AppLauncherIcon) {
        LauncherIconManager.applyIcon(context, icon)
        _selectedLauncherIcon.value = icon
        _statusMessage.value = SettingsMessage(
            "App icon set to ${icon.title} (${icon.launcherLabel}). Home screen may take a moment to refresh."
        )
    }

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

    fun setHideBalances(hide: Boolean) {
        viewModelScope.launch {
            prefsRepository.setHideBalances(hide)
        }
    }

    fun setFlagSecure(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setFlagSecure(enabled)
        }
    }

    fun setDisplayName(name: String) {
        viewModelScope.launch {
            prefsRepository.setDisplayName(name)
        }
    }

    fun updateMonthlyBudget(
        input: String,
        onError: (String) -> Unit,
        onSuccess: () -> Unit
    ) {
        when (val res = validator.validateOpeningBalance(input)) {
            is ValidationResult.Invalid -> onError(res.message)
            is ValidationResult.Valid -> {
                viewModelScope.launch {
                    prefsRepository.setMonthlyBudget(res.value)
                    onSuccess()
                }
            }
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

    fun exportCsv(uri: Uri) {
        viewModelScope.launch {
            val res = backupManager.exportCsvToUri(uri)
            _statusMessage.value = if (res.isSuccess) {
                SettingsMessage("CSV exported (${res.getOrThrow()} transactions).")
            } else {
                SettingsMessage(
                    res.exceptionOrNull()?.message ?: "CSV export failed",
                    isError = true
                )
            }
        }
    }

    fun exportPdfStatement(uri: Uri, month: YearMonth) {
        viewModelScope.launch {
            val res = backupManager.exportPdfStatementToUri(uri, month)
            _statusMessage.value = if (res.isSuccess) {
                SettingsMessage("PDF statement saved (${res.getOrThrow()} monthly transactions).")
            } else {
                SettingsMessage(
                    res.exceptionOrNull()?.message ?: "PDF export failed",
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
            _statusMessage.value = SettingsMessage("Separate Ember PIN enabled.")
        }
    }

    fun setAllowBiometricWithPin(allow: Boolean) {
        viewModelScope.launch {
            prefsRepository.setAllowBiometricWithPin(allow)
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            budgetRepository.deleteAll()
            recurringRepository.deleteAll()
            transactionRepository.deleteAll()
            iouRepository.deleteAll()
            prefsRepository.resetAll()
        }
    }

    class Factory(
        private val prefsRepository: UserPreferencesRepository,
        private val transactionRepository: TransactionRepository,
        private val iouRepository: IouRepository,
        private val recurringRepository: RecurringRepository,
        private val budgetRepository: BudgetRepository,
        private val backupManager: BackupManager,
        private val validator: ValidateInputsUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SettingsViewModel(
                prefsRepository,
                transactionRepository,
                iouRepository,
                recurringRepository,
                budgetRepository,
                backupManager,
                validator
            ) as T
    }
}
