package com.example.finalproject.di

import android.content.Context
import androidx.room.Room
import com.example.finalproject.data.local.AppDatabase
import com.example.finalproject.data.repository.StudyRepository
import com.example.finalproject.data.repository.StudyRepositoryImpl

class AppContainer(context: Context) {

    private val database: AppDatabase = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        "study_planner.db"
    ).build()

    val studyRepository: StudyRepository = StudyRepositoryImpl(database)
}
