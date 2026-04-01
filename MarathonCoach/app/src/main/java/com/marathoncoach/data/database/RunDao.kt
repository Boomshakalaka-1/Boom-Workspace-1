package com.marathoncoach.data.database

import androidx.room.*
import com.marathoncoach.data.models.Run
import kotlinx.coroutines.flow.Flow

@Dao
interface RunDao {
    @Insert
    suspend fun insert(run: Run): Long

    @Update
    suspend fun update(run: Run)

    @Delete
    suspend fun delete(run: Run)

    @Query("SELECT * FROM runs ORDER BY date DESC")
    fun getAllRuns(): Flow<List<Run>>

    @Query("SELECT * FROM runs ORDER BY date DESC LIMIT :limit")
    fun getRecentRuns(limit: Int = 10): Flow<List<Run>>

    @Query("SELECT * FROM runs WHERE id = :id")
    suspend fun getRunById(id: Long): Run?

    @Query("SELECT SUM(distanceMeters) FROM runs")
    fun getTotalDistanceMeters(): Flow<Double?>

    @Query("SELECT COUNT(*) FROM runs")
    fun getTotalRunCount(): Flow<Int>

    @Query("SELECT * FROM runs WHERE date >= :fromDate ORDER BY date DESC")
    fun getRunsSince(fromDate: Long): Flow<List<Run>>

    @Query("SELECT * FROM runs WHERE date BETWEEN :start AND :end ORDER BY date")
    fun getRunsBetween(start: Long, end: Long): Flow<List<Run>>

    @Query("SELECT MIN(avgPaceSecondsPerKm) FROM runs WHERE distanceMeters >= 5000 AND avgPaceSecondsPerKm > 0")
    fun getBestPace5k(): Flow<Double?>

    @Query("SELECT MAX(distanceMeters) FROM runs")
    fun getLongestRun(): Flow<Double?>
}
