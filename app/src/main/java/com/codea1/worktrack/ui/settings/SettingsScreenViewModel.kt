package com.codea1.worktrack.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codea1.worktrack.data.SettingsRepository
import com.codea1.worktrack.data.Work
import com.codea1.worktrack.data.WorksRepository
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsScreenViewModel @Inject constructor(
    private val worksRepository: WorksRepository,
    private val settingsRepository: SettingsRepository
) :
    ViewModel() {

    private var _isCrashlyticsEnabled =
        MutableStateFlow(FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled)
    val isCrashlyticsEnabled: StateFlow<Boolean> = _isCrashlyticsEnabled

    val selectedWork: StateFlow<Work?> = settingsRepository.getDefaultWork().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = null
    )

    fun setCrashlyticsEnabled(enabled: Boolean) {
        val firebaseInstance = FirebaseCrashlytics.getInstance()
        firebaseInstance.setCrashlyticsCollectionEnabled(enabled)
        _isCrashlyticsEnabled.value = firebaseInstance.isCrashlyticsCollectionEnabled
    }

    fun getWorks(): StateFlow<List<Work>> {
        return worksRepository.getAllWorks().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )
    }

    fun setSelectedWork(work: Work?) {
        viewModelScope.launch {
            settingsRepository.setDefaultWork(work)
        }
    }
}