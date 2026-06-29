package com.fitness.tracker.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitness.tracker.ui.theme.DarkGreen
import com.fitness.tracker.ui.theme.FitnessTrackerTheme
import com.fitness.tracker.ui.theme.LightGreen
import com.fitness.tracker.ui.theme.PrimaryBlue
import com.fitness.tracker.ui.theme.SkyBlue
import com.fitness.tracker.ui.theme.SkyBlueDeep

/**
 * Onboarding welcome screen. Renders a soft illustrated outdoor scene (sun rays,
 * clouds, rolling hills and a runner) with a prominent "Get Started" call to action.
 */
@Composable
fun WelcomeScreen(
    onGetStartedClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(SkyBlue, SkyBlueDeep)
                )
            )
    ) {
        // Illustrated background scene
        WelcomeScene(modifier = Modifier.fillMaxSize())

        // Runner figure sitting on the hills
        Text(
            text = "🏃",
            fontSize = 140.sp,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 80.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(96.dp))

            Text(
                text = "Welcome",
                fontSize = 46.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF11131A)
            )

            Spacer(modifier = Modifier.weight(1f))

            // Get Started CTA
            Button(
                onClick = onGetStartedClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(vertical = 14.dp)
            ) {
                Text(
                    text = "Get Started",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}

/**
 * The decorative scene drawn behind the welcome content: radiating sun rays,
 * fluffy clouds, rolling green hills and a simple running figure.
 */
@Composable
private fun WelcomeScene(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // --- Sun rays radiating from the top ---
        val rayApex = Offset(w * 0.5f, h * 0.05f)
        val rayColor = Color.White.copy(alpha = 0.18f)
        val rayCount = 14
        for (i in 0 until rayCount) {
            rotate(degrees = (360f / rayCount) * i, pivot = rayApex) {
                val path = Path().apply {
                    moveTo(rayApex.x, rayApex.y)
                    lineTo(rayApex.x - w * 0.06f, rayApex.y + h * 1.2f)
                    lineTo(rayApex.x + w * 0.06f, rayApex.y + h * 1.2f)
                    close()
                }
                drawPath(path, color = rayColor)
            }
        }

        // --- Rolling green hills at the bottom ---
        val hillBack = Path().apply {
            moveTo(0f, h * 0.82f)
            cubicTo(w * 0.30f, h * 0.74f, w * 0.65f, h * 0.90f, w, h * 0.80f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(hillBack, color = LightGreen)

        val hillFront = Path().apply {
            moveTo(0f, h * 0.90f)
            cubicTo(w * 0.35f, h * 0.84f, w * 0.70f, h * 0.98f, w, h * 0.88f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(hillFront, color = DarkGreen)

        // --- Clouds ---
        drawCloud(Offset(w * 0.18f, h * 0.30f), w * 0.10f)
        drawCloud(Offset(w * 0.80f, h * 0.22f), w * 0.12f)
        drawCloud(Offset(w * 0.70f, h * 0.48f), w * 0.08f)
    }
}

/** Draws a soft three-lobe cloud centered at [center]. */
private fun DrawScope.drawCloud(center: Offset, radius: Float) {
    val cloudColor = Color.White.copy(alpha = 0.9f)
    drawCircle(cloudColor, radius = radius, center = center)
    drawCircle(cloudColor, radius = radius * 0.75f, center = center + Offset(-radius, radius * 0.2f))
    drawCircle(cloudColor, radius = radius * 0.8f, center = center + Offset(radius, radius * 0.1f))
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun WelcomeScreenPreview() {
    FitnessTrackerTheme {
        WelcomeScreen()
    }
}
