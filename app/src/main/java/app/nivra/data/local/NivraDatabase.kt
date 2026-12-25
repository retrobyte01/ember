package app.nivra.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase as FrameworkSqliteDb
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import app.nivra.core.security.DatabaseKeyManager
import app.nivra.data.local.dao.CategoryBudgetDao
import app.nivra.data.local.dao.IouDao
import app.nivra.data.local.dao.PersonDao
import app.nivra.data.local.dao.RecurringRuleDao
import app.nivra.data.local.dao.TransactionDao
import app.nivra.data.local.entity.CategoryBudgetEntity
import app.nivra.data.local.entity.IouEntity
import app.nivra.data.local.entity.IouPaymentEntity
import app.nivra.data.local.entity.PersonEntity
import app.nivra.data.local.entity.RecurringRuleEntity
import app.nivra.data.local.entity.TransactionEntity
import net.zetetic.database.sqlcipher.SQLiteDatabase as CipherSqliteDb
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import java.io.File

@Database(
    entities = [
        TransactionEntity::class,
        PersonEntity::class,
        IouEntity::class,
        IouPaymentEntity::class,
        RecurringRuleEntity::class,
        CategoryBudgetEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class NivraDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun personDao(): PersonDao
    abstract fun iouDao(): IouDao
    abstract fun recurringRuleDao(): RecurringRuleDao
    abstract fun categoryBudgetDao(): CategoryBudgetDao

    companion object {
        private const val DB_NAME = "nivra.db"
        private val SQLITE_HEADER = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE ious ADD COLUMN externalRef TEXT")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_ious_externalRef ON ious(externalRef)")
                db.execSQL("ALTER TABLE iou_payments ADD COLUMN nonce TEXT")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_iou_payments_nonce ON iou_payments(nonce)")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS recurring_rules (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        type TEXT NOT NULL,
                        amountPaise INTEGER NOT NULL,
                        categoryId TEXT NOT NULL,
                        note TEXT NOT NULL,
                        frequency TEXT NOT NULL,
                        nextDueEpochDay INTEGER NOT NULL,
                        active INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_recurring_rules_nextDueEpochDay ON recurring_rules(nextDueEpochDay)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_recurring_rules_active ON recurring_rules(active)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS category_budgets (
                        categoryId TEXT PRIMARY KEY NOT NULL,
                        limitPaise INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun create(context: Context): NivraDatabase {
            val appContext = context.applicationContext
            System.loadLibrary("sqlcipher")
            val dbKey = DatabaseKeyManager.getOrCreateDatabaseKey(appContext)
            try {
                migratePlaintextDbIfNeeded(appContext, dbKey)

                return Room.databaseBuilder(
                    appContext,
                    NivraDatabase::class.java,
                    DB_NAME
                )
                    .openHelperFactory(SupportOpenHelperFactory(dbKey.copyOf()))
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
            } finally {
                dbKey.fill(0)
            }
        }

        private fun migratePlaintextDbIfNeeded(context: Context, dbKey: ByteArray) {
            val dbFile = context.getDatabasePath(DB_NAME)
            if (!dbFile.exists() || !isPlaintextSqlite(dbFile)) return

            // Flush any pending WAL frames into the main plaintext file before export
            var legacyVersion = 3
            runCatching {
                FrameworkSqliteDb.openDatabase(
                    dbFile.absolutePath,
                    null,
                    FrameworkSqliteDb.OPEN_READWRITE
                ).use { legacy ->
                    legacyVersion = legacy.version
                    legacy.rawQuery("PRAGMA wal_checkpoint(TRUNCATE)", null).use { it.moveToFirst() }
                }
            }

            val parent = dbFile.parentFile ?: return
            val tempEnc = File(parent, "$DB_NAME.migrated")
            if (tempEnc.exists()) tempEnc.delete()
            File(parent, "$DB_NAME.migrated-wal").delete()
            File(parent, "$DB_NAME.migrated-shm").delete()

            val migratedDb = CipherSqliteDb.openDatabase(
                tempEnc.absolutePath,
                dbKey.copyOf(),
                null,
                CipherSqliteDb.CREATE_IF_NECESSARY or CipherSqliteDb.OPEN_READWRITE,
                null,
                null
            )
            try {
                migratedDb.rawExecSQL("ATTACH DATABASE ? AS plaintext KEY ''", dbFile.absolutePath)
                migratedDb.query("SELECT sqlcipher_export('main', 'plaintext')").use { it.moveToFirst() }
                migratedDb.rawExecSQL("DETACH DATABASE plaintext")
                migratedDb.version = legacyVersion
            } finally {
                migratedDb.close()
            }

            val backupPlain = File(parent, "$DB_NAME.plain.bak")
            backupPlain.delete()
            check(dbFile.renameTo(backupPlain)) { "Failed to stage plaintext database for encryption" }
            if (!tempEnc.renameTo(dbFile)) {
                backupPlain.renameTo(dbFile)
                error("Failed to install encrypted database")
            }
            File(parent, "$DB_NAME-wal").delete()
            File(parent, "$DB_NAME-shm").delete()
            File(parent, "$DB_NAME-journal").delete()
            File(parent, "$DB_NAME.migrated-wal").delete()
            File(parent, "$DB_NAME.migrated-shm").delete()
            backupPlain.delete()
        }

        private fun isPlaintextSqlite(file: File): Boolean {
            if (file.length() < SQLITE_HEADER.size) return false
            val header = ByteArray(SQLITE_HEADER.size)
            file.inputStream().use { input ->
                val read = input.read(header)
                if (read < SQLITE_HEADER.size) return false
            }
            return header.contentEquals(SQLITE_HEADER)
        }
    }
}
