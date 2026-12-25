package app.nivra.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import app.nivra.data.local.dao.IouDao
import app.nivra.data.local.dao.PersonDao
import app.nivra.data.local.dao.TransactionDao
import app.nivra.data.local.entity.IouEntity
import app.nivra.data.local.entity.IouPaymentEntity
import app.nivra.data.local.entity.PersonEntity
import app.nivra.data.local.entity.TransactionEntity

@Database(
    entities = [
        TransactionEntity::class,
        PersonEntity::class,
        IouEntity::class,
        IouPaymentEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class NivraDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun personDao(): PersonDao
    abstract fun iouDao(): IouDao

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

        fun create(context: Context): NivraDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                NivraDatabase::class.java,
                DB_NAME
            )
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
