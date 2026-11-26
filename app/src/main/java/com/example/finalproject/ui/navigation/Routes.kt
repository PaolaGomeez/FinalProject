package com.example.finalproject.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object Home

@Serializable
data class PlanForm(val planId: Long? = null)

@Serializable
data class PlanDetail(val planId: Long)

@Serializable
data class QuestionForm(val topicId: Long, val questionId: Long? = null)

@Serializable
data class Quiz(val topicId: Long)

@Serializable
data class Results(val attemptId: Long)
