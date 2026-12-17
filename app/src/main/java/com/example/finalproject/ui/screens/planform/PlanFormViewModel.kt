package com.example.finalproject.ui.screens.planform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.finalproject.StudyPlannerApp
import com.example.finalproject.data.local.entity.StudyPlanEntity
import com.example.finalproject.data.local.entity.TopicEntity
import com.example.finalproject.data.repository.StudyRepository
import com.example.finalproject.domain.GenerateScheduleUseCase
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val MAX_SUBJECT_LENGTH = 40
private const val DEFAULT_PLAN_COLOR = "#EEF1F6"

class PlanFormViewModel(
    planId: Long?,
    private val repository: StudyRepository,
    private val generateSchedule: GenerateScheduleUseCase = GenerateScheduleUseCase()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlanFormUiState(isEditing = planId != null))
    val uiState: StateFlow<PlanFormUiState> = _uiState.asStateFlow()

    fun onSubjectChange(subject: String) {
        _uiState.update { it.copy(subject = subject, subjectError = validateSubject(subject)) }
    }

    fun onExamDateChange(examDate: Long) {
        val today = LocalDate.now().toEpochDay()
        _uiState.update {
            it.copy(
                examDate = examDate,
                examDateError = validateExamDate(examDate, today),
                daysUntilExam = (examDate - today).toInt().takeIf { days -> days > 0 }
            )
        }
    }

    fun onNewTopicChange(name: String) {
        _uiState.update { it.copy(newTopic = name, topicsError = null) }
    }

    fun onAddTopic() {
        _uiState.update { state ->
            val name = state.newTopic.trim()
            when {
                name.isEmpty() -> state
                state.hasTopic(name) -> state.copy(topicsError = "\"$name\" is already on the list")
                else -> state.copy(topics = state.topics + name, newTopic = "", topicsError = null)
            }
        }
    }

    fun onRemoveTopic(index: Int) {
        _uiState.update { state ->
            val topics = state.topics.filterIndexed { i, _ -> i != index }
            state.copy(
                topics = topics,
                topicsError = if (topics.isEmpty()) "Add at least one topic" else null
            )
        }
    }

    fun save() {
        val state = _uiState.value
        val examDate = state.examDate
        if (!state.canSave || examDate == null) return

        val today = LocalDate.now().toEpochDay()
        val examDateError = validateExamDate(examDate, today)
        if (examDateError != null) {
            _uiState.update { it.copy(examDateError = examDateError, daysUntilExam = null) }
            return
        }

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val names = state.topicsToSave
            val schedule = generateSchedule(names.size, today, examDate)
            repository.createPlan(
                plan = StudyPlanEntity(
                    subject = state.subject.trim(),
                    examDate = examDate,
                    colorHex = DEFAULT_PLAN_COLOR,
                    createdAt = System.currentTimeMillis()
                ),
                topics = names.mapIndexed { index, name ->
                    TopicEntity(planId = 0, name = name, scheduledDate = schedule[index])
                }
            )
            _uiState.update { it.copy(isSaving = false, isSaved = true) }
        }
    }

    private fun validateSubject(subject: String): String? = when {
        subject.isBlank() -> "Enter a subject"
        subject.trim().length > MAX_SUBJECT_LENGTH -> "Use $MAX_SUBJECT_LENGTH characters or fewer"
        else -> null
    }

    private fun validateExamDate(examDate: Long, today: Long): String? =
        if (examDate > today) null else "Choose a future date"

    companion object {
        fun factory(planId: Long?): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as StudyPlannerApp
                PlanFormViewModel(planId, app.container.studyRepository)
            }
        }
    }
}
