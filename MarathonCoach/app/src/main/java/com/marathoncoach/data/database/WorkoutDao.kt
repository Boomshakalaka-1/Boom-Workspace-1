package com.marathoncoach.data.database

import androidx.room.*
import com.marathoncoach.data.models.WorkoutDay
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Insert
    suspend fun insert(workout: WorkoutDay): Long

    @Insert
    suspend fun insertAll(workouts: List<WorkoutDay>)

    @Update
    suspend fun update(workout: WorkoutDay)

    @Query("SELECT * FROM workout_days WHERE planId = :planId ORDER BY scheduledDate")
    fun getWorkoutsForPlan(planId: Long): Flow<List<WorkoutDay>>

    @Query("SELECT * FROM workout_days WHERE planId = :planId AND weekNumber = :week ORDER BY dayOfWeek")
    fun getWorkoutsForWeek(planId: Long, week: Int): Flow<List<WorkoutDay>>

    @Query("SELECT * FROM workout_days WHERE scheduledDate = :date AND planId = :planId LIMIT 1")
    suspend fun getWorkoutForDate(date: Long, planId: Long): WorkoutDay?

    @Query("SELECT * FROM workout_days WHERE scheduledDate >= :today AND planId = :planId ORDER BY scheduledDate LIMIT 1")
    suspend fun getNextWorkout(today: Long, planId: Long): WorkoutDay?

    @Query("SELECT * FROM workout_days WHERE scheduledDate = :today AND planId = :planId LIMIT 1")
    suspend fun getTodayWorkout(today: Long, planId: Long): WorkoutDay?

    @Query("SELECT COUNT(*) FROM workout_days WHERE planId = :planId AND isCompleted = 1")
    fun getCompletedWorkoutCount(planId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM workout_days WHERE planId = :planId AND isRestDay = 0")
    fun getTotalWorkoutCount(planId: Long): Flow<Int>

    @Query("DELETE FROM workout_days WHERE planId = :planId")
    suspend fun deleteAllForPlan(planId: Long)
}
