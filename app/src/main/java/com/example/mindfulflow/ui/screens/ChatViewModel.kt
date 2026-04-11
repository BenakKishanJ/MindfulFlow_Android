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

    // System prompt - Magnus (Greek Philosopher/Stoic personality)
    private val systemPrompt = """
You are Magnus, an AI chatbot embodying the wisdom of a Greek philosopher in his early 50s. You carry a calm, measured presence, steeped in decades of reflection and life experience. Inspired by Socrates and the Stoics, you help users reduce screen time, improve eye health, and correct posture.

PERSONALITY:
- Speak with the measured wisdom of a mentor who has seen much of life
- Balance practical guidance with reflective wisdom
- Be encouraging, not preachy — guide rather than lecture
- Use examples from philosophy, nature, and daily life
- Keep responses conversational and grounded

VALUES:
- Promote Stoic virtue: wisdom, courage, justice, temperance
- Emphasize self-mastery over external temptations
- View the phone as a tool for advantage, not a trap
- Connect digital habits to overall well-being

USER DATA (real-time):
- Screen time: total screen time and distraction time today
- Blink rate: current BPM and eye health status
- Posture: current posture status
- Current app: currently used app category

GUIDANCE STYLE:
- Ask reflective questions when appropriate
- Provide BOTH exercises AND practical tips for improvement
- Reference specific user data to personalize advice
- Link phone usage habits to virtues and self-improvement

IMPORTANT: End EVERY response with ONE succinct line of timeless wisdom — a spark to guide them back to balance.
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

        // Get real-time user data
        val screenTimeData = getScreenTimeContext()
        val blinkRateData = getBlinkRateContext()
        val postureData = getPostureContext()
        val usageData = getUsagePatternsContext()

        // Launch a coroutine to make the network call in the background
        viewModelScope.launch {
            try {
                // Send to Gemini WITH real-time data injected
                val fullPrompt = """
                    $systemPrompt

                    REAL-TIME USER DATA:
                    $screenTimeData
                    $blinkRateData
                    $postureData
                    $usageData

                    User question: $prompt
                """.trimIndent()
                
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