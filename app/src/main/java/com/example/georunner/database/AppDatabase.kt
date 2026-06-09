package com.example.georunner.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Point::class, RunData::class],
    version = 2
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun PointDao(): PointDao
    abstract fun RunDataDao(): RunDataDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "geo_runner_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}