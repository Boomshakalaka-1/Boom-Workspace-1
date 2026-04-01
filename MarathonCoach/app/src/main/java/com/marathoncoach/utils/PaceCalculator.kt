package com.marathoncoach.utils

import kotlin.math.roundToInt

object PaceCalculator {

    fun formatPace(secondsPerKm: Double): String {
        if (secondsPerKm <= 0 || secondsPerKm.isInfinite() || secondsPerKm.isNaN()) return "--:--"
        val minutes = (secondsPerKm / 60).toInt()
        val seconds = (secondsPerKm % 60).roundToInt()
        return "%d:%02d".format(minutes, seconds)
    }

    fun formatDuration(totalSeconds: Long): String {
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds)
        else "%d:%02d".format(minutes, seconds)
    }

    fun formatDistance(meters: Double): String {
        val km = meters / 1000.0
        return if (km >= 10) "%.1f km".format(km) else "%.2f km".format(km)
    }

    fun formatDistanceKm(km: Double): String {
        return if (km >= 10) "%.1f km".format(km) else "%.2f km".format(km)
    }

    fun calculatePace(distanceMeters: Double, durationSeconds: Long): Double {
        if (distanceMeters <= 0 || durationSeconds <= 0) return 0.0
        val distanceKm = distanceMeters / 1000.0
        return durationSeconds.toDouble() / distanceKm
    }

    fun calculateSpeed(distanceMeters: Double, durationSeconds: Long): Double {
        if (distanceMeters <= 0 || durationSeconds <= 0) return 0.0
        return (distanceMeters / durationSeconds) * 3.6 // km/h
    }

    fun estimateCalories(distanceMeters: Double, weightKg: Double = 70.0): Int {
        // MET-based estimate for running (~7 MET for moderate pace)
        val distanceKm = distanceMeters / 1000.0
        return (distanceKm * weightKg * 1.036).roundToInt()
    }

    fun marathonFinishTime(paceSecondsPerKm: Double): String {
        val totalSeconds = (paceSecondsPerKm * 42.195).toLong()
        return formatDuration(totalSeconds)
    }

    fun paceFromGoalTime(goalTimeMinutes: Int): Double {
        return (goalTimeMinutes * 60.0) / 42.195
    }

    fun easyPaceRange(racePaceSecondsPerKm: Double): Pair<Double, Double> {
        // Easy pace is 60-90 seconds per km slower than race pace
        return Pair(racePaceSecondsPerKm + 60, racePaceSecondsPerKm + 90)
    }

    fun tempoPace(racePaceSecondsPerKm: Double): Double {
        // Tempo is 15-20 sec/km faster than race pace for easy runners
        return racePaceSecondsPerKm - 15
    }

    fun intervalPace(racePaceSecondsPerKm: Double): Double {
        // VO2max intervals — 10K pace approx
        return racePaceSecondsPerKm - 30
    }

    // Determine if runner is in "the wall" zone (30-35km)
    fun isInWallZone(distanceMeters: Double): Boolean {
        val km = distanceMeters / 1000.0
        return km in 28.0..35.0
    }

    fun getWallIntensity(distanceMeters: Double): Float {
        val km = distanceMeters / 1000.0
        return when {
            km < 28 -> 0f
            km < 30 -> ((km - 28) / 2).toFloat()
            km < 33 -> 1f
            km < 35 -> ((35 - km) / 2).toFloat()
            else -> 0f
        }
    }
}
