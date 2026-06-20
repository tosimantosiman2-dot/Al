package com.example.data.dao

import androidx.room.*
import com.example.data.entity.Deposit
import kotlinx.coroutines.flow.Flow

@Dao
interface DepositDao {
    @Query("SELECT * FROM deposits ORDER BY timestamp DESC")
    fun getAllDeposits(): Flow<List<Deposit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeposit(deposit: Deposit): Long

    @Update
    suspend fun updateDeposit(deposit: Deposit)

    @Query("DELETE FROM deposits")
    suspend fun clearAll()
}
