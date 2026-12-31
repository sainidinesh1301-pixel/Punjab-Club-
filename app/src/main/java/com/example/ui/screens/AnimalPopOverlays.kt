package com.example.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PoppinsFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Crash-safe lightweight tone helper matching Hago Animal Pop's pop & fanfare cues. */
internal object AnimalPopSound {
    private var toneGen: ToneGenerator? = null

    private fun ensure(): ToneGenerator? {
        if (toneGen == null) {
            toneGen = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 65) }.getOrNull()
        }
        return toneGen
    }

    fun playSpin(enabled: Boolean) {
        if (!enabled) return
        runCatching { ensure()?.startTone(ToneGenerator.TONE_PROP_BEEP, 70) }
    }

    fun playPop(enabled: Boolean, cascadeIndex: Int) {
        if (!enabled) return
        val tone = when (cascadeIndex % 3) {
            0 -> ToneGenerator.TONE_PROP_ACK
            1 -> ToneGenerator.TONE_DTMF_9
            else -> ToneGenerator.TONE_DTMF_D
        }
        runCatching { ensure()?.startTone(tone, 95) }
    }

    fun playWinFanfare(enabled: Boolean) {
        if (!enabled) return
        runCatching { ensure()?.startTone(ToneGenerator.TONE_CDMA_CONFIRM, 240) }
    }

    fun release() {
        runCatching {
            toneGen?.release()
            toneGen = null
        }
    }
}

/**
 * Exact angled golden metallic "WIN 15" celebration graphic with embedded
 * blue crystal diamond, magenta ribbon swooshes, and star sparks (00:18–00:19).
 */
@Composable
internal fun AnimalPopWinBanner(
    visible: Boolean,
    amount: Int,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(initialScale = 0.55f) + fadeIn(),
        exit = scaleOut(targetScale = 1.15f) + fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(width = 270.dp, height = 160.dp)
                .testTag("animal_pop_win_banner"),
            contentAlignment = Alignment.Center
        ) {
            // Radiant starburst rays & sparkles behind WIN 15
            Canvas(modifier = Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2f, size.height / 2f)
                // Warm golden halo
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            Color(0xFFFDE047).copy(alpha = 0.72f),
                            Color(0xFFE91E63).copy(alpha = 0.30f),
                            Color.Transparent
                        ),
                        center = c,
                        radius = size.minDimension * 0.8f
                    ),
                    radius = size.minDimension * 0.8f,
                    center = c
                )
                // Spark rays
                for (i in 0 until 12) {
                    val a = i * 2.0 * PI / 12.0
                    val end = Offset(
                        c.x + (cos(a) * size.width * 0.45f).toFloat(),
                        c.y + (sin(a) * size.height * 0.45f).toFloat()
                    )
                    drawLine(
                        color = if (i % 2 == 0) Color(0xFFFFEE58) else Color(0xFFF48FB1),
                        start = Offset(
                            c.x + (cos(a) * size.width * 0.14f).toFloat(),
                            c.y + (sin(a) * size.height * 0.14f).toFloat()
                        ),
                        end = end,
                        strokeWidth = 4f,
                        cap = StrokeCap.Round
                    )
                }
                // Purple/gold confetti dots
                val confetti = listOf(
                    0.15f to 0.25f to Color(0xFFFFEB3B),
                    0.82f to 0.20f to Color(0xFF38BDF8),
                    0.18f to 0.78f to Color(0xFFFF4081),
                    0.85f to 0.74f to Color(0xFFFFEB3B),
                    0.48f to 0.12f to Color(0xFFE040FB)
                )
                confetti.forEach { (pos, col) ->
                    drawCircle(col, radius = 6f, center = Offset(size.width * pos.first, size.height * pos.second))
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.rotate(-6f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.offset(y = 8.dp)
                ) {
                    Text(
                        text = "W",
                        style = TextStyle(
                            brush = Brush.verticalGradient(
                                listOf(Color(0xFFFFFDE7), Color(0xFFFFC107), Color(0xFFE65100))
                            ),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 54.sp
                        )
                    )
                    CrystalDiamondIcon(
                        size = 46.dp,
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .shadow(8.dp, CircleShape)
                    )
                    Text(
                        text = "N",
                        style = TextStyle(
                            brush = Brush.verticalGradient(
                                listOf(Color(0xFFFFFDE7), Color(0xFFFFC107), Color(0xFFE65100))
                            ),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 54.sp
                        )
                    )
                }
                Text(
                    text = "$amount",
                    style = TextStyle(
                        brush = Brush.verticalGradient(
                            listOf(Color.White, Color(0xFFFFEB3B), Color(0xFFF57C00))
                        ),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 62.sp
                    ),
                    modifier = Modifier.offset(y = (-14).dp)
                )
            }
        }
    }
}

