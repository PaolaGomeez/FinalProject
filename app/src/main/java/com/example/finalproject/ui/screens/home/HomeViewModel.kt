package com.example.finalproject.ui.screens.home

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
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(repository: StudyRepository) : ViewModel() {

    val uiState: StateFlow<HomeUiState?> = combine(
        repository.observePlans(),
        repository.observeAllTopics()
    ) { plans, topics ->
        buildUiState(plans, topics, today = LocalDate.now().toEpochDay())
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    private fun buildUiState(
        plans: List<StudyPlanEntity>,
        topics: List<TopicEntity>,
        today: Long
    ): HomeUiState {
        val plansById = plans.associateBy { it.id }
        val topicsByPlan = topics.groupBy { it.planId }
        return HomeUiState(
            todayTopics = topics
                .filter { it.scheduledDate == today }
                .mapNotNull { topic -> plansById[topic.planId]?.let { topic.toTodayTopic(it, today) } },
            plans = plans
                .sortedBy { it.examDate < today }
                .map { it.toSummary(topicsByPlan[it.id].orEmpty(), today) }
        )
    }

    private fun TopicEntity.toTodayTopic(plan: StudyPlanEntity, today: Long): TodayTopic {
        val firstDay = plan.createdDay()
        return TodayTopic(
            topicId = id,
            planId = plan.id,
            name = name,
            subject = plan.subject,
            dayNumber = (today - firstDay + 1).toInt(),
            totalDays = (plan.examDate - firstDay).toInt()
        )
    }

    private fun StudyPlanEntity.toSummary(topics: List<TopicEntity>, today: Long) = PlanSummary(
        planId = id,
        subject = subject,
        daysLeft = (examDate - today).toInt(),
        progressPercent = if (topics.isEmpty()) 0 else topics.count { it.isDone } * 100 / topics.size
    )

    private fun StudyPlanEntity.createdDay(): Long =
        Instant.ofEpochMilli(createdAt).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as StudyPlannerApp
                HomeViewModel(app.container.studyRepository)
            }
        }
    }
}
