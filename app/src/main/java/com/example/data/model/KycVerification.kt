package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kyc_verifications")
data class KycVerification(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long,
    val userName: String,
    val userEmail: String,
    val nikKtp: String,
    val address: String,
    val occupation: String,
    val bankName: String,
    val bankAccountNumber: String,
    val bankAccountHolder: String,
    val status: KycStatus = KycStatus.PENDING,
    val adminNote: String? = null,
    val submittedAt: Long = System.currentTimeMillis(),
    val reviewedAt: Long? = null
)
