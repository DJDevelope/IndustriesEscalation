package com.smartbusiness.industriesescalation.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "breakdown_reports")
data class BreakdownReport(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,           // Who reported it
    val userDesignation: String,  // Their designation
    val machineName: String,
    val lineNumber: String,
    val issueDescription: String,
    val photoUri: String?,        // Path to the image
    val priority: String,
    val reportingTo: String,      // e.g., "Shift Engineer"
    val reportingToId: String,      // e.g., "Shift Engineer"
    val status: String = "Pending", // Pending, In Progress, Resolved
    val timestamp: Long = System.currentTimeMillis(),

    // Timestamps for escalation logic
    val acknowledgedTime: Long? = null,
    val completedTime: Long? = null,
    val isEscalated: Boolean = false,
    val escalatedTimestamp: Long? = null

)






