package com.marathoncoach.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marathoncoach.data.models.Achievement
import com.marathoncoach.data.models.AchievementCategory
import com.marathoncoach.data.repository.RunRepository
import com.marathoncoach.data.repository.TrainingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AchievementsViewModel @Inject constructor(
    private val trainingRepository: TrainingRepository,
    private val runRepository: RunRepository
) : ViewModel() {

    data class AchievementsUiState(
        val achievements: List<Achievement> = emptyList(),
        val selectedCategory: AchievementCategory? = null,
        val totalXp: Int = 0,
        val unlockedCount: Int = 0,
        val totalCount: Int = 0,
        val recentlyUnlocked: List<Achievement> = emptyList()
    )

    private val _uiState = MutableStateFlow(AchievementsUiState())
    val uiState: StateFlow<AchievementsUiState> = _uiState.asStateFlow()

    init {
        loadAchievements()
    }

    private fun loadAchievements() {
        viewModelScope.launch {
            combine(
                trainingRepository.allAchievements,
                trainingRepository.totalXp,
                trainingRepository.unlockedCount
            ) { achievements, totalXp, unlockedCount ->
                val recentlyUnlocked = achievements
                    .filter { it.isUnlocked }
                    .sortedByDescending { it.unlockedAt }
                    .take(3)

                AchievementsUiState(
                    achievements = achievements,
                    totalXp = totalXp ?: 0,
                    unlockedCount = unlockedCount,
                    totalCount = achievements.size,
                    recentlyUnlocked = recentlyUnlocked
                )
            }.collect { state ->
                val filtered = if (_uiState.value.selectedCategory != null) {
                    state.copy(achievements = state.achievements.filter {
                        it.category == _uiState.value.selectedCategory
                    })
                } else state
                _uiState.value = filtered
            }
        }
    }

    fun filterByCategory(category: AchievementCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
        loadAchievements()
    }

    suspend fun checkAndUnlockAchievements(
        totalDistanceKm: Double,
        currentStreak: Int,
        bestPaceSecondsPerKm: Double,
        completedWeeks: Int,
        moodBefore: Int,
        lastRunDistanceKm: Double
    ): List<Achievement> {
        val newlyUnlocked = mutableListOf<Achievement>()

        val checks = mapOf(
            "first_run" to true,
            "5k" to (lastRunDistanceKm >= 5.0),
            "10k" to (lastRunDistanceKm >= 10.0),
            "half_marathon" to (lastRunDistanceKm >= 21.0),
            "30k" to (lastRunDistanceKm >= 30.0),
            "marathon_distance" to (lastRunDistanceKm >= 42.0),
            "total_100k" to (totalDistanceKm >= 100.0),
            "total_500k" to (totalDistanceKm >= 500.0),
            "streak_3" to (currentStreak >= 3),
            "streak_7" to (currentStreak >= 7),
            "streak_30" to (currentStreak >= 30),
            "plan_week_1" to (completedWeeks >= 1),
            "plan_half_way" to (completedWeeks >= 10),
            "wall_broken" to (lastRunDistanceKm >= 30.0),
            "bad_day_run" to (moodBefore <= 2 && lastRunDistanceKm > 0),
            "sub_6_pace" to (bestPaceSecondsPerKm in 1.0..360.0),
            "sub_5_pace" to (bestPaceSecondsPerKm in 1.0..300.0),
        )

        for ((achievementId, condition) in checks) {
            if (condition) {
                val unlocked = trainingRepository.unlockAchievement(achievementId)
                unlocked?.let { newlyUnlocked.add(it) }
            }
        }

        return newlyUnlocked
    }
}
