package com.marathoncoach.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.marathoncoach.data.models.*
import com.marathoncoach.ui.theme.*
import com.marathoncoach.utils.PaceCalculator
import com.marathoncoach.viewmodels.DashboardViewModel

@Composable
fun DashboardScreen(
    onStartRun: () -> Unit,
    onViewTrainingPlan: () -> Unit,
    onViewAchievements: () -> Unit,
    onViewMentalCoach: () -> Unit,
    onViewProgress: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.showOnboarding) {
        OnboardingScreen(onComplete = { name, goal, level, raceDate ->
            viewModel.completeOnboarding(name, goal, level, raceDate)
        })
        return
    }

    if (uiState.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = CoachOrange)
        }
        return
    }

    // Achievement unlock popup
    uiState.newlyUnlockedAchievement?.let { achievement ->
        AchievementUnlockDialog(achievement = achievement, onDismiss = { viewModel.dismissNewAchievement() })
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Header with XP bar
        item { DashboardHeader(uiState) }

        // Daily affirmation
        item { AffirmationCard(uiState.dailyAffirmation) }

        // Today's workout
        item {
            uiState.todayWorkout?.let { workout ->
                TodayWorkoutCard(workout = workout, onStart = onStartRun)
            } ?: uiState.nextWorkout?.let { workout ->
                NextWorkoutCard(workout = workout, onViewPlan = onViewTrainingPlan)
            } ?: RestDayCard()
        }

        // Quick stats row
        item { StatsRow(uiState) }

        // Plan progress
        uiState.activePlan?.let { plan ->
            item { PlanProgressCard(plan = plan, progress = uiState.planProgress, onViewPlan = onViewTrainingPlan) }
        }

        // Quick actions
        item {
            QuickActionsRow(
                onStartRun = onStartRun,
                onMentalCoach = onViewMentalCoach,
                onAchievements = onViewAchievements,
                onProgress = onViewProgress
            )
        }

        // Recent runs
        if (uiState.recentRuns.isNotEmpty()) {
            item {
                Text(
                    "Recent Runs",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            items(uiState.recentRuns.take(5)) { run ->
                RecentRunItem(run = run)
            }
        }
    }
}

@Composable
private fun DashboardHeader(uiState: DashboardViewModel.DashboardUiState) {
    val profile = uiState.userProfile
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(CoachOrangeDark, DarkBackground)
                )
            )
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Hey, ${profile.name}!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        profile.levelTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CoachOrangeLight
                    )
                }
                // Streak badge
                if (profile.currentStreak > 0) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🔥", fontSize = 24.sp)
                        Text(
                            "${profile.currentStreak}",
                            style = MaterialTheme.typography.titleMedium,
                            color = WallAmber,
                            fontWeight = FontWeight.Bold
                        )
                        Text("streak", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // XP Progress bar
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Level ${profile.level}",
                        style = MaterialTheme.typography.labelMedium,
                        color = XpGold
                    )
                    Text(
                        "${profile.xp % profile.xpToNextLevel} / ${profile.xpToNextLevel} XP",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { profile.xpProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = XpGold,
                    trackColor = DarkCard
                )
            }
        }
    }
}

@Composable
private fun AffirmationCard(affirmation: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("💬", fontSize = 24.sp)
            Spacer(Modifier.width(12.dp))
            Text(
                affirmation,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )
        }
    }
}

