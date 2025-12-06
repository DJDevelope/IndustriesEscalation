package com.smartbusiness.industriesescalation.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import androidx.room.Embedded
import androidx.room.Relation
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken



@Entity(
    tableName = "reports",
    foreignKeys = [
        ForeignKey(
            entity = Machine::class,
            parentColumns = arrayOf("machineId"),
            childColumns = arrayOf("machineId"),
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = User::class,
            parentColumns = arrayOf("userId"),
            childColumns = arrayOf("createdBy"),
            onDelete = ForeignKey.CASCADE
        )
    ]
)
@TypeConverters(Converters::class)
data class Report(
    @PrimaryKey val reportId: String,
    val machineId: String,
    val createdBy: String,
    val currentLevel: Int = 1,
    val status: String,
    val severity: String,
    val title: String,
    val description: String,
    val attachments: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val actionHistory: List<ActionEntry> = emptyList(),
    val timerStartAtLevel2: Long? = null, // For Supervisor
    val timerStartAtLevel3: Long? = null, // For Manager
    val timerStartAtLevel4: Long? = null  // For HOD
)

data class ActionEntry(
    val byUserId: String,
    val byDesignation: String,
    val action: String,
    val notes: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

data class ReportWithDetails(
    @Embedded val report: Report,
    @Relation(parentColumn = "machineId", entityColumn = "machineId", entity = Machine::class)
    val machine: Machine,
    @Relation(parentColumn = "createdBy", entityColumn = "userId", entity = User::class)
    val creator: User
)

class Converters {
    private val gson = Gson()
    @androidx.room.TypeConverter
    fun fromActionHistory(value: List<ActionEntry>): String = gson.toJson(value)
    @androidx.room.TypeConverter
    fun toActionHistory(value: String): List<ActionEntry> = gson.fromJson(value, object : TypeToken<List<ActionEntry>>() {}.type)
    @androidx.room.TypeConverter
    fun fromAttachments(value: List<String>): String = gson.toJson(value)
    @androidx.room.TypeConverter
    fun toAttachments(value: String): List<String> = gson.fromJson(value, object : TypeToken<List<String>>() {}.type)
}
