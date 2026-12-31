package com.griefguide.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class GriefGuideTypeConverters {
    @TypeConverter
    fun fromJournalEntryType(value: JournalEntryType): String = value.name

    @TypeConverter
    fun toJournalEntryType(value: String): JournalEntryType =
        JournalEntryType.valueOf(value)
}

@Database(
    entities = [JournalEntryEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(GriefGuideTypeConverters::class)
abstract class GriefGuideDatabase : RoomDatabase() {
    abstract fun journalDao(): JournalDao

    companion object {
        @Volatile
        private var INSTANCE: GriefGuideDatabase? = null

        fun getInstance(context: Context): GriefGuideDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GriefGuideDatabase::class.java,
                    "griefguide.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = false)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
