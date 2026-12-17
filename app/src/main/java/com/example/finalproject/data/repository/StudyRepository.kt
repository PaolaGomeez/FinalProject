package com.example.finalproject.data.repository

import com.example.finalproject.data.local.entity.QuestionEntity
import com.example.finalproject.data.local.entity.QuizAttemptEntity
import com.example.finalproject.data.local.entity.StudyPlanEntity
import com.example.finalproject.data.local.entity.TopicEntity
import kotlinx.coroutines.flow.Flow

interface StudyRepository {

    fun observePlans(): Flow<List<StudyPlanEntity>>
    fun observePlan(planId: Long): Flow<StudyPlanEntity?>
    suspend fun getPlan(planId: Long): StudyPlanEntity?
    suspend fun createPlan(plan: StudyPlanEntity, topics: List<TopicEntity>): Long
    suspend fun updatePlan(
        plan: StudyPlanEntity,
        topics: List<TopicEntity>,
        removedTopics: List<TopicEntity>
    )
    suspend fun deletePlan(plan: StudyPlanEntity)

    fun observeAllTopics(): Flow<List<TopicEntity>>
    fun observeTopics(planId: Long): Flow<List<TopicEntity>>
    fun observeTopicsForDay(day: Long): Flow<List<TopicEntity>>
    suspend fun getTopic(topicId: Long): TopicEntity?
    suspend fun updateTopic(topic: TopicEntity)
    suspend fun deleteTopic(topic: TopicEntity)

    fun observeQuestionsForPlan(planId: Long): Flow<List<QuestionEntity>>
    fun observeQuestions(topicId: Long): Flow<List<QuestionEntity>>
    suspend fun getQuestions(topicId: Long): List<QuestionEntity>
    suspend fun getQuestion(questionId: Long): QuestionEntity?
    suspend fun addQuestion(question: QuestionEntity): Long
    suspend fun updateQuestion(question: QuestionEntity)
    suspend fun deleteQuestion(question: QuestionEntity)

    suspend fun saveAttempt(attempt: QuizAttemptEntity): Long
    suspend fun getAttempt(attemptId: Long): QuizAttemptEntity?
    fun observeAttemptTimes(): Flow<List<Long>>
}
