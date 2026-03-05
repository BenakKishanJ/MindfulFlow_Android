package com.example.mindfulflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
// New Markdown imports
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor

@Composable
fun ChatbotScreen(viewModel: ChatViewModel = viewModel()) {
    // 1. Collect the messages from the ViewModel
    val messages by viewModel.messages.collectAsState()

    // 2. Keep track of what the user is currently typing
    var inputText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // 3. The Scrollable Chat History
        LazyColumn(
            modifier = Modifier
                .weight(1f) // Pushes the input field to the bottom
                .fillMaxWidth(),
            reverseLayout = true // Starts the list from the bottom
        ) {
            // Reverse the list so the newest messages appear at the bottom
            items(messages.reversed()) { message ->
                ChatBubble(message = message)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 4. The Input Area (Text Field + Send Button)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Ask your wellness coach...") },
                shape = RoundedCornerShape(24.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (inputText.isNotBlank()) {
                        viewModel.sendMessage(inputText)
                        inputText = "" // Clear field after sending
                    }
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send Message"
                )
            }
        }
    }
}

// 5. The custom Chat Bubble with Markdown support
@Composable
fun ChatBubble(message: ChatMessage) {
    val isUser = message.isUser

    // Align user messages to the right, AI messages to the left
    val alignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart

    // Pick colors based on who is speaking
    val bubbleColor = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = alignment
    ) {
        // Replaced standard Text with the multiplatform Markdown component
        Markdown(
            content = message.text,
            colors = markdownColor(
                text = textColor
            ),
            modifier = Modifier
                .background(
                    color = bubbleColor,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(12.dp)
        )
    }
}