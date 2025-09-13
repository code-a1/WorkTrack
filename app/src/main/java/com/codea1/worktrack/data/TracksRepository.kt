package com.codea1.worktrack.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TracksRepository @Inject constructor(private val trackDao: TrackDao) {
    suspend fun insertTrack(track: Track) = trackDao.insertTrack(track)

    fun getAllTracksWithWork(): Flow<List<TrackWithWork>> {
        val tracks = trackDao.getAllTracksWithWork()
        val trackWithWorks = tracks.map { list ->
            list.map { tjw ->
                TrackWithWork(
                    id = tjw.id,
                    workId = tjw.workId,
                    startTime = tjw.startTime,
                    endTime = tjw.endTime,
                    date = tjw.date,
                    description = tjw.note,
                    work = Work(
                        id = tjw.workId,
                        name = tjw.name,
                        hourlyRate = tjw.hourlyRate,
                        color = tjw.color
                    )
                )
            }
        }
        return trackWithWorks
    }

    fun getTracksWithWorkBetweenDates(startDate: Long, endDate: Long): Flow<List<TrackWithWork>> {
        val tracks = trackDao.getTracksWithWorkBetweenDates(startDate, endDate)
        val trackWithWorks = tracks.map { list ->
            list.map { tjw ->
                TrackWithWork(
                    id = tjw.id,
                    workId = tjw.workId,
                    startTime = tjw.startTime,
                    endTime = tjw.endTime,
                    date = tjw.date,
                    description = tjw.note,
                    work = Work(
                        id = tjw.workId,
                        name = tjw.name,
                        hourlyRate = tjw.hourlyRate,
                        color = tjw.color
                    )
                )
            }
        }
        return trackWithWorks
    }

    suspend fun getTrackByID(id: Int) = trackDao.getTrackByID(id)

    suspend fun updateTrack(track: Track) = trackDao.updateTrack(track)

    suspend fun deleteTrackByID(id: Int) = trackDao.deleteTrackByID(id)

    suspend fun getTrackSummary(startDate: Long, endDate: Long) =
        trackDao.getTrackSummary(startDate, endDate)

    suspend fun getTotalPayment(startDate: Long, endDate: Long) =
        trackDao.getTotalPayment(startDate, endDate)

    fun getTotalPaymentFlow(startDate: Long, endDate: Long) =
        trackDao.getTotalPaymentFlow(startDate, endDate)

    fun getTotalTimeFlow(startDate: Long, endDate: Long) =
        trackDao.getTotalTimeFlow(startDate, endDate)

    fun getDailyMaxPayment(startDate: Long, endDate: Long) =
        trackDao.getDailyMaxPayment(startDate, endDate)

    suspend fun getTotalDailyPayment(wID: Int, date: Long) =
        trackDao.getTotalDailyPayment(wID, date)
}