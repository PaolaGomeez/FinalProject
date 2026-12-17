package com.example.finalproject.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.finalproject.data.local.dao.QuestionDao
import com.example.finalproject.data.local.dao.QuizAttemptDao
import com.example.finalproject.data.local.dao.StudyPlanDao
import com.example.finalproject.data.local.dao.TopicDao
import com.example.finalproject.data.local.entity.QuestionEntity
import com.example.finalproject.data.local.entity.QuizAttemptEntity
import com.example.finalproject.data.local.entity.StudyPlanEntity
import com.example.finalproject.data.local.entity.TopicEntity

@Database(
    entities = [
        StudyPlanEntity::class,
        TopicEntity::class,
        QuestionEntity::class,
        QuizAttemptEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studyPlanDao(): StudyPlanDao
    abstract fun topicDao(): TopicDao
    abstract fun questionDao(): QuestionDao
    abstract fun quizAttemptDao(): QuizAttemptDao
}
