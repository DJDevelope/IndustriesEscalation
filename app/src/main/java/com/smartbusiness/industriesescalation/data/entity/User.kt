package com.smartbusiness.industriesescalation.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey


@Entity(tableName = "users", indices = [Index(value = ["mobile"], unique = true)])
data class User(
    @PrimaryKey val userId: String,
    val fullName: String,
    val mobile: String,
    val address: String,
    val designation: String, // "FieldWorker", "Supervisor", "Manager", "HOD"
    val passwordHash: String,
    val createdAt: Long = System.currentTimeMillis()
)
