package com.marathoncoach.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "training_plans")
data class TrainingPlan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val startDate: Long,
    val raceDate: Long,
    val goalTimeMinutes: Int = 0, // 0 = finish only
    val currentWeek: Int = 1,
    val totalWeeks: Int = 18,
    val isActive: Boolean = true,
    val fitnessLevel: FitnessLevel = FitnessLevel.BEGINNER
)

enum class FitnessLevel {
    BEGINNER,     // Can run 5km, no marathon experience
    INTERMEDIATE, // Has run a half marathon
    ADVANCED      // Sub-4hr marathon goal
}

data class UserProfile(
    val name: String = "",
    val goalTimeMinutes: Int = 0,
    val fitnessLevel: FitnessLevel = FitnessLevel.BEGINNER,
    val weeklyRunDays: Int = 4,
    val restDays: List<Int> = listOf(3, 7), // Wednesday, Sunday = rest
    val xp: Int = 0,
    val level: Int = 1,
    val totalDistanceKm: Double = 0.0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0
) {
    val levelTitle: String get() = when (level) {
        1 -> "Rookie Runner"
        2 -> "Park Pacer"
        3 -> "Road Runner"
        4 -> "Trail Blazer"
        5 -> "Speed Seeker"
        6 -> "Distance Devotee"
        7 -> "Endurance Athlete"
        8 -> "Iron Legs"
        9 -> "Marathon Warrior"
        10 -> "Legend of the Roads"
        else -> "Ultra Legend"
    }
    val xpToNextLevel: Int get() = level * 500
    val xpProgress: Float get() = (xp % xpToNextLevel).toFloat() / xpToNextLevel
}
