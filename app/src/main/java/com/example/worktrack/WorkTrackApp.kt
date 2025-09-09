package com.example.worktrack

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.worktrack.ui.navigation.AppNavHost
import com.example.worktrack.ui.navigation.Home

@Composable
fun WorkTrackApp() {
    val navController = rememberNavController()
    val startDestination = Home

    AppNavHost(navController, startDestination)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(modifier: Modifier = Modifier) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        title = {
            Text("WorkTrack")
        },
        modifier = modifier
    )
}