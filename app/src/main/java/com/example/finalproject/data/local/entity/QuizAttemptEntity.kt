package com.example.finalproject.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// One finished quiz. Used for the Results screen, the daily streak and future progress charts.
@Entity(
    tableName = "quiz_attempts",
    // Fast lookup of "all attempts of topic X".
    indices = [Index("topicId")]
)
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    // Topic that was practiced. Not a foreign key on purpose: attempts must survive when a
    // plan or topic is deleted, so the student doesn't lose the days of their streak.
    val topicId: Long,
    // Number of correct answers.
    val score: Int,
    // Number of questions in the quiz.
    val total: Int,
    // Moment the quiz was finished, in epoch millis. The streak uses the day of this moment.
    val takenAt: Long
)
