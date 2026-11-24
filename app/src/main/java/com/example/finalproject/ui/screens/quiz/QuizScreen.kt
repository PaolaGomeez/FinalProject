package com.example.finalproject.ui.screens.quiz

import androidx.compose.runtime.Composable
import com.example.finalproject.ui.components.PlaceholderAction
import com.example.finalproject.ui.components.PlaceholderScreen

@Composable
fun QuizScreen(
    topicId: Long,
    onFinished: (attemptId: Long) -> Unit,
    onBack: () -> Unit
) {
    PlaceholderScreen(
        title = "Quiz",
        details = "topicId = $topicId",
        actions = listOf(
            // Fake attempt ID until the quiz saves a real QuizAttemptEntity.
            PlaceholderAction("Finish quiz") { onFinished(1L) },
            PlaceholderAction("Back", onBack)
        )
    )
}
