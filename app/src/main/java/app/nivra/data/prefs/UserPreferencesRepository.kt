package app.nivra.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.nivra.domain.model.AppCurrency
import app.nivra.domain.model.AppLockMode
import app.nivra.domain.model.AppTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.nivraDataStore: DataStore<Preferences> by preferencesDataStore(name = "nivra_prefs")

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val openingBalancePaise: Long = 0L,
    val selectedTheme: AppTheme = AppTheme.NIVRA_TERMINAL,
    val selectedCurrency: AppCurrency = AppCurrency.INR,
    val appLockMode: AppLockMode = AppLockMode.OFF,
    val pinHash: String = "",
    val pinSalt: String = "",
    val allowBiometricWithPin: Boolean = true
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val OPENING_BALANCE_PAISE = longPreferencesKey("opening_balance_paise")
        val SELECTED_THEME = stringPreferencesKey("selected_theme")
        val SELECTED_CURRENCY = stringPreferencesKey("selected_currency")
        val APP_LOCK_MODE = stringPreferencesKey("app_lock_mode")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val ALLOW_BIOMETRIC_WITH_PIN = booleanPreferencesKey("allow_biometric_with_pin")
    }

    val preferences: Flow<UserPreferences> = context.nivraDataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs ->
            UserPreferences(
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                openingBalancePaise = prefs[Keys.OPENING_BALANCE_PAISE] ?: 0L,
                selectedTheme = AppTheme.fromId(prefs[Keys.SELECTED_THEME]),
                selectedCurrency = AppCurrency.fromCode(prefs[Keys.SELECTED_CURRENCY]),
                appLockMode = AppLockMode.fromId(prefs[Keys.APP_LOCK_MODE]),
                pinHash = prefs[Keys.PIN_HASH] ?: "",
                pinSalt = prefs[Keys.PIN_SALT] ?: "",
                allowBiometricWithPin = prefs[Keys.ALLOW_BIOMETRIC_WITH_PIN] ?: true
            )
        }

    suspend fun completeOnboarding(openingBalancePaise: Long) {
        context.nivraDataStore.edit { prefs ->
            prefs[Keys.OPENING_BALANCE_PAISE] = openingBalancePaise
            prefs[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun updateOpeningBalance(openingBalancePaise: Long) {
        context.nivraDataStore.edit { prefs ->
            prefs[Keys.OPENING_BALANCE_PAISE] = openingBalancePaise
        }
    }

    suspend fun setTheme(theme: AppTheme) {
        context.nivraDataStore.edit { prefs ->
            prefs[Keys.SELECTED_THEME] = theme.id
        }
    }

    suspend fun setCurrency(currency: AppCurrency) {
        context.nivraDataStore.edit { prefs ->
            prefs[Keys.SELECTED_CURRENCY] = currency.code
        }
    }

    suspend fun disableLock() {
        context.nivraDataStore.edit { prefs ->
            prefs[Keys.APP_LOCK_MODE] = AppLockMode.OFF.id
            prefs[Keys.PIN_HASH] = ""
            prefs[Keys.PIN_SALT] = ""
        }
    }

    suspend fun enableDeviceCredentialLock() {
        context.nivraDataStore.edit { prefs ->
            prefs[Keys.APP_LOCK_MODE] = AppLockMode.DEVICE_CREDENTIAL.id
            prefs[Keys.PIN_HASH] = ""
            prefs[Keys.PIN_SALT] = ""
        }
    }

    suspend fun enableCustomPinLock(pinHash: String, pinSalt: String, allowBiometric: Boolean) {
        context.nivraDataStore.edit { prefs ->
            prefs[Keys.APP_LOCK_MODE] = AppLockMode.CUSTOM_PIN.id
            prefs[Keys.PIN_HASH] = pinHash
            prefs[Keys.PIN_SALT] = pinSalt
            prefs[Keys.ALLOW_BIOMETRIC_WITH_PIN] = allowBiometric
        }
    }

    suspend fun setAllowBiometricWithPin(allow: Boolean) {
        context.nivraDataStore.edit { prefs ->
            prefs[Keys.ALLOW_BIOMETRIC_WITH_PIN] = allow
        }
    }

    suspend fun applyBackupPreferences(
        openingBalancePaise: Long,
        currency: AppCurrency
    ) {
        context.nivraDataStore.edit { prefs ->
            prefs[Keys.OPENING_BALANCE_PAISE] = openingBalancePaise
            prefs[Keys.SELECTED_CURRENCY] = currency.code
            prefs[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun resetOnboarding() {
        context.nivraDataStore.edit { prefs ->
            prefs[Keys.OPENING_BALANCE_PAISE] = 0L
            prefs[Keys.ONBOARDING_COMPLETED] = false
            prefs[Keys.APP_LOCK_MODE] = AppLockMode.OFF.id
            prefs[Keys.PIN_HASH] = ""
            prefs[Keys.PIN_SALT] = ""
        }
    }
}
