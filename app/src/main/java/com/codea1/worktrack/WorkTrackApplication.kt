package com.codea1.worktrack

import android.app.Application
import com.codea1.worktrack.data.AppDatabase
import com.codea1.worktrack.data.TracksRepository
import com.codea1.worktrack.data.WorksRepository
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class WorkTrackApplication : Application()