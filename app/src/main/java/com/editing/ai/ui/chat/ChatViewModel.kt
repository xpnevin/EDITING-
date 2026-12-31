package com.editing.ai.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.editing.ai.data.ChatRepository
import com.editing.ai.data.ChatMessage
import com.editing.ai.data.SettingsStore
import com.editing.ai.data.db.ConversationEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatUiState(
    val conversations: List<ConversationEntity> = emptyList(),
    val selectedId: Long? = null,
    val messages: List<ChatMessage> = emptyList(),
    val isSending: Boolean = false,
    val errorMessage: String? = null,
    val apiKeyConfigured: Boolean = false,
    val demoMode: Boolean = true,
    val model: String = SettingsStore.DEFAULT_MODEL
)

class ChatViewModel(
    private val repository: ChatRepository,
    private val settings: SettingsStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ChatUiState(
            apiKeyConfigured = settings.apiKey.isNotBlank(),
            demoMode = settings.demoMode,
            model = settings.model
        )
    )
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var observingConversation: Long? = null

    init {
        viewModelScope.launch {
            repository.conversations.collect { conversations ->
                _uiState.update { it.copy(conversations = conversations) }
                if (_uiState.value.selectedId == null && conversations.isNotEmpty()) {
                    selectConversation(conversations.first().id)
                }
            }
        }
    }

    fun selectConversation(conversationId: Long) {
        if (observingConversation == conversationId) return
        observingConversation = conversationId
        viewModelScope.launch {
            repository.messages(conversationId).collect { messages ->
                _uiState.update { it.copy(selectedId = conversationId, messages = messages) }
            }
        }
    }

    fun newConversation() {
        viewModelScope.launch {
            val id = repository.newConversation()
            selectConversation(id)
        }
    }

    fun deleteConversation(conversationId: Long) {
        if (_uiState.value.selectedId == conversationId) {
            observingConversation = null
        }
        viewModelScope.launch {
            repository.deleteConversation(conversationId)
        }
    }

    fun sendMessage(text: String) {
        val state = _uiState.value
        val trimmed = text.trim()
        if (trimmed.isEmpty() || state.isSending) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSending = true, errorMessage = null) }
            try {
                val conversationId = state.selectedId
                    ?: repository.newConversation().also { selectConversation(it) }
                val error = repository.sendMessage(conversationId, trimmed)
                _uiState.update {
                    it.copy(isSending = false, errorMessage = error)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSending = false, errorMessage = e.message ?: "Unexpected error")
                }
            }
        }
    }

    fun saveSettings(apiKey: String, model: String, demoMode: Boolean) {
        settings.apiKey = apiKey.trim()
        settings.model = model.trim().ifBlank { SettingsStore.DEFAULT_MODEL }
        settings.demoMode = demoMode
        _uiState.update {
            it.copy(
                apiKeyConfigured = settings.apiKey.isNotBlank(),
                demoMode = demoMode,
                model = settings.model
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    class Factory(
        private val repository: ChatRepository,
        private val settings: SettingsStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
                return ChatViewModel(repository, settings) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
