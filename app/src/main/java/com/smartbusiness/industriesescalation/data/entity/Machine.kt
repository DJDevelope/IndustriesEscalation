package com.smartbusiness.industriesescalation.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "machines")
data class Machine(
    @PrimaryKey val machineId: String,
    val name: String,
    val location: String,
    val details: String
)