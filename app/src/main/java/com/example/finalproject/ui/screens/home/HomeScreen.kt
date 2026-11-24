package com.example.finalproject.ui.screens.home

import androidx.compose.runtime.Composable
import com.example.finalproject.ui.components.PlaceholderAction
import com.example.finalproject.ui.components.PlaceholderScreen

@Composable
fun HomeScreen(
    onNewPlanClick: () -> Unit,
    onPlanClick: (planId: Long) -> Unit
) {
    PlaceholderScreen(
        title = "Home",
        details = "Streak, Today topics and study plans will go here.",
        actions = listOf(
            PlaceholderAction("New plan", onNewPlanClick),
            PlaceholderAction("Open plan 1") { onPlanClick(1L) }
        )
    )
}
