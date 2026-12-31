package com.editing.ai.data

/** Role of a chat participant. */
enum class MessageRole {
    USER,
    MODEL
}

/** Domain model for a single chat message. */
data class ChatMessage(
    val id: Long = 0,
    val role: MessageRole,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)
