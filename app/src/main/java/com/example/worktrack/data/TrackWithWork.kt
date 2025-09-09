package com.example.worktrack.data

class TrackWithWork(
    id: Int,
    workId: Int,
    startTime: Int,
    endTime: Int,
    date: Long,
    description: String? = null,
    val work: Work
) : Track(id, workId, startTime, endTime, date, description)