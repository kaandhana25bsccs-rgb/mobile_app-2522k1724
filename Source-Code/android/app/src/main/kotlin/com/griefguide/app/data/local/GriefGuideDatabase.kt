package com.griefguide.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

class GriefGuideTypeConverters {
    @TypeConverter
    fun fromJournalEntryType(value: JournalEntryType): String = value.name

    @TypeConverter
    fun toJournalEntryType(value: String): JournalEntryType =
        JournalEntryType.valueOf(value)

    @TypeConverter
    fun fromImportantDateType(value: ImportantDateType): String = value.name

    @TypeConverter
    fun toImportantDateType(value: String): ImportantDateType =
        ImportantDateType.valueOf(value)
}

@Database(
    entities = [JournalEntryEntity::class, ImportantDateEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(GriefGuideTypeConverters::class)
abstract class GriefGuideDatabase : RoomDatabase() {
    abstract fun journalDao(): JournalDao
    abstract fun importantDateDao(): ImportantDateDao

    companion object {
        @Volatile
        private var INSTANCE: GriefGuideDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS important_dates (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        dateMillis INTEGER NOT NULL,
                        eventType TEXT NOT NULL,
                        repeatAnnually INTEGER NOT NULL,
                        reminderEnabled INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): GriefGuideDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GriefGuideDatabase::class.java,
                    "griefguide.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
