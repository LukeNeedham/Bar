package com.lukeneedham.bar.contacts.ui

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.bar.contacts.ContactDevice
import com.lukeneedham.bar.contacts.ContactRepository
import com.lukeneedham.bar.contacts.PickResult
import com.lukeneedham.bar.voice.bike.ChatApp
import com.lukeneedham.bar.voice.bike.ChatLauncher
import com.lukeneedham.bar.voice.bike.ChatLink
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ContactsViewModel(
    private val repository: ContactRepository,
    private val device: ContactDevice,
    private val chats: ChatLauncher,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactsUiState())
    val uiState: StateFlow<ContactsUiState> = _uiState.asStateFlow()

    private val photos = mutableMapOf<String, ImageBitmap?>()

    init {
        viewModelScope.launch {
            repository.contacts.collect { saved ->
                val items = saved.map { contact ->
                    val photo = contact.photoPath?.let { path -> photos.getOrPut(path) { device.photo(path) } }
                    ContactItem(contact.number, contact.name, contact.app, photo)
                }
                _uiState.update { it.copy(contacts = items) }
            }
        }
    }

    fun onAddContact() {
        viewModelScope.launch {
            when (val result = device.pick()) {
                is PickResult.Picked -> {
                    repository.save(result.contact)
                    _uiState.update { it.copy(permissionDenied = false) }
                }
                PickResult.PermissionDenied -> _uiState.update { it.copy(permissionDenied = true) }
                PickResult.Cancelled -> Unit
            }
        }
    }

    fun onAppChange(number: String, app: ChatApp) {
        viewModelScope.launch { repository.setApp(number, app) }
    }

    fun onChat(number: String) {
        _uiState.value.contacts.firstOrNull { it.number == number }?.let { chats.open(ChatLink(it.app, it.number)) }
    }

    fun onCall(number: String) {
        _uiState.value.contacts.firstOrNull { it.number == number }?.let { chats.call(ChatLink(it.app, it.number)) }
    }

    fun onRemove(number: String) {
        viewModelScope.launch { repository.remove(number) }
    }
}
