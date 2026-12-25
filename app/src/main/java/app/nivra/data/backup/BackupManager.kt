package app.nivra.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import app.nivra.data.local.NivraDatabase
import app.nivra.data.prefs.UserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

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
                    recurringRules = database.recurringRuleDao().getAllSnapshot()
                )
            }
            val json = BackupSerializer.encode(payload)
            context.contentResolver.openOutputStream(uri)?.use { out ->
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
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(csv.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: error("Could not open CSV destination")
            txs.size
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

                database.transactionDao().insertAll(payload.transactions)
                database.personDao().insertAll(payload.people)
                database.iouDao().insertAllIous(payload.ious)
                database.iouDao().insertAllPayments(payload.iouPayments)
                database.recurringRuleDao().insertAll(payload.recurringRules)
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
