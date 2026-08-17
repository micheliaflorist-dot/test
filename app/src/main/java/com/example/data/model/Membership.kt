package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MembershipStatus {
    ACTIVE,
    PENDING,
    COMPLETED,
    EXPIRED,
    CANCELLED
}

@Entity(tableName = "memberships")
data class Membership(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long,
    val programId: Long,
    val programName: String,
    val programCode: String,
    val principalAmount: Double,
    val startDate: Long = System.currentTimeMillis(),
    val periodWeeks: Int = 17,
    val periodMonths: Int = 4,
    val endDate: Long = System.currentTimeMillis() + (periodWeeks * 7L * 24 * 60 * 60 * 1000L),
    val profitPercent: Double = 7.0,
    val profitIntervalDays: Int = 7,
    val returnRatePercent: Double = 7.0,
    val accumulatedEarnings: Double = 0.0,
    val status: MembershipStatus = MembershipStatus.ACTIVE,
    val lastPayoutDate: Long = System.currentTimeMillis()
)

