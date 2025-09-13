package com.codea1.worktrack.di

import android.content.Context
import androidx.room.Room
import com.codea1.worktrack.data.AppDatabase
import com.codea1.worktrack.data.TrackDao
import com.codea1.worktrack.data.WorkDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Singleton
    @Provides
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(context, AppDatabase::class.java, "worktrack_database")
            .build()
    }

    @Singleton
    @Provides
    fun provideWorkDao(database: AppDatabase): WorkDao {
        return database.workDao()
    }

    @Singleton
    @Provides
    fun provideTrackDao(database: AppDatabase): TrackDao {
        return database.trackDao()
    }
}