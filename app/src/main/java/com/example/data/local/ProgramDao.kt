package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Program
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgramDao {
    @Query("SELECT * FROM programs ORDER BY priority ASC")
    fun getAllPrograms(): Flow<List<Program>>

    @Query("SELECT * FROM programs WHERE isAvailable = 1 ORDER BY priority ASC")
    fun getAvailablePrograms(): Flow<List<Program>>

    @Query("SELECT * FROM programs WHERE id = :id LIMIT 1")
    fun getProgramByIdFlow(id: Long): Flow<Program?>

    @Query("SELECT * FROM programs WHERE id = :id LIMIT 1")
    suspend fun getProgramById(id: Long): Program?

    @Query("SELECT * FROM programs WHERE code = :code LIMIT 1")
    suspend fun getProgramByCode(code: String): Program?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgram(program: Program): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(programs: List<Program>)

    @Update
    suspend fun updateProgram(program: Program)

    @Delete
    suspend fun deleteProgram(program: Program)

    @Query("DELETE FROM programs WHERE id = :id")
    suspend fun deleteProgramById(id: Long)
}
