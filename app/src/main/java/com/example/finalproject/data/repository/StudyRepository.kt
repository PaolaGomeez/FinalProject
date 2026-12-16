package com.example.finalproject.data.repository

import com.example.finalproject.data.local.entity.QuestionEntity
import com.example.finalproject.data.local.entity.QuizAttemptEntity
import com.example.finalproject.data.local.entity.StudyPlanEntity
import com.example.finalproject.data.local.entity.TopicEntity
import kotlinx.coroutines.flow.Flow

// Single entry point to the app's study data for the ViewModels.
// ViewModels depend on this interface, not on Room, so they can be tested with a fake repository.
interface StudyRepository {

    // Study plans
    fun observePlans(): Flow<List<StudyPlanEntity>>
    fun observePlan(planId: Long): Flow<StudyPlanEntity?>
    suspend fun getPlan(planId: Long): StudyPlanEntity?
    // Saves a new plan and its topics together. Returns the new plan id.
    suspend fun createPlan(plan: StudyPlanEntity, topics: List<TopicEntity>): Long
    suspend fun updatePlan(plan: StudyPlanEntity)
    suspend fun deletePlan(plan: StudyPlanEntity)

    // Topics
    fun observeTopics(planId: Long): Flow<List<TopicEntity>>
    fun observeTopicsForDay(day: Long): Flow<List<TopicEntity>>
    suspend fun getTopic(topicId: Long): TopicEntity?
    suspend fun updateTopic(topic: TopicEntity)
    suspend fun deleteTopic(topic: TopicEntity)

    // Questions
    fun observeQuestions(topicId: Long): Flow<List<QuestionEntity>>
    suspend fun getQuestions(topicId: Long): List<QuestionEntity>
    suspend fun getQuestion(questionId: Long): QuestionEntity?
    suspend fun addQuestion(question: QuestionEntity): Long
    suspend fun updateQuestion(question: QuestionEntity)
    suspend fun deleteQuestion(question: QuestionEntity)

    // Quiz attempts
    suspend fun saveAttempt(attempt: QuizAttemptEntity): Long
    suspend fun getAttempt(attemptId: Long): QuizAttemptEntity?
    fun observeAttemptTimes(): Flow<List<Long>>
}
