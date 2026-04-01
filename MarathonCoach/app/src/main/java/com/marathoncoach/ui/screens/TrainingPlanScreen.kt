package com.marathoncoach.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.marathoncoach.data.models.*
import com.marathoncoach.ui.theme.*
import com.marathoncoach.utils.PaceCalculator
import com.marathoncoach.viewmodels.DashboardViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TrainingPlanScreen(
    onStartRun: (WorkoutDay) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val plan = uiState.activePlan

    if (plan == null) {
        Box(Modifier.fillMaxSize().background(DarkBackground), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("📋", fontSize = 48.sp)
                Spacer(Modifier.height(16.dp))
                Text("No active training plan", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Text("Complete onboarding to start your plan", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }
        return
    }

    var selectedWeek by remember { mutableIntStateOf(plan.currentWeek) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(CoachOrangeDark.copy(alpha = 0.6f), DarkBackground)))
                .padding(16.dp)
        ) {
            Column {
                Text("Training Plan", style = MaterialTheme.typography.headlineMedium, color = TextPrimary, fontWeight = FontWeight.Black)
                Text(plan.name, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                // Overall progress bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Week ${plan.currentWeek} of ${plan.totalWeeks}", style = MaterialTheme.typography.bodySmall, color = CoachOrange)
                    val raceDate = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(plan.raceDate))
                    Text("Race: $raceDate", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { uiState.planProgress },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color = CoachOrange,
                    trackColor = DarkCard
                )
            }
        }

        // Phase legend
        PhaseLegend()

        // Week selector
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(plan.totalWeeks) { weekIndex ->
                val week = weekIndex + 1
                val phase = getPhase(week)
                val phaseColor = phaseColor(phase)
                val isCurrent = week == plan.currentWeek
                val isSelected = week == selectedWeek

                Surface(
                    onClick = { selectedWeek = week },
                    color = when {
                        isSelected -> phaseColor
                        isCurrent -> phaseColor.copy(alpha = 0.3f)
                        else -> DarkCard
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = if (isCurrent && !isSelected) BorderStroke(1.dp, phaseColor) else null
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "W$week",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) TextPrimary else if (isCurrent) phaseColor else TextSecondary,
                            fontWeight = if (isSelected || isCurrent) FontWeight.Bold else FontWeight.Normal
                        )
                        if (isCurrent) {
                            Text("NOW", style = MaterialTheme.typography.labelMedium, color = if (isSelected) TextPrimary else phaseColor, fontSize = 8.sp)
                        }
                    }
                }
            }
        }

        // Phase header for selected week
        val selectedPhase = getPhase(selectedWeek)
        WeekPhaseHeader(week = selectedWeek, phase = selectedPhase)

        // Workout days for selected week
        // Note: In full implementation, these come from the DB via ViewModel
        // Here we show placeholder content that mirrors the real structure
        WeekWorkoutList(
            weekNumber = selectedWeek,
            phase = selectedPhase,
            onStartRun = onStartRun
        )
    }
}

@Composable
private fun PhaseLegend() {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val phases = listOf(
            TrainingPhase.BASE to "Base",
            TrainingPhase.BUILD to "Build",
            TrainingPhase.PEAK to "Peak",
            TrainingPhase.TAPER to "Taper"
        )
        items(phases) { (phase, label) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(phaseColor(phase)))
                Spacer(Modifier.width(4.dp))
                Text(label, style = MaterialTheme.typography.labelMedium, color = TextMuted)
            }
        }
    }
}

@Composable
private fun WeekPhaseHeader(week: Int, phase: TrainingPhase) {
    val color = phaseColor(phase)
    val description = when (phase) {
        TrainingPhase.BASE -> "Building your aerobic foundation. Keep it easy and consistent."
        TrainingPhase.BUILD -> "Progressive overload begins. Tempo work + long run mileage increases."
        TrainingPhase.PEAK -> "Highest mileage weeks. This is where your marathon fitness is built."
        TrainingPhase.TAPER -> "Reduce volume, maintain intensity. Let the fitness set in."
        TrainingPhase.RACE_WEEK -> "Race week! Short runs only. Trust everything you've done."
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    "Week $week — ${phase.name.replace("_", " ")}",
                    style = MaterialTheme.typography.titleSmall,
                    color = color,
                    fontWeight = FontWeight.Bold
                )
                Text(description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}

@Composable
private fun WeekWorkoutList(
    weekNumber: Int,
    phase: TrainingPhase,
    onStartRun: (WorkoutDay) -> Unit
) {
    // Generate representative workouts for display (in production, comes from DB)
    val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val sampleWorkouts = generateSampleWeek(weekNumber, phase)

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(7) { dayIndex ->
            val workout = sampleWorkouts[dayIndex]
            WorkoutDayRow(
                dayName = dayNames[dayIndex],
                workout = workout,
                onStart = { onStartRun(workout) }
            )
        }
    }
}

