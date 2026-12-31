package com.griefguide.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ImportantDateDao {
    @Query("SELECT * FROM important_dates ORDER BY dateMillis ASC")
    fun observeAll(): Flow<List<ImportantDateEntity>>

    @Query("SELECT * FROM important_dates WHERE id = :id")
    suspend fun getById(id: Long): ImportantDateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(date: ImportantDateEntity): Long

    @Update
    suspend fun update(date: ImportantDateEntity)

    @Delete
    suspend fun delete(date: ImportantDateEntity)
}
