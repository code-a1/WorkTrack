package com.example.worktrack.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertWork(work: Work)

    @Query("SELECT * FROM Work")
    fun getAllWorks(): Flow<List<Work>>

    @Query("SELECT * FROM Work")
    suspend fun getAllWorksSync(): List<Work>

    @Query("SELECT * FROM Work WHERE name = :name")
    suspend fun getWorkByName(name: String): Work?

    @Update
    suspend fun updateWork(work: Work)

    @Query("SELECT * FROM Work WHERE id = :id")
    suspend fun getWorkByID(id: Int): Work?

    @Query("DELETE FROM Work WHERE id = :id")
    suspend fun deleteWorkByID(id: Int)
}