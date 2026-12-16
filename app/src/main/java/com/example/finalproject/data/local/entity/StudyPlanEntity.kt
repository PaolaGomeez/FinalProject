package com.example.finalproject.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// One study plan per subject. Room turns this class into the "study_plans" table.
@Entity(tableName = "study_plans")
data class StudyPlanEntity(
    // 0 means "not saved yet": Room assigns a new id on insert.
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    // Date without time, stored as epoch day (LocalDate.toEpochDay()) to avoid time zone bugs.
    val examDate: Long,
    // Card color as "#RRGGBB".
    val colorHex: String,
    // Exact moment the plan was created, in epoch millis (System.currentTimeMillis()).
    val createdAt: Long
)
