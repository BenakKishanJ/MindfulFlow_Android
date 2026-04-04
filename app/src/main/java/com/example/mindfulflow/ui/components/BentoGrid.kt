package com.example.mindfulflow.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mindfulflow.ui.theme.Canvas
import com.example.mindfulflow.ui.theme.MindfulFlowTheme

/**
 * A reusable 2-column bento grid layout with 12dp spacing and vertically scrollable root.
 *
 * Use this as the root layout for all bento-based screens. Place [BentoCard] children directly
 * inside the content lambda. Cards are arranged in rows of 2 with equal weight distribution.
 *
 * @param modifier Modifier applied to the root Column
 * @param content Slot for [BentoCard] children
 */
@Composable
fun BentoGrid(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        content()
    }
}

/**
 * Creates a single row within a [BentoGrid] that holds two cards side by side.
 *
 * @param modifier Modifier applied to the Row
 * @param start The card for the left column (fills half the width)
 * @param end The card for the right column (fills half the width)
 */
@Composable
fun BentoGridRow(
    modifier: Modifier = Modifier,
    start: @Composable () -> Unit,
    end: @Composable () -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            start()
        }
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            end()
        }
    }
}

/**
 * Creates a full-width row within a [BentoGrid] for cards that span both columns.
 *
 * @param modifier Modifier applied to the content
 * @param content The full-width card content
 */
@Composable
fun BentoGridFullRow(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth()
    ) {
        content()
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F7F2)
@Composable
private fun BentoGridPreview() {
    MindfulFlowTheme {
        BentoGrid {
            BentoGridRow(
                start = {
                    BentoCard(isActive = false) {
                        androidx.compose.material3.Text("Card 1")
                    }
                },
                end = {
                    BentoCard(isActive = true) {
                        androidx.compose.material3.Text("Card 2")
                    }
                }
            )
            BentoGridRow(
                start = {
                    BentoCard(isActive = false) {
                        androidx.compose.material3.Text("Card 3")
                    }
                },
                end = {
                    BentoCard(isActive = false) {
                        androidx.compose.material3.Text("Card 4")
                    }
                }
            )
        }
    }
}
