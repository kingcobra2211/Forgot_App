package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.MemoryDao
import com.example.data.model.*

@Database(
    entities = [
        Memory::class,
        ParkingDetail::class,
        MoneyDetail::class,
        DocumentDetail::class,
        MedicineDetail::class,
        ShoppingDetail::class,
        PlaceDetail::class,
        GiftDetail::class,
        WishlistDetail::class
    ],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun memoryDao(): MemoryDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE memories ADD COLUMN attachmentPaths TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE memories ADD COLUMN isDailyReminder INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE medicine_details ADD COLUMN morningTime TEXT NOT NULL DEFAULT '08:00 AM'")
                db.execSQL("ALTER TABLE medicine_details ADD COLUMN afternoonTime TEXT NOT NULL DEFAULT '01:00 PM'")
                db.execSQL("ALTER TABLE medicine_details ADD COLUMN nightTime TEXT NOT NULL DEFAULT '09:00 PM'")
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "forgot_database"
                )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
