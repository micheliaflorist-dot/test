package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class UserRole {
    MEMBER,
    ADMIN,
    SUPER_ADMIN
}

enum class KycStatus {
    NOT_SUBMITTED,
    PENDING,
    VERIFIED,
    REJECTED
}

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val email: String,
    val phone: String,
    val passwordHash: String,
    val referralCode: String,
    val referredBy: String? = null,
    val role: UserRole = UserRole.MEMBER,
    val kycStatus: KycStatus = KycStatus.NOT_SUBMITTED,
    val balance: Double = 0.0,
    val totalInvested: Double = 0.0,
    val totalBonus: Double = 0.0,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val twoFactorEnabled: Boolean = false,
    val activeSessionsCount: Int = 1
)
