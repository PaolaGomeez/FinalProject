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

    // Plan Detail: list of questions of one topic (updates after add / edit / swipe-to-delete).
    @Query("SELECT * FROM questions WHERE topicId = :topicId ORDER BY id ASC")
    fun observeByTopic(topicId: Long): Flow<List<QuestionEntity>>

    // Quiz: read once when the quiz starts, so questions don't change mid-quiz.
    @Query("SELECT * FROM questions WHERE topicId = :topicId ORDER BY id ASC")
    suspend fun getByTopic(topicId: Long): List<QuestionEntity>

    // Edit Question form: read once to fill the fields.
    @Query("SELECT * FROM questions WHERE id = :id")
    suspend fun getById(id: Long): QuestionEntity?

    @Insert
    suspend fun insert(question: QuestionEntity): Long

    @Update
    suspend fun update(question: QuestionEntity)

    @Delete
    suspend fun delete(question: QuestionEntity)
}
