package com.codea1.worktrack.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreTime
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.material3.Typography
import androidx.compose.material3.animateFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.codea1.worktrack.AppTopBar
import com.codea1.worktrack.R
import com.codea1.worktrack.data.TrackWithWork
import com.codea1.worktrack.data.Work
import com.codea1.worktrack.ui.navigation.New
import com.codea1.worktrack.ui.navigation.Onboarding
import com.codea1.worktrack.ui.navigation.Report
import com.codea1.worktrack.ui.navigation.Settings
import com.codea1.worktrack.ui.navigation.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    homeScreenViewModel: HomeScreenViewModel = hiltViewModel()
) {
    LaunchedEffect(true) {
        if (homeScreenViewModel.isOnboardingToDisplay()) {
            navController.navigate(Onboarding)
        }
    }

    val works = homeScreenViewModel.works.collectAsState()
    val fabMenuExpanded = homeScreenViewModel.fabMenuExpanded.collectAsState()

    var cp by remember { mutableStateOf(PaddingValues(0.dp)) }

    BackHandler(fabMenuExpanded.value) { homeScreenViewModel.shrinkFabMenu() }

    Box {
        Scaffold(
            modifier = modifier,
            bottomBar = {
                Box {
                    NavigationBar(windowInsets = NavigationBarDefaults.windowInsets) {
                        NavigationBarItem(
                            selected = true,
                            onClick = {},
                            icon = {
                                Icon(
                                    Icons.Default.Home,
                                    contentDescription = stringResource(R.string.home)
                                )
                            },
                            label = { Text(text = stringResource(R.string.home)) }
                        )
                        NavigationBarItem(
                            selected = false,
                            onClick = {
                                navController.navigate(route = Report)
                            },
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
            cp = contentPadding
            HomeScreenContent(
                modifier = Modifier.padding(contentPadding),
                works = works.value,
                navController = navController,
                tracks = homeScreenViewModel.tracks.collectAsState().value
            )
        }
        if (fabMenuExpanded.value) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.DarkGray.copy(alpha = 0.5f))
                    .clickable { homeScreenViewModel.shrinkFabMenu() }
                    .zIndex(0f)
            )
        }
        if (cp.calculateBottomPadding() > 0.dp) {
            FloatingActionButtonMenu(
                modifier = Modifier
                    .padding(cp)
                    .align(AbsoluteAlignment.BottomRight),
                expanded = fabMenuExpanded.value,
                button = {
                    ToggleFloatingActionButton(
                        checked = fabMenuExpanded.value,
                        onCheckedChange = { homeScreenViewModel.toggleFabMenu() },
                        modifier =
                            Modifier
                                .animateFloatingActionButton(
                                    visible = true,
                                    alignment = Alignment.BottomEnd,
                                )
                    ) {
                        checkedProgress
                        Icon(
                            painter = rememberVectorPainter(if (fabMenuExpanded.value) Icons.Filled.Close else Icons.Filled.Add),
                            contentDescription = null,
                            modifier = Modifier.animateIcon({ if (fabMenuExpanded.value) 1f else 0f }),
                        )
                    }
                }

            ) {
                FloatingActionButtonMenuItem(
                    onClick = {
                        homeScreenViewModel.shrinkFabMenu()
                        navController.navigate(New())
                    },
                    icon = {
                        Icon(
                            Icons.Default.Work,
                            contentDescription = stringResource(R.string.work)
                        )
                    },
                    text = { Text(text = stringResource(R.string.new_work)) },
                )

                val context = LocalContext.current

                FloatingActionButtonMenuItem(
                    onClick = {
                        if (works.value != null && works.value!!.isNotEmpty()) {
                            homeScreenViewModel.shrinkFabMenu()
                            navController.navigate(Track())
                        } else {
                            homeScreenViewModel.shrinkFabMenu()
                            CoroutineScope(Dispatchers.Main).launch {
                                homeScreenViewModel.snackBarHostState.showSnackbar(
                                    context.getString(
                                        R.string.create_work_first
                                    )
                                )
                            }
                        }
                    },
                    icon = {
                        Icon(
                            Icons.Default.MoreTime,
                            contentDescription = stringResource(R.string.new_recording)
                        )
                    },
                    text = { Text(text = stringResource(R.string.new_recording)) },
                )
            }
        }
        SnackbarHost(
            hostState = homeScreenViewModel.snackBarHostState,
            modifier = Modifier
                .padding(cp)
                .align(AbsoluteAlignment.BottomRight)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeScreenContent(
    modifier: Modifier = Modifier,
    works: List<Work>?,
    navController: NavHostController,
    tracks: List<TrackWithWork>?
) {
    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn {
            item {
                Box(
                    modifier = Modifier
                        .background(color = MaterialTheme.colorScheme.surfaceContainer)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.my_works),
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .animateItem(
                                fadeInSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow
                                ),
                            ),
                        style = Typography().titleMediumEmphasized
                    )
                }
            }
            if (works != null && works.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.no_works_to_display),
                            style = Typography().bodyMediumEmphasized,
                            modifier = Modifier
                                .padding(16.dp)
                                .align(Alignment.Center)
                                .animateItem(
                                    fadeInSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessLow
                                    ),
                                ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else if (works != null) {
                items(works) { elem ->
                    ListItem(
                        headlineContent = {
                            Text(text = elem.name)
                        },
                        supportingContent = {
                            Text(text = String.format(Locale.ROOT, "%.2f €/h", elem.hourlyRate))
                        },
                        modifier = Modifier
                            .clickable(
                                onClick = {
                                    navController.navigate(New(elem.id))
                                }
                            )
                            .animateItem(
                                fadeInSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow
                                ),
                            ),
                        leadingContent = {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(shape = CircleShape)
                                    .background(Color(elem.color))
                            )
                        }
                    )
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .background(color = MaterialTheme.colorScheme.surfaceContainer)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.latest_recordings),
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .animateItem(
                                fadeInSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow
                                ),
                            ),
                        style = Typography().titleMediumEmphasized
                    )
                }
            }

            if (tracks != null) {
                items(tracks) { track ->
                    TrackListItem(
                        track = track, onClick = {
                            navController.navigate(Track(track.id))
                        }, modifier = Modifier.animateItem(
                            fadeInSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            ),
                        )
                    )
                }
            }

            if (tracks != null && tracks.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.no_recordings_to_display),
                            style = Typography().bodyMediumEmphasized,
                            modifier = Modifier
                                .padding(16.dp)
                                .align(Alignment.Center)
                                .animateItem(
                                    fadeInSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessLow
                                    ),
                                ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

        }
    }
}