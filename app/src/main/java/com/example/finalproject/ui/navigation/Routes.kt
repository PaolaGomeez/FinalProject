package com.example.finalproject.ui.navigation

import kotlinx.serialization.Serializable

// Type-safe routes for Navigation Compose.
// Each screen is a class and its properties are the screen's arguments.
// Rule: pass only IDs; each screen loads its own data from Room.

// No arguments, so an object is enough.
@Serializable
data object Home

// One form for create and edit: planId == null means "new plan".
@Serializable
data class PlanForm(val planId: Long? = null)

// One plan: topics by day, notes, progress, edit/delete.
@Serializable
data class PlanDetail(val planId: Long)

// One form for add and edit: questionId == null means "new question" for topicId.
@Serializable
data class QuestionForm(val topicId: Long, val questionId: Long? = null)

// Practice one topic: its questions are loaded by topicId.
@Serializable
data class Quiz(val topicId: Long)

// One finished quiz: the attempt row has score, total and topicId.
@Serializable
data class Results(val attemptId: Long)
