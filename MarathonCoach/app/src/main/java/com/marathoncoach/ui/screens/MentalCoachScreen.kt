package com.marathoncoach.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.marathoncoach.ui.theme.*
import com.marathoncoach.viewmodels.MentalCoachViewModel
import com.marathoncoach.viewmodels.MentalCoachViewModel.BreathingPhase
import com.marathoncoach.viewmodels.MentalCoachViewModel.CrisisType

@Composable
fun MentalCoachScreen(viewModel: MentalCoachViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Daily", "Wall Breaker", "Mindset", "Breathe")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(CoachPurpleDark, DarkBackground)))
                .padding(16.dp)
        ) {
            Column {
                Text(
                    "Mental Coach",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Black
                )
                Text(
                    "The mental game is where marathons are won",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CoachPurpleLight
                )
            }
        }

        // Tab row
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = DarkSurface,
            contentColor = CoachPurple,
            edgePadding = 0.dp
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            title,
                            color = if (selectedTab == index) CoachPurpleLight else TextMuted,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        when (selectedTab) {
            0 -> DailyTab(uiState, viewModel)
            1 -> WallBreakerTab(viewModel)
            2 -> MindsetTab(viewModel)
            3 -> BreathingTab(uiState, viewModel)
        }
    }

    // Crisis support overlay
    if (uiState.showCrisisSupport) {
        CrisisSupportDialog(uiState = uiState, onDismiss = { viewModel.dismissCrisisSupport() })
    }
}

@Composable
private fun DailyTab(
    uiState: MentalCoachViewModel.MentalCoachUiState,
    viewModel: MentalCoachViewModel
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Daily affirmation
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = CoachPurple.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CoachPurple.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "TODAY'S AFFIRMATION",
                            style = MaterialTheme.typography.labelMedium,
                            color = CoachPurpleLight,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        IconButton(onClick = { viewModel.refreshAffirmation() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "New affirmation", tint = CoachPurpleLight)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "\"${uiState.dailyAffirmation}\"",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 28.sp
                    )
                }
            }
        }

        // Crisis buttons
        item {
            Text(
                "I need support with...",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            CrisisButton(
                emoji = "😤",
                label = "I want to quit training",
                description = "Feeling like giving up on the marathon",
                color = WallRed,
                onClick = { viewModel.triggerCrisisSupport(CrisisType.WANT_TO_QUIT) }
            )
        }
        item {
            CrisisButton(
                emoji = "🤕",
                label = "I'm dealing with an injury",
                description = "Pain, setbacks, forced time off",
                color = WallAmber,
                onClick = { viewModel.triggerCrisisSupport(CrisisType.INJURY) }
            )
        }
        item {
            CrisisButton(
                emoji = "📅",
                label = "I missed training",
                description = "Got behind, skipped weeks, lost consistency",
                color = PhaseBase,
                onClick = { viewModel.triggerCrisisSupport(CrisisType.MISSED_TRAINING) }
            )
        }
        item {
            CrisisButton(
                emoji = "😴",
                label = "I have no motivation",
                description = "Can't find the energy or drive",
                color = CoachPurple,
                onClick = { viewModel.triggerCrisisSupport(CrisisType.LOW_MOTIVATION) }
            )
        }
        item {
            CrisisButton(
                emoji = "😰",
                label = "Race anxiety",
                description = "Nervous, scared, doubting myself",
                color = CoachTeal,
                onClick = { viewModel.triggerCrisisSupport(CrisisType.RACE_ANXIETY) }
            )
        }
    }
}

@Composable
private fun CrisisButton(
    emoji: String,
    label: String,
    description: String,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 28.sp)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Text(description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = color)
        }
    }
}

@Composable
private fun WallBreakerTab(viewModel: MentalCoachViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = WallRed.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, WallRed.copy(alpha = 0.4f))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("⚡", fontSize = 28.sp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("The Wall", style = MaterialTheme.typography.titleMedium, color = WallRed, fontWeight = FontWeight.Black)
                        Text(
                            "Around km 30-35, your glycogen depletes and the wall hits. These strategies will carry you through.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        items(viewModel.wallBreakerTips) { tip ->
            TipCard(tip = tip)
        }
    }
}

