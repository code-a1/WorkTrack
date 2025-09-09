package com.example.worktrack.ui.home

import android.content.Context
import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.worktrack.AppCommonsUtils
import com.example.worktrack.R
import com.example.worktrack.data.TrackWithWork
import java.time.LocalDate
import java.util.Locale

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TrackListItem(modifier: Modifier = Modifier, track: TrackWithWork, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onClick() }
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(16.dp, 16.dp)
                .fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(track.work.color))
                ) {}
                Text(
                    text = "${LocalDate.ofEpochDay(track.date).dayOfMonth}\n ${
                        AppCommonsUtils.getMonthName(
                            context = LocalContext.current, month = LocalDate.ofEpochDay(
                                track.date
                            ).month
                        ).take(3)
                    }",
                    style = MaterialTheme.typography.titleSmallEmphasized,
                    modifier = Modifier.width(40.dp),
                    textAlign = TextAlign.Center
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(end = 16.dp)
            ) {
                Text(
                    text = getDurationFromMinutes(track.endTime - track.startTime),
                    style = MaterialTheme.typography.titleMediumEmphasized
                )
                Text(
                    text = "${
                        getTimeFromMinutes(
                            track.startTime,
                            LocalContext.current
                        )
                    } - ${getTimeFromMinutes(track.endTime, LocalContext.current)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Payments,
                    contentDescription = stringResource(R.string.money)
                )
                Text(
                    text = String.format(
                        Locale.ROOT,
                        "%.2f €",
                        track.work.hourlyRate * (((track.endTime - track.startTime) % 1440 + 1440) % 1440) / 60f
                    ),
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

fun getTimeFromMinutes(minutes: Int, context: Context): String {
    val hours = minutes / 60
    val remainingMinutes = minutes % 60
    return if (DateFormat.is24HourFormat(context)) {
        String.format(Locale.ROOT, "%02d:%02d", hours, remainingMinutes)
    } else {
        val amPm = if (hours >= 12) "PM" else "AM"
        val adjustedHour = if (hours % 12 == 0) 12 else hours % 12
        String.format(Locale.ROOT, "%02d:%02d %s", adjustedHour, remainingMinutes, amPm)
    }
}

fun getDurationFromMinutes(rawMinutes: Int): String {
    val minutes = ((rawMinutes % 1440) + 1440) % 1440
    val hours = minutes / 60
    val remainingMinutes = minutes % 60
    return if (hours > 0) {
        String.format(Locale.ROOT, "%dh %dm", hours, remainingMinutes)
    } else {
        String.format(Locale.ROOT, "%dm", remainingMinutes)
    }
}