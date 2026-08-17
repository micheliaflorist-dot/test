package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Referral
import kotlinx.coroutines.flow.Flow

@Dao
interface ReferralDao {
    @Query("SELECT * FROM referrals ORDER BY createdAt DESC")
    fun getAllReferrals(): Flow<List<Referral>>

    @Query("SELECT * FROM referrals WHERE referrerId = :userId ORDER BY createdAt DESC")
    fun getReferralsByUserId(userId: Long): Flow<List<Referral>>

    @Query("SELECT COUNT(*) FROM referrals WHERE referrerId = :userId")
    fun getReferralCountByUserId(userId: Long): Flow<Int>

    @Query("SELECT SUM(commissionAmount) FROM referrals WHERE referrerId = :userId")
    fun getTotalBonusByUserId(userId: Long): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReferral(referral: Referral): Long

    @Update
    suspend fun updateReferral(referral: Referral)
}
