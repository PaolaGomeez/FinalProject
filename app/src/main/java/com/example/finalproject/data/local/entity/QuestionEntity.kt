package com.example.finalproject.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// A multiple-choice question belongs to one topic. Deleting the topic deletes its questions (CASCADE).
@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["id"],
            childColumns = ["topicId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("topicId")]
)
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val topicId: Long,
    val text: String,
    // The 4 answer options. Saved as one JSON text column by Converters.
    val options: List<String>,
    // Position (0..3) of the correct answer inside options.
    val correctIndex: Int,
    // Where the question came from. v1 only creates "MANUAL" questions.
    val source: String = "MANUAL"
)
