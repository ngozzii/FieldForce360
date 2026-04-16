package com.cst3115.enterprise.fieldforce360.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tickets")
data class TicketEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val description: String,
    val location: String,
    val latitude: Double,
    val longitude: Double,
    val priority: String,
    val status: String,
    @ColumnInfo(defaultValue = "0") val isSynced: Boolean = false,
)
