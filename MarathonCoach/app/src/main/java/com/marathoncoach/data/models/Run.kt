package com.marathoncoach.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "runs")
data class Run(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long = System.currentTimeMillis(),
    val distanceMeters: Double = 0.0,
    val durationSeconds: Long = 0,
    val avgPaceSecondsPerKm: Double = 0.0,
    val calories: Int = 0,
    val heartRateAvg: Int = 0,
    val elevationGainMeters: Double = 0.0,
    val runType: RunType = RunType.EASY,
    val completedWorkoutId: Long = -1,
    val moodBefore: Int = 3,     // 1-5 scale
    val moodAfter: Int = 4,      // 1-5 scale
    val notes: String = "",
    val pathPoints: String = "" // JSON-encoded list of lat/lng
)

enum class RunType {
    EASY, TEMPO, INTERVAL, LONG_RUN, RECOVERY, RACE, CROSS_TRAINING
}
