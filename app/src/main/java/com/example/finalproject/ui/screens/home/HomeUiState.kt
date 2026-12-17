package com.example.finalproject.ui.screens.home


data class HomeUiState(
    val streakDays: Int = 0,
    val todayTopics: List<TodayTopic> = emptyList(),
    val plans: List<PlanSummary> = emptyList()
)

data class TodayTopic(
    val topicId: Long,
    val planId: Long,
    val name: String,
    val subject: String,
    val dayNumber: Int,
    val totalDays: Int
)

data class PlanSummary(
    val planId: Long,
    val subject: String,
    val daysLeft: Int,
    val progressPercent: Int
)
