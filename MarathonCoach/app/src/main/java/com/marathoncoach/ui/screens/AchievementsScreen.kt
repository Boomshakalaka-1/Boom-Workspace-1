package com.marathoncoach.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.marathoncoach.data.models.Achievement
import com.marathoncoach.data.models.AchievementCategory
import com.marathoncoach.ui.theme.*
import com.marathoncoach.viewmodels.AchievementsViewModel

@Composable
fun AchievementsScreen(viewModel: AchievementsViewModel = hiltViewModel()) {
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
                .background(Brush.verticalGradient(listOf(CoachOrangeDark.copy(alpha = 0.8f), DarkBackground)))
                .padding(16.dp)
        ) {
            Column {
                Text(
                    "Achievements",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Black
                )
                Text(
                    "${uiState.unlockedCount}/${uiState.totalCount} unlocked  •  ${uiState.totalXp} XP earned",
                    style = MaterialTheme.typography.bodyMedium,
                    color = XpGold
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { if (uiState.totalCount > 0) uiState.unlockedCount.toFloat() / uiState.totalCount else 0f },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color = XpGold,
                    trackColor = DarkCard
                )
            }
        }

        // Category filter
        val categories = listOf(null) + AchievementCategory.values().toList()
        val labels = mapOf(
            null to "All",
            AchievementCategory.DISTANCE to "Distance",
            AchievementCategory.CONSISTENCY to "Streak",
            AchievementCategory.SPEED to "Speed",
            AchievementCategory.COURAGE to "Courage",
            AchievementCategory.TRAINING to "Training",
            AchievementCategory.RACE to "Race"
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                FilterChip(
                    selected = uiState.selectedCategory == category,
                    onClick = { viewModel.filterByCategory(category) },
                    label = { Text(labels[category] ?: "") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CoachOrange,
                        selectedLabelColor = TextPrimary,
                        containerColor = DarkCard,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        // Recently unlocked
        if (uiState.recentlyUnlocked.isNotEmpty()) {
            Text(
                "Recently Unlocked",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                items(uiState.recentlyUnlocked) { achievement ->
                    RecentAchievementChip(achievement)
                }
            }
        }

        // Grid of all achievements
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(uiState.achievements) { achievement ->
                AchievementCard(achievement = achievement)
            }
        }
    }
}

@Composable
private fun RecentAchievementChip(achievement: Achievement) {
    Surface(
        color = XpGold.copy(alpha = 0.2f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, XpGold.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🏆", fontSize = 16.sp)
            Spacer(Modifier.width(8.dp))
            Text(achievement.title, style = MaterialTheme.typography.labelMedium, color = XpGold, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AchievementCard(achievement: Achievement) {
    val categoryColor = when (achievement.category) {
        AchievementCategory.DISTANCE -> CoachTeal
        AchievementCategory.CONSISTENCY -> WallAmber
        AchievementCategory.SPEED -> WallRed
        AchievementCategory.COURAGE -> CoachPurple
        AchievementCategory.TRAINING -> CoachOrange
        AchievementCategory.RACE -> XpGold
        AchievementCategory.SOCIAL -> CoachGreen
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (achievement.isUnlocked) 1f else 0.45f),
        colors = CardDefaults.cardColors(
            containerColor = if (achievement.isUnlocked)
                categoryColor.copy(alpha = 0.15f)
            else
                DarkCard
        ),
        shape = RoundedCornerShape(16.dp),
        border = if (achievement.isUnlocked) BorderStroke(1.dp, categoryColor.copy(alpha = 0.4f)) else null
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        if (achievement.isUnlocked) categoryColor.copy(alpha = 0.25f)
                        else DarkBackground
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (achievement.isUnlocked) {
                    Text("🏅", fontSize = 28.sp)
                } else {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                achievement.title,
                style = MaterialTheme.typography.labelLarge,
                color = if (achievement.isUnlocked) TextPrimary else TextMuted,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(4.dp))

            Text(
                if (achievement.isUnlocked) achievement.description else achievement.requirement,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
                maxLines = 3
            )

            if (achievement.isUnlocked) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = XpGold.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "+${achievement.xpReward} XP",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = XpGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
