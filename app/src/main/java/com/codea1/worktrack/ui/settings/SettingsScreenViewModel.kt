package com.codea1.worktrack.ui.settings

import androidx.lifecycle.ViewModel
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class SettingsScreenViewModel @Inject constructor(): ViewModel() {

    private var _isCrashlyticsEnabled = MutableStateFlow(FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled)
    val isCrashlyticsEnabled: StateFlow<Boolean> = _isCrashlyticsEnabled

    fun setCrashlyticsEnabled(enabled: Boolean) {
        val firebaseInstance = FirebaseCrashlytics.getInstance()
        firebaseInstance.setCrashlyticsCollectionEnabled(enabled)
        _isCrashlyticsEnabled.value = firebaseInstance.isCrashlyticsCollectionEnabled
    }
}