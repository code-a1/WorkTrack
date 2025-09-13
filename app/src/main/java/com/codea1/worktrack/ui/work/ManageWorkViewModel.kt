package com.codea1.worktrack.ui.work

import android.content.Context
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.codea1.worktrack.R
import com.codea1.worktrack.WorkTrackApplication
import com.codea1.worktrack.data.Work
import com.codea1.worktrack.data.WorksRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ManageWorkViewModel @Inject constructor(
    private val workRepository: WorksRepository,
) : ViewModel() {
    val workNameState = TextFieldState()
    val hourlyRateState = TextFieldState()

    val colorList = listOf(
        Color(0xFFF44336),
        Color(0xFF2196F3),
        Color(0xFFFFEB3B),
        Color(0xFF673AB7),
        Color(0xFFFF9800),
        Color(0xFF4CAF50)
    )

    private var _selectedIndex = MutableStateFlow(-1)
    val selectedIndex: StateFlow<Int> = _selectedIndex

    private var _workNameError = MutableStateFlow<Int?>(null)
    val workNameError: StateFlow<Int?> = _workNameError

    private var _hourlyRateError = MutableStateFlow<Int?>(null)
    val hourlyRateError: StateFlow<Int?> = _hourlyRateError

    private var _colorError = MutableStateFlow<Int?>(null)
    val colorError: StateFlow<Int?> = _colorError

    fun setSelectedIndex(newIndex: Int) {
        if (newIndex in -1..<colorList.size)
            _selectedIndex.value = newIndex
    }

    suspend fun insertWork(update: Boolean, id: Int? = null): Boolean {
        var ok = true

        val workName = workNameState.text.toString()

        _workNameError.value = null
        _hourlyRateError.value = null
        _colorError.value = null

        if (workNameState.text.isBlank()) {
            _workNameError.value = R.string.work_name_cannot_be_empty
            ok = false
        }

        if ((!update && workRepository.getWorkByName(workName) != null) ||
            (update && workRepository.getWorkByName(workName) != null && workRepository.getWorkByName(
                workName
            )?.id != id)
        ) {
            _workNameError.value = R.string.work_name_already_exists
            ok = false
        }

        val hourlyRate = hourlyRateState.text.toString().replace(',', '.').toFloatOrNull()

        if (hourlyRateState.text.isBlank()) {
            _hourlyRateError.value = R.string.hourly_rate_cannot_be_empty
            ok = false
        }
        if (hourlyRate == null || hourlyRate <= 0) {
            _hourlyRateError.value = R.string.hourly_rate_must_be_positive
            ok = false

        }
        if (_selectedIndex.value == -1) {
            _colorError.value = R.string.select_color
            ok = false
        }

        if (ok) {
            if (id != null) {
                val work = Work(
                    name = workName,
                    hourlyRate = hourlyRate!!,
                    color = colorList[selectedIndex.value].toArgb(),
                    id = id
                )
                workRepository.updateWork(work)
            } else {
                val work = Work(
                    name = workName,
                    hourlyRate = hourlyRate!!,
                    color = colorList[selectedIndex.value].toArgb(),
                    id = 0
                )
                workRepository.insertWork(work)
            }
            return true
        } else {
            return false
        }
    }

    fun setCurrentWork(id: Int) {
        viewModelScope.launch {
            val work = workRepository.getWorkByID(id)
            if (work != null) {
                workNameState.setTextAndPlaceCursorAtEnd(work.name)
                hourlyRateState.setTextAndPlaceCursorAtEnd(work.hourlyRate.toString())
                _selectedIndex.value = colorList.indexOfFirst { it.toArgb() == work.color }
            }
        }
    }

    suspend fun deleteWork(id: Int) {
        workRepository.deleteWorkByID(id)
    }
}