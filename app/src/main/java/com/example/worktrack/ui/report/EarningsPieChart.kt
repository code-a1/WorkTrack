package com.example.worktrack.ui.report

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.worktrack.R
import java.util.Locale
import kotlin.math.atan2

@Composable
fun EarningsPieChart(
    modifier: Modifier = Modifier,
    trackSummary: List<TrackSummaryPieEntry>,
    total: Float,
    totalTime: Int
) {
    var workID by remember { mutableIntStateOf(-1) }
    var pieCircleSize by remember { mutableStateOf(0.dp) }

    Box {
        var startAngle = 0f
        val rangesMap = mutableMapOf<ClosedFloatingPointRange<Float>, TrackSummaryPieEntry>()
        trackSummary.forEach { work ->
            rangesMap[startAngle..startAngle + work.degrees] = work
            startAngle += work.degrees + 11f
        }
        Canvas(
            modifier = modifier
                .size(250.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .pointerInput(true) {
                    val diff = (size.width) / 2
                    detectTapGestures {
                        var angle = Math.toDegrees(atan2(it.x - diff, diff - it.y).toDouble())
                        angle = (angle - 90 + 360) % 360
                        val halfStrokeAngle =
                            ((6.dp.toPx() / ((size.width - 12.dp.toPx()) * Math.PI)) * 360).toFloat()
                        rangesMap.forEach { range ->
                            val fixedRangeWithStroke =
                                (range.key.start - halfStrokeAngle)..(range.key.endInclusive + halfStrokeAngle)
                            if (angle in fixedRangeWithStroke) {
                                workID = if (workID == range.value.workId) {
                                    -1
                                } else {
                                    range.value.workId
                                }
                            }
                        }
                    }
                }
        ) {

            val strokeWidth = 12.dp.toPx()
            val wh = size.minDimension - strokeWidth

            pieCircleSize = wh.toDp()

            rangesMap.forEach { entry ->
                drawArc(
                    color = Color(entry.value.color),
                    startAngle = entry.key.start,
                    sweepAngle = entry.value.degrees,
                    useCenter = false,
                    style = Stroke(
                        width = strokeWidth + if (workID == entry.value.workId) 2.dp.toPx() else 0f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    ),
                    topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f),
                    size = Size(wh, wh),
                )
            }
        }
        Box(
            Modifier
                .size(size = pieCircleSize)
                .align(Alignment.Center)
        ) {
            if (workID != -1) {
                val work = trackSummary.first {
                    it.workId == workID
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        String.format(Locale.ROOT, "%.2f €", work.payment),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        String.format(
                            Locale.ROOT,
                            "%dh %dm",
                            work.totalTime / 60,
                            work.totalTime % 60
                        ),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(work.workName, textAlign = TextAlign.Center)
                }
            } else {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        String.format(Locale.ROOT, "%.2f €", total),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        String.format(
                            Locale.ROOT,
                            "%dh %dm",
                            totalTime / 60,
                            totalTime % 60
                        ),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(stringResource(R.string.total), textAlign = TextAlign.Center)
                }
            }
        }
    }
}