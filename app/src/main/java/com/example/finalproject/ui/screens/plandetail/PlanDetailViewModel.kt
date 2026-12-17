package com.example.finalproject.ui.screens.plandetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.finalproject.StudyPlannerApp
import com.example.finalproject.data.local.entity.QuestionEntity
import com.example.finalproject.data.local.entity.StudyPlanEntity
import com.example.finalproject.data.local.entity.TopicEntity
import com.example.finalproject.data.repository.StudyRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlanDetailViewModel(
    private val planId: Long,
    private val repository: StudyRepository
) : ViewModel() {

    val uiState: StateFlow<PlanDetailUiState?> = combine(
        repository.observePlan(planId),
        repository.observeTopics(planId),
        repository.observeQuestionsForPlan(planId)
    ) { plan, topics, questions ->
        plan?.let { buildUiState(it, topics, questions, today = LocalDate.now().toEpochDay()) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlanDetailUiState()
    )

    fun deletePlan() {
        viewModelScope.launch {
            repository.getPlan(planId)?.let { repository.deletePlan(it) }
        }
    }

    private fun buildUiState(
        plan: StudyPlanEntity,
        topics: List<TopicEntity>,
        questions: List<QuestionEntity>,
        today: Long
    ): PlanDetailUiState {
        val questionsByTopic = questions.groupBy { it.topicId }
        return PlanDetailUiState(
            subject = plan.subject,
            examDate = plan.examDate,
            daysLeft = (plan.examDate - today).toInt(),
            doneTopics = topics.count { it.isDone },
            totalTopics = topics.size,
            days = topics
                .groupBy { it.scheduledDate }
                .map { (date, dayTopics) ->
                    StudyDay(
                        date = date,
                        isToday = date == today,
                        topics = dayTopics.map { it.toStudyTopic(questionsByTopic[it.id].orEmpty()) }
                    )
                }
        )
    }

    private fun TopicEntity.toStudyTopic(questions: List<QuestionEntity>) = StudyTopic(
        topicId = id,
        name = name,
        hasNotes = notes.isNotBlank(),
        questions = questions.map { TopicQuestion(questionId = it.id, text = it.text) }
    )

    companion object {
        fun factory(planId: Long): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as StudyPlannerApp
                PlanDetailViewModel(planId, app.container.studyRepository)
            }
        }
    }
}
