package com.example.worktrack.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {
    @Insert
    suspend fun insertTrack(track: Track)

    @Query("SELECT Track.id, workId, startTime, endTime, date, note, Work.name, Work.hourlyRate, Work.color FROM Track JOIN Work ON Track.workId = Work.id ORDER BY date DESC, startTime DESC")
    fun getAllTracksWithWork(): Flow<List<TrackJoinWork>>

    @Query("SELECT Track.id, workId, startTime, endTime, date, note, Work.name, Work.hourlyRate, Work.color FROM Track JOIN Work ON Track.workId = Work.id WHERE date >= :startDate AND date <= :endDate ORDER BY date DESC, startTime DESC")
    fun getTracksWithWorkBetweenDates(startDate: Long, endDate: Long): Flow<List<TrackJoinWork>>

    @Update
    suspend fun updateTrack(track: Track)

    @Query("SELECT * FROM Track WHERE id = :id")
    suspend fun getTrackByID(id: Int): Track?

    @Query("DELETE FROM Track WHERE id = :id")
    suspend fun deleteTrackByID(id: Int)

    @Query("SELECT workId, color, CAST(sum(((endTime-startTime)%1440+1440) % 1440) as FLOAT)/60 * CAST(hourlyRate AS FLOAT) as payment, name as workName, sum(((endTime-startTime)%1440+1440) % 1440) as totalTime FROM Track JOIN Work ON Track.workId = Work.id WHERE date >= :startDate AND date <= :endDate GROUP BY workId")
    suspend fun getTrackSummary(startDate: Long, endDate: Long): List<TrackSummary>

    @Query("SELECT sum(CAST(((endTime-startTime)%1440+1440) % 1440 as FLOAT)/60 * CAST(hourlyRate AS FLOAT)) as totale FROM Track JOIN Work ON Track.workId = Work.id WHERE date >= :startDate AND date <= :endDate")
    suspend fun getTotalPayment(startDate: Long, endDate: Long): Float

    @Query("SELECT sum(CAST(((endTime-startTime)%1440+1440) % 1440 as FLOAT)/60 * CAST(hourlyRate AS FLOAT)) as totale FROM Track JOIN Work ON Track.workId = Work.id WHERE date >= :startDate AND date <= :endDate")
    fun getTotalPaymentFlow(startDate: Long, endDate: Long): Flow<Float>

    @Query("SELECT sum(CAST(((endTime-startTime)%1440+1440) % 1440 as FLOAT)) as tot FROM Track JOIN Work ON Track.workId = Work.id WHERE date >= :startDate AND date <= :endDate")
    fun getTotalTimeFlow(startDate: Long, endDate: Long): Flow<Int>

    @Query("SELECT max(payment) FROM (SELECT SUM(CAST(((endTime-startTime)%1440+1440) % 1440 as FLOAT)/60 * CAST(hourlyRate AS FLOAT)) as payment, date FROM work JOIN track ON workId = work.id WHERE date >= :startDate AND date <= :endDate GROUP BY date)")
    fun getDailyMaxPayment(startDate: Long, endDate: Long): Flow<Float>

    @Query("SELECT sum(CAST(((endTime-startTime)%1440+1440) % 1440 as FLOAT)/60 * CAST(hourlyRate AS FLOAT)) as payment FROM track JOIN work ON work.id = workId WHERE date = :date and workId = :wID")
    suspend fun getTotalDailyPayment(wID: Int, date: Long): Float
}


