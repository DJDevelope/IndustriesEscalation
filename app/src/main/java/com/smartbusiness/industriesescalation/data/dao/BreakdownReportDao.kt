package com.smartbusiness.industriesescalation.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.smartbusiness.industriesescalation.data.entity.BreakdownReport
import kotlinx.coroutines.flow.Flow

@Dao
interface BreakdownReportDao {
    @Insert
    suspend fun insertReport(report: BreakdownReport)

    @Update
    suspend fun updateReport(report: BreakdownReport)

    // Get reports specifically for Shift Engineer (not completed ones usually, or all)
    @Query("SELECT * FROM breakdown_reports WHERE reportingTo = 'Shift Engineer' OR reportingTo = 'HOD' ORDER BY timestamp DESC")
    fun getAllReports(): Flow<List<BreakdownReport>>

    // Find reports that are Pending and older than X minutes (e.g., 15 mins = 900000ms)
    @Query("SELECT * FROM breakdown_reports WHERE status = 'Pending' AND (timestamp + :timeoutMillis) < :currentTime")
    suspend fun getReportsForEscalation(currentTime: Long, timeoutMillis: Long): List<BreakdownReport>



    @Query("SELECT * FROM breakdown_reports WHERE reportingTo = :engineerName AND status = 'Pending' ORDER BY timestamp DESC")
    fun getPendingReportsForEngineer(engineerName: String): Flow<List<BreakdownReport>>


    /*@Query("SELECT * FROM breakdown_reports WHERE TRIM(reportingTo) = TRIM(:engineerName) ORDER BY timestamp DESC")
    fun getReportsForEngineer(engineerName: String): Flow<List<BreakdownReport>>
*/
    @Query("""
    SELECT b.* FROM breakdown_reports AS b 
    INNER JOIN users AS u ON TRIM(b.reportingTo) = TRIM(u.fullName) 
    WHERE u.userId = :userId 
    ORDER BY b.timestamp DESC
""")
    fun getReportsForEngineer(userId: String): Flow<List<BreakdownReport>>

    @Query("SELECT * FROM breakdown_reports WHERE status = :status ORDER BY timestamp DESC")
    fun getReportsByStatusFlow(status: String): Flow<List<BreakdownReport>>

    @Query("SELECT * FROM breakdown_reports ORDER BY timestamp DESC")
    fun getAllReportsFlow(): Flow<List<BreakdownReport>>

    // In BreakdownReportDao.kt
    @Query("SELECT * FROM breakdown_reports")
    fun getAllReport(): Flow<List<BreakdownReport>>

    @Update
    suspend fun update(report: BreakdownReport)

    @Delete
    suspend fun deleteReport(report: BreakdownReport)
}
