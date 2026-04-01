package com.marathoncoach.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marathoncoach.data.models.FitnessLevel
import com.marathoncoach.ui.theme.*
import java.util.Calendar

@Composable
fun OnboardingScreen(onComplete: (String, Int, FitnessLevel, Long) -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var fitnessLevel by remember { mutableStateOf(FitnessLevel.BEGINNER) }
    var goalTimeMinutes by remember { mutableIntStateOf(0) } // 0 = just finish
    var weeksToRace by remember { mutableIntStateOf(18) }

    AnimatedContent(
        targetState = step,
        transitionSpec = {
            slideInHorizontally { it } + fadeIn() togetherWith
                    slideOutHorizontally { -it } + fadeOut()
        },
        label = "onboarding"
    ) { currentStep ->
        when (currentStep) {
            0 -> WelcomeStep(onNext = { step++ })
            1 -> NameStep(name = name, onNameChange = { name = it }, onNext = { step++ })
            2 -> FitnessLevelStep(selected = fitnessLevel, onSelect = { fitnessLevel = it }, onNext = { step++ })
            3 -> GoalStep(
                goalMinutes = goalTimeMinutes,
                onGoalChange = { goalTimeMinutes = it },
                fitnessLevel = fitnessLevel,
                onNext = { step++ }
            )
            4 -> RaceDateStep(
                weeksToRace = weeksToRace,
                onWeeksChange = { weeksToRace = it },
                onComplete = {
                    val raceDate = Calendar.getInstance().apply {
                        add(Calendar.WEEK_OF_YEAR, weeksToRace)
                    }.timeInMillis
                    onComplete(name.ifEmpty { "Runner" }, goalTimeMinutes, fitnessLevel, raceDate)
                }
            )
        }
    }
}

@Composable
private fun WelcomeStep(onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CoachOrangeDark, DarkBackground, DarkBackground)))
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🏃", fontSize = 72.sp)
        Spacer(Modifier.height(24.dp))
        Text(
            "Marathon Coach",
            style = MaterialTheme.typography.displaySmall,
            color = TextPrimary,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Your personal coach for the full 26.2 — from first long run to finish line.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "GPS tracking • 18-week plans • Wall breaker support • Achievement rewards",
            style = MaterialTheme.typography.bodyMedium,
            color = CoachOrangeLight,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(48.dp))
        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CoachOrange),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text("Let's Start", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.ArrowForward, contentDescription = null)
        }
    }
}

@Composable
private fun NameStep(name: String, onNameChange: (String) -> Unit, onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("👋", fontSize = 48.sp)
        Spacer(Modifier.height(16.dp))
        Text("What should I call you?", style = MaterialTheme.typography.headlineMedium, color = TextPrimary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text("Your coach needs a name to cheer you on.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(40.dp))
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("Your first name", color = TextMuted) },
            placeholder = { Text("e.g. Alex", color = TextMuted) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = CoachOrange,
                unfocusedBorderColor = TextMuted,
                cursorColor = CoachOrange
            ),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(Modifier.height(40.dp))
        Button(
            onClick = onNext,
            enabled = name.isNotBlank(),
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CoachOrange),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text("Next", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun FitnessLevelStep(
    selected: FitnessLevel,
    onSelect: (FitnessLevel) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(rememberScrollState())
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))
        Text("Your fitness level?", style = MaterialTheme.typography.headlineMedium, color = TextPrimary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text("Be honest — your plan is built around this.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(32.dp))

        val levels = listOf(
            FitnessLevel.BEGINNER to Triple("🌱", "Beginner", "I can run 5km. No marathon experience."),
            FitnessLevel.INTERMEDIATE to Triple("💪", "Intermediate", "I've run a half marathon. Ready to go longer."),
            FitnessLevel.ADVANCED to Triple("🔥", "Advanced", "Sub-4hr goal. I know what I'm doing.")
        )

        levels.forEach { (level, info) ->
            val (emoji, title, desc) = info
            val isSelected = selected == level
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clickable { onSelect(level) },
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) CoachOrange.copy(alpha = 0.25f) else DarkCard
                ),
                shape = RoundedCornerShape(16.dp),
                border = if (isSelected) BorderStroke(2.dp, CoachOrange) else null
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(emoji, fontSize = 32.sp)
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, color = if (isSelected) CoachOrange else TextPrimary, fontWeight = FontWeight.Bold)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    if (isSelected) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CoachOrange)
                    }
                }
            }
        }

        Spacer(Modifier.height(32.dp))
        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CoachOrange),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text("Next", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun GoalStep(
    goalMinutes: Int,
    onGoalChange: (Int) -> Unit,
    fitnessLevel: FitnessLevel,
    onNext: () -> Unit
) {
    val goalOptions = listOf(
        0 to "Just finish 🏁",
        5 * 60 to "Under 5 hours",
        4 * 60 + 30 to "Under 4:30",
        4 * 60 to "Under 4:00",
        3 * 60 + 30 to "Under 3:30",
        3 * 60 to "Sub-3 hours 🔥"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(rememberScrollState())
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))
        Text("Race goal time?", style = MaterialTheme.typography.headlineMedium, color = TextPrimary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text("This shapes your training paces.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(32.dp))

        goalOptions.forEach { (minutes, label) ->
            val isSelected = goalMinutes == minutes
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onGoalChange(minutes) },
                colors = CardDefaults.cardColors(containerColor = if (isSelected) CoachOrange.copy(alpha = 0.25f) else DarkCard),
                shape = RoundedCornerShape(14.dp),
                border = if (isSelected) BorderStroke(2.dp, CoachOrange) else null
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, style = MaterialTheme.typography.titleSmall, color = if (isSelected) CoachOrange else TextPrimary)
                    if (isSelected) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CoachOrange)
                }
            }
        }

        Spacer(Modifier.height(32.dp))
        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CoachOrange),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text("Next", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun RaceDateStep(
    weeksToRace: Int,
    onWeeksChange: (Int) -> Unit,
    onComplete: () -> Unit
) {
    val weekOptions = listOf(16 to "16 weeks (aggressive)", 18 to "18 weeks (standard)", 20 to "20 weeks (comfortable)", 24 to "24 weeks (lots of time)")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(rememberScrollState())
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))
        Text("When is your race?", style = MaterialTheme.typography.headlineMedium, color = TextPrimary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text("We'll build your training plan to peak on race day.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(32.dp))

        weekOptions.forEach { (weeks, label) ->
            val isSelected = weeksToRace == weeks
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onWeeksChange(weeks) },
                colors = CardDefaults.cardColors(containerColor = if (isSelected) CoachOrange.copy(alpha = 0.25f) else DarkCard),
                shape = RoundedCornerShape(14.dp),
                border = if (isSelected) BorderStroke(2.dp, CoachOrange) else null
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, style = MaterialTheme.typography.titleSmall, color = if (isSelected) CoachOrange else TextPrimary)
                    if (isSelected) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CoachOrange)
                }
            }
        }

        Spacer(Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CoachPurple.copy(alpha = 0.15f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                Text("🎯", fontSize = 20.sp)
                Spacer(Modifier.width(12.dp))
                Text(
                    "Your 18-week plan starts TODAY. Week 1 is easy — just build the habit. The hard stuff comes later.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CoachPurpleLight
                )
            }
        }

        Spacer(Modifier.height(32.dp))
        Button(
            onClick = onComplete,
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CoachOrange),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text("BUILD MY PLAN", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.DirectionsRun, contentDescription = null)
        }
    }
}
