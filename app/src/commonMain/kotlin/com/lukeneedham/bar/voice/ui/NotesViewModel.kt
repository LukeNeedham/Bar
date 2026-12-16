package com.lukeneedham.bar.voice.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.bar.voice.notes.ClipboardGateway
import com.lukeneedham.bar.voice.notes.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NotesViewModel(
    private val repository: NoteRepository,
    private val clipboard: ClipboardGateway,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotesUiState())
    val uiState: StateFlow<NotesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.notes.collect { notes ->
                _uiState.update { it.copy(notes = notes.map(NoteItemMapper::toItem)) }
            }
        }
    }

    fun onCopy(id: Long) {
        val note = _uiState.value.notes.firstOrNull { it.id == id } ?: return
        clipboard.copy(note.text)
        _uiState.update { it.copy(copiedId = id) }
    }

    fun onDelete(id: Long) {
        viewModelScope.launch { repository.delete(id) }
    }
}
