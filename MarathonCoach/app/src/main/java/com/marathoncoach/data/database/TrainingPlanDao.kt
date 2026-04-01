package com.marathoncoach.data.database

import androidx.room.*
import com.marathoncoach.data.models.TrainingPlan
import kotlinx.coroutines.flow.Flow

@Dao
interface TrainingPlanDao {
    @Insert
    suspend fun insert(plan: TrainingPlan): Long

    @Update
    suspend fun update(plan: TrainingPlan)

    @Query("SELECT * FROM training_plans WHERE isActive = 1 LIMIT 1")
    fun getActivePlan(): Flow<TrainingPlan?>

    @Query("SELECT * FROM training_plans WHERE isActive = 1 LIMIT 1")
    suspend fun getActivePlanOnce(): TrainingPlan?

    @Query("SELECT * FROM training_plans ORDER BY startDate DESC")
    fun getAllPlans(): Flow<List<TrainingPlan>>

    @Query("UPDATE training_plans SET isActive = 0 WHERE id != :activeId")
    suspend fun deactivateAllExcept(activeId: Long)
}
