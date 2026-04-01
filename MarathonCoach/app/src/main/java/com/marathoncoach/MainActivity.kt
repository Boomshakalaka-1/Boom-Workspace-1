package com.marathoncoach

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.accompanist.permissions.*
import com.marathoncoach.navigation.NavGraph
import com.marathoncoach.navigation.Screen
import com.marathoncoach.ui.theme.*
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalPermissionsApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MarathonCoachTheme {
                val navController = rememberNavController()

                // Request location permissions on launch
                val locationPermissions = rememberMultiplePermissionsState(
                    permissions = buildList {
                        add(Manifest.permission.ACCESS_FINE_LOCATION)
                        add(Manifest.permission.ACCESS_COARSE_LOCATION)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            add(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                )

                LaunchedEffect(Unit) {
                    if (!locationPermissions.allPermissionsGranted) {
                        locationPermissions.launchMultiplePermissionRequest()
                    }
                }

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                val bottomNavItems = listOf(
                    BottomNavItem(Screen.Dashboard.route, Icons.Default.Home, "Home"),
                    BottomNavItem(Screen.TrainingPlan.route, Icons.Default.CalendarMonth, "Plan"),
                    BottomNavItem(Screen.ActiveRun.route, Icons.Default.DirectionsRun, "Run"),
                    BottomNavItem(Screen.MentalCoach.route, Icons.Default.Psychology, "Coach"),
                    BottomNavItem(Screen.Progress.route, Icons.Default.BarChart, "Progress"),
                )

                // Hide bottom nav during active run for immersion
                val isRunScreen = currentDestination?.route == Screen.ActiveRun.route

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DarkBackground),
                    containerColor = DarkBackground,
                    bottomBar = {
                        if (!isRunScreen) {
                            NavigationBar(
                                containerColor = DarkSurface,
                                contentColor = CoachOrange
                            ) {
                                bottomNavItems.forEach { item ->
                                    val isSelected = currentDestination?.hierarchy?.any {
                                        it.route == item.route
                                    } == true

                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = {
                                            navController.navigate(item.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                item.icon,
                                                contentDescription = item.label,
                                                tint = if (isSelected) CoachOrange else TextMuted
                                            )
                                        },
                                        label = {
                                            Text(
                                                item.label,
                                                color = if (isSelected) CoachOrange else TextMuted,
                                                fontSize = 10.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            indicatorColor = CoachOrange.copy(alpha = 0.15f)
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { paddingValues ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {
                        NavGraph(navController = navController)
                    }
                }
            }
        }
    }

    data class BottomNavItem(
        val route: String,
        val icon: ImageVector,
        val label: String
    )
}
