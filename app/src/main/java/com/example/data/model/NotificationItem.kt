package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class NotificationType {
    REGISTRATION,
    PAYMENT_RECEIVED,
    STATUS_CHANGE,
    PROGRAM_EXPIRY,
    ADMIN_ANNOUNCEMENT,
    REFERRAL_BONUS,
    SECURITY_ALERT
}

@Entity(tableName = "notifications")
data class NotificationItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long, // 0 for global broadcast to all users
    val title: String,
    val message: String,
    val type: NotificationType = NotificationType.ADMIN_ANNOUNCEMENT,
    val isRead: Boolean = false,
    val actionUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
