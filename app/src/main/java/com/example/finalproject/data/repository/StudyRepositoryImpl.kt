package com.example.finalproject.data.repository

import androidx.room.withTransaction
import com.example.finalproject.data.local.AppDatabase
import com.example.finalproject.data.local.entity.QuestionEntity
import com.example.finalproject.data.local.entity.QuizAttemptEntity
import com.example.finalproject.data.local.entity.StudyPlanEntity
import com.example.finalproject.data.local.entity.TopicEntity
import kotlinx.coroutines.flow.Flow

class StudyRepositoryImpl(private val db: AppDatabase) : StudyRepository {

    private val planDao = db.studyPlanDao()
    private val topicDao = db.topicDao()
    private val questionDao = db.questionDao()
    private val attemptDao = db.quizAttemptDao()

    override fun observePlans(): Flow<List<StudyPlanEntity>> = planDao.observeAll()

    override fun observePlan(planId: Long): Flow<StudyPlanEntity?> = planDao.observeById(planId)

    override suspend fun getPlan(planId: Long): StudyPlanEntity? = planDao.getById(planId)

    override suspend fun createPlan(plan: StudyPlanEntity, topics: List<TopicEntity>): Long =
        db.withTransaction {
            val planId = planDao.insert(plan)
            topicDao.insertAll(topics.map { it.copy(planId = planId) })
            planId
        }

    override suspend fun updatePlan(
        plan: StudyPlanEntity,
        topics: List<TopicEntity>,
        removedTopics: List<TopicEntity>
    ) {
        db.withTransaction {
            planDao.update(plan)
            removedTopics.forEach { topicDao.delete(it) }
            val (newTopics, keptTopics) = topics.partition { it.id == 0L }
            keptTopics.forEach { topicDao.update(it) }
            topicDao.insertAll(newTopics.map { it.copy(planId = plan.id) })
        }
    }

    override suspend fun deletePlan(plan: StudyPlanEntity) = planDao.delete(plan)

    override fun observeAllTopics(): Flow<List<TopicEntity>> = topicDao.observeAll()

    override fun observeTopics(planId: Long): Flow<List<TopicEntity>> = topicDao.observeByPlan(planId)

    override fun observeTopicsForDay(day: Long): Flow<List<TopicEntity>> = topicDao.observeForDay(day)

    override suspend fun getTopic(topicId: Long): TopicEntity? = topicDao.getById(topicId)

    override suspend fun updateTopic(topic: TopicEntity) = topicDao.update(topic)

    override suspend fun deleteTopic(topic: TopicEntity) = topicDao.delete(topic)

    override fun observeQuestionsForPlan(planId: Long): Flow<List<QuestionEntity>> =
        questionDao.observeByPlan(planId)

    override fun observeQuestions(topicId: Long): Flow<List<QuestionEntity>> =
        questionDao.observeByTopic(topicId)

    override suspend fun getQuestions(topicId: Long): List<QuestionEntity> =
        questionDao.getByTopic(topicId)

    override suspend fun getQuestion(questionId: Long): QuestionEntity? =
        questionDao.getById(questionId)

    override suspend fun addQuestion(question: QuestionEntity): Long = questionDao.insert(question)

    override suspend fun updateQuestion(question: QuestionEntity) = questionDao.update(question)

    override suspend fun deleteQuestion(question: QuestionEntity) = questionDao.delete(question)

    override suspend fun saveAttempt(attempt: QuizAttemptEntity): Long = attemptDao.insert(attempt)

    override suspend fun getAttempt(attemptId: Long): QuizAttemptEntity? = attemptDao.getById(attemptId)

    override fun observeAttemptTimes(): Flow<List<Long>> = attemptDao.observeAllTakenAt()
}
