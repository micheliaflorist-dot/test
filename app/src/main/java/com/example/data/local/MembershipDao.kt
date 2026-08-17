package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Membership
import com.example.data.model.MembershipStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface MembershipDao {
    @Query("SELECT * FROM memberships ORDER BY startDate DESC")
    fun getAllMemberships(): Flow<List<Membership>>

    @Query("SELECT * FROM memberships WHERE userId = :userId ORDER BY startDate DESC")
    fun getMembershipsByUserId(userId: Long): Flow<List<Membership>>

    @Query("SELECT * FROM memberships WHERE userId = :userId AND status = 'ACTIVE' LIMIT 1")
    fun getActiveMembership(userId: Long): Flow<Membership?>

    @Query("SELECT * FROM memberships WHERE id = :id LIMIT 1")
    suspend fun getMembershipById(id: Long): Membership?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembership(membership: Membership): Long

    @Update
    suspend fun updateMembership(membership: Membership)

    @Query("UPDATE memberships SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: MembershipStatus)
}
