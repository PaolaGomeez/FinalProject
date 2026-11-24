package com.example.finalproject.ui.screens.results

import androidx.compose.runtime.Composable
import com.example.finalproject.ui.components.PlaceholderAction
import com.example.finalproject.ui.components.PlaceholderScreen

@Composable
fun ResultsScreen(
    attemptId: Long,
    onBackToPlanClick: () -> Unit,
    onHomeClick: () -> Unit
) {
    PlaceholderScreen(
        title = "Results",
        details = "attemptId = $attemptId",
        actions = listOf(
            PlaceholderAction("Back to plan", onBackToPlanClick),
            PlaceholderAction("Home", onHomeClick)
        )
    )
}
