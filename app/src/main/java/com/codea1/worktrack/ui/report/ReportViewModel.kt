package com.codea1.worktrack.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.codea1.worktrack.WorkTrackApplication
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
import javax.inject.Inject

@HiltViewModel
class ReportViewModel @Inject constructor(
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
        return tracksRepository.getTotalPaymentFlow(startDate = startDate, endDate = endDate)
            .stateIn(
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
        return tracksRepository.getDailyMaxPayment(startDate = startDate, endDate = endDate)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 0f
            )
    }

    fun getTotalDailyPayment(
        startDate: Long,
        endDate: Long
    ): StateFlow<Map<Long, List<Pair<Work, Float>>>> {
        val map = MutableStateFlow<Map<Long, List<Pair<Work, Float>>>>(mutableMapOf())
        val tempMap = mutableMapOf<Long, List<Pair<Work, Float>>>()
        viewModelScope.launch {
            val works = worksRepository.getAllWorksSync()
            works.forEach {
                for (date in startDate..endDate) {
                    tracksRepository.getTotalDailyPayment(it.id, date)
                    if (tracksRepository.getTotalDailyPayment(it.id, date) == 0f) continue
                    tempMap[date] = map.value[date]?.plus(
                        Pair(
                            it,
                            tracksRepository.getTotalDailyPayment(it.id, date)
                        )
                    ) ?: listOf(Pair(it, tracksRepository.getTotalDailyPayment(it.id, date)))
                }
            }
            map.value = tempMap
        }
        return map
    }

    fun getTracksBetweenDates(startDate: Long, endDate: Long) =
        tracksRepository.getTracksWithWorkBetweenDates(startDate, endDate).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = null
        )
}