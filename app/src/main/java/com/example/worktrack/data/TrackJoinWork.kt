package com.example.worktrack.data

class TrackJoinWork(
    id: Int,
    workId: Int,
    startTime: Int,
    endTime: Int,
    date: Long,
    note: String? = null,
    val name: String,
    val hourlyRate: Float,
    val color: Int
) : Track(id, workId, startTime, endTime, date, note)