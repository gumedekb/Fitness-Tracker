package com.fitness.tracker.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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

private data class Meal(
    val title: String,
    val headerColor: Color,
    val items: List<String>
)

/**
 * Diet tab content: a two-column board of meal-planning cards.
 */
@Composable
fun DietScreen(modifier: Modifier = Modifier) {
    val meals = listOf(
        Meal("Breakfast", PrimaryBlueLight, listOf("Greek yogurt + berries", "Oatmeal with banana", "Black coffee")),
        Meal("Meal #1", PrimaryBlue, listOf("Handful of almonds", "Green apple")),
        Meal("Lunch", PrimaryBlueLight, listOf("Grilled chicken breast", "Quinoa salad", "Steamed broccoli")),
        Meal("Meal #2", PrimaryBlue, listOf("Protein shake", "Rice cakes")),
        Meal("Dinner", PrimaryBlueLight, listOf("Salmon fillet", "Sweet potato", "Asparagus")),
        Meal("Meal #3", PrimaryBlue, listOf("Cottage cheese", "Mixed nuts"))
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        // Header with profile avatar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.End
        ) {
            ProfileAvatar()
        }

        Text(
            text = "Diet",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Easy meal planning",
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = GrayText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(28.dp))

        // Two-column grid built from chunked rows
        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            meals.chunked(2).forEach { rowMeals ->
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    rowMeals.forEach { meal ->
                        MealCard(meal = meal, modifier = Modifier.weight(1f))
                    }
                    // Keep the grid aligned if a row has a single card
                    if (rowMeals.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MealCard(meal: Meal, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .height(170.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF1F2F6))
    ) {
        // Colored header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(meal.headerColor)
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = meal.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Column(modifier = Modifier.padding(12.dp)) {
            meal.items.forEach { item ->
                Row(modifier = Modifier.padding(vertical = 3.dp)) {
                    Text(text = "•  ", fontSize = 12.sp, color = PrimaryBlue, fontWeight = FontWeight.Bold)
                    Text(text = item, fontSize = 12.sp, color = DarkText, lineHeight = 16.sp)
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun DietScreenPreview() {
    FitnessTrackerTheme {
        DietScreen()
    }
}
