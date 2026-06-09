package com.example.georunner.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface RunDataDao {

    @Insert
    suspend fun insert(user: RunData): Long

    @Query("SELECT * FROM runData")
    suspend fun getAll(): List<RunData>
}
