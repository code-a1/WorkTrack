package com.codea1.worktrack

import android.app.Application
import com.codea1.worktrack.data.AppDatabase
import com.codea1.worktrack.data.TracksRepository
import com.codea1.worktrack.data.WorksRepository

class WorkTrackApplication: Application() {
    lateinit var worksRepository: WorksRepository
    lateinit var trackRepository: TracksRepository

    override fun onCreate() {
        super.onCreate()
        worksRepository = WorksRepository(AppDatabase.getDB(this).workDao())
        trackRepository = TracksRepository(AppDatabase.getDB(this).trackDao())
    }
}