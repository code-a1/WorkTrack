package com.codea1.worktrack.ui.report

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codea1.worktrack.AppCommonsUtils
import com.codea1.worktrack.data.Work
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.floor

@Composable
fun EarningsBarChart(
    modifier: Modifier = Modifier,
    dayToWorksMap: Map<Long, List<Pair<Work, Float>>>,
    maxDailyPayment: Float,
    selectedDate: LocalDate
) {
    val days = selectedDate.with(TemporalAdjusters.lastDayOfMonth()).dayOfMonth
    val firstEpochDay = selectedDate.with(TemporalAdjusters.firstDayOfMonth()).toEpochDay()
    val textMeasurer = rememberTextMeasurer()

    val bubbleColor = MaterialTheme.colorScheme.inverseSurface
    val bubbleTextColor = MaterialTheme.colorScheme.inverseOnSurface
    val barColor = MaterialTheme.colorScheme.onSurfaceVariant
    val textColor = MaterialTheme.colorScheme.onSurface

    val step = when (maxDailyPayment) {
        in 0f..10f -> 1f
        in 10f..50f -> 5f
        in 50f..100f -> 10f
        in 100f..500f -> 50f
        in 500f..1000f -> 100f
        in 1000f..5000f -> 500f
        in 5000f..10000f -> 1000f
        in 10000f..50000f -> 5000f
        in 50000f..100000f -> 10000f
        else -> 100000f
    }

    var maxSideLabelWidth = 0

    val sideLabelsTexts = Array(
        (maxDailyPayment / step).toInt() + 1,
        init = {
            val m = textMeasurer.measure(
                text = "${(step * it).toInt()} €",
                style = TextStyle(fontSize = 9.sp, color = textColor, textAlign = TextAlign.Center),
            )
            if (m.size.width > maxSideLabelWidth) {
                maxSideLabelWidth = m.size.width
            }
            return@Array m
        }
    )

    var labelDisplayIndicator by remember { mutableStateOf(false) }
    var labelPosition by remember { mutableStateOf(Offset(0f, 0f)) }
    var selectedDay by remember { mutableIntStateOf(0) }

    val dailyMaxOffsetMap = remember { mutableStateMapOf<Int, Offset>() }

    val context = LocalContext.current

    Canvas(
        modifier = modifier
            .height(200.dp)
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .pointerInput(true) {
                detectTapGestures(
                    onPress = {
                        val spacing = 4.dp.toPx()
                        val width = size.width - maxSideLabelWidth - 16.dp.toPx()
                        val barWidth = (width / days.toFloat()) - spacing
                        selectedDay = floor((it.x - barWidth / 2f) / (barWidth + spacing)).toInt()
                        if (selectedDay in 0..<days) {
                            val x = barWidth / 2f + selectedDay * (barWidth + spacing)
                            labelPosition = dailyMaxOffsetMap[selectedDay] ?: Offset(
                                x = x,
                                y = size.height.toFloat() - 20.dp.toPx()
                            )
                            labelDisplayIndicator = true
                            tryAwaitRelease()
                            labelDisplayIndicator = false
                        } else {
                            labelDisplayIndicator = false
                        }
                    }
                )
            }
            .pointerInput(true) {
                detectDragGestures(
                    onDrag = { change, _ ->
                        val spacing = 4.dp.toPx()
                        val width = size.width - maxSideLabelWidth - 16.dp.toPx()
                        val barWidth = (width / days.toFloat()) - spacing
                        selectedDay =
                            floor((change.position.x - barWidth / 2f) / (barWidth + spacing)).toInt()
                        if (selectedDay in 0..<days) {
                            val x = barWidth / 2f + selectedDay * (barWidth + spacing)
                            labelPosition = dailyMaxOffsetMap[selectedDay] ?: Offset(
                                x = x,
                                y = size.height.toFloat() - 20.dp.toPx()
                            )
                            labelDisplayIndicator = true
                        } else {
                            labelDisplayIndicator = false
                        }
                    },
                    onDragEnd = {
                        labelDisplayIndicator = false
                    },
                )
            },
    ) {
        val spacing = 4.dp.toPx()
        val height = size.height - 20.dp.toPx()

        val width = size.width - maxSideLabelWidth - 16.dp.toPx()
        val barWidth = (width / days.toFloat()) - spacing

        sideLabelsTexts.forEachIndexed { h, mt ->
            val y = size.height - (step * h) / maxDailyPayment * height - 20.dp.toPx()
            drawLine(
                color = barColor,
                start = Offset(x = 0f, y = y),
                end = Offset(x = width, y = y),
                strokeWidth = 1.dp.toPx()
            )
            val measuredText = textMeasurer.measure(
                text = "${(step * h).toInt()} €",
                style = TextStyle(fontSize = 9.sp, color = textColor, textAlign = TextAlign.Center),
            )
            val cellCenterX = size.width - 8.dp.toPx()
            drawText(
                mt,
                topLeft = Offset(
                    x = cellCenterX - measuredText.size.width,
                    y = y - measuredText.size.height / 2f,
                )
            )
        }

        for (i in firstEpochDay..<firstEpochDay + days) {
            for (work in dayToWorksMap[i] ?: emptyList()) {
                if (work.second > 0) {
                    var offset = 0f
                    if ((dayToWorksMap[i]?.size ?: 0) > 1) {
                        for (previousWork in dayToWorksMap[i] ?: emptyList()) {
                            if (previousWork.first.id != work.first.id) {
                                offset += (previousWork.second / maxDailyPayment) * height
                            } else break
                        }
                    }

                    var endOffset = Offset(
                        x = barWidth / 2f + (i - firstEpochDay) * (barWidth + spacing),
                        y = height - ((work.second / maxDailyPayment) * height) - offset
                    )

                    if (dayToWorksMap[i]?.last()?.first?.id == work.first.id) {
                        if (endOffset.y >= height - barWidth / 2f + 1f) {
                            drawArc(
                                Color(work.first.color),
                                startAngle = 180f,
                                sweepAngle = 180f,
                                useCenter = true,
                                topLeft = endOffset.copy(
                                    x = endOffset.x - barWidth / 2f,
                                    y = height - barWidth / 2f + 1f
                                ),
                                size = Size(barWidth, barWidth)
                            )
                            endOffset = endOffset.copy(y = height)
                        } else {
                            endOffset = Offset(
                                x = barWidth / 2f + (i - firstEpochDay) * (barWidth + spacing),
                                y = height - ((work.second / maxDailyPayment) * height) - offset + barWidth / 2f
                            )
                            drawArc(
                                Color(work.first.color),
                                startAngle = 180f,
                                sweepAngle = 180f,
                                useCenter = true,
                                topLeft = endOffset.copy(
                                    x = endOffset.x - barWidth / 2f,
                                    y = endOffset.y - barWidth / 2f + 1f
                                ),
                                size = Size(barWidth, barWidth)
                            )
                        }
                    }

                    val end = if (endOffset.y > height) endOffset.copy(y = height) else endOffset

                    drawLine(
                        color = Color(work.first.color),
                        start = Offset(
                            x = barWidth / 2f + (i - firstEpochDay) * (barWidth + spacing),
                            y = height - offset
                        ),
                        end = end,
                        strokeWidth = barWidth
                    )

                    if (work.first.id == dayToWorksMap[i]?.last()?.first?.id) {
                        dailyMaxOffsetMap[(i - firstEpochDay).toInt()] = end
                    }
                }
            }


            if ((i - firstEpochDay) % 5 == 0L || i == firstEpochDay + days - 1) {
                val measuredText = textMeasurer.measure(
                    text = (i - firstEpochDay + 1f.toInt()).toString(),
                    style = TextStyle(
                        fontSize = 9.sp,
                        color = textColor,
                        textAlign = TextAlign.Center
                    ),
                    constraints = Constraints.fixedWidth((barWidth + spacing).toInt())
                )
                val cellCenterX = barWidth / 2f + (i - firstEpochDay) * (barWidth + spacing)
                drawText(
                    measuredText,
                    topLeft = Offset(
                        x = cellCenterX - measuredText.size.width / 2,
                        y = size.height - 15.dp.toPx()
                    )
                )
            }

            if (labelDisplayIndicator) {
                val label = textMeasurer.measure(
                    "${selectedDay + 1} ${
                        AppCommonsUtils.getMonthName(context, selectedDate.month).take(3)
                    } - ${
                        String.format(
                            Locale.ROOT,
                            "%.2f",
                            dayToWorksMap[selectedDay + firstEpochDay]?.map { it.second }
                                ?.sum() ?: 0f
                        )
                    } €"
                )

                drawRoundRect(
                    color = bubbleColor,
                    topLeft = labelPosition.copy(
                        x = labelPosition.x - (10.dp.toPx() + label.size.width) / 2f,
                        y = labelPosition.y - 25.dp.toPx() - (10.dp.toPx() + label.size.height) / 2f
                    ),
                    size = Size(
                        width = 10.dp.toPx() + label.size.width,
                        height = 10.dp.toPx() + label.size.height
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                        5.dp.toPx(),
                        5.dp.toPx()
                    )
                )

                drawText(
                    label,
                    topLeft = labelPosition.copy(
                        x = labelPosition.x - (label.size.width) / 2f,
                        y = labelPosition.y - (label.size.height / 2f) - 25.dp.toPx()
                    ),
                    color = bubbleTextColor
                )
            }
        }
    }
}