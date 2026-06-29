package com.fitness.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.fitness.tracker.ui.components.AppTab
import com.fitness.tracker.ui.components.BottomNavBar
import com.fitness.tracker.ui.screens.ActivityScreen
import com.fitness.tracker.ui.screens.DietScreen
import com.fitness.tracker.ui.screens.HomeScreen
import com.fitness.tracker.ui.screens.ProgressScreen
import com.fitness.tracker.ui.screens.WelcomeScreen
import com.fitness.tracker.ui.screens.WorkoutPlayerScreen
import com.fitness.tracker.ui.screens.WorkoutScheduleScreen
import com.fitness.tracker.ui.theme.FitnessTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FitnessTrackerTheme {
                // Light root surface so the system bar regions never show black.
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FitnessApp()
                }
            }
        }
    }
}

/** Top-level navigation destinations the app can be displaying. */
private sealed interface AppRoute {
    data object Welcome : AppRoute
    data object Main : AppRoute
    data class Player(val exerciseId: String) : AppRoute
}

/**
 * Root composable. Manages navigation between the welcome screen, the tabbed main
 * experience and the full-screen workout player.
 */
@Composable
fun FitnessApp() {
    var route by remember { mutableStateOf<AppRoute>(AppRoute.Welcome) }
    var selectedTab by remember { mutableStateOf(AppTab.Home) }

    when (val current = route) {
        AppRoute.Welcome -> WelcomeScreen(
            onGetStartedClick = { route = AppRoute.Main },
            modifier = Modifier.fillMaxSize()
        )

        is AppRoute.Player -> WorkoutPlayerScreen(
            exerciseId = current.exerciseId,
            onClose = { route = AppRoute.Main },
            modifier = Modifier.fillMaxSize()
        )

        AppRoute.Main -> MainScaffold(
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it },
            onOpenWorkouts = { selectedTab = AppTab.Workouts },
            onStartExercise = { exerciseId -> route = AppRoute.Player(exerciseId) }
        )
    }
}

@Composable
private fun MainScaffold(
    selectedTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    onOpenWorkouts: () -> Unit,
    onStartExercise: (String) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            BottomNavBar(selectedTab = selectedTab, onTabSelected = onTabSelected)
        }
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (selectedTab) {
            AppTab.Home -> HomeScreen(onOpenWorkouts = onOpenWorkouts, modifier = contentModifier)
            AppTab.Progress -> ProgressScreen(modifier = contentModifier)
            AppTab.Activity -> ActivityScreen(modifier = contentModifier)
            AppTab.Workouts -> WorkoutScheduleScreen(onStartExercise = onStartExercise, modifier = contentModifier)
            AppTab.Diet -> DietScreen(modifier = contentModifier)
        }
    }
}
