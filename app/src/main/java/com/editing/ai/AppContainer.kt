package com.editing.ai

import android.content.Context
import com.editing.ai.data.ChatRepository
import com.editing.ai.data.SettingsStore
import com.editing.ai.data.db.AppDatabase

/**
 * Manual dependency container. Keeps the composition root simple and
 * testable without a service locator library.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val database: AppDatabase by lazy { AppDatabase.get(appContext) }

    val settingsStore: SettingsStore by lazy { SettingsStore(appContext) }

    val chatRepository: ChatRepository by lazy {
        ChatRepository(
            chatDao = database.chatDao(),
            settings = settingsStore
        )
    }
}