@Composable
private fun WorkoutDayRow(
    dayName: String,
    workout: WorkoutDay,
    onStart: () -> Unit
) {
    val typeColor = when (workout.workoutType) {
        RunType.LONG_RUN -> PhasePeak
        RunType.TEMPO -> PhaseBuild
        RunType.INTERVAL -> WallRed
        RunType.RECOVERY -> CoachGreen
        RunType.CROSS_TRAINING -> CoachTeal
        RunType.RACE -> XpGold
        else -> PhaseBase
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (workout.isRestDay) DarkBackground else DarkCard
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Day badge
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(40.dp)
            ) {
                Text(dayName, style = MaterialTheme.typography.labelLarge, color = if (workout.isRestDay) TextMuted else typeColor, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.width(12.dp))

            // Workout info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    workout.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (workout.isRestDay) TextMuted else TextPrimary,
                    fontWeight = if (workout.isRestDay) FontWeight.Normal else FontWeight.SemiBold
                )
                if (!workout.isRestDay && workout.targetDistanceKm > 0) {
                    Text(
                        PaceCalculator.formatDistanceKm(workout.targetDistanceKm),
                        style = MaterialTheme.typography.labelMedium,
                        color = typeColor
                    )
                }
                if (workout.isCompleted) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CoachGreen, modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Completed", style = MaterialTheme.typography.labelMedium, color = CoachGreen)
                    }
                }
            }

            // Start button (only for non-rest, non-completed)
            if (!workout.isRestDay && !workout.isCompleted) {
                IconButton(onClick = onStart) {
                    Icon(
                        Icons.Default.PlayCircleFilled,
                        contentDescription = "Start run",
                        tint = typeColor,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}

private fun getPhase(week: Int): TrainingPhase = when (week) {
    in 1..4 -> TrainingPhase.BASE
    in 5..10 -> TrainingPhase.BUILD
    in 11..16 -> TrainingPhase.PEAK
    in 17..18 -> TrainingPhase.TAPER
    else -> TrainingPhase.RACE_WEEK
}

@Composable
private fun phaseColor(phase: TrainingPhase) = when (phase) {
    TrainingPhase.BASE -> PhaseBase
    TrainingPhase.BUILD -> PhaseBuild
    TrainingPhase.PEAK -> PhasePeak
    TrainingPhase.TAPER -> PhaseTaper
    TrainingPhase.RACE_WEEK -> PhaseRaceWeek
}

private fun generateSampleWeek(week: Int, phase: TrainingPhase): List<WorkoutDay> {
    val baseKm = when (phase) {
        TrainingPhase.BASE -> 6.0 + week
        TrainingPhase.BUILD -> 8.0 + week
        TrainingPhase.PEAK -> 10.0 + week * 0.5
        TrainingPhase.TAPER -> 8.0
        TrainingPhase.RACE_WEEK -> 5.0
    }
    val longKm = when (phase) {
        TrainingPhase.BASE -> 12.0 + week * 2
        TrainingPhase.BUILD -> 18.0 + week * 1.5
        TrainingPhase.PEAK -> 26.0 + week * 0.8
        TrainingPhase.TAPER -> 20.0
        TrainingPhase.RACE_WEEK -> 42.195
    }

    val now = System.currentTimeMillis()
    fun wd(type: RunType, km: Double, desc: String, rest: Boolean = false) = WorkoutDay(
        planId = 1L, weekNumber = week, dayOfWeek = 1,
        scheduledDate = now, workoutType = type,
        targetDistanceKm = km, description = desc, isRestDay = rest, phase = phase
    )

    return listOf(
        wd(RunType.EASY, baseKm, "Easy Run ${"%.0f".format(baseKm)}km"),
        wd(RunType.TEMPO, baseKm * 1.2, "Tempo Run ${"%.0f".format(baseKm * 1.2)}km"),
        WorkoutDay(planId = 1L, weekNumber = week, dayOfWeek = 3, scheduledDate = now, isRestDay = true, description = "Rest Day", phase = phase),
        wd(RunType.EASY, baseKm, "Easy Run ${"%.0f".format(baseKm)}km"),
        wd(RunType.RECOVERY, baseKm * 0.8, "Recovery Run ${"%.0f".format(baseKm * 0.8)}km"),
        wd(RunType.LONG_RUN, longKm, "Long Run ${"%.0f".format(longKm)}km"),
        wd(RunType.CROSS_TRAINING, 0.0, "Cross Training / Rest"),
    )
}
