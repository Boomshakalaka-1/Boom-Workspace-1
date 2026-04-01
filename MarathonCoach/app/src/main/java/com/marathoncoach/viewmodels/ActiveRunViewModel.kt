package com.marathoncoach.viewmodels

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.marathoncoach.data.models.*
import com.marathoncoach.data.repository.RunRepository
import com.marathoncoach.data.repository.TrainingRepository
import com.marathoncoach.services.RunTrackingService
import com.marathoncoach.utils.MotivationalMessages
import com.marathoncoach.utils.PaceCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ActiveRunViewModel @Inject constructor(
    application: Application,
    private val runRepository: RunRepository,
    private val trainingRepository: TrainingRepository
) : AndroidViewModel(application) {

    enum class RunState { IDLE, ACTIVE, PAUSED, FINISHED }

    data class ActiveRunUiState(
        val runState: RunState = RunState.IDLE,
        val distanceMeters: Double = 0.0,
        val durationSeconds: Long = 0L,
        val currentPaceSecondsPerKm: Double = 0.0,
        val avgPaceSecondsPerKm: Double = 0.0,
        val calories: Int = 0,
        val currentCoachMessage: String = "",
        val isInWallZone: Boolean = false,
        val wallIntensity: Float = 0f,
        val currentMilestone: String = "",
        val moodBefore: Int = 3,
        val workoutId: Long = -1,
        val currentRunType: RunType = RunType.EASY,
        val splitPaces: List<Pair<Int, Double>> = emptyList(), // km number -> pace
        val currentPhase: TrainingPhase = TrainingPhase.BASE,
        val targetDistanceKm: Double = 0.0,
        val targetProgressFraction: Float = 0f,
        val savedRunId: Long = -1
    )

    private val _uiState = MutableStateFlow(ActiveRunUiState())
    val uiState: StateFlow<ActiveRunUiState> = _uiState.asStateFlow()

    // Tracks last km for split notifications
    private var lastSplitKm = 0
    private var timerJob: Job? = null
    private var startTimeMs = 0L
    private var pausedDurationMs = 0L
    private var pauseStartMs = 0L
    private val splitPaces = mutableListOf<Pair<Int, Double>>()

    fun prepareRun(workout: WorkoutDay?, moodBefore: Int) {
        val type = workout?.workoutType ?: RunType.EASY
        val phase = workout?.phase ?: TrainingPhase.BASE
        _uiState.update {
            it.copy(
                moodBefore = moodBefore,
                workoutId = workout?.id ?: -1,
                currentRunType = type,
                currentPhase = phase,
                targetDistanceKm = workout?.targetDistanceKm ?: 0.0,
                currentCoachMessage = getPreRunMessage(moodBefore)
            )
        }
    }

    fun startRun() {
        startTimeMs = System.currentTimeMillis()
        _uiState.update { it.copy(runState = RunState.ACTIVE) }

        // Start location tracking service
        val intent = Intent(getApplication(), RunTrackingService::class.java).apply {
            action = RunTrackingService.ACTION_START
        }
        getApplication<Application>().startForegroundService(intent)

        // Observe location updates from service
        viewModelScope.launch {
            RunTrackingService.locationUpdates.collect { update ->
                handleLocationUpdate(update)
            }
        }

        startTimer()
    }

    fun pauseRun() {
        pauseStartMs = System.currentTimeMillis()
        timerJob?.cancel()
        _uiState.update { it.copy(runState = RunState.PAUSED) }
        val intent = Intent(getApplication(), RunTrackingService::class.java).apply {
            action = RunTrackingService.ACTION_PAUSE
        }
        getApplication<Application>().startService(intent)
    }

    fun resumeRun() {
        pausedDurationMs += System.currentTimeMillis() - pauseStartMs
        _uiState.update { it.copy(runState = RunState.ACTIVE) }
        startTimer()
        val intent = Intent(getApplication(), RunTrackingService::class.java).apply {
            action = RunTrackingService.ACTION_RESUME
        }
        getApplication<Application>().startService(intent)
    }

    fun finishRun(moodAfter: Int, notes: String = "") {
        timerJob?.cancel()
        val intent = Intent(getApplication(), RunTrackingService::class.java).apply {
            action = RunTrackingService.ACTION_STOP
        }
        getApplication<Application>().startService(intent)

        viewModelScope.launch {
            val state = _uiState.value
            val run = Run(
                date = startTimeMs,
                distanceMeters = state.distanceMeters,
                durationSeconds = state.durationSeconds,
                avgPaceSecondsPerKm = state.avgPaceSecondsPerKm,
                calories = state.calories,
                runType = state.currentRunType,
                completedWorkoutId = state.workoutId,
                moodBefore = state.moodBefore,
                moodAfter = moodAfter,
                notes = notes,
                pathPoints = RunTrackingService.getPathPointsJson()
            )
            val runId = runRepository.saveRun(run)

            // Mark workout complete
            if (state.workoutId > 0) {
                val plan = trainingRepository.getActivePlanOnce()
                plan?.let {
                    val workout = trainingRepository.getTodayWorkout(startTimeMs, it.id)
                    workout?.let { w -> trainingRepository.completeWorkout(w, runId) }
                }
            }

            _uiState.update { it.copy(
                runState = RunState.FINISHED,
                savedRunId = runId,
                currentCoachMessage = getPostRunMessage(state)
            )}
        }
    }

    private fun handleLocationUpdate(update: RunTrackingService.LocationUpdate) {
        val state = _uiState.value
        if (state.runState != RunState.ACTIVE) return

        val newDistanceMeters = update.totalDistanceMeters
        val durationSec = state.durationSeconds
        val avgPace = PaceCalculator.calculatePace(newDistanceMeters, durationSec)
        val calories = PaceCalculator.estimateCalories(newDistanceMeters)
        val isWall = PaceCalculator.isInWallZone(newDistanceMeters)
        val wallIntensity = PaceCalculator.getWallIntensity(newDistanceMeters)

        // Check for km splits
        val currentKm = (newDistanceMeters / 1000).toInt()
        if (currentKm > lastSplitKm) {
            splitPaces.add(Pair(currentKm, update.currentPaceSecondsPerKm))
            lastSplitKm = currentKm
        }

        // Coaching messages at key moments
        val newMilestone = checkMilestones(newDistanceMeters, state.distanceMeters)
        val coachMessage = if (newMilestone.isNotEmpty()) newMilestone
        else if (isWall && !state.isInWallZone) MotivationalMessages.wallMessages.random()
        else state.currentCoachMessage

        val targetProgress = if (state.targetDistanceKm > 0)
            (newDistanceMeters / 1000.0 / state.targetDistanceKm).coerceIn(0.0, 1.0).toFloat()
        else 0f

        _uiState.update {
            it.copy(
                distanceMeters = newDistanceMeters,
                currentPaceSecondsPerKm = update.currentPaceSecondsPerKm,
                avgPaceSecondsPerKm = avgPace,
                calories = calories,
                isInWallZone = isWall,
                wallIntensity = wallIntensity,
                currentMilestone = newMilestone,
                currentCoachMessage = coachMessage,
                splitPaces = splitPaces.toList(),
                targetProgressFraction = targetProgress
            )
        }
    }

    private fun startTimer() {
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val elapsedMs = System.currentTimeMillis() - startTimeMs - pausedDurationMs
                _uiState.update { it.copy(durationSeconds = elapsedMs / 1000) }
            }
        }
    }

    private fun checkMilestones(newDist: Double, oldDist: Double): String {
        val milestones = mapOf(
            1000.0 to "1 km! You're moving. Keep it flowing.",
            5000.0 to "5K! Aerobic engine firing. Stay relaxed.",
            10000.0 to "10 KILOMETRES! You're in the groove now.",
            15000.0 to "15km! Halfway to half marathon. Strong!",
            21097.5 to "HALF MARATHON! 21.1km! You legend.",
            25000.0 to "25km! Into the deep end. This is marathon territory.",
            30000.0 to "30 KILOMETRES! THE WALL ZONE. You've trained for this!",
            35000.0 to "35km — you've beaten the wall. Home stretch!",
            40000.0 to "40km! 2.2km to go. EVERYTHING YOU HAVE.",
            42195.0 to "MARATHON COMPLETE! 42.195km! YOU ARE A MARATHONER!"
        )
        for ((distance, message) in milestones) {
            if (oldDist < distance && newDist >= distance) return message
        }
        return ""
    }

    private fun getPreRunMessage(mood: Int): String = when (mood) {
        1, 2 -> MotivationalMessages.preRunLowMood.random()
        3 -> MotivationalMessages.preRunNeutralMood.random()
        else -> MotivationalMessages.preRunHighMood.random()
    }

    private fun getPostRunMessage(state: ActiveRunUiState): String {
        return when {
            state.distanceMeters >= 42000 -> MotivationalMessages.postRunLongRun.random()
            state.distanceMeters >= 15000 -> MotivationalMessages.postRunLongRun.random()
            state.moodBefore <= 2 -> MotivationalMessages.postRunCelebration.random()
            else -> MotivationalMessages.postRunCelebration.random()
        }
    }

    fun updateCoachMessage() {
        viewModelScope.launch {
            val state = _uiState.value
            val message = MotivationalMessages.getDuringRunMessage(
                state.distanceMeters / 1000.0,
                state.currentRunType,
                state.currentPhase
            )
            _uiState.update { it.copy(currentCoachMessage = message) }
        }
    }
}
