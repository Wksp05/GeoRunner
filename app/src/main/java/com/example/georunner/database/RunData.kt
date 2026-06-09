package com.example.georunner.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "runData")
data class RunData(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val result: Boolean = false,
    val idRun: Int = 0
)