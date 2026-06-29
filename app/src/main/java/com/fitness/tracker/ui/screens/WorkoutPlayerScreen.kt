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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitness.tracker.ui.theme.DarkText
import com.fitness.tracker.ui.theme.FitnessTrackerTheme
import com.fitness.tracker.ui.theme.GrayText
import com.fitness.tracker.ui.theme.PrimaryBlue
import com.fitness.tracker.ui.theme.PrimaryBlueLight
import com.fitness.tracker.ui.theme.ScreenBackground
import kotlinx.coroutines.delay

/**
 * Full-screen workout player with a working countdown timer that can be paused and resumed.
 */
@Composable
fun WorkoutPlayerScreen(
    totalSeconds: Int = 1472, // 00:24:32
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var remaining by remember { mutableIntStateOf(totalSeconds) }
    var isRunning by remember { mutableStateOf(true) }

    // Tick down once per second while running and time remains.
    LaunchedEffect(isRunning) {
        while (isRunning && remaining > 0) {
            delay(1000)
            remaining -= 1
        }
        if (remaining == 0) isRunning = false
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
            CircleIconButton(icon = Icons.Rounded.Close, onClick = onClose)
            CircleIconButton(icon = Icons.Rounded.Timer, onClick = {})
        }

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

        Spacer(Modifier.height(48.dp))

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
            Icon(
                imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isRunning) "Pause" else "Play",
                tint = Color.White,
                modifier = Modifier.size(44.dp)
            )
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

        Spacer(Modifier.height(48.dp))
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
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = DarkText,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun WorkoutPlayerScreenPreview() {
    FitnessTrackerTheme {
        WorkoutPlayerScreen()
    }
}
