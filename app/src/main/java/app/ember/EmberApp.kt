package app.ember

import android.app.Application
import app.ember.core.launcher.LauncherIconManager
import app.ember.data.backup.BackupManager
import app.ember.data.local.EmberDatabase
import app.ember.data.prefs.UserPreferencesRepository
import app.ember.data.repository.BudgetRepository
import app.ember.data.repository.IouRepository
import app.ember.data.repository.RecurringRepository
import app.ember.data.repository.TransactionRepository
import app.ember.domain.usecase.CalculateAnalyticsUseCase
import app.ember.domain.usecase.CalculateBalanceUseCase
import app.ember.domain.usecase.ComputeIouStatusUseCase
import app.ember.domain.usecase.ValidateInputsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppContainer(app: Application) {
    private val _clockTick = MutableStateFlow(System.currentTimeMillis())
    val clockTick: StateFlow<Long> = _clockTick.asStateFlow()

    val database: EmberDatabase by lazy { EmberDatabase.create(app) }
    val preferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(app) }
    val backupManager: BackupManager by lazy { BackupManager(app, database, preferencesRepository) }

    val computeIouStatus: ComputeIouStatusUseCase by lazy { ComputeIouStatusUseCase() }
    val calculateBalance: CalculateBalanceUseCase by lazy { CalculateBalanceUseCase() }
    val calculateAnalytics: CalculateAnalyticsUseCase by lazy { CalculateAnalyticsUseCase() }
    val validateInputs: ValidateInputsUseCase by lazy { ValidateInputsUseCase() }

    val transactionRepository: TransactionRepository by lazy {
        TransactionRepository(database.transactionDao())
    }
    val iouRepository: IouRepository by lazy {
        IouRepository(database, database.iouDao(), database.personDao(), computeIouStatus, clockTick)
    }
    val recurringRepository: RecurringRepository by lazy {
        RecurringRepository(database, database.recurringRuleDao(), database.transactionDao())
    }
    val budgetRepository: BudgetRepository by lazy {
        BudgetRepository(database.categoryBudgetDao())
    }

    fun refreshClock() {
        _clockTick.value = System.currentTimeMillis()
    }
}

class EmberApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        LauncherIconManager.ensureActiveAlias(this)
        container = AppContainer(this)
    }
}
