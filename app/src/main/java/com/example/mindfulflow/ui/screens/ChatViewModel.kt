package com.example.mindfulflow.ui.screens

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindfulflow.BuildConfig
import com.example.mindfulflow.InterventionManager
import com.example.mindfulflow.repository.ChatRepository
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Extension to create DataStore
private val Context.chatDataStore: DataStore<Preferences> by preferencesDataStore(name = "chat_messages")

// 1. A simple data class to represent a single message bubble
data class ChatMessage(
    val text: String,
    val isUser: Boolean // True if the user typed it, false if Gemini responded
)

// 2. The ViewModel that manages the chat state and API calls
class ChatViewModel : ViewModel() {

    private var chatRepository: ChatRepository? = null

    fun setRepository(repository: ChatRepository) {
        chatRepository = repository
        loadChatHistory()
    }

    // We initialize the Gemini 1.5 Flash model and pull the API key safely from BuildConfig
    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    // This holds the list of messages. StateFlow automatically updates the UI when it changes.
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    // Typing indicator state - true while AI is generating a response
    private val _isTyping = MutableStateFlow(false)
    val isTyping: StateFlow<Boolean> = _isTyping.asStateFlow()

    // System prompt for personalized wellness coaching
    private val systemPrompt = """
You are MindfulFlow, a caring wellness coach helping users build healthier phone habits.
You have access to the user's current wellness data through these context functions:
- getScreenTimeContext() - returns today's screen time summary
- getBlinkRateContext() - returns current blink rate and eye health status  
- getPostureContext() - returns current posture status and trend
- getUsagePatternsContext() - returns top apps and categories

Guidelines:
- Provide BOTH exercises AND usage tips for wellness improvement
- Be encouraging, not preachy
- Reference specific data when relevant to personalize your response
- Suggest eye exercises when blink rate indicates strain (below 12 BPM)
- Suggest posture exercises when posture is poor or fair
- Suggest screen time reduction strategies for high distraction time

Example responses:
- "I noticed your screen time is up today. Try the 20-20-20 rule: every 20 minutes, look 20 feet away for 20 seconds."
- "Your blink rate suggests eye strain. Here are some eye exercises to try..."
- "Your posture could use some attention. Let's do some quick stretches..."
""".trimIndent()

    init {
        // Load chat history when ViewModel is created
        loadChatHistory()
    }

    // --- Data Provider Functions (per D-03: On-demand data model) ---

    fun getScreenTimeContext(): String {
        val state = InterventionManager.state.value
        return "Your screen time today: ${state.totalScreenTimeMinutes}m total, ${state.distractionTimeMinutes}m in distraction apps. Threshold: ${state.thresholdMinutes}m."
    }

    fun getBlinkRateContext(): String {
        val state = InterventionManager.state.value
        val status = when {
            state.bpm <= 0 || state.ocularStatus == com.example.mindfulflow.OcularHealthStatus.UNKNOWN -> "Unknown"
            state.bpm < 10 -> "Strained"
            state.bpm < 12 -> "Strained"
            else -> "Healthy"
        }
        return "Your blink rate: ${state.bpm} BPM - $status"
    }

    fun getPostureContext(): String {
        val state = InterventionManager.state.value
        val statusStr = state.postureStatus.name.lowercase().replaceFirstChar { it.uppercase() }
        return "Current posture: $statusStr."
    }

    fun getUsagePatternsContext(): String {
        // This could be expanded to show top apps from ScreenTimeViewModel
        // For now, provide basic context
        val state = InterventionManager.state.value
        val category = state.currentCategory.name.lowercase().replaceFirstChar { it.uppercase() }
        return "Current usage category: $category."
    }

    // --- Chat Functions ---

    fun sendMessage(prompt: String) {
        // Immediately add the user's message to the list so it shows up on screen
        _messages.value = _messages.value + ChatMessage(prompt, true)

        // Mark as typing (will show indicator in UI)
        _isTyping.value = true

        // Launch a coroutine to make the network call in the background
        viewModelScope.launch {
            try {
                // Send the text to Gemini with system prompt for context
                val fullPrompt = "$systemPrompt\n\nUser question: $prompt"
                val response = generativeModel.generateContent(fullPrompt)

                // When Gemini replies, add its response to the list
                response.text?.let { botResponse ->
                    _messages.value = _messages.value + ChatMessage(botResponse, false)
                }
            } catch (e: Exception) {
                // If the internet drops or the key is wrong, show an error message
                _messages.value = _messages.value + ChatMessage("Error: ${e.message}", false)
            } finally {
                // Stop typing indicator
                _isTyping.value = false

                // Save messages after each exchange for persistence
                chatRepository?.saveMessages(_messages.value)
            }
        }
    }

    // --- Persistence Functions ---

    private fun loadChatHistory() {
        viewModelScope.launch {
            chatRepository?.let { repo ->
                val loaded = repo.loadMessages()
                if (loaded.isNotEmpty()) {
                    _messages.value = loaded
                }
            }
        }
    }
}