package com.marathoncoach.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.marathoncoach.data.models.*

@Database(
    entities = [Run::class, WorkoutDay::class, Achievement::class, TrainingPlan::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun runDao(): RunDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun achievementDao(): AchievementDao
    abstract fun trainingPlanDao(): TrainingPlanDao
}
