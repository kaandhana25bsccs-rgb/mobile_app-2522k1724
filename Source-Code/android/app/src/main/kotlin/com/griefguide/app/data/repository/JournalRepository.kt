package com.griefguide.app.data.repository

import com.griefguide.app.data.local.JournalDao
import com.griefguide.app.data.local.JournalEntryEntity
import com.griefguide.app.data.local.JournalEntryType
import kotlinx.coroutines.flow.Flow

interface JournalRepository {
    fun observeAllEntries(): Flow<List<JournalEntryEntity>>
    fun observeEntriesByType(type: JournalEntryType): Flow<List<JournalEntryEntity>>
    suspend fun getEntryById(id: Long): JournalEntryEntity?
    suspend fun saveEntry(entry: JournalEntryEntity): Long
    suspend fun deleteEntry(entry: JournalEntryEntity)
    suspend fun deleteAllEntries()
}

class LocalJournalRepository(
    private val journalDao: JournalDao
) : JournalRepository {
    override fun observeAllEntries(): Flow<List<JournalEntryEntity>> = journalDao.observeAll()

    override fun observeEntriesByType(type: JournalEntryType): Flow<List<JournalEntryEntity>> =
        journalDao.observeByType(type)

    override suspend fun getEntryById(id: Long): JournalEntryEntity? = journalDao.getById(id)

    override suspend fun saveEntry(entry: JournalEntryEntity): Long {
        return if (entry.id == 0L) {
            journalDao.insert(entry)
        } else {
            journalDao.update(entry)
            entry.id
        }
    }

    override suspend fun deleteEntry(entry: JournalEntryEntity) {
        journalDao.delete(entry)
    }

    override suspend fun deleteAllEntries() {
        journalDao.deleteAll()
    }
}
