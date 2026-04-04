package com.example.mindfulflow.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.mindfulflow.ui.components.BentoGrid
import com.example.mindfulflow.ui.components.BentoGridFullRow
import com.example.mindfulflow.ui.components.BentoGridRow
import com.example.mindfulflow.ui.components.EmptyStateCard
import com.example.mindfulflow.ui.components.QuickLinkCard
import com.example.mindfulflow.ui.theme.MindfulFlowTheme

@Composable
fun EyeHealthScreen() {
    BentoGrid {
        BentoGridFullRow {
            EmptyStateCard(
                title = "Eye Health",
                message = "Your blink rate and eye health data will appear here",
                icon = Icons.Filled.Visibility
            )
        }
        BentoGridRow(
            start = {
                QuickLinkCard(
                    icon = Icons.Filled.Settings,
                    label = "Settings",
                    onClick = { /* TODO: Navigate to settings */ }
                )
            },
            end = {
                QuickLinkCard(
                    icon = Icons.Filled.Visibility,
                    label = "Eye Exercises",
                    onClick = { /* TODO: Navigate to eye exercises */ }
                )
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EyeHealthScreenPreview() {
    MindfulFlowTheme {
        EyeHealthScreen()
    }
}
