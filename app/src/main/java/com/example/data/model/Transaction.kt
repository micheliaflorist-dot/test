package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionStatus {
    PENDING_PAYMENT,   // Menunggu Pembayaran
    PAYMENT_VERIFIED,  // Pembayaran Diverifikasi
    ACTIVE,            // Aktif
    COMPLETED,         // Selesai
    REJECTED,          // Ditolak
    CANCELLED          // Dibatalkan
}

enum class TransactionType {
    MEMBERSHIP_DEPOSIT,
    TOP_UP,
    PROFIT_PAYOUT,
    WITHDRAWAL,
    REFERRAL_BONUS
}

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val transactionNumber: String,
    val userId: Long,
    val userName: String,
    val programId: Long?,
    val programName: String?,
    val amount: Double,
    val type: TransactionType = TransactionType.MEMBERSHIP_DEPOSIT,
    val status: TransactionStatus = TransactionStatus.PENDING_PAYMENT,
    val paymentBank: String = "BCA",
    val paymentAccount: String = "8830 1928 3721",
    val paymentAccountName: String = "PT. VANTARA MEDIA INDONESIA",
    val proofNote: String? = null,
    val adminNote: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val verifiedAt: Long? = null
)