@Composable
private fun TodayWorkoutCard(workout: WorkoutDay, onStart: () -> Unit) {
    val phaseColor = when (workout.phase) {
        TrainingPhase.BASE -> PhaseBase
        TrainingPhase.BUILD -> PhaseBuild
        TrainingPhase.PEAK -> PhasePeak
        TrainingPhase.TAPER -> PhaseTaper
        TrainingPhase.RACE_WEEK -> PhaseRaceWeek
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "TODAY'S WORKOUT",
                    style = MaterialTheme.typography.labelMedium,
                    color = phaseColor,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = phaseColor.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        workout.phase.name.replace("_", " "),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = phaseColor
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                workout.description,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            if (workout.targetDistanceKm > 0) {
                Text(
                    "Target: ${PaceCalculator.formatDistanceKm(workout.targetDistanceKm)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                workout.coachingNote,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (workout.psychNote.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = CoachPurple.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = CoachPurpleLight, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            workout.psychNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = CoachPurpleLight,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onStart,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = CoachOrange),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.DirectionsRun, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("START RUN", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun NextWorkoutCard(workout: WorkoutDay, onViewPlan: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable(onClick = onViewPlan),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("NEXT WORKOUT", style = MaterialTheme.typography.labelMedium, color = CoachTeal)
            Spacer(Modifier.height(4.dp))
            Text(workout.description, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(
                "View Training Plan →",
                style = MaterialTheme.typography.bodySmall,
                color = CoachOrange,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun RestDayCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = CoachGreen.copy(alpha = 0.15f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("🌿", fontSize = 32.sp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Rest Day", style = MaterialTheme.typography.titleMedium, color = CoachGreenLight, fontWeight = FontWeight.Bold)
                Text(
                    "Rest is where the magic happens. Your body adapts during recovery, not during the run.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun StatsRow(uiState: DashboardViewModel.DashboardUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(
            modifier = Modifier.weight(1f),
            value = "%.0f".format(uiState.totalDistanceKm),
            unit = "km",
            label = "Total",
            icon = Icons.Default.Route,
            color = CoachTeal
        )
        StatCard(
            modifier = Modifier.weight(1f),
            value = "${uiState.userProfile.currentStreak}",
            unit = "days",
            label = "Streak",
            icon = Icons.Default.Whatshot,
            color = WallAmber
        )
        StatCard(
            modifier = Modifier.weight(1f),
            value = "${uiState.unlockedAchievementCount}",
            unit = "earned",
            label = "Awards",
            icon = Icons.Default.EmojiEvents,
            color = XpGold
        )
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    value: String,
    unit: String,
    label: String,
    icon: ImageVector,
    color: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(2.dp))
                Text(unit, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            }
            Text(label, style = MaterialTheme.typography.labelMedium, color = TextMuted)
        }
    }
}

@Composable
private fun PlanProgressCard(plan: TrainingPlan, progress: Float, onViewPlan: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable(onClick = onViewPlan),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${plan.name}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text("Week ${plan.currentWeek}/${plan.totalWeeks}", style = MaterialTheme.typography.bodyMedium, color = CoachOrange)
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = CoachOrange,
                trackColor = DarkBackground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "%.0f%% complete • Tap to view plan".format(progress * 100),
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun QuickActionsRow(
    onStartRun: () -> Unit,
    onMentalCoach: () -> Unit,
    onAchievements: () -> Unit,
    onProgress: () -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text("Quick Actions", style = MaterialTheme.typography.titleMedium, color = TextPrimary, modifier = Modifier.padding(bottom = 12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionButton(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.DirectionsRun,
                label = "Run Now",
                color = CoachOrange,
                onClick = onStartRun
            )
            QuickActionButton(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Psychology,
                label = "Mental Coach",
                color = CoachPurple,
                onClick = onMentalCoach
            )
            QuickActionButton(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.EmojiEvents,
                label = "Awards",
                color = XpGold,
                onClick = onAchievements
            )
            QuickActionButton(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.BarChart,
                label = "Progress",
                color = CoachTeal,
                onClick = onProgress
            )
        }
    }
}

@Composable
private fun QuickActionButton(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun RecentRunItem(run: Run) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCardAlt),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = when (run.runType) {
                        RunType.LONG_RUN -> PhasePeak.copy(alpha = 0.3f)
                        RunType.TEMPO -> PhaseBuild.copy(alpha = 0.3f)
                        RunType.INTERVAL -> WallRed.copy(alpha = 0.3f)
                        else -> PhaseBase.copy(alpha = 0.3f)
                    },
                    shape = CircleShape,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.DirectionsRun,
                            contentDescription = null,
                            tint = when (run.runType) {
                                RunType.LONG_RUN -> PhasePeak
                                RunType.TEMPO -> PhaseBuild
                                RunType.INTERVAL -> WallRed
                                else -> PhaseBase
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(run.runType.name.replace("_", " "), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Text(PaceCalculator.formatDistance(run.distanceMeters), style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(PaceCalculator.formatDuration(run.durationSeconds), style = MaterialTheme.typography.bodyMedium, color = CoachTeal)
                Text("${PaceCalculator.formatPace(run.avgPaceSecondsPerKm)}/km", style = MaterialTheme.typography.labelMedium, color = TextMuted)
            }
        }
    }
}

@Composable
private fun AchievementUnlockDialog(achievement: Achievement, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkCard,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("🏆", fontSize = 48.sp)
                Spacer(Modifier.height(8.dp))
                Text("Achievement Unlocked!", color = XpGold, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(achievement.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(achievement.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                Surface(color = XpGold.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                    Text("+${achievement.xpReward} XP", modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), color = XpGold, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("AWESOME!", color = CoachOrange, fontWeight = FontWeight.Bold)
            }
        }
    )
}
