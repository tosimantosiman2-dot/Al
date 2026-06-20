package com.example.data.dao

import androidx.room.*
import com.example.data.entity.OtpOrder
import kotlinx.coroutines.flow.Flow

@Dao
interface OtpOrderDao {
    @Query("SELECT * FROM otp_orders ORDER BY timestamp DESC")
    fun getAllOrders(): Flow<List<OtpOrder>>

    @Query("SELECT * FROM otp_orders WHERE id = :id")
    suspend fun getOrderById(id: Int): OtpOrder?

    @Query("SELECT * FROM otp_orders WHERE status = 'PENDING' ORDER BY timestamp DESC")
    fun getActiveOrders(): Flow<List<OtpOrder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OtpOrder): Long

    @Update
    suspend fun updateOrder(order: OtpOrder)

    @Query("DELETE FROM otp_orders")
    suspend fun clearAll()
}
