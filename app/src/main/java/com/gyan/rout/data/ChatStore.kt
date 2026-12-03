package com.gyan.rout.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Local persistence for chats and custom Pals.
 * Everything lives in the app's private files dir as JSON — no account,
 * no cloud, nothing leaves the device except the chat request itself
 * (sent to the Pollinations text API when the user sends a message).
 */
class ChatStore(context: Context) {

    private val filesDir: File = context.filesDir
    private val chatsFile = File(filesDir, "rout_chats.json")
    private val palsFile = File(filesDir, "rout_custom_pals.json")
    private val mutex = Mutex()

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun loadChats(): List<ChatSession> = withContext(Dispatchers.IO) {
        mutex.withLock { readChatsLocked() }
    }

    suspend fun saveChats(chats: List<ChatSession>) = withContext(Dispatchers.IO) {
        mutex.withLock {
            chatsFile.writeText(json.encodeToString(chats))
        }
    }

    suspend fun loadCustomPals(): List<Pal> = withContext(Dispatchers.IO) {
        mutex.withLock { readPalsLocked() }
    }

    suspend fun saveCustomPals(pals: List<Pal>) = withContext(Dispatchers.IO) {
        mutex.withLock {
            palsFile.writeText(json.encodeToString(pals))
        }
    }

    suspend fun clearAllChats() = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (chatsFile.exists()) chatsFile.delete()
        }
    }

    private fun readChatsLocked(): List<ChatSession> {
        if (!chatsFile.exists()) return emptyList()
        return try {
            val parsed = json.decodeFromString<List<ChatSession>>(chatsFile.readText())
            parsed.sortedByDescending { it.updatedAt }
        } catch (e: Exception) {
            // A corrupt file must never crash the app or wipe history silently.
            emptyList()
        }
    }

    private fun readPalsLocked(): List<Pal> {
        if (!palsFile.exists()) return emptyList()
        return try {
            json.decodeFromString<List<Pal>>(palsFile.readText())
        } catch (e: Exception) {
            emptyList()
        }
    }
}
