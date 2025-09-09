package com.example.worktrack.ui.track

import android.text.format.DateFormat
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimePickerState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.worktrack.R
import com.example.worktrack.WorkTrackApplication
import com.example.worktrack.data.Track
import com.example.worktrack.data.TracksRepository
import com.example.worktrack.data.Work
import com.example.worktrack.data.WorksRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class TrackViewModel(
    private val tracksRepository: TracksRepository,
    private val worksRepository: WorksRepository,
    private val dateFormatter: DateTimeFormatter,
    private val is24HFormat: Boolean,
    private val getString: (Int) -> String
) : ViewModel() {

    private var _selectedLocalDate = MutableStateFlow(LocalDate.now())
    val selectedLocalDate = _selectedLocalDate

    private var _selectedWork = MutableStateFlow<Work?>(null)
    val selectedWork: StateFlow<Work?> = _selectedWork

    private var _workErrorMessage = MutableStateFlow<String?>(null)
    val workErrorMessage: StateFlow<String?> = _workErrorMessage

    val descriptionTextFieldState = TextFieldState()

    val selectedDateFormatted: String
        get() = selectedLocalDate.value.format(dateFormatter)

    @OptIn(ExperimentalMaterial3Api::class)
    val startTimePickerState = TimePickerState(
        initialHour = LocalTime.now().hour,
        initialMinute = LocalTime.now().minute,
        is24Hour = is24HFormat
    )

    @OptIn(ExperimentalMaterial3Api::class)
    val endTimePickerState = TimePickerState(
        initialHour = (LocalTime.now().hour + 1) % 24,
        initialMinute = LocalTime.now().minute,
        is24Hour = is24HFormat
    )

    @OptIn(ExperimentalMaterial3Api::class)
    val selectedStartTimeFormatted: String
        get() = formatTime(startTimePickerState.getSelectedTime())

    @OptIn(ExperimentalMaterial3Api::class)
    val selectedEndTimeFormatted: String
        get() = formatTime(endTimePickerState.getSelectedTime())

    @OptIn(ExperimentalMaterial3Api::class)
    suspend fun saveTrack(): Boolean {
        _workErrorMessage.value = null

        val startTime = startTimePickerState.hour * 60 + startTimePickerState.minute
        val endTime = endTimePickerState.hour * 60 + endTimePickerState.minute
        val date = _selectedLocalDate.value.toEpochDay()
        val description = descriptionTextFieldState.text.toString().ifBlank { null }
        val workId = _selectedWork.value?.id

        if (workId == null) {
            _workErrorMessage.value = getString(R.string.select_work_error)
            return false
        }

        tracksRepository.insertTrack(
            Track(
                id = 0,
                workId = workId,
                startTime = startTime,
                endTime = endTime,
                date = date,
                note = description,
            )
        )
        return true
    }

    @OptIn(ExperimentalMaterial3Api::class)
    suspend fun updateTrack(selectedTrackID: Int): Boolean {
        _workErrorMessage.value = null

        val startTime = startTimePickerState.hour * 60 + startTimePickerState.minute
        val endTime = endTimePickerState.hour * 60 + endTimePickerState.minute
        val date = _selectedLocalDate.value.toEpochDay()
        val description = descriptionTextFieldState.text.toString().ifBlank { null }
        val workId = _selectedWork.value?.id

        if (workId == null) {
            _workErrorMessage.value = getString(R.string.select_work_error)
            return false
        }

        tracksRepository.updateTrack(
            Track(
                id = selectedTrackID,
                workId = workId,
                startTime = startTime,
                endTime = endTime,
                date = date,
                note = description,
            )
        )
        return true
    }

    fun setSelectedWork(work: Work?) {
        _selectedWork.value = work
    }

    fun setDate(date: LocalDate) {
        _selectedLocalDate.value = date
    }

    fun getWorks(): StateFlow<List<Work>> {
        return worksRepository.getAllWorks().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )
    }

    @OptIn(ExperimentalMaterial3Api::class)
    fun TimePickerState.getSelectedTime(): LocalTime {
        return LocalTime.of(hour, minute)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    fun setCurrentTrack(id: Int) {
        viewModelScope.launch {
            val track = tracksRepository.getTrackByID(id)
            if (track != null) {
                _selectedLocalDate.value = LocalDate.ofEpochDay(track.date)
                startTimePickerState.hour = track.startTime / 60
                startTimePickerState.minute = track.startTime % 60
                endTimePickerState.hour = track.endTime / 60
                endTimePickerState.minute = track.endTime % 60
                if (track.note != null) {
                    descriptionTextFieldState.setTextAndPlaceCursorAtEnd(track.note)
                }
                val work = worksRepository.getWorkByID(track.workId)
                _selectedWork.value = work
            }
        }
    }

    private fun formatTime(time: LocalTime): String {
        return if (is24HFormat) {
            time.format(DateTimeFormatter.ofPattern("HH:mm"))
        } else {
            time.format(DateTimeFormatter.ofPattern("hh:mm a"))
        }
    }

    suspend fun deleteTrack(selectedTrackID: Int) {
        tracksRepository.deleteTrackByID(selectedTrackID)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as WorkTrackApplication
                val dateOrder = DateFormat.getDateFormatOrder(app)
                dateOrder.map {
                    when (it) {
                        'd' -> "dd"
                        'M' -> "MM"
                        'y' -> "yyyy"
                        else -> it
                    }
                }
                TrackViewModel(
                    tracksRepository = app.trackRepository,
                    worksRepository = app.worksRepository,
                    dateFormatter = DateTimeFormatter.ofPattern(dateOrder.joinToString("/")),
                    is24HFormat = DateFormat.is24HourFormat(app),
                    getString = { app.resources.getString(it) }
                )
            }
        }
    }
}