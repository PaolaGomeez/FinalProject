package com.example.finalproject.ui.screens.planform

import androidx.compose.runtime.Composable
import com.example.finalproject.ui.components.PlaceholderAction
import com.example.finalproject.ui.components.PlaceholderScreen

@Composable
fun PlanFormScreen(
    planId: Long?,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    PlaceholderScreen(
        title = if (planId == null) "New plan" else "Edit plan",
        details = "planId = $planId",
        actions = listOf(
            PlaceholderAction("Save", onSaved),
            PlaceholderAction("Back", onBack)
        )
    )
}
