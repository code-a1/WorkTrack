package com.example.worktrack

import android.app.Application
import com.example.worktrack.data.AppDatabase
import com.example.worktrack.data.TracksRepository
import com.example.worktrack.data.WorksRepository

class WorkTrackApplication: Application() {
    lateinit var worksRepository: WorksRepository
    lateinit var trackRepository: TracksRepository

    override fun onCreate() {
        super.onCreate()
        worksRepository = WorksRepository(AppDatabase.getDB(this).workDao())
        trackRepository = TracksRepository(AppDatabase.getDB(this).trackDao())
    }
}