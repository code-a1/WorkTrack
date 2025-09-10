package com.codea1.worktrack.ui.report

import com.codea1.worktrack.data.TrackSummary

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