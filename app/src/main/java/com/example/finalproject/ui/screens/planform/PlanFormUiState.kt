package com.example.finalproject.ui.screens.planform

data class PlanFormUiState(
    val isEditing: Boolean = false,
    val subject: String = "",
    val subjectError: String? = null,
    val examDate: Long? = null,
    val examDateError: String? = null,
    val daysUntilExam: Int? = null,
    val topics: List<String> = emptyList(),
    val newTopic: String = "",
    val topicsError: String? = null,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false
) {
    val topicsToSave: List<String>
        get() {
            val pending = newTopic.trim()
            return if (pending.isEmpty() || hasTopic(pending)) topics else topics + pending
        }

    val canSave: Boolean
        get() = !isEditing &&
            !isSaving &&
            !isSaved &&
            subject.isNotBlank() &&
            subjectError == null &&
            examDate != null &&
            examDateError == null &&
            topicsToSave.isNotEmpty()

    fun hasTopic(name: String): Boolean = topics.any { it.equals(name, ignoreCase = true) }
}
