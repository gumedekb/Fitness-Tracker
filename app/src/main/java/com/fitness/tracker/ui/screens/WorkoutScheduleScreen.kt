package com.fitness.tracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitness.tracker.model.Catalog
import com.fitness.tracker.model.ExerciseDef
import com.fitness.tracker.ui.AppViewModel
import com.fitness.tracker.ui.components.ProfileAvatar
import com.fitness.tracker.ui.theme.DarkText
import com.fitness.tracker.ui.theme.FitnessTrackerTheme
import com.fitness.tracker.ui.theme.GrayText
import com.fitness.tracker.ui.theme.PrimaryBlue
import com.fitness.tracker.ui.theme.PrimaryBlueDark
import com.fitness.tracker.ui.theme.PrimaryBlueLight
import com.fitness.tracker.ui.theme.ScreenBackground

private data class DayChip(val label: String, val date: Int)

private val weekDays = listOf(
    DayChip("SUN", 30), DayChip("MON", 1), DayChip("TUE", 2), DayChip("WED", 3),
    DayChip("THU", 4), DayChip("FRI", 5), DayChip("SAT", 6)
)

/**
 * Workouts tab: weekday selector, featured "Today's Workout" banner and the exercise
 * list. Tapping the banner or an exercise launches the player via [onStartExercise];
 * the heart toggles a (persisted) favorite.
 */
@Composable
fun WorkoutScheduleScreen(
    onStartExercise: (String) -> Unit = {},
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
        ScheduleHeader()
        WeekStrip(selectedDate = vm.selectedDay, onSelect = vm::selectDay)
        Spacer(Modifier.height(20.dp))
        TodaysWorkoutBanner(
            exerciseCount = Catalog.exercises.size,
            onClick = { Catalog.exercises.firstOrNull()?.let { onStartExercise(it.id) } }
        )
        Spacer(Modifier.height(24.dp))
        ExerciseList(
            onStart = onStartExercise,
            isDone = vm::isExerciseDone,
            isFavorite = vm::isFavorite,
            onToggleFavorite = vm::toggleFavorite
        )
    }
}

@Composable
private fun ScheduleHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Daily Activity",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )
        ProfileAvatar()
    }
}

@Composable
private fun WeekStrip(selectedDate: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        weekDays.forEach { day ->
            val selected = day.date == selectedDate
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onSelect(day.date) }
            ) {
                Text(
                    text = day.label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) PrimaryBlue else GrayText
                )
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (selected) PrimaryBlue else Color(0xFFF0F0F4)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = day.date.toString(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color.White else DarkText
                    )
                }
            }
        }
    }
}

@Composable
private fun TodaysWorkoutBanner(exerciseCount: Int, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .height(150.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(PrimaryBlueDark, PrimaryBlueLight)))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = "🏋️",
            fontSize = 90.sp,
            color = Color.White.copy(alpha = 0.18f),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp)
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White.copy(alpha = 0.25f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = "$exerciseCount Exercises",
                fontSize = 11.sp,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "📅", fontSize = 13.sp)
                Spacer(Modifier.width(6.dp))
                Text(text = "WED", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Today's\nWorkout",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                lineHeight = 30.sp
            )
        }
    }
}

@Composable
private fun ExerciseList(
    onStart: (String) -> Unit,
    isDone: (String) -> Boolean,
    isFavorite: (String) -> Boolean,
    onToggleFavorite: (String) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        Text(
            text = "Exercises",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )
        Spacer(Modifier.height(16.dp))
        Catalog.exercises.forEach { exercise ->
            ExerciseRow(
                exercise = exercise,
                done = isDone(exercise.id),
                favorite = isFavorite(exercise.id),
                onClick = { onStart(exercise.id) },
                onToggleFavorite = { onToggleFavorite(exercise.id) }
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ExerciseRow(
    exercise: ExerciseDef,
    done: Boolean,
    favorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Thumbnail with a "done" overlay
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(listOf(Color(0xFFB9C4D6), Color(0xFF8C99AE)))),
            contentAlignment = Alignment.Center
        ) {
            if (done) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PrimaryBlue.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "✓", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            } else {
                Text(text = "🏋️", fontSize = 26.sp)
            }
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(PrimaryBlueLight.copy(alpha = 0.2f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${exercise.sets} exercises",
                    fontSize = 10.sp,
                    color = PrimaryBlue,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = exercise.name,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
            Spacer(Modifier.height(2.dp))
            Row {
                Text(text = exercise.day, fontSize = 12.sp, color = GrayText)
                Spacer(Modifier.width(12.dp))
                Text(text = "${exercise.durationMins} Mins", fontSize = 12.sp, color = GrayText)
            }
        }

        Text(
            text = if (favorite) "♥" else "♡",
            fontSize = 22.sp,
            color = if (favorite) PrimaryBlue else GrayText,
            modifier = Modifier.clickable(onClick = onToggleFavorite)
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun WorkoutScheduleScreenPreview() {
    FitnessTrackerTheme {
        WorkoutScheduleScreen()
    }
}
