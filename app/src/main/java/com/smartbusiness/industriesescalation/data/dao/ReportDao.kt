package com.smartbusiness.industriesescalation.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.smartbusiness.industriesescalation.data.entity.Report
import com.smartbusiness.industriesescalation.data.entity.ReportWithDetails



@Dao
interface ReportDao {
    @Insert
    suspend fun insertReport(report: Report)

    @Update
    suspend fun updateReport(report: Report)

    @Query("SELECT * FROM reports WHERE status IN (:statuses) AND currentLevel = :level ORDER BY createdAt DESC")
    suspend fun getReportsByStatusAndLevel(statuses: List<String>, level: Int): List<Report>

    @Query("SELECT * FROM reports WHERE reportId = :reportId")
    suspend fun getReportById(reportId: String): Report?

    @Transaction
    @Query("SELECT * FROM reports WHERE reportId = :reportId")
    suspend fun getReportWithDetails(reportId: String): ReportWithDetails?

    @Transaction
    @Query("SELECT * FROM reports WHERE status IN (:statuses) AND currentLevel = :level ORDER BY createdAt DESC")
    suspend fun getReportsWithDetailsByStatusAndLevel(statuses: List<String>, level: Int): List<ReportWithDetails>


}
