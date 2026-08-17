package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AuditLog
import com.example.data.model.KycVerification
import com.example.data.model.Membership
import com.example.data.model.NotificationItem
import com.example.data.model.Program
import com.example.data.model.Referral
import com.example.data.model.Transaction
import com.example.data.model.User

@Database(
    entities = [
        User::class,
        Program::class,
        Transaction::class,
        Membership::class,
        Referral::class,
        NotificationItem::class,
        KycVerification::class,
        AuditLog::class
    ],
    version = 2,
    exportSchema = false
)
abstract class VantaraDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun programDao(): ProgramDao
    abstract fun transactionDao(): TransactionDao
    abstract fun membershipDao(): MembershipDao
    abstract fun referralDao(): ReferralDao
    abstract fun notificationDao(): NotificationDao
    abstract fun kycDao(): KycDao
    abstract fun auditLogDao(): AuditLogDao

    companion object {
        @Volatile
        private var INSTANCE: VantaraDatabase? = null

        fun getDatabase(context: Context): VantaraDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    VantaraDatabase::class.java,
                    "vantara_medika_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
