package com.codea1.worktrack.ui.track

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimePickerState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codea1.worktrack.R
import com.codea1.worktrack.data.SettingsRepository
import com.codea1.worktrack.data.Track
import com.codea1.worktrack.data.TracksRepository
import com.codea1.worktrack.data.Work
import com.codea1.worktrack.data.WorksRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class TrackScreenViewModel @Inject constructor(
    private val tracksRepository: TracksRepository,
    private val worksRepository: WorksRepository,
    private val dateFormatter: DateTimeFormatter,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private var _selectedLocalDate = MutableStateFlow(
        if (LocalTime.now().hour == 0) {
            LocalDate.now().minusDays(1)
        } else {
            LocalDate.now()
        }
    )
    val selectedLocalDate = _selectedLocalDate

    private var _selectedWork = MutableStateFlow<Work?>(null)
    val selectedWork: StateFlow<Work?> = _selectedWork

    fun loadDefaultWork() {
        viewModelScope.launch {
            val defaultWork = settingsRepository.getDefaultWorkSync()
            _selectedWork.value = defaultWork
        }
    }

    private var _workErrorMessage = MutableStateFlow<Int?>(null)
    val workErrorMessage: StateFlow<Int?> = _workErrorMessage

    val descriptionTextFieldState = TextFieldState()

    val selectedDateFormatted: String
        get() = selectedLocalDate.value.format(dateFormatter)

    suspend fun saveTrack(): Boolean {
        val startTimeValue = startTime
        val endTimeValue = endTime
        if (startTimeValue != null && endTimeValue != null) {
            _workErrorMessage.value = null
            val date = _selectedLocalDate.value.toEpochDay()
            val description = descriptionTextFieldState.text.toString().ifBlank { null }
            val workId = _selectedWork.value?.id

            if (workId == null) {
                _workErrorMessage.value = R.string.select_work_error
                return false
            }

            tracksRepository.insertTrack(
                Track(
                    id = 0,
                    workId = workId,
                    startTime = startTimeValue,
                    endTime = endTimeValue,
                    date = date,
                    note = description,
                )
            )
            return true
        } else {
            return false
        }
    }

    private var startTime: Int? = null

    fun setStartTime(hours: Int, minutes: Int) {
        val time = hours * 60 + minutes
        startTime = time
    }

    private var endTime: Int? = null

    fun setEndTime(hours: Int, minutes: Int) {
        val time = hours * 60 + minutes
        endTime = time
    }

    suspend fun updateTrack(selectedTrackID: Int): Boolean {
        val startTimeValue = startTime
        val endTimeValue = endTime
        if (startTimeValue != null && endTimeValue != null) {
            _workErrorMessage.value = null

            val date = _selectedLocalDate.value.toEpochDay()
            val description = descriptionTextFieldState.text.toString().ifBlank { null }
            val workId = _selectedWork.value?.id

            if (workId == null) {
                _workErrorMessage.value = R.string.select_work_error
                return false
            }

            tracksRepository.updateTrack(
                Track(
                    id = selectedTrackID,
                    workId = workId,
                    startTime = startTimeValue,
                    endTime = endTimeValue,
                    date = date,
                    note = description,
                )
            )
            return true
        } else {
            return false
        }
    }

    fun setSelectedWork(work: Work?) {
        _selectedWork.value = work
    }

    fun setDate(date: LocalDate) {
        _selectedLocalDate.value = date
    }

    val works: StateFlow<List<Work>> =
        worksRepository.getAllWorks().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    @OptIn(ExperimentalMaterial3Api::class)
    fun setCurrentTrack(
        id: Int,
        startTimePickerState: TimePickerState,
        endTimePickerState: TimePickerState
    ) {
        viewModelScope.launch {
            val track = tracksRepository.getTrackByID(id)
            if (track != null) {
                _selectedLocalDate.value = LocalDate.ofEpochDay(track.date)
                startTimePickerState.hour = track.startTime / 60
                startTimePickerState.minute = track.startTime % 60
                startTime = track.startTime
                endTimePickerState.hour = track.endTime / 60
                endTimePickerState.minute = track.endTime % 60
                endTime = track.endTime
                if (track.note != null) {
                    descriptionTextFieldState.setTextAndPlaceCursorAtEnd(track.note)
                }
                val work = worksRepository.getWorkByID(track.workId)
                _selectedWork.value = work
            }
        }
    }

    fun formatTime(time: LocalTime, is24HFormat: Boolean): String {
        return if (is24HFormat) {
            time.format(DateTimeFormatter.ofPattern("HH:mm"))
        } else {
            time.format(DateTimeFormatter.ofPattern("hh:mm a"))
        }
    }

    suspend fun deleteTrack(selectedTrackID: Int) {
        tracksRepository.deleteTrackByID(selectedTrackID)
    }
}