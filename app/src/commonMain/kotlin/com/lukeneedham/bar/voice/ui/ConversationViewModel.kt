package com.lukeneedham.bar.voice.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.bar.voice.chat.ConversationLog
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Shows the lines of one conversation, which [open] picks: the page knows which one it is for, the ViewModel is made before that. */
class ConversationViewModel(private val log: ConversationLog) : ViewModel() {

    private val _uiState = MutableStateFlow(ConversationUiState())
    val uiState: StateFlow<ConversationUiState> = _uiState.asStateFlow()

    private var openId: Long? = null
    private var collecting: Job? = null

    fun open(conversationId: Long) {
        if (openId == conversationId) return
        openId = conversationId
        collecting?.cancel()
        collecting = viewModelScope.launch {
            log.messages(conversationId).collect { messages ->
                _uiState.update { it.copy(messages = messages.map(MessageItemMapper::toItem)) }
            }
        }
    }

    fun onDelete() {
        val id = openId ?: return
        viewModelScope.launch {
            collecting?.cancel()
            log.delete(id)
            _uiState.update { it.copy(isDeleted = true) }
        }
    }
}
