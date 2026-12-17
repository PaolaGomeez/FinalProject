package com.example.finalproject

import android.app.Application
import com.example.finalproject.di.AppContainer

class StudyPlannerApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
