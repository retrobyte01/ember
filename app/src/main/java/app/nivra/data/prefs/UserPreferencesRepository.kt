package app.nivra.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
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
    val allowBiometricWithPin: Boolean = true,
    val failedPinAttempts: Int = 0,
    val pinLockoutUntilMillis: Long = 0L,
    val hideBalances: Boolean = false,
    val monthlyBudgetPaise: Long = 0L,
    val flagSecureEnabled: Boolean = false,
    val displayName: String = ""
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
        val FAILED_PIN_ATTEMPTS = intPreferencesKey("failed_pin_attempts")
        val PIN_LOCKOUT_UNTIL_MILLIS = longPreferencesKey("pin_lockout_until_millis")
        val HIDE_BALANCES = booleanPreferencesKey("hide_balances")
        val MONTHLY_BUDGET_PAISE = longPreferencesKey("monthly_budget_paise")
        val FLAG_SECURE_ENABLED = booleanPreferencesKey("flag_secure_enabled")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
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
                allowBiometricWithPin = prefs[Keys.ALLOW_BIOMETRIC_WITH_PIN] ?: true,
                failedPinAttempts = prefs[Keys.FAILED_PIN_ATTEMPTS] ?: 0,
                pinLockoutUntilMillis = prefs[Keys.PIN_LOCKOUT_UNTIL_MILLIS] ?: 0L,
                hideBalances = prefs[Keys.HIDE_BALANCES] ?: false,
                monthlyBudgetPaise = prefs[Keys.MONTHLY_BUDGET_PAISE] ?: 0L,
                flagSecureEnabled = prefs[Keys.FLAG_SECURE_ENABLED] ?: false,
                displayName = prefs[Keys.DISPLAY_NAME] ?: ""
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

    suspend fun setHideBalances(hide: Boolean) {
        context.nivraDataStore.edit { prefs ->
            prefs[Keys.HIDE_BALANCES] = hide
        }
    }

    suspend fun setMonthlyBudget(budgetPaise: Long) {
        context.nivraDataStore.edit { prefs ->
            prefs[Keys.MONTHLY_BUDGET_PAISE] = budgetPaise.coerceAtLeast(0L)
        }
    }

    suspend fun setFlagSecure(enabled: Boolean) {
        context.nivraDataStore.edit { prefs ->
            prefs[Keys.FLAG_SECURE_ENABLED] = enabled
        }
    }

    suspend fun setDisplayName(name: String) {
        context.nivraDataStore.edit { prefs ->
            prefs[Keys.DISPLAY_NAME] = name.trim().take(40)
        }
    }

    suspend fun disableLock() {
        context.nivraDataStore.edit { prefs ->
            prefs[Keys.APP_LOCK_MODE] = AppLockMode.OFF.id
            prefs[Keys.PIN_HASH] = ""
            prefs[Keys.PIN_SALT] = ""
            prefs[Keys.FAILED_PIN_ATTEMPTS] = 0
            prefs[Keys.PIN_LOCKOUT_UNTIL_MILLIS] = 0L
        }
    }

    suspend fun enableDeviceCredentialLock() {
        context.nivraDataStore.edit { prefs ->
            prefs[Keys.APP_LOCK_MODE] = AppLockMode.DEVICE_CREDENTIAL.id
            prefs[Keys.PIN_HASH] = ""
            prefs[Keys.PIN_SALT] = ""
            prefs[Keys.FAILED_PIN_ATTEMPTS] = 0
            prefs[Keys.PIN_LOCKOUT_UNTIL_MILLIS] = 0L
        }
    }

    suspend fun enableCustomPinLock(pinHash: String, pinSalt: String, allowBiometric: Boolean) {
        context.nivraDataStore.edit { prefs ->
            prefs[Keys.APP_LOCK_MODE] = AppLockMode.CUSTOM_PIN.id
            prefs[Keys.PIN_HASH] = pinHash
            prefs[Keys.PIN_SALT] = pinSalt
            prefs[Keys.ALLOW_BIOMETRIC_WITH_PIN] = allowBiometric
            prefs[Keys.FAILED_PIN_ATTEMPTS] = 0
            prefs[Keys.PIN_LOCKOUT_UNTIL_MILLIS] = 0L
        }
    }

    suspend fun setAllowBiometricWithPin(allow: Boolean) {
        context.nivraDataStore.edit { prefs ->
            prefs[Keys.ALLOW_BIOMETRIC_WITH_PIN] = allow
        }
    }

    suspend fun recordFailedPinAttempt(nowMillis: Long): Pair<Int, Long> {
        var newAttempts = 0
        var lockoutUntil = 0L
        context.nivraDataStore.edit { prefs ->
            val prev = prefs[Keys.FAILED_PIN_ATTEMPTS] ?: 0
            val next = prev + 1
            if (next >= 5) {
                newAttempts = 0
                lockoutUntil = nowMillis + 30_000L
            } else {
                newAttempts = next
                lockoutUntil = 0L
            }
            prefs[Keys.FAILED_PIN_ATTEMPTS] = newAttempts
            prefs[Keys.PIN_LOCKOUT_UNTIL_MILLIS] = lockoutUntil
        }
        return newAttempts to lockoutUntil
    }

    suspend fun clearPinLockout() {
        context.nivraDataStore.edit { prefs ->
            prefs[Keys.FAILED_PIN_ATTEMPTS] = 0
            prefs[Keys.PIN_LOCKOUT_UNTIL_MILLIS] = 0L
        }
    }

    suspend fun applyBackupPreferences(
        openingBalancePaise: Long,
        currency: AppCurrency,
        monthlyBudgetPaise: Long = 0L,
        displayName: String = ""
    ) {
        context.nivraDataStore.edit { prefs ->
            prefs[Keys.OPENING_BALANCE_PAISE] = openingBalancePaise
            prefs[Keys.SELECTED_CURRENCY] = currency.code
            if (monthlyBudgetPaise >= 0L) prefs[Keys.MONTHLY_BUDGET_PAISE] = monthlyBudgetPaise
            if (displayName.isNotBlank()) prefs[Keys.DISPLAY_NAME] = displayName.trim().take(40)
            prefs[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun resetAll() {
        context.nivraDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
