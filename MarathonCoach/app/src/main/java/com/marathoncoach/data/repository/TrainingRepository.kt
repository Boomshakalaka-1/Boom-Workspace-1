package com.marathoncoach.data.repository

import com.marathoncoach.data.database.AchievementDao
import com.marathoncoach.data.database.TrainingPlanDao
import com.marathoncoach.data.database.WorkoutDao
import com.marathoncoach.data.models.*
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TrainingRepository @Inject constructor(
    private val planDao: TrainingPlanDao,
    private val workoutDao: WorkoutDao,
    private val achievementDao: AchievementDao
) {
    val activePlan: Flow<TrainingPlan?> = planDao.getActivePlan()
    val allAchievements: Flow<List<Achievement>> = achievementDao.getAllAchievements()
    val unlockedAchievements: Flow<List<Achievement>> = achievementDao.getUnlockedAchievements()
    val unlockedCount: Flow<Int> = achievementDao.getUnlockedCount()
    val totalXp: Flow<Int?> = achievementDao.getTotalXp()

    suspend fun createPlan(plan: TrainingPlan, workouts: List<WorkoutDay>): Long {
        val planId = planDao.insert(plan)
        planDao.deactivateAllExcept(planId)
        val workoutsWithPlanId = workouts.map { it.copy(planId = planId) }
        workoutDao.insertAll(workoutsWithPlanId)
        return planId
    }

    suspend fun getActivePlanOnce(): TrainingPlan? = planDao.getActivePlanOnce()

    fun getWorkoutsForPlan(planId: Long): Flow<List<WorkoutDay>> =
        workoutDao.getWorkoutsForPlan(planId)

    fun getWorkoutsForWeek(planId: Long, week: Int): Flow<List<WorkoutDay>> =
        workoutDao.getWorkoutsForWeek(planId, week)

    suspend fun getTodayWorkout(today: Long, planId: Long): WorkoutDay? =
        workoutDao.getTodayWorkout(today, planId)

    suspend fun getNextWorkout(today: Long, planId: Long): WorkoutDay? =
        workoutDao.getNextWorkout(today, planId)

    suspend fun completeWorkout(workout: WorkoutDay, runId: Long) {
        workoutDao.update(workout.copy(isCompleted = true, completedRunId = runId))
    }

    suspend fun updatePlan(plan: TrainingPlan) = planDao.update(plan)

    suspend fun initializeAchievements() {
        achievementDao.insertAll(Achievements.ALL)
    }

    suspend fun unlockAchievement(achievementId: String): Achievement? {
        val achievement = achievementDao.getAchievementById(achievementId) ?: return null
        if (achievement.isUnlocked) return null
        val unlocked = achievement.copy(isUnlocked = true, unlockedAt = System.currentTimeMillis())
        achievementDao.update(unlocked)
        return unlocked
    }

    suspend fun getAchievementById(id: String): Achievement? =
        achievementDao.getAchievementById(id)

    fun getCompletedWorkoutCount(planId: Long): Flow<Int> =
        workoutDao.getCompletedWorkoutCount(planId)

    fun getTotalWorkoutCount(planId: Long): Flow<Int> =
        workoutDao.getTotalWorkoutCount(planId)
}
