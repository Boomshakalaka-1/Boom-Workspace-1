package com.marathoncoach.navigation

import androidx.compose.animation.*
import androidx.compose.runtime.Composable
import androidx.navigation.*
import androidx.navigation.compose.*
import com.marathoncoach.ui.screens.*

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object ActiveRun : Screen("active_run")
    object TrainingPlan : Screen("training_plan")
    object Achievements : Screen("achievements")
    object MentalCoach : Screen("mental_coach")
    object Progress : Screen("progress")
}

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route,
        enterTransition = { slideInHorizontally { it / 4 } + fadeIn() },
        exitTransition = { slideOutHorizontally { -it / 4 } + fadeOut() },
        popEnterTransition = { slideInHorizontally { -it / 4 } + fadeIn() },
        popExitTransition = { slideOutHorizontally { it / 4 } + fadeOut() }
    ) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onStartRun = { navController.navigate(Screen.ActiveRun.route) },
                onViewTrainingPlan = { navController.navigate(Screen.TrainingPlan.route) },
                onViewAchievements = { navController.navigate(Screen.Achievements.route) },
                onViewMentalCoach = { navController.navigate(Screen.MentalCoach.route) },
                onViewProgress = { navController.navigate(Screen.Progress.route) }
            )
        }

        composable(Screen.ActiveRun.route) {
            ActiveRunScreen(
                workout = null, // In production: passed via navigation args or shared ViewModel
                onFinish = { navController.popBackStack() }
            )
        }

        composable(Screen.TrainingPlan.route) {
            TrainingPlanScreen(
                onStartRun = { _ -> navController.navigate(Screen.ActiveRun.route) }
            )
        }

        composable(Screen.Achievements.route) {
            AchievementsScreen()
        }

        composable(Screen.MentalCoach.route) {
            MentalCoachScreen()
        }

        composable(Screen.Progress.route) {
            ProgressScreen()
        }
    }
}
