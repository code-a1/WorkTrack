package com.example.worktrack.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.worktrack.WorkTrackApplication
import com.example.worktrack.data.TracksRepository
import com.example.worktrack.data.Work
import com.example.worktrack.data.WorksRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate


class ReportViewModel(
    private val tracksRepository: TracksRepository,
    private val worksRepository: WorksRepository
) : ViewModel() {

    private var _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate

    fun setSelectedDate(newDate: LocalDate) {
        _selectedDate.value = newDate
    }

    fun getTrackSummary(startDate: Long, endDate: Long): StateFlow<List<TrackSummaryPieEntry>> {
        val res = MutableStateFlow(listOf<TrackSummaryPieEntry>())
        viewModelScope.launch {
            val summary = tracksRepository.getTrackSummary(startDate = startDate, endDate = endDate)
            val tot = getTotalPayment(startDate, endDate)
            res.value = summary.map {
                TrackSummaryPieEntry(
                    workId = it.workId,
                    workName = it.workName,
                    color = it.color,
                    payment = it.payment,
                    degrees = it.payment / tot * (360f - 11f * summary.size),
                    totalTime = it.totalTime
                )
            }
        }
        return res
    }

    private suspend fun getTotalPayment(startDate: Long, endDate: Long): Float {
        return tracksRepository.getTotalPayment(startDate = startDate, endDate = endDate)
    }

    fun getTotalPaymentFlow(startDate: Long, endDate: Long): StateFlow<Float> {
        return tracksRepository.getTotalPaymentFlow(startDate = startDate, endDate = endDate).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0f
        )
    }

    fun getTotalTimeFlow(startDate: Long, endDate: Long): StateFlow<Int> {
        return tracksRepository.getTotalTimeFlow(startDate = startDate, endDate = endDate).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )
    }

    fun getDailyMaxPayment(startDate: Long, endDate: Long): StateFlow<Float> {
        return tracksRepository.getDailyMaxPayment(startDate = startDate, endDate = endDate).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0f
        )
    }

    fun getTotalDailyPayment(startDate: Long, endDate: Long): StateFlow<Map<Long, List<Pair<Work, Float>>>> {
        val map = MutableStateFlow<Map<Long, List<Pair<Work, Float>>>>(mutableMapOf())
        viewModelScope.launch {
            val works = worksRepository.getAllWorksSync()
            works.forEach{
                val newMap = map.value.toMutableMap()
                for (date in startDate..endDate) {
                    tracksRepository.getTotalDailyPayment(it.id, date)
                    if (tracksRepository.getTotalDailyPayment(it.id, date) == 0f) continue
                    newMap[date] = map.value[date]?.plus(Pair(it, tracksRepository.getTotalDailyPayment(it.id, date))) ?: listOf(Pair(it, tracksRepository.getTotalDailyPayment(it.id, date)))
                }
                map.value = newMap.toMap()
            }
            map.value = map.value
        }
        return map
    }

    fun getTracksBetweenDates(startDate: Long, endDate: Long) = tracksRepository.getTracksWithWorkBetweenDates(startDate, endDate).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as WorkTrackApplication

                ReportViewModel(app.trackRepository, app.worksRepository)
            }
        }
    }
}