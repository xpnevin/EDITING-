package com.editing.ai.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.editing.ai.data.ChatMessage
import com.editing.ai.data.MessageRole

/** A single conversation (chat thread). */
@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toTitle(): String = title
}

/** A single message inside a conversation. */
@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entityClass = ConversationEntity::class,
            parentColumns = ["id"],
            childColumns = ["conversationId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class MessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val conversationId: Long,
    val role: String,
    val text: String,
    val createdAt: Long
)

/** Maps [MessageEntity] rows to the domain [ChatMessage] model. */
fun MessageEntity.toDomain(): ChatMessage =
    ChatMessage(
        id = id,
        role = if (role == MessageRole.USER.name) MessageRole.USER else MessageRole.MODEL,
        text = text,
        timestamp = createdAt
    )

/** Maps a domain [ChatMessage] to a database row. */
fun ChatMessage.toEntity(conversationId: Long): MessageEntity =
    MessageEntity(
        id = if (id == 0L) 0 else id,
        conversationId = conversationId,
        role = role.name,
        text = text,
        createdAt = timestamp
    )
