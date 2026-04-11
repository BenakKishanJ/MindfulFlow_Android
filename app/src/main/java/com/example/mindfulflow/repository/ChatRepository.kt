package com.example.mindfulflow.repository

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.mindfulflow.ui.screens.ChatMessage
import kotlinx.coroutines.flow.first

// Extension property to create DataStore instance
private val Context.chatDataStore: DataStore<Preferences> by preferencesDataStore(name = "chat_messages")

/**
 * Repository for managing chat message persistence using DataStore Preferences.
 * Handles saving and loading chat history to survive app restarts.
 * Uses a simple delimiter-based format to avoid serialization dependencies.
 */
class ChatRepository(private val context: Context) {

    companion object {
        private val MESSAGES_KEY = stringPreferencesKey("chat_messages")
        private const val MESSAGE_DELIMITER = "||MSG||"
        private const val FIELD_DELIMITER = "||FIELD||"
    }

    /**
     * Save the list of chat messages to DataStore.
     * Uses simple delimiter-based encoding.
     */
    suspend fun saveMessages(messages: List<ChatMessage>) {
        try {
            val encoded = messages.joinToString(MESSAGE_DELIMITER) { msg ->
                "${msg.text}$FIELD_DELIMITER${msg.isUser}"
            }
            context.chatDataStore.edit { preferences ->
                preferences[MESSAGES_KEY] = encoded
            }
            Log.d("ChatRepository", "Saved ${messages.size} messages")
        } catch (e: Exception) {
            Log.e("ChatRepository", "Failed to save messages: ${e.message}")
        }
    }

    /**
     * Load chat messages from DataStore.
     * Returns empty list if no messages saved or on error.
     */
    suspend fun loadMessages(): List<ChatMessage> {
        return try {
            val preferences = context.chatDataStore.data.first()
            val encoded = preferences[MESSAGES_KEY]
            if (encoded.isNullOrEmpty()) {
                emptyList()
            } else {
                encoded.split(MESSAGE_DELIMITER).mapNotNull { msgStr ->
                    val parts = msgStr.split(FIELD_DELIMITER)
                    if (parts.size == 2) {
                        ChatMessage(text = parts[0], isUser = parts[1].toBoolean())
                    } else null
                }
            }
        } catch (e: Exception) {
            Log.e("ChatRepository", "Failed to load messages: ${e.message}")
            emptyList()
        }
    }

    /**
     * Clear all saved messages.
     */
    suspend fun clearMessages() {
        context.chatDataStore.edit { preferences ->
            preferences.remove(MESSAGES_KEY)
        }
    }
}