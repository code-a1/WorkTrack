package com.codea1.worktrack.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.codea1.worktrack.ui.home.HomeScreen
import com.codea1.worktrack.ui.onboarding.OnboardingScreen
import com.codea1.worktrack.ui.report.ReportScreen
import com.codea1.worktrack.ui.settings.SettingsScreen
import com.codea1.worktrack.ui.track.TrackScreen
import com.codea1.worktrack.ui.work.ManageWorkScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: Destination,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController,
        startDestination = startDestination,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None }
    ) {
        val onClickTrack = { id: Int -> navController.navigate(Track(id))}
        val onClickSettings = { navController.navigate(Settings) }
        val onClickHome = { navController.navigate(Home) }
        val onClickReport = { navController.navigate(Report) }
        val onClose: () -> Unit = { navController.popBackStack() }

        composable<Home> {
            HomeScreen(
                modifier = modifier,
                onOnboardingToDisplay = {navController.navigate(Onboarding)},
                onClickReport = onClickReport,
                onClickSettings = onClickSettings,
                onClickNewWork = { navController.navigate(Work()) },
                onClickNewTrack = { navController.navigate(Track()) },
                onClickWork = {navController.navigate(Work(it))},
                onClickTrack = onClickTrack,
            )
        }
        composable<Report> {
            ReportScreen(
                modifier = modifier,
                onClickTrack = onClickTrack,
                onClickHome = onClickHome,
                onClickSettings = onClickSettings
            )
        }
        composable<Work>(
            enterTransition = {
                slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = tween(300)
                )
            },
            exitTransition = {
                slideOutVertically(
                    animationSpec = tween(300),
                    targetOffsetY = { it }
                )
            }
        ) { backStackEntry ->
            val work: Work = backStackEntry.toRoute()
            ManageWorkScreen(
                newWork = work,
                onClose = onClose,
                onClickHome = onClickHome
            )
        }
        composable<Track>(
            enterTransition = {
                slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = tween(300)
                )
            },
            exitTransition = {
                slideOutVertically(
                    animationSpec = tween(300),
                    targetOffsetY = { it }
                )
            }
        ) { backStackEntry ->
            val track: Track = backStackEntry.toRoute()
            TrackScreen(
                selectedTrack = track,
                onClose = onClose
            )
        }
        composable<Settings> {
            SettingsScreen(
                modifier = modifier,
                onClickHome = onClickHome,
                onClickReport = onClickReport
            )
        }
        composable<Onboarding> {
            OnboardingScreen(modifier, { navController.navigate(Home) })
        }
    }
}