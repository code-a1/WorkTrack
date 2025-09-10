package com.codea1.worktrack.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Work::class, Track::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workDao(): WorkDao
    abstract fun trackDao(): TrackDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getDB(context: Context): AppDatabase {
            return instance ?: synchronized(this){
                Room.databaseBuilder(context, AppDatabase::class.java, "worktrack_database")
                    .build()
                    .also { instance = it }
            }
        }
    }
}