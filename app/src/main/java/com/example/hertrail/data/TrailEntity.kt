package com.example.hertrail.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trails")
data class TrailEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val location: String,
    val difficulty: String,
    val distanceKm: Double,
    val durationHours: Int,
    val description: String
)
