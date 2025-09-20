package com.codea1.worktrack.ui.home

import androidx.compose.material3.SnackbarHostState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codea1.worktrack.data.SettingsRepository
import com.codea1.worktrack.data.TracksRepository
import com.codea1.worktrack.data.Work
import com.codea1.worktrack.data.WorksRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeScreenViewModel @Inject constructor(
    workRepository: WorksRepository,
    trackRepository: TracksRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    val works: StateFlow<List<Work>?> = workRepository.getAllWorks().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _fabMenuExpanded = MutableStateFlow(false)
    val fabMenuExpanded: StateFlow<Boolean> = _fabMenuExpanded

    val snackBarHostState = SnackbarHostState()

    val tracks = trackRepository.getAllTracksWithWork().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun shrinkFabMenu() {
        _fabMenuExpanded.value = false
    }

    fun toggleFabMenu() {
        _fabMenuExpanded.value = !_fabMenuExpanded.value
    }

    suspend fun isOnboardingToDisplay() = settingsRepository.isOnboardingToDisplay()
}