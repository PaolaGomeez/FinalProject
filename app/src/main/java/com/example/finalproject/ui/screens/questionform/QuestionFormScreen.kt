package com.example.finalproject.ui.screens.questionform

import androidx.compose.runtime.Composable
import com.example.finalproject.ui.components.PlaceholderAction
import com.example.finalproject.ui.components.PlaceholderScreen

@Composable
fun QuestionFormScreen(
    topicId: Long,
    questionId: Long?,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    PlaceholderScreen(
        title = if (questionId == null) "New question" else "Edit question",
        details = "topicId = $topicId, questionId = $questionId",
        actions = listOf(
            PlaceholderAction("Save", onSaved),
            PlaceholderAction("Back", onBack)
        )
    )
}
