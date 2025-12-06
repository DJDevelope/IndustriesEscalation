package com.smartbusiness.industriesescalation.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.smartbusiness.industriesescalation.data.entity.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: User)

    @Query("SELECT * FROM users WHERE mobile = :mobile AND passwordHash = :passwordHash")
    suspend fun getUser(mobile: String, passwordHash: String): User?

    @Query("SELECT * FROM users WHERE userId = :userId")
    suspend fun getUserById(userId: String): User?

    @Query("SELECT COUNT(*) FROM users WHERE mobile = :mobile")
    suspend fun checkMobileExists(mobile: String): Int

    // 1. For UI Observation (returns Flow to auto-update screens)
    @Query("SELECT * FROM users WHERE designation = :designation")
    fun getUsersByDesignationFlow(designation: String): Flow<List<User>>

    // 2. For Business Logic/AuthViewModel (returns List for one-time checks)
    // This fixes the issue where AuthViewModel expects a List, not a Flow
    @Query("SELECT * FROM users WHERE designation = :designation")
    suspend fun getUsersByDesignation(designation: String): List<User>

    // Hardcoded to return ONLY Shift Engineers
    @Query("SELECT * FROM users WHERE designation = 'Shift Engineer'")
    fun getShiftEngineersFlow(): Flow<List<User>>


}
