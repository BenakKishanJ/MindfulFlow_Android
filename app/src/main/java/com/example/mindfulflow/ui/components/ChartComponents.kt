package com.example.mindfulflow.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mindfulflow.ui.theme.MindfulFlowTheme
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.columnSeries
import com.patrykandpatrick.vico.compose.cartesian.data.lineSeries
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart

/**
 * A bar chart card for screen time category breakdown.
 *
 * Wraps a Vico column chart in a BentoCard-style container.
 * Chart colors use Vico defaults — custom theming deferred to Phase 12 screen integration.
 *
 * @param entries List of (label, value) pairs for the chart
 * @param modifier Modifier applied to the card
 * @param label Chart title shown at the top
 * @param isActive Whether this card is in the "active/featured" state
 */
@Composable
fun BentoBarChart(
    entries: List<Pair<String, Float>>,
    modifier: Modifier = Modifier,
    label: String = "",
    isActive: Boolean = false
) {
    if (entries.isEmpty()) {
        EmptyStateCardBento(
            title = "No chart data",
            message = "Data will appear after a day of tracking."
        )
        return
    }

    val modelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(entries) {
        modelProducer.runTransaction {
            columnSeries {
                series(entries.map { it.second })
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.secondaryContainer
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (label.isNotEmpty()) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                CartesianChartHost(
                    rememberCartesianChart(
                        rememberColumnCartesianLayer(),
                        startAxis = VerticalAxis.rememberStart(),
                        bottomAxis = HorizontalAxis.rememberBottom(),
                    ),
                    modelProducer,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

/**
 * A line chart card for trends (blink rate, posture score, etc.).
 *
 * Wraps a Vico line chart in a BentoCard-style container.
 * Chart colors use Vico defaults — custom theming deferred to Phase 12 screen integration.
 *
 * @param values List of Y values for the line chart
 * @param modifier Modifier applied to the card
 * @param label Chart title shown at the top
 * @param isActive Whether this card is in the "active/featured" state
 */
@Composable
fun BentoLineChart(
    values: List<Float>,
    modifier: Modifier = Modifier,
    label: String = "",
    isActive: Boolean = false
) {
    if (values.isEmpty()) {
        EmptyStateCardBento(
            title = "No chart data",
            message = "Data will appear after a day of tracking."
        )
        return
    }

    val modelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(values) {
        modelProducer.runTransaction {
            lineSeries {
                series(values)
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.secondaryContainer
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (label.isNotEmpty()) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                CartesianChartHost(
                    rememberCartesianChart(
                        rememberLineCartesianLayer(),
                        startAxis = VerticalAxis.rememberStart(),
                        bottomAxis = HorizontalAxis.rememberBottom(),
                    ),
                    modelProducer,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F7F2)
@Composable
private fun BentoBarChartPreview() {
    MindfulFlowTheme {
        BentoBarChart(
            entries = listOf(
                "Mon" to 3.5f,
                "Tue" to 4.2f,
                "Wed" to 2.8f,
                "Thu" to 5.1f,
                "Fri" to 4.0f,
                "Sat" to 3.2f,
                "Sun" to 2.5f
            ),
            label = "Screen Time (hours)"
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F7F2)
@Composable
private fun BentoLineChartPreview() {
    MindfulFlowTheme {
        BentoLineChart(
            values = listOf(12f, 15f, 11f, 18f, 14f, 16f, 13f),
            label = "Blink Rate (BPM)"
        )
    }
}
