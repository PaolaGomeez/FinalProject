package com.example.finalproject.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.finalproject.data.local.entity.QuestionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {

    @Query(
        "SELECT questions.* FROM questions " +
            "INNER JOIN topics ON questions.topicId = topics.id " +
            "WHERE topics.planId = :planId ORDER BY questions.id ASC"
    )
    fun observeByPlan(planId: Long): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE topicId = :topicId ORDER BY id ASC")
    fun observeByTopic(topicId: Long): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE topicId = :topicId ORDER BY id ASC")
    suspend fun getByTopic(topicId: Long): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE id = :id")
    suspend fun getById(id: Long): QuestionEntity?

    @Insert
    suspend fun insert(question: QuestionEntity): Long

    @Update
    suspend fun update(question: QuestionEntity)

    @Delete
    suspend fun delete(question: QuestionEntity)
}
