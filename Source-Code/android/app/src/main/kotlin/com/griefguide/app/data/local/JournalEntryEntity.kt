package com.griefguide.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class JournalEntryType {
    MEMORY,
    UNSENT_LETTER
}

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val content: String,
    val createdAt: Long,
    val updatedAt: Long,
    val entryType: JournalEntryType
)
