package com.example.finalproject.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_plans")
data class StudyPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val examDate: Long,
    val colorHex: String,
    val createdAt: Long
)
