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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.marathoncoach.data.models.Run
import com.marathoncoach.data.models.RunType
import com.marathoncoach.ui.theme.*
import com.marathoncoach.utils.PaceCalculator
import com.marathoncoach.viewmodels.DashboardViewModel

@Composable
fun ProgressScreen(viewModel: DashboardViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(CoachTealDark.copy(alpha = 0.6f), DarkBackground)))
                .padding(16.dp)
        ) {
            Column {
                Text("Progress", style = MaterialTheme.typography.headlineMedium, color = TextPrimary, fontWeight = FontWeight.Black)
                Text("Your marathon journey in numbers", style = MaterialTheme.typography.bodyMedium, color = CoachTealLight)
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Level & XP card
            item { LevelCard(uiState.userProfile) }

            // Summary stats
            item { AllTimeSummaryCard(uiState) }

            // Weekly mileage chart (simplified bar chart)
            if (uiState.recentRuns.isNotEmpty()) {
                item { WeeklyMileageCard(uiState.recentRuns) }
            }

            // Run type breakdown
            if (uiState.recentRuns.isNotEmpty()) {
                item { RunTypeBreakdownCard(uiState.recentRuns) }
            }

            // Streaks
            item { StreakCard(uiState.userProfile) }

            // Mood correlation
            if (uiState.recentRuns.isNotEmpty()) {
                item { MoodInsightCard(uiState.recentRuns) }
            }

            // Training plan progress
            uiState.activePlan?.let { plan ->
                item { PlanSummaryCard(plan.currentWeek, plan.totalWeeks, uiState.planProgress) }
            }
        }
    }
}

@Composable
private fun LevelCard(profile: com.marathoncoach.data.models.UserProfile) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Brush.horizontalGradient(
                listOf(CoachOrangeDark, CoachPurpleDark)
            ).let { DarkCard }
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(CoachOrangeDark.copy(alpha = 0.5f), CoachPurpleDark.copy(alpha = 0.5f))))
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("LEVEL ${profile.level}", style = MaterialTheme.typography.headlineSmall, color = XpGold, fontWeight = FontWeight.Black)
                        Text(profile.levelTitle, style = MaterialTheme.typography.bodyLarge, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    }
                    Surface(color = XpGold.copy(alpha = 0.2f), shape = CircleShape) {
                        Text("⭐", fontSize = 32.sp, modifier = Modifier.padding(12.dp))
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${profile.xp % profile.xpToNextLevel} / ${profile.xpToNextLevel} XP", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Text("${profile.xpToNextLevel - (profile.xp % profile.xpToNextLevel)} XP to next level", style = MaterialTheme.typography.labelMedium, color = XpGold)
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { profile.xpProgress },
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                    color = XpGold,
                    trackColor = DarkBackground
                )
            }
        }
    }
}

@Composable
private fun AllTimeSummaryCard(uiState: DashboardViewModel.DashboardUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("All-Time Stats", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                BigStat("%.0f".format(uiState.totalDistanceKm), "km total", CoachTeal)
                BigStat("${uiState.recentRuns.size}", "runs logged", CoachOrange)
                BigStat("${uiState.unlockedAchievementCount}", "awards", XpGold)
            }
        }
    }
}

@Composable
private fun BigStat(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = color, fontWeight = FontWeight.Black)
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextMuted)
    }
}

@Composable
private fun WeeklyMileageCard(recentRuns: List<Run>) {
    // Group by day-of-week offset and show a simple bar chart
    val last7Runs = recentRuns.take(7)
    val maxDist = last7Runs.maxOfOrNull { it.distanceMeters } ?: 1.0

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Recent Runs", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
            Text("Last ${last7Runs.size} runs", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth().height(100.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                last7Runs.forEach { run ->
                    val fraction = (run.distanceMeters / maxDist).coerceIn(0.0, 1.0)
                    val barColor = when (run.runType) {
                        RunType.LONG_RUN -> PhasePeak
                        RunType.TEMPO -> PhaseBuild
                        RunType.INTERVAL -> WallRed
                        RunType.RECOVERY -> CoachGreen
                        else -> PhaseBase
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(fraction.toFloat())
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(barColor)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                last7Runs.forEach { run ->
                    Text(
                        "%.1f".format(run.distanceMeters / 1000),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        fontSize = 9.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun RunTypeBreakdownCard(recentRuns: List<Run>) {
    val breakdown = recentRuns.groupBy { it.runType }.mapValues { it.value.size }
    val total = recentRuns.size.toFloat()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Run Type Mix", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            breakdown.entries.sortedByDescending { it.value }.forEach { (type, count) ->
                val fraction = count / total
                val color = when (type) {
                    RunType.LONG_RUN -> PhasePeak
                    RunType.TEMPO -> PhaseBuild
                    RunType.INTERVAL -> WallRed
                    RunType.RECOVERY -> CoachGreen
                    RunType.EASY -> PhaseBase
                    else -> CoachTeal
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        type.name.replace("_", " "),
                        style = MaterialTheme.typography.labelMedium,
                        color = color,
                        modifier = Modifier.width(100.dp)
                    )
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = color,
                        trackColor = DarkBackground
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("$count", style = MaterialTheme.typography.labelMedium, color = TextMuted, modifier = Modifier.width(24.dp))
                }
            }
        }
    }
}

@Composable
private fun StreakCard(profile: com.marathoncoach.data.models.UserProfile) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = WallAmber.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, WallAmber.copy(alpha = 0.3f))
    ) {
        Row(modifier = Modifier.padding(20.dp)) {
            Text("🔥", fontSize = 40.sp)
            Spacer(Modifier.width(16.dp))
            Column {
                Text("Running Streaks", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Column {
                        Text("${profile.currentStreak}", style = MaterialTheme.typography.headlineSmall, color = WallAmber, fontWeight = FontWeight.Black)
                        Text("current\nstreak", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                    }
                    Column {
                        Text("${profile.longestStreak}", style = MaterialTheme.typography.headlineSmall, color = CoachOrange, fontWeight = FontWeight.Black)
                        Text("longest\never", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun MoodInsightCard(recentRuns: List<Run>) {
    val avgMoodBefore = recentRuns.map { it.moodBefore }.average()
    val avgMoodAfter = recentRuns.map { it.moodAfter }.average()
    val improvement = avgMoodAfter - avgMoodBefore

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CoachPurple.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, CoachPurple.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🧠", fontSize = 24.sp)
                Spacer(Modifier.width(8.dp))
                Text("Mood Insight", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                MoodStat("%.1f".format(avgMoodBefore), "avg before run", CoachPurpleLight)
                MoodStat("%.1f".format(avgMoodAfter), "avg after run", CoachGreenLight)
                if (improvement > 0) {
                    MoodStat("+%.1f".format(improvement), "boost", XpGold)
                }
            }
            if (improvement > 0.5) {
                Spacer(Modifier.height(12.dp))
                Text(
                    "Running improves your mood ${String.format("%.1f", improvement)} points on average. Remember this on the days you don't want to go.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun MoodStat(value: String, label: String, color: Color) {
    Column {
        Text(value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextMuted)
    }
}

@Composable
private fun PlanSummaryCard(currentWeek: Int, totalWeeks: Int, progress: Float) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Training Plan Progress", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                Text("Week $currentWeek/$totalWeeks", style = MaterialTheme.typography.bodyMedium, color = CoachOrange)
            }
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)),
                color = CoachOrange,
                trackColor = DarkBackground
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "%.0f%% complete — ${totalWeeks - currentWeek} weeks to race day".format(progress * 100),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}
