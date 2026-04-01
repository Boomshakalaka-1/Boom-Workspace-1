package com.marathoncoach.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_days")
data class WorkoutDay(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: Long = 0,
    val weekNumber: Int = 0,
    val dayOfWeek: Int = 0, // 1=Monday, 7=Sunday
    val scheduledDate: Long = 0L,
    val workoutType: RunType = RunType.EASY,
    val targetDistanceKm: Double = 0.0,
    val targetDurationMinutes: Int = 0,
    val description: String = "",
    val coachingNote: String = "",
    val psychNote: String = "",       // Mental coaching specific to this workout
    val isCompleted: Boolean = false,
    val completedRunId: Long = -1,
    val isRestDay: Boolean = false,
    val phase: TrainingPhase = TrainingPhase.BASE
)

enum class TrainingPhase {
    BASE,       // Weeks 1-4:  Build aerobic base, low intensity
    BUILD,      // Weeks 5-10: Increase mileage + tempo work
    PEAK,       // Weeks 11-16: Highest mileage, race-specific work
    TAPER,      // Weeks 17-18: Reduce volume, stay sharp
    RACE_WEEK   // Week 19-20: Race week + recovery
}
