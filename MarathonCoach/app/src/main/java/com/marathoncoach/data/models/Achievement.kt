package com.marathoncoach.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "achievements")
data class Achievement(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val iconName: String,
    val category: AchievementCategory,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long = 0L,
    val xpReward: Int = 0,
    val requirement: String = "" // human-readable requirement
)

enum class AchievementCategory {
    DISTANCE,       // Milestone distances
    CONSISTENCY,    // Streak-based
    SPEED,          // Pace milestones
    COURAGE,        // Tough run completions, mental challenges
    SOCIAL,         // Sharing / community
    TRAINING,       // Training plan adherence
    RACE            // Race-related
}

// All pre-defined achievements
object Achievements {
    val ALL = listOf(
        // Distance milestones
        Achievement("first_run", "First Step", "Completed your very first run!", "directions_run", AchievementCategory.DISTANCE, xpReward = 50, requirement = "Complete 1 run"),
        Achievement("5k", "5K Club", "Ran 5 kilometers!", "star", AchievementCategory.DISTANCE, xpReward = 100, requirement = "Run 5km in a single run"),
        Achievement("10k", "10K Warrior", "Ran 10 kilometers!", "military_tech", AchievementCategory.DISTANCE, xpReward = 150, requirement = "Run 10km in a single run"),
        Achievement("half_marathon", "Half-Way Hero", "Completed a half marathon distance (21.1km)!", "emoji_events", AchievementCategory.DISTANCE, xpReward = 300, requirement = "Run 21.1km in a single run"),
        Achievement("30k", "30K Breaker", "Conquered 30km — you've beaten the wall!", "local_fire_department", AchievementCategory.DISTANCE, xpReward = 500, requirement = "Run 30km in a single run"),
        Achievement("marathon_distance", "MARATHONER!", "You ran a full 42.195km!", "workspace_premium", AchievementCategory.DISTANCE, xpReward = 1000, requirement = "Run 42.195km in a single run"),
        Achievement("total_100k", "Century Club", "Logged 100km total!", "track_changes", AchievementCategory.DISTANCE, xpReward = 200, requirement = "Log 100km total across all runs"),
        Achievement("total_500k", "Road Warrior", "Logged 500km total!", "route", AchievementCategory.DISTANCE, xpReward = 500, requirement = "Log 500km total across all runs"),

        // Consistency / Streaks
        Achievement("streak_3", "Getting Started", "3 days running streak!", "local_fire_department", AchievementCategory.CONSISTENCY, xpReward = 75, requirement = "Run 3 days in a row"),
        Achievement("streak_7", "Week Warrior", "7 days running streak!", "whatshot", AchievementCategory.CONSISTENCY, xpReward = 150, requirement = "Run 7 days in a row"),
        Achievement("streak_30", "Unstoppable", "30-day running streak!", "bolt", AchievementCategory.CONSISTENCY, xpReward = 400, requirement = "Run 30 days in a row"),
        Achievement("plan_week_1", "Week 1 Done!", "Completed your first training week!", "calendar_today", AchievementCategory.TRAINING, xpReward = 100, requirement = "Complete all workouts in week 1"),
        Achievement("plan_half_way", "Halfway There!", "Completed 10 weeks of your marathon plan!", "flag", AchievementCategory.TRAINING, xpReward = 350, requirement = "Complete 10 weeks of training"),
        Achievement("plan_complete", "Training Champion", "Completed your full marathon training plan!", "emoji_events", AchievementCategory.TRAINING, xpReward = 750, requirement = "Complete all 18 weeks of training"),

        // Courage / Mental
        Achievement("wall_broken", "Wall Breaker", "You ran through the wall — past 30km and kept going!", "psychology", AchievementCategory.COURAGE, xpReward = 500, requirement = "Complete a run over 30km"),
        Achievement("rainy_run", "Rain Dancer", "You ran in the rain. Legendary.", "water_drop", AchievementCategory.COURAGE, xpReward = 100, requirement = "Log a run in adverse conditions"),
        Achievement("bad_day_run", "Rising Above", "You ran on a bad day. That takes real courage.", "self_improvement", AchievementCategory.COURAGE, xpReward = 200, requirement = "Complete a run when mood was 1-2 before starting"),
        Achievement("early_bird", "Dawn Patrol", "Ran before 6am. The world is yours.", "wb_sunny", AchievementCategory.COURAGE, xpReward = 100, requirement = "Complete a run that starts before 6am"),
        Achievement("comeback", "Comeback Kid", "Returned to training after a break. Welcome back!", "refresh", AchievementCategory.COURAGE, xpReward = 150, requirement = "Complete a run after a 7+ day gap"),

        // Speed
        Achievement("sub_6_pace", "Speed Demon", "Ran a km at sub-6 minute pace!", "speed", AchievementCategory.SPEED, xpReward = 200, requirement = "Average pace under 6:00/km for a run"),
        Achievement("sub_5_pace", "Flying Feet", "Ran at sub-5 minute pace!", "rocket_launch", AchievementCategory.SPEED, xpReward = 300, requirement = "Average pace under 5:00/km for a run"),
        Achievement("pr_5k", "5K Personal Best", "New 5K personal record!", "leaderboard", AchievementCategory.SPEED, xpReward = 250, requirement = "Set a new 5K PR"),
        Achievement("pr_10k", "10K Personal Best", "New 10K personal record!", "leaderboard", AchievementCategory.SPEED, xpReward = 300, requirement = "Set a new 10K PR"),
        Achievement("pr_half", "Half Marathon PR", "New half marathon personal record!", "leaderboard", AchievementCategory.SPEED, xpReward = 400, requirement = "Set a new half marathon PR")
    )
}
