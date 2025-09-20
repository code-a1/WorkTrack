package com.codea1.worktrack.ui.report

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowLeft
import androidx.compose.material.icons.automirrored.filled.ArrowRight
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.codea1.worktrack.AppCommonsUtils
import com.codea1.worktrack.AppTopBar
import com.codea1.worktrack.R
import com.codea1.worktrack.ui.home.TrackListItem
import com.codea1.worktrack.ui.navigation.Home
import com.codea1.worktrack.ui.navigation.Settings
import com.codea1.worktrack.ui.navigation.Track
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

@Composable
fun ReportScreen(modifier: Modifier = Modifier, navController: NavHostController) {
    Box {
        Scaffold(
            modifier = modifier,
            bottomBar = {
                Box {
                    NavigationBar(windowInsets = NavigationBarDefaults.windowInsets) {
                        NavigationBarItem(
                            selected = false,
                            onClick = {
                                navController.navigate(route = Home)
                            },
                            icon = {
                                Icon(
                                    Icons.Default.Home,
                                    contentDescription = stringResource(R.string.home)
                                )
                            },
                            label = { Text(text = stringResource(R.string.home)) }
                        )
                        NavigationBarItem(
                            selected = true,
                            onClick = {},
                            icon = {
                                Icon(
                                    Icons.Default.QueryStats,
                                    contentDescription = stringResource(R.string.report)
                                )
                            },
                            label = { Text(text = stringResource(R.string.report)) }
                        )
                        NavigationBarItem(
                            selected = false,
                            onClick = {
                                navController.navigate(route = Settings)
                            },
                            icon = {
                                Icon(
                                    Icons.Default.Settings,
                                    contentDescription = stringResource(R.string.settings)
                                )
                            },
                            label = { Text(text = stringResource(R.string.settings)) }
                        )
                    }
                }
            },
            topBar = {
                AppTopBar()
            }
        ) { contentPadding ->
            ReportScreenContent(Modifier.padding(contentPadding), onClickTrackID = { id ->
                navController.navigate(Track(id))
            })
        }
    }
}

@Composable
@Preview
fun ReportScreenPreview() {
    ReportScreen(Modifier, rememberNavController())
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ReportScreenContent(
    modifier: Modifier = Modifier,
    reportScreenViewModel: ReportScreenViewModel = hiltViewModel(),
    onClickTrackID: (Int) -> Unit
) {
    val selectedDate = reportScreenViewModel.selectedDate.collectAsState().value

    val fistDayOfMonth = selectedDate.with(TemporalAdjusters.firstDayOfMonth()).toEpochDay()
    val lastDayOfMonth = selectedDate.with(TemporalAdjusters.lastDayOfMonth()).toEpochDay()
    val monthName = AppCommonsUtils.getMonthName(
        month = selectedDate.month,
        context = LocalContext.current
    )
    val year = selectedDate.year

    val trackSummary =
        reportScreenViewModel.getTrackSummary(fistDayOfMonth, lastDayOfMonth).collectAsState()
    val total = reportScreenViewModel.getTotalPaymentFlow(fistDayOfMonth, lastDayOfMonth)
        .collectAsStateWithLifecycle()
    val totalTime =
        reportScreenViewModel.getTotalTimeFlow(fistDayOfMonth, lastDayOfMonth).collectAsState()

    val workMap =
        reportScreenViewModel.getTotalDailyPayment(fistDayOfMonth, lastDayOfMonth).collectAsState()
    val dailyMaxPayment =
        reportScreenViewModel.getDailyMaxPayment(fistDayOfMonth, lastDayOfMonth).collectAsState()

    val monthTracks = remember(fistDayOfMonth, lastDayOfMonth) {
        reportScreenViewModel.getTracksBetweenDates(fistDayOfMonth, lastDayOfMonth)
    }.collectAsState(initial = null)

    Box(modifier = modifier.fillMaxWidth()) {
        Column {
            val monthTracksValue = monthTracks.value
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                IconButton(onClick = {
                    reportScreenViewModel.setSelectedDate(selectedDate.minusMonths(1))
                }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowLeft,
                        contentDescription = stringResource(R.string.previous)
                    )
                }
                Text(
                    text = "$monthName $year",
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp)
                )
                IconButton(
                    onClick = {
                        if (selectedDate.month != LocalDate.now().month || selectedDate.year != LocalDate.now().year) {
                            reportScreenViewModel.setSelectedDate(selectedDate.plusMonths(1))
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowRight,
                        contentDescription = stringResource(R.string.next),
                    )
                }
            }
            HorizontalDivider()

            AnimatedVisibility(
                visible = monthTracksValue == null,
                enter = EnterTransition.None,
                exit = fadeOut(animationSpec = tween(durationMillis = 100, delayMillis = 50))
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    androidx.compose.material3.CircularProgressIndicator()
                }
            }

            if (monthTracksValue != null && monthTracksValue.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = stringResource(R.string.no_tracks_in_this_month),
                            modifier = Modifier.size(128.dp),
                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
                        )
                        Text(
                            text = stringResource(R.string.no_tracks_in_this_month),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(16.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else if (!monthTracksValue.isNullOrEmpty()) {
                LazyColumn(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            EarningsPieChart(
                                trackSummary = trackSummary.value,
                                total = total.value,
                                totalTime = totalTime.value
                            )
                        }
                    }
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.BarChart,
                                contentDescription = stringResource(R.string.chart),
                            )
                            Text(
                                text = stringResource(R.string.daily_work_distribution),
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                    item {
                        EarningsBarChart(
                            dayToWorksMap = workMap.value,
                            maxDailyPayment = dailyMaxPayment.value,
                            selectedDate = selectedDate
                        )
                    }

                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Receipt,
                                contentDescription = stringResource(R.string.recordings),
                            )
                            Text(
                                text = stringResource(R.string.monthly_recordings),
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                    items(monthTracksValue) { track ->
                        TrackListItem(track = track, onClick = { onClickTrackID(track.id) })
                    }
                }
            }
        }
    }
}

