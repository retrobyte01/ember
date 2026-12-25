package app.nivra.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import app.nivra.core.date.DateUtils
import app.nivra.core.export.StatementPdfExporter
import app.nivra.data.local.NivraDatabase
import app.nivra.data.prefs.UserPreferencesRepository
import app.nivra.domain.usecase.CalculateAnalyticsUseCase
import app.nivra.domain.usecase.CalculateBalanceUseCase
import app.nivra.domain.usecase.ComputeIouStatusUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.time.YearMonth

class BackupManager(
    private val context: Context,
    private val database: NivraDatabase,
    private val prefsRepository: UserPreferencesRepository
) {
    companion object {
        private const val MAX_IMPORT_BYTES = 10 * 1024 * 1024 // 10 MB cap prevents OOM DoS
    }

    suspend fun exportToUri(uri: Uri): Result<BackupPayload> = withContext(Dispatchers.IO) {
        runCatching {
            val prefs = prefsRepository.preferences.first()
            val payload = database.withTransaction {
                BackupPayload(
                    exportedAtMillis = System.currentTimeMillis(),
                    openingBalancePaise = prefs.openingBalancePaise,
                    currency = prefs.selectedCurrency,
                    monthlyBudgetPaise = prefs.monthlyBudgetPaise,
                    displayName = prefs.displayName,
                    transactions = database.transactionDao().getAllSnapshot(),
                    people = database.personDao().getAllSnapshot(),
                    ious = database.iouDao().getAllIousSnapshot(),
                    iouPayments = database.iouDao().getAllPaymentsSnapshot(),
                    recurringRules = database.recurringRuleDao().getAllSnapshot(),
                    categoryBudgets = database.categoryBudgetDao().getAllSnapshot()
                )
            }
            val json = BackupSerializer.encode(payload)
            val stream = context.contentResolver.openOutputStream(uri, "wt")
                ?: context.contentResolver.openOutputStream(uri)
            stream?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: error("Could not open backup destination")
            payload
        }
    }

    suspend fun exportCsvToUri(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val prefs = prefsRepository.preferences.first()
            val txs = database.transactionDao().getAllSnapshot()
            val csv = BackupSerializer.encodeTransactionsCsv(txs, prefs.selectedCurrency)
            val stream = context.contentResolver.openOutputStream(uri, "wt")
                ?: context.contentResolver.openOutputStream(uri)
            stream?.use { out ->
                out.write(csv.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: error("Could not open CSV destination")
            txs.size
        }
    }

    suspend fun exportPdfStatementToUri(uri: Uri, month: YearMonth): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val prefs = prefsRepository.preferences.first()
            val computeStatus = ComputeIouStatusUseCase()
            val todayEpoch = DateUtils.todayEpochDay()
            val snapshot = database.withTransaction {
                val txEntities = database.transactionDao().getAllSnapshot()
                val iouRows = database.iouDao().getAllIousWithRelationsSnapshot()
                Triple(
                    txEntities.map { it.toDomain() },
                    iouRows.map { row ->
                        computeStatus.buildDetails(
                            iou = row.iou.toDomain(),
                            person = row.person.toDomain(),
                            payments = row.payments.map { it.toDomain() },
                            todayEpochDay = todayEpoch
                        )
                    },
                    prefs
                )
            }
            val (txs, ious, userPrefs) = snapshot
            val balance = CalculateBalanceUseCase()(
                openingBalancePaise = userPrefs.openingBalancePaise,
                transactions = txs,
                ious = ious,
                yearMonth = month
            )
            val analytics = CalculateAnalyticsUseCase()(txs, month)
            val stream = context.contentResolver.openOutputStream(uri, "wt")
                ?: context.contentResolver.openOutputStream(uri)
            stream?.use { out ->
                StatementPdfExporter.writeMonthlyStatement(
                    output = out,
                    month = month,
                    currency = userPrefs.selectedCurrency,
                    availableBalancePaise = balance.availableBalancePaise,
                    analytics = analytics,
                    transactions = txs,
                    activeIous = ious,
                    accountHolder = userPrefs.displayName
                )
            } ?: error("Could not open PDF destination")
            analytics.transactionCount
        }
    }

    suspend fun readFromUri(uri: Uri): Result<BackupPayload> = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
                val out = ByteArrayOutputStream()
                val buf = ByteArray(8192)
                var total = 0
                while (true) {
                    val n = input.read(buf)
                    if (n < 0) break
                    total += n
                    require(total <= MAX_IMPORT_BYTES) { "Backup file is too large (max 10 MB)" }
                    out.write(buf, 0, n)
                }
                out.toString(Charsets.UTF_8.name())
            } ?: error("Could not open backup file")
            BackupSerializer.decode(bytes).getOrThrow()
        }
    }

    suspend fun restorePayload(payload: BackupPayload): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            database.withTransaction {
                database.iouDao().deleteAllPayments()
                database.iouDao().deleteAll()
                database.personDao().deleteAll()
                database.transactionDao().deleteAll()
                database.recurringRuleDao().deleteAll()
                database.categoryBudgetDao().deleteAll()

                database.transactionDao().insertAll(payload.transactions)
                database.personDao().insertAll(payload.people)
                database.iouDao().insertAllIous(payload.ious)
                database.iouDao().insertAllPayments(payload.iouPayments)
                database.recurringRuleDao().insertAll(payload.recurringRules)
                database.categoryBudgetDao().insertAll(payload.categoryBudgets)
            }
            prefsRepository.applyBackupPreferences(
                openingBalancePaise = payload.openingBalancePaise,
                currency = payload.currency,
                monthlyBudgetPaise = payload.monthlyBudgetPaise,
                displayName = payload.displayName
            )
        }
    }
}
