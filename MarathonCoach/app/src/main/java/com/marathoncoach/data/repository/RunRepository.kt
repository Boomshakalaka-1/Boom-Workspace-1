package com.marathoncoach.data.repository

import com.marathoncoach.data.database.RunDao
import com.marathoncoach.data.models.Run
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RunRepository @Inject constructor(private val runDao: RunDao) {
    val allRuns: Flow<List<Run>> = runDao.getAllRuns()
    val recentRuns: Flow<List<Run>> = runDao.getRecentRuns(10)
    val totalDistanceMeters: Flow<Double?> = runDao.getTotalDistanceMeters()
    val totalRunCount: Flow<Int> = runDao.getTotalRunCount()
    val bestPace5k: Flow<Double?> = runDao.getBestPace5k()
    val longestRun: Flow<Double?> = runDao.getLongestRun()

    suspend fun saveRun(run: Run): Long = runDao.insert(run)
    suspend fun updateRun(run: Run) = runDao.update(run)
    suspend fun deleteRun(run: Run) = runDao.delete(run)
    suspend fun getRunById(id: Long): Run? = runDao.getRunById(id)
    fun getRunsSince(fromDate: Long): Flow<List<Run>> = runDao.getRunsSince(fromDate)
    fun getRunsBetween(start: Long, end: Long): Flow<List<Run>> = runDao.getRunsBetween(start, end)
}
