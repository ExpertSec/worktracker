package com.workout.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.workout.tracker.ui.screens.*
import com.workout.tracker.ui.theme.*
import com.workout.tracker.viewmodel.TimerViewModel
import com.workout.tracker.viewmodel.WorkoutViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkoutTrackerTheme {
                WorkoutTrackerApp()
            }
        }
    }
}

// ── Navigation routes ─────────────────────────────────────────────────────────

object Routes {
    const val HOME   = "home"
    const val STATS  = "stats"
    const val HISTORY = "history"
    const val ADD    = "add_workout"
    const val ACTIVE = "active_workout"
    const val FINISH = "finish"
}

data class NavItem(val route: String, val label: String, val icon: ImageVector)

val bottomNavItems = listOf(
    NavItem(Routes.HOME,    "Workouts", Icons.Rounded.FitnessCenter),
    NavItem(Routes.STATS,   "Stats",    Icons.Rounded.BarChart),
    NavItem(Routes.HISTORY, "History",  Icons.Rounded.History),
)

// ── App root ──────────────────────────────────────────────────────────────────

@Composable
fun WorkoutTrackerApp() {
    val navController = rememberNavController()
    val workoutVm: WorkoutViewModel = viewModel()
    val timerVm: TimerViewModel     = viewModel()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute      = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(Routes.HOME, Routes.STATS, Routes.HISTORY)
    val showFab       = currentRoute == Routes.HOME

    // FAB animation
    val fabScale = remember { Animatable(0f) }
    LaunchedEffect(currentRoute) {
        if (showFab) {
            fabScale.snapTo(0f)
            fabScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }

    Scaffold(
        containerColor = Background,
        floatingActionButton = {
            if (showFab) {
                FloatingActionButton(
                    onClick          = { navController.navigate(Routes.ADD) },
                    containerColor   = Accent,
                    contentColor     = Color.White,
                    modifier         = Modifier.size((56 * fabScale.value).dp),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add workout", modifier = Modifier.size(28.dp))
                }
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = Surface,
                    tonalElevation = 0.dp,
                    modifier       = Modifier.background(Surface),
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick  = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState    = true
                                }
                            },
                            icon     = { Icon(item.icon, contentDescription = item.label) },
                            label    = { Text(item.label) },
                            colors   = NavigationBarItemDefaults.colors(
                                selectedIconColor   = Accent,
                                selectedTextColor   = Accent,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary,
                                indicatorColor      = Accent.copy(alpha = 0.12f),
                            ),
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController    = navController,
            startDestination = Routes.HOME,
            modifier         = Modifier.padding(padding),
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    vm             = workoutVm,
                    onStartWorkout = { workout ->
                        workoutVm.startWorkout(workout)
                        navController.navigate(Routes.ACTIVE)
                    },
                )
            }
            composable(Routes.STATS) {
                StatsScreen(vm = workoutVm)
            }
            composable(Routes.HISTORY) {
                HistoryScreen(vm = workoutVm)
            }
            composable(Routes.ADD) {
                AddWorkoutScreen(
                    vm     = workoutVm,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.ACTIVE) {
                ActiveWorkoutScreen(
                    vm       = workoutVm,
                    timerVm  = timerVm,
                    onFinish = {
                        navController.navigate(Routes.FINISH) {
                            popUpTo(Routes.ACTIVE) { inclusive = true }
                        }
                    },
                    onCancel = { navController.popBackStack() },
                )
            }
            composable(Routes.FINISH) {
                FinishScreen(
                    vm     = workoutVm,
                    onHome = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                )
            }
        }
    }
}
