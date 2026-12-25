package app.ember.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.ember.data.prefs.UserPreferencesRepository
import app.ember.domain.usecase.ValidateInputsUseCase
import app.ember.domain.usecase.ValidationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingUiState(
    val step: Int = 0, // 0 = Welcome, 1 = Starting Balance
    val amountInput: String = "",
    val error: String? = null,
    val isSaving: Boolean = false
)

class OnboardingViewModel(
    private val prefsRepository: UserPreferencesRepository,
    private val validator: ValidateInputsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun goToBalanceStep() {
        _uiState.update { it.copy(step = 1, error = null) }
    }

    fun goBack() {
        _uiState.update { it.copy(step = 0, error = null) }
    }

    fun onAmountChange(value: String) {
        val filtered = value.filter { it.isDigit() || it == '.' || it == ',' }
        _uiState.update { it.copy(amountInput = filtered, error = null) }
    }

    fun setQuickAmount(rupees: Long) {
        _uiState.update { it.copy(amountInput = rupees.toString(), error = null) }
    }

    fun complete() {
        val current = _uiState.value
        if (current.isSaving) return
        when (val res = validator.validateOpeningBalance(current.amountInput)) {
            is ValidationResult.Invalid -> {
                _uiState.update { it.copy(error = res.message) }
            }
            is ValidationResult.Valid -> {
                _uiState.update { it.copy(isSaving = true, error = null) }
                viewModelScope.launch {
                    prefsRepository.completeOnboarding(res.value)
                }
            }
        }
    }

    class Factory(
        private val prefsRepository: UserPreferencesRepository,
        private val validator: ValidateInputsUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            OnboardingViewModel(prefsRepository, validator) as T
    }
}
