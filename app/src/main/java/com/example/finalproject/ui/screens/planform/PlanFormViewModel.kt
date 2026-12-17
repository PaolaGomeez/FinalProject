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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val MAX_SUBJECT_LENGTH = 40
private const val DEFAULT_PLAN_COLOR = "#EEF1F6"

class PlanFormViewModel(
    private val planId: Long?,
    private val repository: StudyRepository,
    private val generateSchedule: GenerateScheduleUseCase = GenerateScheduleUseCase()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlanFormUiState(isEditing = planId != null))
    val uiState: StateFlow<PlanFormUiState> = _uiState.asStateFlow()

    init {
        if (planId != null) loadPlan(planId)
    }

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
            val subject = state.subject.trim()
            if (planId == null) {
                createPlan(subject, examDate, state.topicsToSave, today)
            } else {
                updatePlan(planId, subject, examDate, state.topicsToSave, today)
            }
            _uiState.update { it.copy(isSaving = false, isSaved = true) }
        }
    }

    private fun loadPlan(planId: Long) {
        viewModelScope.launch {
            val plan = repository.getPlan(planId) ?: return@launch
            val topics = repository.observeTopics(planId).first()
            onSubjectChange(plan.subject)
            onExamDateChange(plan.examDate)
            _uiState.update { state -> state.copy(topics = topics.map { it.name }) }
        }
    }

    private suspend fun createPlan(
        subject: String,
        examDate: Long,
        topicNames: List<String>,
        today: Long
    ) {
        val topics = topicNames.map { TopicEntity(planId = 0, name = it, scheduledDate = today) }
        repository.createPlan(
            plan = StudyPlanEntity(
                subject = subject,
                examDate = examDate,
                colorHex = DEFAULT_PLAN_COLOR,
                createdAt = System.currentTimeMillis()
            ),
            topics = schedulePending(topics, today, examDate)
        )
    }

    private suspend fun updatePlan(
        planId: Long,
        subject: String,
        examDate: Long,
        topicNames: List<String>,
        today: Long
    ) {
        val plan = repository.getPlan(planId) ?: return
        val savedTopics = repository.observeTopics(planId).first()
        val topics = topicNames.map { name ->
            savedTopics.find { it.name.equals(name, ignoreCase = true) }?.copy(name = name)
                ?: TopicEntity(planId = planId, name = name, scheduledDate = today)
        }
        val removedTopics = savedTopics.filter { saved -> topics.none { it.id == saved.id } }
        val scheduleChanged = examDate != plan.examDate ||
            removedTopics.isNotEmpty() ||
            topics.any { it.id == 0L }

        repository.updatePlan(
            plan = plan.copy(subject = subject, examDate = examDate),
            topics = if (scheduleChanged) schedulePending(topics, today, examDate) else topics,
            removedTopics = removedTopics
        )
    }

    private fun schedulePending(
        topics: List<TopicEntity>,
        today: Long,
        examDate: Long
    ): List<TopicEntity> {
        val days = generateSchedule(topics.count { !it.isDone }, today, examDate).iterator()
        return topics.map { if (it.isDone) it else it.copy(scheduledDate = days.next()) }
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
