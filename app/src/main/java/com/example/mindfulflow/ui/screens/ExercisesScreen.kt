package com.example.mindfulflow.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun ExercisesScreen() {
    // A Box is a layout that allows you to stack elements or align them easily
    Box(
        modifier = Modifier.fillMaxSize(), // Makes the box fill the whole screen
        contentAlignment = Alignment.Center // Centers everything inside it
    ) {
        Text(text = "Exercises Screen")
    }
}