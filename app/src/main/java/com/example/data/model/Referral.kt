package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "referrals")
data class Referral(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val referrerId: Long,
    val referrerCode: String,
    val referredUserId: Long,
    val referredUserName: String,
    val referredUserEmail: String,
    val programName: String? = null,
    val transactionAmount: Double = 0.0,
    val commissionAmount: Double = 0.0,
    val status: String = "ACTIVE", // PENDING, ACTIVE, PAID
    val createdAt: Long = System.currentTimeMillis()
)
