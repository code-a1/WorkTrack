package com.example.worktrack.ui.report

import com.example.worktrack.data.TrackSummary

class TrackSummaryPieEntry(
    workId: Int,
    workName: String,
    color: Int,
    payment: Float,
    totalTime: Int,
    val degrees: Float
) :
    TrackSummary(
        workId, workName,
        color,
        payment,
        totalTime
    )