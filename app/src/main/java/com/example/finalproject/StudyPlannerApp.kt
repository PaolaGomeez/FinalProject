package com.example.finalproject

import android.app.Application
import com.example.finalproject.di.AppContainer

// Created once when the app starts, before any screen. Holds the AppContainer for the whole app.
// ViewModel factories get the repository from here: (application as StudyPlannerApp).container
class StudyPlannerApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
