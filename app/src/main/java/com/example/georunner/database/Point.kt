package com.example.georunner.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "points")
data class Point(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val runId: Int,
    val name: String,
    val latitude: Double,
    val longitude: Double
)