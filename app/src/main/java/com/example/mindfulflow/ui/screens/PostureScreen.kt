package com.example.mindfulflow.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.mindfulflow.ui.components.BentoGrid
import com.example.mindfulflow.ui.components.BentoGridFullRow
import com.example.mindfulflow.ui.components.BentoGridRow
import com.example.mindfulflow.ui.components.EmptyStateCard
import com.example.mindfulflow.ui.components.QuickLinkCard
import com.example.mindfulflow.ui.theme.MindfulFlowTheme

@Composable
fun PostureScreen() {
    BentoGrid {
        BentoGridFullRow {
            EmptyStateCard(
                title = "Posture",
                message = "Your posture analytics will appear here",
                icon = Icons.Filled.Accessibility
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
                    icon = Icons.Filled.Accessibility,
                    label = "Posture Exercises",
                    onClick = { /* TODO: Navigate to posture exercises */ }
                )
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PostureScreenPreview() {
    MindfulFlowTheme {
        PostureScreen()
    }
}
