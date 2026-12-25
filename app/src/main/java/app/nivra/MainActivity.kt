package app.nivra

import android.graphics.Color
import android.os.Bundle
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
import androidx.lifecycle.viewmodel.compose.viewModel
import app.nivra.core.security.BiometricAvailability
import app.nivra.core.security.BiometricHelper
import app.nivra.data.prefs.UserPreferences
import app.nivra.domain.model.AppLockMode
import app.nivra.ui.components.NivraBackdrop
import app.nivra.ui.navigation.NivraMainShell
import app.nivra.ui.onboarding.OnboardingScreen
import app.nivra.ui.onboarding.OnboardingViewModel
import app.nivra.ui.security.LockScreen
import app.nivra.ui.theme.Nivra
import app.nivra.ui.theme.NivraTheme

class MainActivity : FragmentActivity() {

    private var isUnlocked by mutableStateOf(false)
    private var suppressNextLock by mutableStateOf(false)
    private var lastStoppedAtMillis = 0L

    override fun onStop() {
        super.onStop()
        lastStoppedAtMillis = System.currentTimeMillis()
    }

    override fun onStart() {
        super.onStart()
        if (lastStoppedAtMillis > 0L) {
            val awayMs = System.currentTimeMillis() - lastStoppedAtMillis
            if (suppressNextLock) {
                suppressNextLock = false
            } else if (awayMs > 1_500L) {
                isUnlocked = false
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val container = (application as NivraApp).container

        setContent {
            val prefs by container.preferencesRepository.preferences.collectAsState(initial = null)
            val currentPrefs = prefs ?: UserPreferences()

            NivraTheme(
                theme = currentPrefs.selectedTheme,
                currency = currentPrefs.selectedCurrency
            ) {
                val isLight = Nivra.spec.isLightAppearance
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
                    !isUnlocked

                when {
                    prefs == null -> {
                        NivraBackdrop { Box(Modifier.fillMaxSize()) }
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
                        LockScreen(
                            mode = currentPrefs.appLockMode,
                            storedPinHash = currentPrefs.pinHash,
                            storedPinSalt = currentPrefs.pinSalt,
                            allowBiometricWithPin = currentPrefs.allowBiometricWithPin,
                            canUseBiometric = canStrongBio,
                            onRequestBiometric = {
                                suppressNextLock = true
                                BiometricHelper.authenticate(
                                    activity = this,
                                    title = "Unlock Nivra",
                                    subtitle = "Confirm your identity to continue",
                                    allowDeviceCredential = currentPrefs.appLockMode == AppLockMode.DEVICE_CREDENTIAL,
                                    onSuccess = {
                                        suppressNextLock = false
                                        isUnlocked = true
                                    },
                                    onError = { suppressNextLock = false },
                                    onCancelled = { suppressNextLock = false }
                                )
                            },
                            onUnlocked = { isUnlocked = true }
                        )
                    }
                    else -> {
                        NivraMainShell(
                            container = container,
                            onSuppressAutoLock = { suppressNextLock = true }
                        )
                    }
                }
            }
        }
    }
}
