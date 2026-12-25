package app.ember

import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import app.ember.core.security.BiometricAvailability
import app.ember.core.security.BiometricHelper
import app.ember.data.prefs.UserPreferences
import app.ember.domain.model.AppLockMode
import app.ember.ui.components.EmberBackdrop
import app.ember.ui.navigation.EmberMainShell
import app.ember.ui.onboarding.OnboardingScreen
import app.ember.ui.onboarding.OnboardingViewModel
import app.ember.ui.security.LockScreen
import app.ember.ui.theme.Ember
import app.ember.ui.theme.EmberTheme
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {

    private var isUnlocked by mutableStateOf(false)
    private var suppressLockUntilMillis = 0L
    private var lastStoppedAtMillis = 0L
    private var pendingSensitiveAction: (() -> Unit)? by mutableStateOf(null)

    override fun onStop() {
        super.onStop()
        lastStoppedAtMillis = System.currentTimeMillis()
    }

    override fun onStart() {
        super.onStart()
        val now = System.currentTimeMillis()
        if (lastStoppedAtMillis > 0L) {
            if (now <= suppressLockUntilMillis) {
                suppressLockUntilMillis = 0L
            } else if (now - lastStoppedAtMillis > 500L) {
                isUnlocked = false
            }
        }
        val app = application as EmberApp
        app.container.refreshClock()
        lifecycleScope.launch {
            app.container.recurringRepository.processDueRules()
        }
    }

    private fun armShortLockSuppression() {
        // Short 15-second window strictly for OS pickers/prompts; resets immediately on return
        suppressLockUntilMillis = System.currentTimeMillis() + 15_000L
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val container = (application as EmberApp).container

        setContent {
            val prefs by container.preferencesRepository.preferences.collectAsState(initial = null)
            val currentPrefs = prefs ?: UserPreferences()

            LaunchedEffect(currentPrefs.flagSecureEnabled) {
                if (currentPrefs.flagSecureEnabled) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            EmberTheme(
                theme = currentPrefs.selectedTheme,
                currency = currentPrefs.selectedCurrency,
                hideBalances = currentPrefs.hideBalances
            ) {
                val isLight = Ember.spec.isLightAppearance
                LaunchedEffect(isLight) {
                    val style = if (isLight) {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    }
                    enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                }

                val lockActive = currentPrefs.onboardingCompleted &&
                    currentPrefs.appLockMode != AppLockMode.OFF &&
                    (!isUnlocked || pendingSensitiveAction != null)

                when {
                    prefs == null -> {
                        EmberBackdrop { Box(Modifier.fillMaxSize()) }
                    }
                    !currentPrefs.onboardingCompleted -> {
                        val onboardingVm: OnboardingViewModel = viewModel(
                            factory = OnboardingViewModel.Factory(
                                container.preferencesRepository,
                                container.validateInputs
                            )
                        )
                        OnboardingScreen(viewModel = onboardingVm)
                    }
                    lockActive -> {
                        val canStrongBio = BiometricHelper.checkStrongBiometricAvailability(this) ==
                            BiometricAvailability.AVAILABLE
                        val isSensitiveConfirm = pendingSensitiveAction != null
                        LockScreen(
                            mode = currentPrefs.appLockMode,
                            storedPinHash = currentPrefs.pinHash,
                            storedPinSalt = currentPrefs.pinSalt,
                            allowBiometricWithPin = currentPrefs.allowBiometricWithPin,
                            canUseBiometric = canStrongBio,
                            persistedFailedAttempts = currentPrefs.failedPinAttempts,
                            persistedLockoutUntilMillis = currentPrefs.pinLockoutUntilMillis,
                            title = if (isSensitiveConfirm) "Verify identity" else "Ember is locked",
                            onCancel = if (isSensitiveConfirm) ({ pendingSensitiveAction = null }) else null,
                            onRecordFailedPin = {
                                container.preferencesRepository.recordFailedPinAttempt(System.currentTimeMillis())
                            },
                            onClearLockout = {
                                container.preferencesRepository.clearPinLockout()
                            },
                            onRequestBiometric = {
                                armShortLockSuppression()
                                BiometricHelper.authenticate(
                                    activity = this,
                                    title = if (isSensitiveConfirm) "Confirm identity" else "Unlock Ember",
                                    subtitle = "Confirm your identity to continue",
                                    allowDeviceCredential = currentPrefs.appLockMode == AppLockMode.DEVICE_CREDENTIAL,
                                    onSuccess = {
                                        suppressLockUntilMillis = 0L
                                        isUnlocked = true
                                        val action = pendingSensitiveAction
                                        pendingSensitiveAction = null
                                        action?.invoke()
                                    },
                                    onError = { suppressLockUntilMillis = 0L },
                                    onCancelled = {
                                        suppressLockUntilMillis = 0L
                                        if (isSensitiveConfirm && currentPrefs.appLockMode == AppLockMode.DEVICE_CREDENTIAL) {
                                            pendingSensitiveAction = null
                                        }
                                    }
                                )
                            },
                            onUnlocked = {
                                isUnlocked = true
                                val action = pendingSensitiveAction
                                pendingSensitiveAction = null
                                action?.invoke()
                            }
                        )
                    }
                    else -> {
                        EmberMainShell(
                            container = container,
                            onSuppressAutoLock = { armShortLockSuppression() },
                            onRequireAuth = { action ->
                                if (currentPrefs.appLockMode == AppLockMode.OFF) {
                                    action()
                                } else {
                                    pendingSensitiveAction = action
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
