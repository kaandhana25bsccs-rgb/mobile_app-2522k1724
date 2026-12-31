package com.griefguide.app.data.repository

import com.griefguide.app.data.local.ImportantDateDao
import com.griefguide.app.data.local.ImportantDateEntity
import kotlinx.coroutines.flow.Flow

interface ImportantDateRepository {
    fun observeAllDates(): Flow<List<ImportantDateEntity>>
    suspend fun getDateById(id: Long): ImportantDateEntity?
    suspend fun saveDate(date: ImportantDateEntity): Long
    suspend fun deleteDate(date: ImportantDateEntity)
}

class LocalImportantDateRepository(
    private val importantDateDao: ImportantDateDao
) : ImportantDateRepository {
    override fun observeAllDates(): Flow<List<ImportantDateEntity>> = importantDateDao.observeAll()

    override suspend fun getDateById(id: Long): ImportantDateEntity? = importantDateDao.getById(id)

    override suspend fun saveDate(date: ImportantDateEntity): Long {
        return if (date.id == 0L) {
            importantDateDao.insert(date)
        } else {
            importantDateDao.update(date)
            date.id
        }
    }

    override suspend fun deleteDate(date: ImportantDateEntity) {
        importantDateDao.delete(date)
    }
}
