package com.fitness.tracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitness.tracker.model.Catalog
import com.fitness.tracker.model.MealDef
import com.fitness.tracker.ui.AppViewModel
import com.fitness.tracker.ui.components.ProfileAvatar
import com.fitness.tracker.ui.theme.DarkText
import com.fitness.tracker.ui.theme.FitnessTrackerTheme
import com.fitness.tracker.ui.theme.GrayText
import com.fitness.tracker.ui.theme.PrimaryBlue
import com.fitness.tracker.ui.theme.PrimaryBlueLight
import com.fitness.tracker.ui.theme.ScreenBackground

/**
 * Diet tab: a two-column board of meal cards. Each food item can be checked off as
 * eaten; the state is persisted and feeds the "Meals" ring on the Progress tab.
 */
@Composable
fun DietScreen(
    modifier: Modifier = Modifier,
    vm: AppViewModel = viewModel()
) {
    val headerColors = listOf(PrimaryBlueLight, PrimaryBlue)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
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

        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Catalog.meals.chunked(2).forEachIndexed { rowIndex, rowMeals ->
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    rowMeals.forEachIndexed { colIndex, meal ->
                        val index = rowIndex * 2 + colIndex
                        MealCard(
                            meal = meal,
                            headerColor = headerColors[index % headerColors.size],
                            isEaten = vm::isMealEaten,
                            onToggle = vm::toggleMeal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowMeals.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MealCard(
    meal: MealDef,
    headerColor: Color,
    isEaten: (String) -> Boolean,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(180.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF1F2F6))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerColor)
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
                val key = Catalog.mealItemKey(meal.title, item)
                val eaten = isEaten(key)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggle(key) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (eaten) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(PrimaryBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "✓", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, GrayText, CircleShape)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = item,
                        fontSize = 12.sp,
                        color = if (eaten) GrayText else DarkText,
                        textDecoration = if (eaten) TextDecoration.LineThrough else null,
                        lineHeight = 16.sp
                    )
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
