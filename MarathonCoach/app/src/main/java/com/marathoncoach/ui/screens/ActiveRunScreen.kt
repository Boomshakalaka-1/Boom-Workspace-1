package com.marathoncoach.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.marathoncoach.data.models.WorkoutDay
import com.marathoncoach.ui.theme.*
import com.marathoncoach.utils.PaceCalculator
import com.marathoncoach.viewmodels.ActiveRunViewModel
import com.marathoncoach.viewmodels.ActiveRunViewModel.RunState

@Composable
fun ActiveRunScreen(
    workout: WorkoutDay? = null,
    onFinish: () -> Unit,
    viewModel: ActiveRunViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showMoodPicker by remember { mutableStateOf(true) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var moodAfter by remember { mutableIntStateOf(3) }
    var notes by remember { mutableStateOf("") }

    // Pre-run mood picker
    if (showMoodPicker && uiState.runState == RunState.IDLE) {
        PreRunMoodScreen(
            coachMessage = uiState.currentCoachMessage,
            workout = workout,
            onReady = { mood ->
                viewModel.prepareRun(workout, mood)
                showMoodPicker = false
            }
        )
        return
    }

    // Finish dialog
    if (showFinishDialog) {
        PostRunDialog(
            distanceKm = uiState.distanceMeters / 1000.0,
            durationSeconds = uiState.durationSeconds,
            coachMessage = uiState.currentCoachMessage,
            moodAfter = moodAfter,
            notes = notes,
            onMoodChange = { moodAfter = it },
            onNotesChange = { notes = it },
            onConfirm = {
                viewModel.finishRun(moodAfter, notes)
                showFinishDialog = false
            },
            onDismiss = { showFinishDialog = false }
        )
    }

    // Navigate away after run is saved
    if (uiState.runState == RunState.FINISHED) {
        RunSummaryScreen(uiState = uiState, onDone = onFinish)
        return
    }

    // Wall zone overlay
    val wallBg = if (uiState.isInWallZone)
        Brush.radialGradient(listOf(WallRed.copy(alpha = 0.25f * uiState.wallIntensity), DarkBackground))
    else
        Brush.verticalGradient(listOf(DarkBackground, DarkBackground))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(wallBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RunTypeBadge(uiState)
                if (uiState.runState == RunState.ACTIVE) {
                    Surface(
                        color = WallRed.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PulsingDot()
                            Spacer(Modifier.width(6.dp))
                            Text("LIVE", color = WallRed, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Main distance display
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    PaceCalculator.formatDistance(uiState.distanceMeters),
                    style = MaterialTheme.typography.displayMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Black
                )
                Text("DISTANCE", style = MaterialTheme.typography.labelMedium, color = TextMuted, letterSpacing = 3.sp)
            }

            Spacer(Modifier.height(8.dp))

            // Target progress bar
            if (uiState.targetDistanceKm > 0) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    LinearProgressIndicator(
                        progress = { uiState.targetProgressFraction },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = if (uiState.isInWallZone) WallRed else CoachOrange,
                        trackColor = DarkCard,
                        strokeCap = StrokeCap.Round
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Target: ${PaceCalculator.formatDistanceKm(uiState.targetDistanceKm)}  •  ${(uiState.targetProgressFraction * 100).toInt()}% complete",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Stats grid
            RunStatsGrid(uiState)

            Spacer(Modifier.height(24.dp))

            // Wall zone alert
            AnimatedVisibility(
                visible = uiState.isInWallZone,
                enter = slideInVertically() + fadeIn(),
                exit = slideOutVertically() + fadeOut()
            ) {
                WallZoneCard(wallIntensity = uiState.wallIntensity)
            }

            // Coach message card
            CoachMessageCard(
                message = uiState.currentCoachMessage,
                milestone = uiState.currentMilestone,
                onRefresh = { viewModel.updateCoachMessage() }
            )

            Spacer(Modifier.weight(1f))

            // Controls
            RunControls(
                runState = uiState.runState,
                onStart = { viewModel.startRun() },
                onPause = { viewModel.pauseRun() },
                onResume = { viewModel.resumeRun() },
                onStop = { showFinishDialog = true }
            )
        }
    }
}

@Composable
private fun RunTypeBadge(uiState: ActiveRunViewModel.ActiveRunUiState) {
    Surface(
        color = when (uiState.currentRunType) {
            com.marathoncoach.data.models.RunType.LONG_RUN -> PhasePeak.copy(alpha = 0.3f)
            com.marathoncoach.data.models.RunType.TEMPO -> PhaseBuild.copy(alpha = 0.3f)
            com.marathoncoach.data.models.RunType.INTERVAL -> WallRed.copy(alpha = 0.3f)
            else -> PhaseBase.copy(alpha = 0.3f)
        },
        shape = RoundedCornerShape(20.dp)
    ) {
        Text(
            uiState.currentRunType.name.replace("_", " "),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            color = TextPrimary,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun PulsingDot() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    Box(
        modifier = Modifier
            .size(8.dp)
            .scale(scale)
            .background(WallRed, CircleShape)
    )
}

@Composable
private fun RunStatsGrid(uiState: ActiveRunViewModel.ActiveRunUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatBox(
            modifier = Modifier.weight(1f),
            value = PaceCalculator.formatDuration(uiState.durationSeconds),
            label = "TIME",
            color = CoachTeal
        )
        StatBox(
            modifier = Modifier.weight(1f),
            value = PaceCalculator.formatPace(uiState.avgPaceSecondsPerKm),
            label = "AVG PACE /KM",
            color = CoachOrange
        )
    }
    Spacer(Modifier.height(12.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatBox(
            modifier = Modifier.weight(1f),
            value = PaceCalculator.formatPace(uiState.currentPaceSecondsPerKm),
            label = "CURRENT PACE",
            color = CoachPurpleLight
        )
        StatBox(
            modifier = Modifier.weight(1f),
            value = "${uiState.calories}",
            label = "CALORIES",
            color = WallAmber
        )
    }
}

@Composable
private fun StatBox(modifier: Modifier = Modifier, value: String, label: String, color: Color) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = color, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelMedium, color = TextMuted, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun WallZoneCard(wallIntensity: Float) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = WallRed.copy(alpha = 0.2f)
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, WallRed.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("⚡", fontSize = 20.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    "WALL ZONE",
                    style = MaterialTheme.typography.labelLarge,
                    color = WallRed,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "You're in the wall zone. This is where champions are made. Keep moving.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun CoachMessageCard(message: String, milestone: String, onRefresh: () -> Unit) {
    val displayMessage = milestone.ifEmpty { message }
    val isMilestone = milestone.isNotEmpty()

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isMilestone) CoachOrange.copy(alpha = 0.2f) else CoachPurple.copy(alpha = 0.15f)
        ),
        shape = RoundedCornerShape(16.dp),
        border = if (isMilestone) BorderStroke(1.dp, CoachOrange.copy(alpha = 0.6f)) else null
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(if (isMilestone) "🎉" else "💪", fontSize = 20.sp)
            Spacer(Modifier.width(10.dp))
            Text(
                displayMessage,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = if (isMilestone) CoachOrangeLight else CoachPurpleLight
            )
            IconButton(onClick = onRefresh, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Refresh, contentDescription = "New message", tint = TextMuted, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun RunControls(
    runState: RunState,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (runState) {
            RunState.IDLE -> {
                Button(
                    onClick = onStart,
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CoachOrange),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(32.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("START", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                }
            }
            RunState.ACTIVE -> {
                OutlinedButton(
                    onClick = onStop,
                    modifier = Modifier.weight(1f).height(64.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WallRed),
                    border = BorderStroke(2.dp, WallRed),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Icon(Icons.Default.Stop, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("FINISH", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onPause,
                    modifier = Modifier.weight(1f).height(64.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkCard),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Icon(Icons.Default.Pause, contentDescription = null, tint = TextPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text("PAUSE", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
            }
            RunState.PAUSED -> {
                OutlinedButton(
                    onClick = onStop,
                    modifier = Modifier.weight(1f).height(64.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WallRed),
                    border = BorderStroke(2.dp, WallRed),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Icon(Icons.Default.Stop, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("FINISH", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onResume,
                    modifier = Modifier.weight(1f).height(64.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CoachOrange),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("RESUME", fontWeight = FontWeight.Bold)
                }
            }
            RunState.FINISHED -> {}
        }
    }
}

@Composable
private fun PreRunMoodScreen(
    coachMessage: String,
    workout: WorkoutDay?,
    onReady: (Int) -> Unit
) {
    var selectedMood by remember { mutableIntStateOf(3) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("How are you feeling?", style = MaterialTheme.typography.headlineMedium, color = TextPrimary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text("Be honest — your coach adapts to you", style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center)

        Spacer(Modifier.height(40.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val moods = listOf("😫" to 1, "😕" to 2, "😐" to 3, "😊" to 4, "🔥" to 5)
            moods.forEach { (emoji, score) ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selectedMood == score) CoachOrange.copy(alpha = 0.3f) else Color.Transparent)
                        .clickable { selectedMood = score }
                        .padding(12.dp)
                ) {
                    Text(emoji, fontSize = 36.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("$score", style = MaterialTheme.typography.labelMedium, color = if (selectedMood == score) CoachOrange else TextMuted)
                }
            }
        }

        Spacer(Modifier.height(32.dp))

        // Adaptive coach message
        val preMessage = when (selectedMood) {
            1, 2 -> "Running when you feel low is one of the most powerful things a runner can do. Let's go."
            3 -> "Neutral is fine. The run will find its rhythm. Trust the process."
            4 -> "Good energy! Channel it into a smooth, controlled effort."
            5 -> "You're FIRED UP! Use that energy wisely — start controlled, finish strong."
            else -> ""
        }
        Card(
            colors = CardDefaults.cardColors(containerColor = CoachPurple.copy(alpha = 0.2f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                Text("🧠", fontSize = 20.sp)
                Spacer(Modifier.width(8.dp))
                Text(preMessage, style = MaterialTheme.typography.bodyMedium, color = CoachPurpleLight)
            }
        }

        workout?.let {
            Spacer(Modifier.height(16.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("TODAY'S GOAL", style = MaterialTheme.typography.labelMedium, color = CoachOrange)
                    Text(it.description, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                    if (it.targetDistanceKm > 0) {
                        Text(PaceCalculator.formatDistanceKm(it.targetDistanceKm), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            }
        }

        Spacer(Modifier.height(40.dp))

        Button(
            onClick = { onReady(selectedMood) },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CoachOrange),
            shape = RoundedCornerShape(20.dp)
        ) {
            Icon(Icons.Default.DirectionsRun, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("LET'S RUN", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun PostRunDialog(
    distanceKm: Double,
    durationSeconds: Long,
    coachMessage: String,
    moodAfter: Int,
    notes: String,
    onMoodChange: (Int) -> Unit,
    onNotesChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkCard,
        title = { Text("Finish Run?", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    "${PaceCalculator.formatDistanceKm(distanceKm)} • ${PaceCalculator.formatDuration(durationSeconds)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = CoachOrange
                )
                Spacer(Modifier.height(16.dp))
                Text("How do you feel now?", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                    listOf("😫" to 1, "😕" to 2, "😐" to 3, "😊" to 4, "🔥" to 5).forEach { (emoji, score) ->
                        Text(
                            emoji, fontSize = 28.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (moodAfter == score) CoachOrange.copy(0.3f) else Color.Transparent)
                                .clickable { onMoodChange(score) }
                                .padding(8.dp)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = onNotesChange,
                    label = { Text("Run notes (optional)", color = TextMuted) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextSecondary,
                        focusedBorderColor = CoachOrange,
                        unfocusedBorderColor = TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = CoachOrange)
            ) { Text("SAVE RUN", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Keep Running", color = CoachTeal) }
        }
    )
}

@Composable
private fun RunSummaryScreen(
    uiState: ActiveRunViewModel.ActiveRunUiState,
    onDone: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(32.dp))
        Text("🎉", fontSize = 64.sp)
        Spacer(Modifier.height(16.dp))
        Text("RUN COMPLETE!", style = MaterialTheme.typography.headlineLarge, color = CoachOrange, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(uiState.currentCoachMessage, style = MaterialTheme.typography.bodyLarge, color = TextSecondary, textAlign = TextAlign.Center)

        Spacer(Modifier.height(32.dp))

        // Summary stats
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkCard),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                SummaryStatRow("Distance", PaceCalculator.formatDistance(uiState.distanceMeters), CoachTeal)
                Divider(color = DarkBackground, modifier = Modifier.padding(vertical = 8.dp))
                SummaryStatRow("Time", PaceCalculator.formatDuration(uiState.durationSeconds), CoachOrange)
                Divider(color = DarkBackground, modifier = Modifier.padding(vertical = 8.dp))
                SummaryStatRow("Avg Pace", "${PaceCalculator.formatPace(uiState.avgPaceSecondsPerKm)}/km", CoachPurpleLight)
                Divider(color = DarkBackground, modifier = Modifier.padding(vertical = 8.dp))
                SummaryStatRow("Calories", "${uiState.calories} kcal", WallAmber)
            }
        }

        // Splits
        if (uiState.splitPaces.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("KM Splits", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    uiState.splitPaces.forEach { (km, pace) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("KM $km", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Text(PaceCalculator.formatPace(pace) + "/km", style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CoachOrange),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text("DONE", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun SummaryStatRow(label: String, value: String, color: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
    }
}
