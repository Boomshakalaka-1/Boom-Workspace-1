package com.marathoncoach.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marathoncoach.data.repository.TrainingRepository
import com.marathoncoach.utils.MotivationalMessages
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MentalCoachViewModel @Inject constructor(
    private val trainingRepository: TrainingRepository
) : ViewModel() {

    enum class CrisisType { WANT_TO_QUIT, INJURY, MISSED_TRAINING, LOW_MOTIVATION, RACE_ANXIETY }

    data class MentalCoachUiState(
        val dailyAffirmation: String = "",
        val currentCrisisResponse: String = "",
        val crisisType: CrisisType? = null,
        val showCrisisSupport: Boolean = false,
        val breathingActive: Boolean = false,
        val breathingPhase: BreathingPhase = BreathingPhase.INHALE,
        val breathingCount: Int = 0,
        val totalBreathingRounds: Int = 4
    )

    enum class BreathingPhase { INHALE, HOLD, EXHALE, REST }

    private val _uiState = MutableStateFlow(MentalCoachUiState(
        dailyAffirmation = MotivationalMessages.dailyAffirmations.random()
    ))
    val uiState: StateFlow<MentalCoachUiState> = _uiState.asStateFlow()

    val wallBreakerTips = listOf(
        BreakingTip(
            "Fuel Before the Wall",
            "Start fueling at 45 min intervals from the very beginning. Don't wait until you feel depleted.",
            "nutrition"
        ),
        BreakingTip(
            "Break Miles Into Chunks",
            "Don't think about 42km. Think about the next 3km. Then the next. Then the next.",
            "strategy"
        ),
        BreakingTip(
            "The Power Word Technique",
            "Pick a word that means something — STRONG, FINISH, MOM, LOVE — and repeat it when the wall hits.",
            "psychology"
        ),
        BreakingTip(
            "Body Scan Reset",
            "When hitting the wall, do a body scan: relax your jaw, drop your shoulders, unclench your fists. Reset your form.",
            "body"
        ),
        BreakingTip(
            "The 10-Step Promise",
            "You don't have to run 12 more km. You only have to take 10 more steps. Then 10 more. That's all.",
            "psychology"
        ),
        BreakingTip(
            "Gratitude Running",
            "At mile 20, start naming things you're grateful for. One thing per step. It sounds simple. It works.",
            "mindset"
        ),
        BreakingTip(
            "Remember Your Why",
            "Why are you doing this? Who are you doing it for? Bring that reason to the front of your mind RIGHT NOW.",
            "psychology"
        ),
        BreakingTip(
            "Negative Split Strategy",
            "The best way to avoid the wall: run the first half slower than you think you should. Beat the wall by never hitting it.",
            "strategy"
        )
    )

    val trainingMindsetTips = listOf(
        BreakingTip("Embrace the Suck", "Hard training runs are building mental calluses. You're learning to be comfortable with discomfort.", "mindset"),
        BreakingTip("Progress Over Perfection", "A bad run is better than no run. A modified run beats a missed run. Progress, not perfection.", "mindset"),
        BreakingTip("Sleep Is Training", "Sleep is when your body actually builds. 8 hours is a training session you can't skip.", "recovery"),
        BreakingTip("Trust the Taper", "Taper madness is real. Your legs feel heavy and you want to run MORE. Don't. Trust your coach.", "taper"),
        BreakingTip("Run Your Race", "Race day: start slower than you think you should. The people who fly past at mile 5 often walk at mile 22.", "race"),
        BreakingTip("Visualize the Finish", "Every day, spend 2 minutes vividly imagining yourself crossing the finish line. Your brain can't tell the difference.", "psychology"),
        BreakingTip("The Compound Effect", "Missing one run doesn't derail training. Missing a week doesn't either. Consistent effort over months — that's the game.", "consistency")
    )

    data class BreakingTip(val title: String, val content: String, val category: String)

    fun triggerCrisisSupport(type: CrisisType) {
        val message = when (type) {
            CrisisType.WANT_TO_QUIT -> MotivationalMessages.crisisMessages.random()
            CrisisType.INJURY -> MotivationalMessages.injuryMessages.random()
            CrisisType.MISSED_TRAINING -> MotivationalMessages.setbackMessages.random()
            CrisisType.LOW_MOTIVATION -> MotivationalMessages.crisisMessages.random()
            CrisisType.RACE_ANXIETY -> "Race anxiety is just excitement in disguise. Your body is ready. Your mind needs convincing. You've done the work."
        }
        _uiState.update { it.copy(
            showCrisisSupport = true,
            crisisType = type,
            currentCrisisResponse = message
        )}
    }

    fun dismissCrisisSupport() {
        _uiState.update { it.copy(showCrisisSupport = false, crisisType = null) }
    }

    fun refreshAffirmation() {
        _uiState.update { it.copy(dailyAffirmation = MotivationalMessages.dailyAffirmations.random()) }
    }

    fun startBreathingExercise() {
        _uiState.update { it.copy(breathingActive = true, breathingCount = 0, breathingPhase = BreathingPhase.INHALE) }
        viewModelScope.launch {
            repeat(4) { round ->
                // Box breathing: 4 counts in, 4 hold, 4 out, 4 rest
                _uiState.update { it.copy(breathingPhase = BreathingPhase.INHALE, breathingCount = round + 1) }
                kotlinx.coroutines.delay(4000)
                _uiState.update { it.copy(breathingPhase = BreathingPhase.HOLD) }
                kotlinx.coroutines.delay(4000)
                _uiState.update { it.copy(breathingPhase = BreathingPhase.EXHALE) }
                kotlinx.coroutines.delay(4000)
                _uiState.update { it.copy(breathingPhase = BreathingPhase.REST) }
                kotlinx.coroutines.delay(4000)
            }
            _uiState.update { it.copy(breathingActive = false) }
        }
    }

    fun stopBreathingExercise() {
        _uiState.update { it.copy(breathingActive = false) }
    }
}
