package com.example.mindfulflow.ui.components

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindfulflow.MainActivity
import com.example.mindfulflow.R

private val PillBlue = Color(0xFF437F97)
private val PillRed = Color(0xFFd32f2f)

private val wisdomQuotes = listOf(
    "The unexamined phone time is time you'll never get back.",
    "Every moment of distraction is a choice.",
    "You wake in your bed and believe whatever you want to believe.",
    "I show you how deep the rabbit hole goes.",
    "The unexamined life is not worth living. — Socrates"
)

@Composable
fun MatrixInterventionOverlay(
    onContinue: () -> Unit,
    onSeekWisdom: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedQuote = remember { wisdomQuotes.random() }
    val context = LocalContext.current
    var showDisappointment by remember { mutableStateOf(false) }

    if (showDisappointment) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "A moment of wisdom...",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Very well. But remember: every moment of distraction is a choice. The app will open, but the time spent here is time you'll never get back. Use it wisely.",
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(onClick = { showDisappointment = false }) {
                        Text("Go back")
                    }
                    Button(onClick = {
                        showDisappointment = false
                        onContinue()
                    }) {
                        Text("I understand")
                    }
                }
            }
        }
    } else {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "A moment of choice...",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "You're about to enter distraction. Choose wisely.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Image(
                    painter = painterResource(id = R.drawable.intervention_choice),
                    contentDescription = "Blue pill or red pill choice",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Blue Pill: Continue - Stay in the illusion",
                    fontSize = 12.sp,
                    color = PillBlue,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Red Pill: Seek Wisdom - Examine your habit",
                    fontSize = 12.sp,
                    color = PillRed,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "\"$selectedQuote\"",
                    fontSize = 12.sp,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { showDisappointment = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PillBlue,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Blue Pill", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            try {
                                val intent = Intent(context, MainActivity::class.java).apply {
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                                    putExtra("open_screen", "chat")
                                }
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                // Ignore if activity can't be started
                            }
                            onSeekWisdom()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PillRed,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Red Pill", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}