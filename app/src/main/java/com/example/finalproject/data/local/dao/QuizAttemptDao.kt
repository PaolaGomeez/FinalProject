package com.example.finalproject.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.finalproject.data.local.entity.QuizAttemptEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizAttemptDao {

    // Quiz: saves the finished quiz and returns its id for the Results route.
    @Insert
    suspend fun insert(attempt: QuizAttemptEntity): Long

    // Results screen.
    @Query("SELECT * FROM quiz_attempts WHERE id = :id")
    suspend fun getById(id: Long): QuizAttemptEntity?

    // Streak: the moment of every attempt, newest first.
    @Query("SELECT takenAt FROM quiz_attempts ORDER BY takenAt DESC")
    fun observeAllTakenAt(): Flow<List<Long>>
}
