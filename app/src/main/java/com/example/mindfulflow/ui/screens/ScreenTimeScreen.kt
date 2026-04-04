package com.example.mindfulflow.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.mindfulflow.ui.components.BentoGrid
import com.example.mindfulflow.ui.components.BentoGridFullRow
import com.example.mindfulflow.ui.components.BentoGridRow
import com.example.mindfulflow.ui.components.EmptyStateCard
import com.example.mindfulflow.ui.components.QuickLinkCard
import com.example.mindfulflow.ui.theme.MindfulFlowTheme

@Composable
fun ScreenTimeScreen(
    navController: NavHostController = rememberNavController()
) {
    BentoGrid {
        BentoGridFullRow {
            EmptyStateCard(
                title = "Screen Time",
                message = "Your screen time analytics will appear here",
                icon = Icons.Filled.AccessTime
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
                    icon = Icons.Filled.AccessTime,
                    label = "History",
                    onClick = { /* TODO: Navigate to history */ }
                )
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ScreenTimeScreenPreview() {
    MindfulFlowTheme {
        ScreenTimeScreen()
    }
}
