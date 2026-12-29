package com.lukeneedham.bar.contacts.ui

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.bar.contacts.ContactDevice
import com.lukeneedham.bar.contacts.ContactKey
import com.lukeneedham.bar.contacts.ContactRepository
import com.lukeneedham.bar.contacts.PickResult
import com.lukeneedham.bar.contacts.SavedContact
import com.lukeneedham.bar.voice.bike.ChatApp
import com.lukeneedham.bar.voice.bike.ChatLauncher
import com.lukeneedham.bar.voice.bike.ChatLink
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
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
        viewModelScope.launch { repository.contacts.collect { show(it) } }
        viewModelScope.launch { refreshFromPhone() }
    }

    /** Reads the name and photo of every saved contact from the phone again, found by number, and keeps what changed. */
    private suspend fun refreshFromPhone() {
        val saved = repository.contacts.first()
        val fresh = device.refresh(saved)
        fresh.filter { it !in saved }.forEach { repository.save(it) }
        // A photo can change in its file with the path staying the same
        photos.clear()
        show(repository.contacts.first())
    }

    private suspend fun show(saved: List<SavedContact>) {
        val items = saved.map { contact ->
            val photo = contact.photoPath?.let { path -> photos.getOrPut(path) { device.photo(path) } }
            val taken = saved.filter { it.number == contact.number && it !== contact }.map { it.app }.toSet()
            ContactItem(contact.number, contact.name, contact.app, photo, taken)
        }
        _uiState.update { it.copy(contacts = items) }
    }

    fun onAddContact() {
        viewModelScope.launch {
            when (val result = device.pick()) {
                is PickResult.Picked -> {
                    repository.save(result.contact)
                    _uiState.update { it.copy(error = null) }
                }
                PickResult.PermissionDenied -> _uiState.update { it.copy(error = ContactsError.PermissionDenied) }
                PickResult.NoCountryCode -> _uiState.update { it.copy(error = ContactsError.NoCountryCode) }
                PickResult.Cancelled -> Unit
            }
        }
    }

    fun onAppChange(key: ContactKey, app: ChatApp) {
        if (_uiState.value.contacts.any { it.key == key.copy(app = app) }) {
            _uiState.update { it.copy(error = ContactsError.AlreadySaved) }
            return
        }
        _uiState.update { it.copy(error = null) }
        viewModelScope.launch { repository.setApp(key, app) }
    }

    fun onChat(key: ContactKey) {
        chats.open(ChatLink(key.app, key.number))
    }

    fun onCall(key: ContactKey) {
        chats.call(ChatLink(key.app, key.number))
    }

    fun onRemove(key: ContactKey) {
        viewModelScope.launch { repository.remove(key) }
    }
}
