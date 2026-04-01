package com.marathoncoach.viewmodels

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marathoncoach.data.models.*
import com.marathoncoach.data.repository.RunRepository
import com.marathoncoach.data.repository.TrainingRepository
import com.marathoncoach.utils.MotivationalMessages
import com.marathoncoach.utils.PaceCalculator
import com.marathoncoach.utils.TrainingPlanGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val runRepository: RunRepository,
    private val trainingRepository: TrainingRepository,
    private val dataStore: DataStore<Preferences>
) : ViewModel() {

    companion object {
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_XP = intPreferencesKey("user_xp")
        val USER_LEVEL = intPreferencesKey("user_level")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val LONGEST_STREAK = intPreferencesKey("longest_streak")
        val LAST_RUN_DATE = longPreferencesKey("last_run_date")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val GOAL_TIME_MINUTES = intPreferencesKey("goal_time_minutes")
        val FITNESS_LEVEL = stringPreferencesKey("fitness_level")
    }

    data class DashboardUiState(
        val userProfile: UserProfile = UserProfile(),
        val todayWorkout: WorkoutDay? = null,
        val nextWorkout: WorkoutDay? = null,
        val activePlan: TrainingPlan? = null,
        val recentRuns: List<Run> = emptyList(),
        val totalDistanceKm: Double = 0.0,
        val unlockedAchievementCount: Int = 0,
        val dailyAffirmation: String = "",
        val weekProgress: Float = 0f,
        val planProgress: Float = 0f,
        val isLoading: Boolean = true,
        val showOnboarding: Boolean = false,
        val newlyUnlockedAchievement: Achievement? = null
    )

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboard()
    }

    private fun loadDashboard() {
        viewModelScope.launch {
            val prefs = dataStore.data.first()
            val onboardingDone = prefs[ONBOARDING_DONE] ?: false

            if (!onboardingDone) {
                _uiState.update { it.copy(showOnboarding = true, isLoading = false) }
                return@launch
            }

            combine(
                runRepository.recentRuns,
                runRepository.totalDistanceMeters,
                trainingRepository.activePlan,
                trainingRepository.unlockedCount,
                dataStore.data
            ) { recentRuns, totalDist, plan, unlockedCount, prefs ->
                val xp = prefs[USER_XP] ?: 0
                val level = prefs[USER_LEVEL] ?: 1
                val streak = prefs[CURRENT_STREAK] ?: 0
                val longestStreak = prefs[LONGEST_STREAK] ?: 0
                val name = prefs[USER_NAME] ?: "Runner"

                val userProfile = UserProfile(
                    name = name,
                    xp = xp,
                    level = level,
                    currentStreak = streak,
                    longestStreak = longestStreak,
                    totalDistanceKm = (totalDist ?: 0.0) / 1000.0
                )

                DashboardUiState(
                    userProfile = userProfile,
                    activePlan = plan,
                    recentRuns = recentRuns,
                    totalDistanceKm = (totalDist ?: 0.0) / 1000.0,
                    unlockedAchievementCount = unlockedCount,
                    dailyAffirmation = MotivationalMessages.dailyAffirmations.random(),
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state

                // Load today's and next workout
                state.activePlan?.let { plan ->
                    val todayStart = getTodayStart()
                    val today = trainingRepository.getTodayWorkout(todayStart, plan.id)
                    val next = if (today == null) trainingRepository.getNextWorkout(todayStart, plan.id) else null

                    // Calculate week progress
                    val completed = trainingRepository.getCompletedWorkoutCount(plan.id).first()
                    val total = trainingRepository.getTotalWorkoutCount(plan.id).first()
                    val planProgress = if (total > 0) completed.toFloat() / total else 0f

                    _uiState.update { it.copy(
                        todayWorkout = today,
                        nextWorkout = next,
                        planProgress = planProgress
                    )}
                }
            }
        }
    }

    fun completeOnboarding(
        name: String,
        goalTimeMinutes: Int,
        fitnessLevel: FitnessLevel,
        raceDate: Long
    ) {
        viewModelScope.launch {
            dataStore.edit { prefs ->
                prefs[USER_NAME] = name
                prefs[GOAL_TIME_MINUTES] = goalTimeMinutes
                prefs[FITNESS_LEVEL] = fitnessLevel.name
                prefs[ONBOARDING_DONE] = true
                prefs[USER_XP] = 0
                prefs[USER_LEVEL] = 1
                prefs[CURRENT_STREAK] = 0
                prefs[LONGEST_STREAK] = 0
            }

            // Create the training plan
            val startDate = System.currentTimeMillis()
            val plan = TrainingPlan(
                name = "My Marathon Plan",
                startDate = startDate,
                raceDate = raceDate,
                goalTimeMinutes = goalTimeMinutes,
                fitnessLevel = fitnessLevel,
                totalWeeks = 18
            )
            val planWithId = plan.copy(id = 0) // will be auto-generated
            val workouts = TrainingPlanGenerator.generatePlan(planWithId, startDate)
            trainingRepository.createPlan(planWithId, workouts)

            // Initialize achievements
            trainingRepository.initializeAchievements()

            _uiState.update { it.copy(showOnboarding = false) }
            loadDashboard()
        }
    }

    fun addXp(amount: Int) {
        viewModelScope.launch {
            dataStore.edit { prefs ->
                val currentXp = (prefs[USER_XP] ?: 0) + amount
                val currentLevel = prefs[USER_LEVEL] ?: 1
                prefs[USER_XP] = currentXp

                // Level up check
                val xpForNextLevel = currentLevel * 500
                if (currentXp >= xpForNextLevel) {
                    prefs[USER_LEVEL] = currentLevel + 1
                }
            }
        }
    }

    fun updateStreak(didRunToday: Boolean) {
        viewModelScope.launch {
            dataStore.edit { prefs ->
                val lastRunDate = prefs[LAST_RUN_DATE] ?: 0L
                val currentStreak = prefs[CURRENT_STREAK] ?: 0
                val longestStreak = prefs[LONGEST_STREAK] ?: 0

                if (didRunToday) {
                    val today = getTodayStart()
                    val yesterday = today - 86400000L
                    val newStreak = if (lastRunDate >= yesterday) currentStreak + 1 else 1
                    prefs[CURRENT_STREAK] = newStreak
                    prefs[LAST_RUN_DATE] = today
                    if (newStreak > longestStreak) {
                        prefs[LONGEST_STREAK] = newStreak
                    }
                }
            }
        }
    }

    fun dismissNewAchievement() {
        _uiState.update { it.copy(newlyUnlockedAchievement = null) }
    }

    private fun getTodayStart(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}
