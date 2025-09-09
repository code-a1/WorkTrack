package com.example.worktrack.ui.navigation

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
import com.example.worktrack.ui.home.HomeScreen
import com.example.worktrack.ui.work.ManageWork
import com.example.worktrack.ui.report.ReportScreen
import com.example.worktrack.ui.track.Track

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: Home,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController,
        startDestination = startDestination,
        enterTransition = { EnterTransition.None},
        exitTransition = { ExitTransition.None}
    ) {
        composable<Home>{
            HomeScreen(modifier, navController)
        }
        composable<Report>{
            ReportScreen(modifier, navController)
        }
        composable<New>(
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
        ){
            backStackEntry ->
            val new: New = backStackEntry.toRoute()
            ManageWork(navController, new)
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
        ) {
            backStackEntry ->
                val track: Track = backStackEntry.toRoute()
                Track(navController, track)
        }
    }
}