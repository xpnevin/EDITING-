package com.editing.ai.data

import com.editing.ai.data.db.ConversationEntity
import com.editing.ai.data.db.ChatDao
import com.editing.ai.data.db.toEntity
import com.editing.ai.data.gemini.GeminiClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Single source of truth for chat data. Reads flow from Room;
 * writes go to Room and, when demo mode is off, to the Gemini API.
 */
class ChatRepository(
    private val chatDao: ChatDao,
    private val settings: SettingsStore,
    private val gemini: GeminiClient = GeminiClient()
) {

    val conversations: Flow<List<ConversationEntity>> = chatDao.observeConversations()

    fun messages(conversationId: Long): Flow<List<ChatMessage>> =
        chatDao.observeMessages(conversationId).map { rows ->
            rows.map { it.toDomain() }
        }

    suspend fun newConversation(title: String = "New chat"): Long =
        chatDao.insertConversation(
            ConversationEntity(
                title = title,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
        )

    suspend fun renameConversation(conversationId: Long, title: String) =
        chatDao.updateTitle(conversationId, title)

    suspend fun deleteConversation(conversationId: Long) =
        chatDao.deleteConversation(conversationId)

    /**
     * Persists the user message, asks the model (or the built-in demo
     * responder), and persists the reply. Returns an error message on
     * failure instead of throwing.
     */
    suspend fun sendMessage(conversationId: Long, text: String): String? {
        val now = System.currentTimeMillis()

        chatDao.insertMessage(ChatMessage(role = MessageRole.USER, text = text).toEntity(conversationId))

        // Give the conversation a real title from its first message.
        val conversation = chatDao.getConversation(conversationId)
        if (conversation?.title == "New chat") {
            chatDao.updateTitle(conversationId, text.take(24))
        }
        chatDao.touchConversation(conversationId, now)

        val reply = if (settings.demoMode || settings.apiKey.isBlank()) {
            demoReply(text)
        } else {
            gemini.generateContent(
                apiKey = settings.apiKey,
                model = settings.model,
                prompt = text
            ).getOrElse { error ->
                chatDao.insertMessage(
                    ChatMessage(
                        role = MessageRole.MODEL,
                        text = "⚠️ $error",
                        timestamp = System.currentTimeMillis()
                    ).toEntity(conversationId)
                )
                chatDao.touchConversation(conversationId, System.currentTimeMillis())
                return "${error.message ?: "Request failed"}"
            }
        }

        chatDao.insertMessage(
            ChatMessage(role = MessageRole.MODEL, text = reply).toEntity(conversationId)
        )
        chatDao.touchConversation(conversationId, System.currentTimeMillis())
        return null
    }

    /**
     * Built-in offline responder so the app is fully usable without a key.
     */
    private fun demoReply(prompt: String): String = buildString {
        append("🤖 Demo mode: you said \"")
        append(prompt.take(120).trim())
        if (prompt.length > 120) append("…")
        append("\".\n\n")
        append("Add a Google Gemini API key in the settings (top-right gear icon) ")
        append("and turn off Demo Mode to get real AI answers.")
    }
}
