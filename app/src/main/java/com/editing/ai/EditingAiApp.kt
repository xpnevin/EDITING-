package com.editing.ai

import android.app.Application

/**
 * Application entry point. Holds the single [AppContainer] so that
 * ViewModels and other components can access app-wide dependencies.
 */
class EditingAiApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
