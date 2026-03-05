package com.example.mindfulflow.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindfulflow.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// 1. A simple data class to represent a single message bubble
data class ChatMessage(
    val text: String,
    val isUser: Boolean // True if the user typed it, false if Gemini responded
)

// 2. The ViewModel that manages the chat state and API calls
class ChatViewModel : ViewModel() {

    // We initialize the Gemini 1.5 Flash model and pull the API key safely from BuildConfig
    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    // This holds the list of messages. StateFlow automatically updates the UI when it changes.
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    fun sendMessage(prompt: String) {
        // Immediately add the user's message to the list so it shows up on screen
        _messages.value = _messages.value + ChatMessage(prompt, true)

        // Launch a coroutine to make the network call in the background
        viewModelScope.launch {
            try {
                // Send the text to Gemini
                val response = generativeModel.generateContent(prompt)

                // When Gemini replies, add its response to the list
                response.text?.let { botResponse ->
                    _messages.value = _messages.value + ChatMessage(botResponse, false)
                }
            } catch (e: Exception) {
                // If the internet drops or the key is wrong, show an error message
                _messages.value = _messages.value + ChatMessage("Error: ${e.message}", false)
            }
        }
    }
}