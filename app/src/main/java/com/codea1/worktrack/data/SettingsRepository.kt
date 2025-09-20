package com.codea1.worktrack.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SettingsRepository @Inject constructor(
    private val settingsDataStore: DataStore<Preferences>,
    private val workDao: WorkDao
) {

    private val DEFAULT_WORK_ID_KEY = intPreferencesKey("default_work_id")
    private val ONBOARDING_KEY = booleanPreferencesKey("is_first_run")

    fun getDefaultWork() = settingsDataStore.data.map {
        workDao.getWorkByID(it[DEFAULT_WORK_ID_KEY] ?: -1)
    }

    suspend fun getDefaultWorkSync(): Work? {
        val workId = settingsDataStore.data.first()[DEFAULT_WORK_ID_KEY] ?: -1
        return workDao.getWorkByID(workId)
    }

    suspend fun setDefaultWork(work: Work?) = settingsDataStore.edit {
        it[DEFAULT_WORK_ID_KEY] = work?.id ?: -1
    }

    suspend fun isOnboardingToDisplay(): Boolean {
        return settingsDataStore.data.first()[ONBOARDING_KEY] ?: true
    }

    suspend fun setOnboardingCompleted() = settingsDataStore.edit {
        it[ONBOARDING_KEY] = false
    }
}