package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily
import kotlinx.coroutines.delay

@Composable
fun PkBattleModal(
    isHindi: Boolean,
    teamAName: String,
    teamBName: String,
    onDismiss: () -> Unit,
    onPostEvent: (String) -> Unit
) {
    val fontFamily = brandFontFamily(isHindi)
    val safeTeamA = teamAName.ifBlank { "P R Saini" }
    val safeTeamB = teamBName.ifBlank { "Guest User" }

    var scoreA by remember { mutableIntStateOf(0) }
    var scoreB by remember { mutableIntStateOf(0) }
    var pkTimeSeconds by remember { mutableIntStateOf(300) } // 5 minutes
    var isRunning by remember { mutableStateOf(false) }
    var resultText by remember { mutableStateOf("") }

    fun finishBattle() {
        isRunning = false
        resultText = when {
            scoreA > scoreB -> "TEAM A JEET GAYI JI! $safeTeamA WINNER!"
            scoreB > scoreA -> "TEAM B JEET GAYI JI! $safeTeamB WINNER!"
            else -> "DRAW HO GAYA JI!"
        }
        onPostEvent("PK Result: $resultText ($scoreA - $scoreB)")
    }

    LaunchedEffect(isRunning) {
        if (isRunning) {
            while (pkTimeSeconds > 0 && isRunning) {
                delay(1000L)
                pkTimeSeconds -= 1
            }
            if (isRunning && pkTimeSeconds <= 0) {
                finishBattle()
            }
        }
    }

    val total = scoreA + scoreB
    val targetFraction = if (total > 0) {
        (scoreA.toFloat() / total.toFloat()).coerceIn(0.05f, 0.95f)
    } else {
        0.5f
    }
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "pk_bar_fraction"
    )

    val mins = pkTimeSeconds / 60
    val secs = pkTimeSeconds % 60
    val timerFormatted = "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"

    val infinite = rememberInfiniteTransition(label = "pk_pulse")
    val timerPulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = if (isRunning && pkTimeSeconds <= 60) 1.09f else 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pk_timer_pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(80f)
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(onClick = onDismiss)
            .testTag("pk_battle_modal"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF111118),
            tonalElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 24.dp)
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        listOf(Color(0xFFFF5252), ClubYellow, Color(0xFF448AFF))
                    ),
                    shape = RoundedCornerShape(22.dp)
                )
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Spacer(modifier = Modifier.width(48.dp))
                    Text(
                        text = "PK BATTLE",
                        color = ClubYellow,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 21.sp,
                        maxLines = 1
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("pk_battle_close")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close PK Battle",
                            tint = PureWhite.copy(alpha = 0.85f)
                        )
                    }
                }

                // Live 5-min timer
                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = Color(0xFF2B1114),
                    modifier = Modifier
                        .scale(timerPulse)
                        .border(1.dp, Color(0xFFFF5252).copy(alpha = 0.7f), RoundedCornerShape(50.dp))
                ) {
                    Text(
                        text = timerFormatted,
                        color = Color(0xFFFF5252),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 26.sp,
                        modifier = Modifier
                            .padding(horizontal = 20.dp, vertical = 6.dp)
                            .testTag("pk_timer_text")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Team A vs Team B cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // TEAM A (Red)
                    PkTeamCard(
                        badge = "TEAM A",
                        playerLabel = safeTeamA,
                        score = scoreA,
                        gradientColors = listOf(Color(0xFFE53935), Color(0xFF8E0000)),
                        borderColor = Color(0xFFFF8A80),
                        buttonTagPrefix = "pk_team_a",
                        onAddPoints = { pts ->
                            scoreA += pts
                            onPostEvent("TEAM A ($safeTeamA) ko Gift +$pts mila!")
                        },
                        modifier = Modifier.weight(1f)
                    )

                    // VS Emblem
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(ClubYellow, Color(0xFFFF6F00))
                                )
                            )
                            .border(2.dp, PureWhite, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "VS",
                            color = Color(0xFF141418),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }

                    // TEAM B (Blue)
                    PkTeamCard(
                        badge = "TEAM B",
                        playerLabel = safeTeamB,
                        score = scoreB,
                        gradientColors = listOf(Color(0xFF1E88E5), Color(0xFF0D47A1)),
                        borderColor = Color(0xFF82B1FF),
                        buttonTagPrefix = "pk_team_b",
                        onAddPoints = { pts ->
                            scoreB += pts
                            onPostEvent("TEAM B ($safeTeamB) ko Gift +$pts mila!")
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // PK Percentage labels
                val pctA = (animatedFraction * 100).toInt()
                val pctB = 100 - pctA
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "$pctA%",
                        color = Color(0xFFFF8A80),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "$pctB%",
                        color = Color(0xFF82B1FF),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Gold/Red/Blue PK Power Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(Color(0xFF1565C0))
                        .border(1.dp, ClubYellow.copy(alpha = 0.65f), RoundedCornerShape(11.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedFraction)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFE53935), ClubYellow)
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Main Start / End controls
                Button(
                    onClick = {
                        scoreA = 0
                        scoreB = 0
                        pkTimeSeconds = 300
                        resultText = ""
                        isRunning = true
                        onPostEvent("PK BATTLE SHURU HO GAYA! $safeTeamA vs $safeTeamB (05:00)")
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ClubYellow,
                        contentColor = Color(0xFF141418)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("pk_start_button")
                ) {
                    Text(
                        text = if (isRunning) "PK RESTART KARO JI" else "PK START KARO JI",
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        maxLines = 1
                    )
                }

                if (isRunning) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { finishBattle() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("pk_finish_now_button")
                    ) {
                        Text(
                            text = if (isHindi) "अभी रिज़ल्ट देखें" else "End & Show Winner",
                            color = ClubYellow,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                if (resultText.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF3A2D06),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, ClubYellow, RoundedCornerShape(14.dp))
                            .testTag("pk_result_banner")
                    ) {
                        Text(
                            text = resultText,
                            color = ClubYellow,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PkTeamCard(
    badge: String,
    playerLabel: String,
    score: Int,
    gradientColors: List<Color>,
    borderColor: Color,
    buttonTagPrefix: String,
    onAddPoints: (points: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(gradientColors))
            .border(1.5.dp, borderColor.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = badge,
            color = PureWhite,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 12.sp,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = playerLabel,
            color = PureWhite.copy(alpha = 0.90f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "$score",
            color = ClubYellow,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 28.sp,
            modifier = Modifier.testTag("${buttonTagPrefix}_score")
        )
        Text(
            text = "Points",
            color = PureWhite.copy(alpha = 0.75f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = { onAddPoints(10) },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black.copy(alpha = 0.35f),
                contentColor = PureWhite
            ),
            shape = RoundedCornerShape(10.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("${buttonTagPrefix}_gift_10")
        ) {
            Text("Gift +10", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Button(
            onClick = { onAddPoints(100) },
            colors = ButtonDefaults.buttonColors(
                containerColor = ClubYellow,
                contentColor = Color(0xFF141418)
            ),
            shape = RoundedCornerShape(10.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("${buttonTagPrefix}_gift_100")
        ) {
            Text("Gift +100", fontSize = 11.5.sp, fontWeight = FontWeight.Black, maxLines = 1)
        }
    }
}

/**
 * Compact floating PK badge placed cleanly inside Party & Live rooms.
 */
@Composable
fun FloatingPkChip(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick)
            .testTag("room_floating_pk_button"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50.dp))
                .background(
                    Brush.horizontalGradient(listOf(Color(0xFFD32F2F), Color(0xFF1565C0)))
                )
                .border(1.5.dp, ClubYellow, RoundedCornerShape(50.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PK",
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp,
                maxLines = 1
            )
        }
    }
}
