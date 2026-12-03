package com.gyan.rout.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gyan.rout.data.ChatMessage
import com.gyan.rout.data.ChatSession
import com.gyan.rout.data.ChatStore
import com.gyan.rout.data.Pal
import com.gyan.rout.data.PollinationsApi
import com.gyan.rout.data.SettingsStore
import com.gyan.rout.data.autoTitle
import com.gyan.rout.data.palById
import com.gyan.rout.data.routModelById
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

data class RoutUiState(
    val chats: List<ChatSession> = emptyList(),
    val customPals: List<Pal> = emptyList(),
    val userName: String = "",
    val defaultModelId: String = "r1-pro",
    val activePalId: String? = null,
    val generatingSessionId: String? = null,
    val isLoading: Boolean = true
)

class RoutViewModel(application: Application) : AndroidViewModel(application) {

    private val chatStore = ChatStore(application)
    private val settingsStore = SettingsStore(application)

    private val _state = MutableStateFlow(RoutUiState())
    val state: StateFlow<RoutUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val chats = chatStore.loadChats()
            val pals = chatStore.loadCustomPals()
            _state.update { it.copy(chats = chats, customPals = pals) }
            combine(
                settingsStore.userName,
                settingsStore.defaultModelId,
                settingsStore.activePalId
            ) { name, modelId, palId ->
                Triple(name, modelId, palId)
            }.collect { (name, modelId, palId) ->
                _state.update {
                    it.copy(
                        userName = name,
                        defaultModelId = modelId,
                        activePalId = palId,
                        isLoading = false
                    )
                }
            }
        }
    }

    // ---- Chats ----

    /** Creates a new chat with the default model + active Pal, returns its id. */
    fun newChat(): String {
        val id = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val session = ChatSession(
            id = id,
            title = "New chat",
            modelId = _state.value.defaultModelId,
            palId = _state.value.activePalId,
            createdAt = now,
            updatedAt = now
        )
        _state.update { it.copy(chats = listOf(session) + it.chats) }
        persistChats()
        return id
    }

    fun deleteChat(sessionId: String) {
        _state.update { it.copy(chats = it.chats.filterNot { s -> s.id == sessionId }) }
        persistChats()
    }

    fun clearAllChats() {
        viewModelScope.launch {
            chatStore.clearAllChats()
            _state.update { it.copy(chats = emptyList()) }
        }
    }

    // ---- Sending ----

    fun sendMessage(sessionId: String, rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty()) return
        val current = _state.value
        if (current.generatingSessionId != null) return // one reply at a time
        val session = current.chats.firstOrNull { it.id == sessionId } ?: return

        val userMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            role = "user",
            text = text,
            timestamp = System.currentTimeMillis()
        )
        val isFirstMessage = session.messages.isEmpty()
        val updated = session.copy(
            title = if (isFirstMessage) autoTitle(text) else session.title,
            messages = session.messages + userMessage,
            updatedAt = System.currentTimeMillis()
        )
        updateSession(updated)
        _state.update { it.copy(generatingSessionId = sessionId) }

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                val model = routModelById(updated.modelId)
                val pal = palById(updated.palId, current.customPals)
                PollinationsApi.chat(model, pal, updated.messages, text)
            }
            val reply = when (result) {
                is PollinationsApi.ChatResult.Success -> ChatMessage(
                    id = UUID.randomUUID().toString(),
                    role = "assistant",
                    text = result.text,
                    timestamp = System.currentTimeMillis()
                )
                is PollinationsApi.ChatResult.Error -> ChatMessage(
                    id = UUID.randomUUID().toString(),
                    role = "assistant",
                    // Honest failure notice — never a fake answer.
                    text = "⚠️ " + result.message,
                    timestamp = System.currentTimeMillis(),
                    isError = true
                )
            }
            val latest = _state.value.chats.firstOrNull { it.id == sessionId } ?: return@launch
            updateSession(
                latest.copy(
                    messages = latest.messages + reply,
                    updatedAt = System.currentTimeMillis()
                )
            )
            _state.update { it.copy(generatingSessionId = null) }
        }
    }

    /** Drops the last assistant reply and asks again with the same history. */
    fun regenerate(sessionId: String) {
        val current = _state.value
        if (current.generatingSessionId != null) return
        val session = current.chats.firstOrNull { it.id == sessionId } ?: return
        val lastUser = session.messages.lastOrNull { it.role == "user" } ?: return
        val trimmed = session.messages.dropLastWhile { it.role == "assistant" }
        updateSession(session.copy(messages = trimmed, updatedAt = System.currentTimeMillis()))
        _state.update { it.copy(generatingSessionId = sessionId) }

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                val model = routModelById(session.modelId)
                val pal = palById(session.palId, current.customPals)
                PollinationsApi.chat(model, pal, trimmed, lastUser.text)
            }
            val reply = when (result) {
                is PollinationsApi.ChatResult.Success -> ChatMessage(
                    id = UUID.randomUUID().toString(),
                    role = "assistant",
                    text = result.text,
                    timestamp = System.currentTimeMillis()
                )
                is PollinationsApi.ChatResult.Error -> ChatMessage(
                    id = UUID.randomUUID().toString(),
                    role = "assistant",
                    text = "⚠️ " + result.message,
                    timestamp = System.currentTimeMillis(),
                    isError = true
                )
            }
            val latest = _state.value.chats.firstOrNull { it.id == sessionId } ?: return@launch
            updateSession(
                latest.copy(
                    messages = latest.messages + reply,
                    updatedAt = System.currentTimeMillis()
                )
            )
            _state.update { it.copy(generatingSessionId = null) }
        }
    }

    fun setChatModel(sessionId: String, modelId: String) {
        val session = _state.value.chats.firstOrNull { it.id == sessionId } ?: return
        updateSession(session.copy(modelId = modelId, updatedAt = System.currentTimeMillis()))
    }

    // ---- Models / Pals / Settings ----

    fun setDefaultModel(modelId: String) {
        viewModelScope.launch { settingsStore.setDefaultModelId(modelId) }
    }

    fun setUserName(name: String) {
        viewModelScope.launch { settingsStore.setUserName(name) }
    }

    fun setActivePal(palId: String?) {
        viewModelScope.launch { settingsStore.setActivePalId(palId) }
    }

    fun addCustomPal(name: String, personality: String) {
        val cleanName = name.trim()
        val cleanPersonality = personality.trim()
        if (cleanName.isEmpty() || cleanPersonality.isEmpty()) return
        val pal = Pal(
            id = "pal-custom-" + UUID.randomUUID().toString(),
            name = cleanName,
            emoji = "✦",
            description = "Custom Pal — $cleanName",
            personality = cleanPersonality,
            isCustom = true
        )
        val updated = _state.value.customPals + pal
        _state.update { it.copy(customPals = updated) }
        viewModelScope.launch { chatStore.saveCustomPals(updated) }
    }

    fun deleteCustomPal(palId: String) {
        val updated = _state.value.customPals.filterNot { it.id == palId }
        _state.update {
            it.copy(
                customPals = updated,
                activePalId = if (it.activePalId == palId) null else it.activePalId
            )
        }
        viewModelScope.launch {
            chatStore.saveCustomPals(updated)
            if (_state.value.activePalId == palId) settingsStore.setActivePalId(null)
        }
    }

    // ---- Helpers ----

    private fun updateSession(updated: ChatSession) {
        _state.update { state ->
            state.copy(
                chats = state.chats.map { if (it.id == updated.id) updated else it }
                    .sortedByDescending { it.updatedAt }
            )
        }
        persistChats()
    }

    private fun persistChats() {
        val snapshot = _state.value.chats
        viewModelScope.launch { chatStore.saveChats(snapshot) }
    }
}