/**
 * Exact Hago "Animal Pop" Reward Unlock popup card (00:20–00:24):
 * - Overlapping purple "Animal Pop" title pill at top
 * - Bright yellow border & dark purple card body
 * - Yellow headline "You've won 15 crystals!"
 * - Subtext with pink/magenta "one-off" highlight
 * - Two overlapping glossy pill buttons at bottom: gray "No, thanks" & blue "10 crystals to unlock"
 */
@Composable
internal fun AnimalPopUnlockPopup(
    rewardAmount: Int,
    onNoThanks: () -> Unit,
    onUnlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .testTag("animal_pop_unlock_popup"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            // Card body with bright golden-yellow border
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = 24.dp)
                    .shadow(16.dp, RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF43388F), Color(0xFF282061))
                        )
                    )
                    .border(2.5.dp, Color(0xFFFFEA00), RoundedCornerShape(18.dp))
                    .padding(start = 18.dp, end = 18.dp, top = 34.dp, bottom = 36.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "You've won $rewardAmount crystals!",
                        color = Color(0xFFFFEE58),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 19.sp,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White)) { append("(A ") }
                            withStyle(SpanStyle(color = Color(0xFFFF4081), fontWeight = FontWeight.Black)) { append("one-off") }
                            withStyle(SpanStyle(color = Color.White)) { append(" 10 crystals is required to unlock full reward)") }
                        },
                        fontFamily = PoppinsFontFamily,
                        fontSize = 13.5.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp
                    )
                }
            }

            // Overlapping top pill title "Animal Pop"
            Box(
                modifier = Modifier
                    .shadow(6.dp, RoundedCornerShape(50.dp))
                    .clip(RoundedCornerShape(50.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF5E54B5), Color(0xFF3E358A))
                        )
                    )
                    .border(2.dp, Color(0xFF9FA8DA), RoundedCornerShape(50.dp))
                    .padding(horizontal = 24.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Animal Pop",
                    color = Color.White,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                )
            }

            // Overlapping bottom pill buttons: No, thanks | 10 crystals to unlock
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onNoThanks,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .shadow(6.dp, RoundedCornerShape(50.dp))
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFFB0BEC5), Color(0xFF546E7A))),
                            RoundedCornerShape(50.dp)
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(50.dp))
                        .testTag("animal_pop_no_thanks_btn")
                ) {
                    Text(
                        text = "No, thanks",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onUnlock,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .weight(1.22f)
                        .height(48.dp)
                        .shadow(6.dp, RoundedCornerShape(50.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF60A5FA), Color(0xFF2563EB), Color(0xFF1E40AF))
                            ),
                            RoundedCornerShape(50.dp)
                        )
                        .border(1.5.dp, Color(0xFFBFDBFE), RoundedCornerShape(50.dp))
                        .testTag("animal_pop_unlock_btn")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "10 crystals",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            lineHeight = 13.sp,
                            maxLines = 1
                        )
                        Text(
                            text = "to unlock",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            lineHeight = 12.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
