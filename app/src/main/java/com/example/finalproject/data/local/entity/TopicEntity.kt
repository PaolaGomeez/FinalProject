package com.example.finalproject.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// A topic belongs to one study plan. Deleting the plan deletes its topics (CASCADE).
@Entity(
    tableName = "topics",
    foreignKeys = [
        ForeignKey(
            entity = StudyPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    // Fast lookup of "all topics of plan X".
    indices = [Index("planId")]
)
data class TopicEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: Long,
    val name: String,
    val notes: String = "",
    // Day this topic is scheduled for, as epoch day (same format as StudyPlanEntity.examDate).
    val scheduledDate: Long,
    val isDone: Boolean = false,
    // Best quiz result as a percentage (0..100). null means "not practiced yet".
    val bestScore: Int? = null
)
