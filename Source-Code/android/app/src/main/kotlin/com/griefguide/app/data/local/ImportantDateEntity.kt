package com.griefguide.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ImportantDateType {
    BIRTHDAY,
    ANNIVERSARY,
    CUSTOM
}

@Entity(tableName = "important_dates")
data class ImportantDateEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val dateMillis: Long,
    val eventType: ImportantDateType,
    val repeatAnnually: Boolean = true,
    val reminderEnabled: Boolean = false
)
