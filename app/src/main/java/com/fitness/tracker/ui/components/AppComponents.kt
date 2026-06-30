package com.fitness.tracker.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitness.tracker.ui.AppViewModel
import com.fitness.tracker.ui.theme.PrimaryBlue
import com.fitness.tracker.ui.theme.SurfaceWhite

/**
 * App tabs surfaced in the bottom navigation bar. Each carries an emoji glyph so the
 * app needs no Material icons dependency. Ordering drives on-screen order.
 */
enum class AppTab(val label: String, val emoji: String) {
    Home("Home", "🏠"),
    Progress("Progress", "📋"),
    Activity("Activity", "📅"),
    Workouts("Workouts", "▶️"),
    Diet("Diet", "🍎")
}

/**
 * Modern white bottom navigation bar. The selected tab is enlarged, fully opaque and
 * underlined by a small blue dot; unselected tabs are quiet and faded.
 */
@Composable
fun BottomNavBar(
    selectedTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceWhite,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        shadowElevation = 14.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(70.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppTab.entries.forEach { tab ->
                BottomNavItem(
                    tab = tab,
                    selected = tab == selectedTab,
                    onClick = { onTabSelected(tab) }
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    tab: AppTab,
    selected: Boolean,
    onClick: () -> Unit
) {
    val glyphAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0.45f,
        label = "navItemAlpha"
    )
    val glyphSize by animateFloatAsState(
        targetValue = if (selected) 27f else 23f,
        label = "navItemSize"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .size(width = 52.dp, height = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = tab.emoji,
            fontSize = glyphSize.sp,
            modifier = Modifier.alpha(glyphAlpha)
        )
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (selected) PrimaryBlue else Color.Transparent)
        )
    }
}

/**
 * Circular profile avatar. Tapping it opens a dialog to edit the user's display name,
 * which is persisted via [AppViewModel].
 */
@Composable
fun ProfileAvatar(
    modifier: Modifier = Modifier,
    size: Int = 44
) {
    val vm: AppViewModel = viewModel()
    var showDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Color(0xFFDDE3F5))
            .clickable { showDialog = true },
        contentAlignment = Alignment.Center
    ) {
        Text(text = "👤", fontSize = (size * 0.5).sp)
    }

    if (showDialog) {
        var nameInput by remember { mutableStateOf(vm.userName) }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Edit profile") },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Your name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.updateUserName(nameInput)
                    showDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }
}
