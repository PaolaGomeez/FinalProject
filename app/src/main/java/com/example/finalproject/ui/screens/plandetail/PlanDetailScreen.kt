package com.example.finalproject.ui.screens.plandetail

import androidx.compose.runtime.Composable
import com.example.finalproject.ui.components.PlaceholderAction
import com.example.finalproject.ui.components.PlaceholderScreen

@Composable
fun PlanDetailScreen(
    planId: Long,
    onEditPlanClick: (planId: Long) -> Unit,
    onAddQuestionClick: (topicId: Long) -> Unit,
    onEditQuestionClick: (topicId: Long, questionId: Long) -> Unit,
    onStartQuizClick: (topicId: Long) -> Unit,
    onBack: () -> Unit
) {
    // Fake topic and question IDs until Room is ready.
    val topicId = 1L
    val questionId = 1L

    PlaceholderScreen(
        title = "Plan Detail",
        details = "planId = $planId",
        actions = listOf(
            PlaceholderAction("Edit plan") { onEditPlanClick(planId) },
            PlaceholderAction("Add question") { onAddQuestionClick(topicId) },
            PlaceholderAction("Edit question 1") { onEditQuestionClick(topicId, questionId) },
            PlaceholderAction("Start quiz") { onStartQuizClick(topicId) },
            PlaceholderAction("Back", onBack)
        )
    )
}
