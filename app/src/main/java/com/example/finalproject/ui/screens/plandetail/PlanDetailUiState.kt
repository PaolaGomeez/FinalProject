package com.example.finalproject.ui.screens.plandetail

data class PlanDetailUiState(
    val subject: String = "",
    val examDate: Long? = null,
    val daysLeft: Int = 0,
    val doneTopics: Int = 0,
    val totalTopics: Int = 0,
    val days: List<StudyDay> = emptyList()
) {
    val progressPercent: Int
        get() = if (totalTopics == 0) 0 else doneTopics * 100 / totalTopics
}

data class StudyDay(
    val date: Long,
    val isToday: Boolean,
    val topics: List<StudyTopic>
)

data class StudyTopic(
    val topicId: Long,
    val name: String,
    val hasNotes: Boolean,
    val questions: List<TopicQuestion>
)

data class TopicQuestion(
    val questionId: Long,
    val text: String
)
