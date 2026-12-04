package com.example.studyzen.ui.screens.support

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.local.entity.MessageEntity
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class ChatUiState(
    val messages: List<MessageEntity> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class ChatViewModel(
    private val repository: ZenSathiRepository,
    val currentUserEmail: String,
    val otherUserEmail: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        loadMessages()
    }

    private fun loadMessages() {
        viewModelScope.launch {
            repository.markMessagesAsRead(currentUserEmail, otherUserEmail)
            repository.getChatHistory(currentUserEmail, otherUserEmail)
                .catch { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message, isLoading = false) }
                .collectLatest { messages ->
                    _uiState.value = _uiState.value.copy(
                        messages = messages,
                        isLoading = false
                    )
                }
        }
    }

    fun sendMessage(content: String) {
        if (content.isBlank()) return
        
        viewModelScope.launch {
            val message = MessageEntity(
                senderEmail = currentUserEmail,
                receiverEmail = otherUserEmail,
                content = content.trim()
            )
            repository.sendMessage(message)
        }
    }
}
