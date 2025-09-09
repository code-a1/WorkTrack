package com.example.worktrack.ui.work

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.worktrack.R
import com.example.worktrack.WorkTrackApplication
import com.example.worktrack.data.Work
import com.example.worktrack.data.WorksRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ManageWorkViewModel(private val workRepository: WorksRepository, private val getString: (Int) -> String): ViewModel() {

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

    private var _workNameError = MutableStateFlow<String?>(null)
    val workNameError: StateFlow<String?> = _workNameError

    private var _hourlyRateError = MutableStateFlow<String?>(null)
    val hourlyRateError: StateFlow<String?> = _hourlyRateError

    private var _colorError = MutableStateFlow<String?>(null)
    val colorError: StateFlow<String?> = _colorError

    fun setSelectedIndex(newIndex: Int){
        if(newIndex in -1..< colorList.size)
            _selectedIndex.value = newIndex
    }

    suspend fun insertWork(update: Boolean, id: Int? = null): Boolean {
        var ok = true

        val workName = workNameState.text.toString()

        _workNameError.value = null
        _hourlyRateError.value = null

        if (workNameState.text.isBlank()){
            _workNameError.value = getString(R.string.work_name_cannot_be_empty)
            ok = false
        }

        if ((!update && workRepository.getWorkByName(workName) != null) ||
            (update && workRepository.getWorkByName(workName) != null && workRepository.getWorkByName(workName)?.id != id)) {
            _workNameError.value = getString(R.string.work_name_already_exists)
            ok = false
        }

        val hourlyRate = hourlyRateState.text.toString().replace(',', '.').toFloatOrNull()

        if (hourlyRateState.text.isBlank()) {
            _hourlyRateError.value = getString(R.string.hourly_rate_cannot_be_empty)
            ok = false
        }
        if (hourlyRate == null || hourlyRate <= 0) {
            _hourlyRateError.value = getString(R.string.hourly_rate_must_be_positive)
            ok = false

        }
        if (_selectedIndex.value == -1) {
            _colorError.value = getString(R.string.select_color)
            ok = false
        }

        if (ok){
            if (id != null) {
                val work = Work(
                    name = workName,
                    hourlyRate = hourlyRate!!,
                    color = colorList[selectedIndex.value].toArgb(),
                    id = id
                )
                workRepository.updateWork(work)
            }else {
                val work = Work(
                    name = workName,
                    hourlyRate = hourlyRate!!,
                    color = colorList[selectedIndex.value].toArgb(),
                    id = 0
                )
                workRepository.insertWork(work)
            }
            return true
        }else {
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

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as WorkTrackApplication

                ManageWorkViewModel(
                    workRepository = application.worksRepository,
                    getString = {
                        application.resources.getString(it)
                    }
                )
            }
        }
    }
}