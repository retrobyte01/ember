package app.nivra.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import app.nivra.data.local.dao.IouDao
import app.nivra.data.local.dao.PersonDao
import app.nivra.data.local.dao.RecurringRuleDao
import app.nivra.data.local.dao.TransactionDao
import app.nivra.data.local.entity.IouEntity
import app.nivra.data.local.entity.IouPaymentEntity
import app.nivra.data.local.entity.PersonEntity
import app.nivra.data.local.entity.RecurringRuleEntity
import app.nivra.data.local.entity.TransactionEntity

@Database(
    entities = [
        TransactionEntity::class,
        PersonEntity::class,
        IouEntity::class,
        IouPaymentEntity::class,
        RecurringRuleEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class NivraDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun personDao(): PersonDao
    abstract fun iouDao(): IouDao
    abstract fun recurringRuleDao(): RecurringRuleDao

    companion object {
        private const val DB_NAME = "nivra.db"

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

        fun create(context: Context): NivraDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                NivraDatabase::class.java,
                DB_NAME
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .build()
    }
}