@Composable
private fun TipCard(tip: MentalCoachViewModel.BreakingTip) {
    val categoryColor = when (tip.category) {
        "psychology" -> CoachPurple
        "strategy" -> CoachTeal
        "nutrition" -> CoachGreen
        "body" -> CoachOrange
        "mindset" -> PhaseBuild
        "recovery" -> PhaseBase
        "taper" -> PhaseTaper
        "race" -> PhaseRaceWeek
        "consistency" -> CoachTeal
        else -> TextSecondary
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(tip.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                Surface(
                    color = categoryColor.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        tip.category.uppercase(),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = categoryColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(tip.content, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, lineHeight = 22.sp)
        }
    }
}

@Composable
private fun MindsetTab(viewModel: MentalCoachViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Training Mindset",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                "The mental skills that separate finishers from starters",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(viewModel.trainingMindsetTips) { tip ->
            TipCard(tip = tip)
        }
    }
}

@Composable
private fun BreathingTab(
    uiState: MentalCoachViewModel.MentalCoachUiState,
    viewModel: MentalCoachViewModel
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(16.dp))
        Text("Box Breathing", style = MaterialTheme.typography.headlineSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
        Text(
            "Used by Navy SEALs and elite athletes to control stress and reset focus",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(Modifier.height(40.dp))

        if (uiState.breathingActive) {
            BreathingVisualizer(phase = uiState.breathingPhase, count = uiState.breathingCount, total = uiState.totalBreathingRounds)
            Spacer(Modifier.height(32.dp))
            OutlinedButton(
                onClick = { viewModel.stopBreathingExercise() },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                border = BorderStroke(1.dp, TextMuted),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Stop")
            }
        } else {
            // Instructions
            val steps = listOf(
                "4 sec" to "Inhale through your nose",
                "4 sec" to "Hold your breath",
                "4 sec" to "Exhale through your mouth",
                "4 sec" to "Rest (empty lungs)"
            )
            steps.forEachIndexed { index, (time, instruction) ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = CoachPurple.copy(alpha = 0.3f),
                        shape = CircleShape,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("${index + 1}", color = CoachPurpleLight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(instruction, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Text(time, style = MaterialTheme.typography.labelMedium, color = CoachPurpleLight)
                    }
                }
            }

            Spacer(Modifier.height(40.dp))

            Button(
                onClick = { viewModel.startBreathingExercise() },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CoachPurple),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Air, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Start 4 Rounds", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(24.dp))
            Text(
                "Do this before a hard run, after a tough training day, or whenever anxiety hits.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BreathingVisualizer(phase: BreathingPhase, count: Int, total: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "breathing")
    val scale by infiniteTransition.animateFloat(
        initialValue = if (phase == BreathingPhase.INHALE) 0.6f else 1.0f,
        targetValue = if (phase == BreathingPhase.INHALE) 1.0f else 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val phaseLabel = when (phase) {
        BreathingPhase.INHALE -> "Inhale"
        BreathingPhase.HOLD -> "Hold"
        BreathingPhase.EXHALE -> "Exhale"
        BreathingPhase.REST -> "Rest"
    }
    val phaseColor = when (phase) {
        BreathingPhase.INHALE -> CoachTeal
        BreathingPhase.HOLD -> CoachOrange
        BreathingPhase.EXHALE -> CoachPurpleLight
        BreathingPhase.REST -> TextSecondary
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size((140 * scale).dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(listOf(phaseColor.copy(alpha = 0.6f), phaseColor.copy(alpha = 0.1f)))
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(phaseLabel, style = MaterialTheme.typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(24.dp))
        Text("Round $count of $total", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(total) { i ->
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (i < count) phaseColor else DarkCard)
                )
            }
        }
    }
}

@Composable
private fun CrisisSupportDialog(
    uiState: MentalCoachViewModel.MentalCoachUiState,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkCard,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🧠", fontSize = 24.sp)
                Spacer(Modifier.width(8.dp))
                Text("Your Coach Is Here", color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column {
                Text(
                    uiState.currentCrisisResponse,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary,
                    lineHeight = 26.sp
                )
                Spacer(Modifier.height(16.dp))
                Surface(
                    color = CoachPurple.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "Remember: every single marathon runner has felt what you're feeling right now.",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = CoachPurpleLight
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CoachPurple)
            ) { Text("Thank you", fontWeight = FontWeight.Bold) }
        }
    )
}
