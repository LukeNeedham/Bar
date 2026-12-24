package com.lukeneedham.bar.voice.models.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.bar.voice.models.ModelAccount
import com.lukeneedham.bar.voice.models.ModelIds
import com.lukeneedham.bar.voice.models.ModelRepository
import com.lukeneedham.bar.voice.models.ProviderKind
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Adds, edits or deletes one account. [accountId] is null for a new one. Nothing is saved until Save. */
class AccountViewModel(
    private val accountId: String?,
    private val repository: ModelRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AccountUiState(name = ProviderKind.OpenAi.displayName, canSave = true))
    val uiState: StateFlow<AccountUiState> = _uiState.asStateFlow()

    private val _events = Channel<AccountEvent>(Channel.BUFFERED)
    val events: Flow<AccountEvent> = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            val saved = repository.load()
            val account = saved.account(accountId)
            if (account != null) {
                _uiState.value = AccountUiState(
                    isLoaded = true,
                    isNew = false,
                    name = account.name,
                    provider = account.provider,
                    baseUrl = account.baseUrl,
                    apiKey = account.apiKey,
                    modelCount = saved.models.count { it.accountId == account.id },
                    canSave = account.name.isNotBlank(),
                )
            } else {
                _uiState.update { it.copy(isLoaded = true) }
            }
        }
    }

    fun onNameChange(name: String) = change { it.copy(name = name) }

    /** A new provider keeps a name the user typed, and takes the provider's name when the name was still the old provider's. */
    fun onProviderChange(provider: ProviderKind) = change {
        val isDefaultName = it.name.isBlank() || it.name == it.provider.displayName
        it.copy(provider = provider, name = if (isDefaultName) provider.displayName else it.name)
    }

    fun onBaseUrlChange(baseUrl: String) = change { it.copy(baseUrl = baseUrl) }

    fun onApiKeyChange(apiKey: String) = change { it.copy(apiKey = apiKey) }

    fun onToggleKeyShown() = change { it.copy(isKeyShown = !it.isKeyShown) }

    fun onSave() {
        val form = _uiState.value
        if (!form.canSave) return
        viewModelScope.launch {
            val saved = repository.load()
            val id = accountId ?: ModelIds.newId("account")
            repository.save(
                saved.withAccount(
                    ModelAccount(
                        id = id,
                        name = form.name.trim(),
                        provider = form.provider,
                        baseUrl = form.baseUrl.trim(),
                        apiKey = form.apiKey.trim(),
                    ),
                ),
            )
            _events.send(AccountEvent.Done)
        }
    }

    /** Deletes the account and its models. */
    fun onDelete() {
        val id = accountId ?: return
        viewModelScope.launch {
            repository.save(repository.load().withoutAccount(id))
            _events.send(AccountEvent.Done)
        }
    }

    private fun change(transform: (AccountUiState) -> AccountUiState) {
        _uiState.update {
            val changed = transform(it)
            changed.copy(canSave = changed.name.isNotBlank())
        }
    }
}
