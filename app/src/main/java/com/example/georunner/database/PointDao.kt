package com.example.georunner.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface PointDao {
    @Insert
    suspend fun insert(user: Point)
    @Query("SELECT * FROM points")
    suspend fun getAll(): List<Point>
}
