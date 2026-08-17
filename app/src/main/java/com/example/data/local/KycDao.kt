package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.KycStatus
import com.example.data.model.KycVerification
import kotlinx.coroutines.flow.Flow

@Dao
interface KycDao {
    @Query("SELECT * FROM kyc_verifications ORDER BY submittedAt DESC")
    fun getAllKyc(): Flow<List<KycVerification>>

    @Query("SELECT * FROM kyc_verifications WHERE userId = :userId ORDER BY submittedAt DESC LIMIT 1")
    fun getKycByUserIdFlow(userId: Long): Flow<KycVerification?>

    @Query("SELECT * FROM kyc_verifications WHERE userId = :userId ORDER BY submittedAt DESC LIMIT 1")
    suspend fun getKycByUserId(userId: Long): KycVerification?

    @Query("SELECT * FROM kyc_verifications WHERE id = :id LIMIT 1")
    suspend fun getKycById(id: Long): KycVerification?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKyc(kyc: KycVerification): Long

    @Update
    suspend fun updateKyc(kyc: KycVerification)

    @Query("UPDATE kyc_verifications SET status = :status, adminNote = :note, reviewedAt = :reviewedAt WHERE id = :id")
    suspend fun updateKycStatus(id: Long, status: KycStatus, note: String?, reviewedAt: Long?)
}
