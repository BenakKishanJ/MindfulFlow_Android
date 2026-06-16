package com.example.mindfulflow.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindfulflow.R
import com.example.mindfulflow.ui.theme.*

// ── Font families ─────────────────────────────────────────────────────────────
private val BricolageGrotesqueEB = FontFamily(Font(R.font.bricolage_grotesque_extrabold, FontWeight.ExtraBold))
private val DMSansBold = FontFamily(Font(R.font.dm_sans_bold, FontWeight.Bold))
private val DMSansRegular = FontFamily(Font(R.font.dm_sans_regular, FontWeight.Normal))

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
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedQuote = remember { wisdomQuotes.random() }
    val context = LocalContext.current
    var showDisappointment by remember { mutableStateOf(false) }

    if (showDisappointment) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(24.dp)
                .border(1.dp, LightBlueAccent.copy(alpha = 0.4f), RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "A moment of wisdom...",
                    fontFamily = BricolageGrotesqueEB,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Very well. But remember: every moment of distraction is a choice. The app will open, but the time spent here is time you'll never get back. Use it wisely.",
                    fontFamily = DMSansRegular,
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(
                        onClick = { showDisappointment = false },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Go back",
                            fontFamily = DMSansBold,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                    Button(
                        onClick = {
                            showDisappointment = false
                            onContinue()
                            onDismiss()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LightBlueAccent,
                            contentColor = Color(0xFF191C1A)
                        )
                    ) {
                        Text(
                            text = "I understand",
                            fontFamily = DMSansBold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    } else {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(24.dp)
                .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "A moment of choice...",
                    fontFamily = BricolageGrotesqueEB,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "You're about to enter distraction. Choose wisely.",
                    fontFamily = DMSansRegular,
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                Image(
                    painter = painterResource(id = R.drawable.intervention_choice),
                    contentDescription = "Blue pill or red pill choice",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp))
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Blue Pill: Continue - Stay in the illusion",
                    fontFamily = DMSansBold,
                    fontSize = 13.sp,
                    color = LightBlueAccent,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Red Pill: Seek Wisdom - Examine your habit",
                    fontFamily = DMSansBold,
                    fontSize = 13.sp,
                    color = DistractionRed,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "\"$selectedQuote\"",
                    fontFamily = DMSansRegular,
                    fontSize = 13.sp,
                    fontStyle = FontStyle.Italic,
                    color = Color.White.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(28.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { showDisappointment = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LightBlueAccent,
                            contentColor = Color(0xFF191C1A) // High contrast text
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                    ) {
                        Text(
                            text = "Blue Pill",
                            fontFamily = DMSansBold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Button(
                        onClick = {
                            onDismiss()
                            onSeekWisdom()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DistractionRed,
                            contentColor = Color(0xFF191C1A) // High contrast text
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                    ) {
                        Text(
                            text = "Red Pill",
                            fontFamily = DMSansBold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}
