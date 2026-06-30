package com.fitness.tracker.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitness.tracker.ui.components.ProfileAvatar
import com.fitness.tracker.ui.theme.DarkText
import com.fitness.tracker.ui.theme.FitnessTrackerTheme
import com.fitness.tracker.ui.theme.GrayText
import com.fitness.tracker.ui.theme.PrimaryBlue
import com.fitness.tracker.ui.theme.PrimaryBlueLight
import com.fitness.tracker.ui.theme.ScreenBackground
import kotlinx.coroutines.delay

/**
 * Activity tab content: a live "time" summary card plus a daily activity line chart.
 */
@Composable
fun ActivityScreen(modifier: Modifier = Modifier) {
    // Live stopwatch that ticks up every second while this tab is visible.
    var elapsed by remember { mutableIntStateOf(5072) } // seed at 01:24:32
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            elapsed += 1
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        ActivityHeader()
        TimeCard(elapsedSeconds = elapsed)
        Spacer(Modifier.height(16.dp))
        MyActivityCard()
    }
}

@Composable
private fun ActivityHeader() {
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
private fun TimeCard(elapsedSeconds: Int) {
    val hours = (elapsedSeconds / 3600).toString().padStart(2, '0')
    val minutes = ((elapsedSeconds % 3600) / 60).toString().padStart(2, '0')
    val seconds = (elapsedSeconds % 60).toString().padStart(2, '0')
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    brush = Brush.linearGradient(
                        listOf(PrimaryBlueLight, PrimaryBlue)
                    )
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Time",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Text(text = "⋮", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(Modifier.height(16.dp))

            // Big time read-out
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TimeUnit(value = hours, label = "Hour")
                TimeColon()
                TimeUnit(value = minutes, label = "Minute")
                TimeColon()
                TimeUnit(value = seconds, label = "Second")
            }

            Spacer(Modifier.height(20.dp))

            // Stat pills
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatPill(emoji = "👟", value = "654", label = "steps")
                StatPill(emoji = "⏰", value = "2,5", label = "Hours")
            }
        }
    }
}

@Composable
private fun TimeUnit(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.85f)
        )
    }
}

@Composable
private fun TimeColon() {
    Text(
        text = ":",
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
private fun StatPill(
    emoji: String,
    value: String,
    label: String
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.25f))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emoji, fontSize = 16.sp)
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(text = label, fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
        }
    }
}

@Composable
private fun MyActivityCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My Activity",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "TODAY",
                        fontSize = 11.sp,
                        color = GrayText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(text = "▾", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GrayText)
                }
            }

            Spacer(Modifier.height(20.dp))

            ActivityLineChart(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("06:00", "12:00", "18:00", "22:00", "02:00").forEach {
                    Text(text = it, fontSize = 10.sp, color = GrayText)
                }
            }
        }
    }
}

/** Smooth line chart drawn with a cubic Bézier path and a soft gradient fill. */
@Composable
private fun ActivityLineChart(modifier: Modifier = Modifier) {
    // Normalized sample points (0f..1f) representing a day's activity
    val points = listOf(0.55f, 0.30f, 0.70f, 0.45f, 0.85f, 0.40f, 0.60f, 0.25f, 0.50f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stepX = w / (points.size - 1)

        fun pointAt(i: Int) = Offset(stepX * i, h - (points[i] * h))

        val linePath = Path().apply {
            val first = pointAt(0)
            moveTo(first.x, first.y)
            for (i in 0 until points.size - 1) {
                val p0 = pointAt(i)
                val p1 = pointAt(i + 1)
                val midX = (p0.x + p1.x) / 2
                cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
            }
        }

        // Gradient fill under the curve
        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                listOf(PrimaryBlueLight.copy(alpha = 0.35f), Color.Transparent)
            )
        )

        // The line itself
        drawPath(
            path = linePath,
            color = PrimaryBlueLight,
            style = Stroke(width = 4.dp.toPx())
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun ActivityScreenPreview() {
    FitnessTrackerTheme {
        ActivityScreen()
    }
}
