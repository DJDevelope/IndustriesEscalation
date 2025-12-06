package com.smartbusiness.industriesescalation.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "hierarchy",
    foreignKeys = [
        ForeignKey(entity = User::class, parentColumns = arrayOf("userId"), childColumns = arrayOf("subordinateId"), onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = User::class, parentColumns = arrayOf("userId"), childColumns = arrayOf("superiorId"), onDelete = ForeignKey.CASCADE)
    ]
)
data class Hierarchy(
    @PrimaryKey val hierarchyId: String,
    val subordinateId: String, // e.g., FieldWorker userId
    val superiorId: String     // e.g., Supervisor userId
)
