package app.nivra.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import app.nivra.data.local.NivraDatabase
import app.nivra.data.prefs.UserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class BackupManager(
    private val context: Context,
    private val database: NivraDatabase,
    private val prefsRepository: UserPreferencesRepository
) {
    suspend fun exportToUri(uri: Uri): Result<BackupPayload> = withContext(Dispatchers.IO) {
        runCatching {
            val prefs = prefsRepository.preferences.first()
            val payload = database.withTransaction {
                BackupPayload(
                    exportedAtMillis = System.currentTimeMillis(),
                    openingBalancePaise = prefs.openingBalancePaise,
                    currency = prefs.selectedCurrency,
                    transactions = database.transactionDao().getAllSnapshot(),
                    people = database.personDao().getAllSnapshot(),
                    ious = database.iouDao().getAllIousSnapshot(),
                    iouPayments = database.iouDao().getAllPaymentsSnapshot()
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

    suspend fun readFromUri(uri: Uri): Result<BackupPayload> = withContext(Dispatchers.IO) {
        runCatching {
            val json = context.contentResolver.openInputStream(uri)?.use { input ->
                input.bufferedReader(Charsets.UTF_8).readText()
            } ?: error("Could not open backup file")
            BackupSerializer.decode(json).getOrThrow()
        }
    }

    suspend fun restorePayload(payload: BackupPayload): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            database.withTransaction {
                database.iouDao().deleteAllPayments()
                database.iouDao().deleteAll()
                database.personDao().deleteAll()
                database.transactionDao().deleteAll()

                database.transactionDao().insertAll(payload.transactions)
                database.personDao().insertAll(payload.people)
                database.iouDao().insertAllIous(payload.ious)
                database.iouDao().insertAllPayments(payload.iouPayments)
            }
            prefsRepository.applyBackupPreferences(
                openingBalancePaise = payload.openingBalancePaise,
                currency = payload.currency
            )
        }
    }
}
