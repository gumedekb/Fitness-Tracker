package com.fitness.tracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Canvas
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitness.tracker.model.Catalog
import com.fitness.tracker.ui.AppViewModel
import com.fitness.tracker.ui.theme.DarkText
import com.fitness.tracker.ui.theme.FitnessTrackerTheme
import com.fitness.tracker.ui.theme.GrayText
import com.fitness.tracker.ui.theme.PrimaryBlue
import com.fitness.tracker.ui.theme.PrimaryBlueLight
import com.fitness.tracker.ui.theme.ScreenBackground
import kotlinx.coroutines.delay

/**
 * Full-screen workout player with a working countdown timer for the chosen exercise.
 * Finishing the timer (or tapping "Mark as complete") records the exercise as done.
 */
@Composable
fun WorkoutPlayerScreen(
    exerciseId: String,
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier,
    vm: AppViewModel = viewModel()
) {
    val exercise = remember(exerciseId) { Catalog.exerciseById(exerciseId) }
    val totalSeconds = (exercise?.durationMins ?: 24) * 60

    var remaining by remember(exerciseId) { mutableIntStateOf(totalSeconds) }
    var isRunning by remember(exerciseId) { mutableStateOf(true) }

    fun complete() {
        vm.setExerciseDone(exerciseId, true)
        onClose()
    }

    // Tick down once per second while running.
    LaunchedEffect(isRunning, exerciseId) {
        while (isRunning && remaining > 0) {
            delay(1000)
            remaining -= 1
        }
        if (remaining == 0) complete()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleIconButton(glyph = "✕", onClick = onClose)
            CircleIconButton(
                glyph = "↻",
                onClick = {
                    remaining = totalSeconds
                    isRunning = true
                }
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = exercise?.name ?: "Workout",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )

        Spacer(Modifier.weight(1f))

        // Athlete on a mat
        Text(text = "🧍", fontSize = 120.sp)
        Box(
            modifier = Modifier
                .width(150.dp)
                .height(16.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFFE6E9F2))
        )

        Spacer(Modifier.height(40.dp))

        // Play / pause control
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(PrimaryBlueLight, PrimaryBlue)))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { isRunning = !isRunning },
            contentAlignment = Alignment.Center
        ) {
            if (isRunning) {
                // Pause glyph drawn as two bars (no core "Pause" icon exists)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(2) {
                        Box(
                            modifier = Modifier
                                .size(width = 10.dp, height = 34.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color.White)
                        )
                    }
                }
            } else {
                // Play triangle drawn so it stays crisp white
                Canvas(modifier = Modifier.size(40.dp)) {
                    val path = Path().apply {
                        moveTo(size.width * 0.22f, size.height * 0.15f)
                        lineTo(size.width * 0.22f, size.height * 0.85f)
                        lineTo(size.width * 0.86f, size.height * 0.5f)
                        close()
                    }
                    drawPath(path, Color.White)
                }
            }
        }

        Spacer(Modifier.weight(1f))

        // Countdown
        Text(
            text = "Time Left",
            fontSize = 14.sp,
            color = GrayText,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Top
        ) {
            val hours = remaining / 3600
            val minutes = (remaining % 3600) / 60
            val seconds = remaining % 60
            CountdownUnit(value = hours, label = "Hour")
            CountdownColon()
            CountdownUnit(value = minutes, label = "Minute")
            CountdownColon()
            CountdownUnit(value = seconds, label = "Second")
        }

        TextButton(onClick = { complete() }) {
            Text(text = "Mark as complete", color = PrimaryBlue, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun CountdownUnit(value: Int, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(80.dp)
    ) {
        Text(
            text = value.toString().padStart(2, '0'),
            fontSize = 38.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )
        Text(text = label, fontSize = 12.sp, color = GrayText)
    }
}

@Composable
private fun CountdownColon() {
    Text(
        text = ":",
        fontSize = 34.sp,
        fontWeight = FontWeight.Bold,
        color = DarkText,
        modifier = Modifier.padding(top = 2.dp)
    )
}

@Composable
private fun CircleIconButton(
    glyph: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(text = glyph, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DarkText)
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun WorkoutPlayerScreenPreview() {
    FitnessTrackerTheme {
        WorkoutPlayerScreen(exerciseId = "pushups")
    }
}
