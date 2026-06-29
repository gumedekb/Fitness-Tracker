package com.fitness.tracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitness.tracker.model.Catalog
import com.fitness.tracker.model.LevelDef
import com.fitness.tracker.ui.AppViewModel
import com.fitness.tracker.ui.components.ProfileAvatar
import com.fitness.tracker.ui.theme.CardBlue
import com.fitness.tracker.ui.theme.DarkText
import com.fitness.tracker.ui.theme.FitnessTrackerTheme
import com.fitness.tracker.ui.theme.GrayText
import com.fitness.tracker.ui.theme.PrimaryBlue
import com.fitness.tracker.ui.theme.ScreenBackground

// Visual style for a workout category circle
private data class CategoryStyle(
    val icon: ImageVector,
    val tint: Color,
    val container: Color
)

private val categoryStyles: Map<String, CategoryStyle> = mapOf(
    "Gym" to CategoryStyle(Icons.Rounded.FitnessCenter, Color(0xFF8B5E3C), Color(0xFFF1E2D2)),
    "Yoga" to CategoryStyle(Icons.Rounded.SelfImprovement, Color(0xFFE08A3C), Color(0xFFFBE7D2)),
    "Cardio" to CategoryStyle(Icons.Rounded.DirectionsRun, Color(0xFF5C8A3C), Color(0xFFE2EFD2)),
    "Stretch" to CategoryStyle(Icons.Rounded.AccessibilityNew, Color(0xFFC85C9E), Color(0xFFF7DCEC))
)

/**
 * Home tab: greeting, workout category selector and difficulty presets. Selections are
 * persisted; choosing a level opens the Workouts tab via [onOpenWorkouts].
 */
@Composable
fun HomeScreen(
    onOpenWorkouts: () -> Unit = {},
    modifier: Modifier = Modifier,
    vm: AppViewModel = viewModel()
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        HomeHeader(vm.userName)
        Spacer(Modifier.height(8.dp))
        WorkoutSelectionSection(
            selected = vm.selectedCategory,
            onSelect = vm::selectCategory
        )
        Spacer(Modifier.height(8.dp))
        DifficultyLevelsSection(
            selected = vm.selectedLevel,
            onSelect = { level ->
                vm.selectLevel(level)
                onOpenWorkouts()
            }
        )
    }
}

@Composable
private fun HomeHeader(userName: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Welcome Back",
                fontSize = 15.sp,
                color = GrayText,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = userName,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
        }
        ProfileAvatar()
    }
}

@Composable
private fun WorkoutSelectionSection(selected: String, onSelect: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionTitle(title = "Today's workouts", subtitle = "Select Workout")

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(horizontal = 24.dp)
        ) {
            items(Catalog.categories) { category ->
                WorkoutCircle(
                    name = category,
                    selected = category == selected,
                    onClick = { onSelect(category) }
                )
            }
        }
    }
}

@Composable
private fun WorkoutCircle(name: String, selected: Boolean, onClick: () -> Unit) {
    val style = categoryStyles[name] ?: return
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(style.container)
                .then(
                    if (selected) Modifier.border(3.dp, PrimaryBlue, CircleShape) else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = name,
                tint = style.tint,
                modifier = Modifier.size(34.dp)
            )
        }
        Text(
            text = name,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) PrimaryBlue else DarkText,
            modifier = Modifier.padding(top = 10.dp)
        )
    }
}

@Composable
private fun DifficultyLevelsSection(selected: String, onSelect: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionTitle(title = "Choose Your Level")

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 24.dp)
        ) {
            items(Catalog.levels) { level ->
                DifficultyLevelCard(
                    level = level,
                    selected = level.name == selected,
                    onClick = { onSelect(level.name) }
                )
            }
        }
    }
}

@Composable
private fun DifficultyLevelCard(level: LevelDef, selected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .size(width = 160.dp, height = 170.dp)
            .then(if (selected) Modifier.border(2.dp, PrimaryBlue, RoundedCornerShape(20.dp)) else Modifier)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = CardBlue),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(PrimaryBlue, Color(0xFF8FA3FF)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.FitnessCenter,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column {
                Text(
                    text = level.name,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = GrayText,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(text = level.duration, fontSize = 13.sp, color = GrayText)
                }
            }

            Text(
                text = "${level.exercises} Exercises",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryBlue
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String? = null) {
    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        Text(
            text = title,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                fontSize = 14.sp,
                color = GrayText,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun HomeScreenPreview() {
    FitnessTrackerTheme {
        HomeScreen()
    }
}
