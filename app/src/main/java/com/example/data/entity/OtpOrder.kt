package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "otp_orders")
data class OtpOrder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val serviceName: String,
    val phoneNumber: String,
    val price: Int,
    val otpCode: String? = null,
    val status: String, // PENDING, RECEIVED, CANCELED
    val operatorName: String, // Telkomsel, Indosat, XL, AXIS
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 900 // 15 Minutes
)
