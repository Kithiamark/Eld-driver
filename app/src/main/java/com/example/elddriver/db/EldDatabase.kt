package com.example.elddriver.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.elddriver.db.EldTypeConverters

@Database(
    entities = [EldLogEntity::class, SafetyEventEntity::class, FaultCodeEntity::class],
    version = 5
)
@TypeConverters(EldTypeConverters::class)
abstract class EldDatabase : RoomDatabase() {

    abstract fun eldLogDao(): EldLogDao
    abstract fun telematicsDao(): TelematicsDao

    companion object {
        @Volatile
        private var INSTANCE: EldDatabase? = null

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE eld_logs ADD COLUMN malfunctionCode TEXT")
            }
        }

        fun get(context: Context): EldDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EldDatabase::class.java,
                    "eld.db"
                )
                    .addMigrations(MIGRATION_4_5)
                    .fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
    }
}
