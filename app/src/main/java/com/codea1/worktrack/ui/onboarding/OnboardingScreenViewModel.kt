package com.codea1.worktrack.ui.onboarding

import androidx.lifecycle.ViewModel
import com.codea1.worktrack.data.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class OnboardingScreenViewModel @Inject constructor(private val settingsRepository: SettingsRepository) :
    ViewModel() {

    suspend fun setOnboardingDisplayed() = settingsRepository.setOnboardingCompleted()

}