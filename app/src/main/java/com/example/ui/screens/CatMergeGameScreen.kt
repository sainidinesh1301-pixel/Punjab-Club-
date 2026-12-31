package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private const val CAT_GRID_COUNT = 16
private const val CAT_MAX_LEVEL = 10

private data class CatTier(
    val level: Int,
    val name: String,
    val furColor: Color,
    val earInner: Color,
    val bgTint: Color,
    val badgeColor: Color,
    val hasBow: Boolean = false,
    val hasCrown: Boolean = false
)

private val CAT_TIERS = listOf(
    CatTier(1, "Kitten", Color(0xFFFFF3E0), Color(0xFFF48FB1), Color(0xFFFFE4E6), Color(0xFFFB7185)),
    CatTier(2, "Ginger", Color(0xFFFFB74D), Color(0xFFFFCCBC), Color(0xFFFFEDD5), Color(0xFFF97316)),
    CatTier(3, "Snowy", Color(0xFFFFFFFF), Color(0xFFF8BBD0), Color(0xFFE0F2FE), Color(0xFF38BDF8)),
    CatTier(4, "Sky Bow", Color(0xFF93C5FD), Color(0xFFF9A8D4), Color(0xFFDBEAFE), Color(0xFF2563EB), hasBow = true),
    CatTier(5, "Peach", Color(0xFFFDBA74), Color(0xFFFDA4AF), Color(0xFFFEF3C7), Color(0xFFD97706), hasBow = true),
    CatTier(6, "Minty", Color(0xFF86EFAC), Color(0xFFFDE68A), Color(0xFFDCFCE7), Color(0xFF16A34A), hasBow = true),
    CatTier(7, "Lavender", Color(0xFFD8B4FE), Color(0xFFFBCFE8), Color(0xFFF3E8FF), Color(0xFF9333EA), hasCrown = true),
    CatTier(8, "Golden", Color(0xFFFDE047), Color(0xFFFFAB91), Color(0xFFFEF9C3), Color(0xFFCA8A04), hasCrown = true),
    CatTier(9, "Coral", Color(0xFFFB7185), Color(0xFFFDE68A), Color(0xFFFFE4E6), Color(0xFFE11D48), hasCrown = true),
    CatTier(10, "Queen", Color(0xFFF472B6), Color(0xFFFEF08A), Color(0xFFFDF2F8), Color(0xFF7E22CE), hasBow = true, hasCrown = true)
)

/**
 * Pure-fun Cat Merge game (ZERO money, ZERO coins, ZERO withdraw buttons, ZERO cash popups!).
 * Merge 2 identical cats: LV1 + LV1 = LV2, LV2 + LV2 = LV3 ... up to LV10 with sparkling glow!
 */
@Composable
fun CatMergeGameScreen(
    isHindi: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val haptics = LocalHapticFeedback.current
    val fontFamily = brandFontFamily(isHindi)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // 4x4 grid holding cat level (0 = empty, 1..10 = LV1..LV10)
    val cells = remember {
        mutableStateListOf(
            1, 1, 2, 0,
            0, 1, 0, 2,
            0, 0, 1, 0,
            0, 0, 0, 0
        )
    }

    var selectedIdx by remember { mutableStateOf<Int?>(null) }
    var glowingIdx by remember { mutableStateOf<Int?>(null) }
    var bestLevel by remember { mutableIntStateOf(2) }
    var totalMerges by remember { mutableIntStateOf(0) }
    var mergeBanner by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(glowingIdx) {
        if (glowingIdx != null) {
            delay(550L)
            glowingIdx = null
        }
    }

    LaunchedEffect(mergeBanner) {
        if (mergeBanner != null) {
            delay(1300L)
            mergeBanner = null
        }
    }

    fun spawnNewCat() {
        val empties = cells.indices.filter { cells[it] == 0 }
        if (empties.isEmpty()) {
            mergeBanner = if (isHindi) "पहले 2 एक जैसी बिल्ली मिलाओ!" else "Merge 2 matching cats first!"
            return
        }
        val slot = empties.random()
        val lvl = if (Random.nextFloat() < 0.22f) 2 else 1
        cells[slot] = lvl
        glowingIdx = slot
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun resetGame() {
        val starter = listOf(1, 1, 2, 0, 0, 1, 0, 2, 0, 0, 1, 0, 0, 0, 0, 0)
        starter.forEachIndexed { idx, v -> cells[idx] = v }
        selectedIdx = null
        glowingIdx = null
        bestLevel = 2
        totalMerges = 0
        mergeBanner = null
    }

    fun onCellTap(index: Int) {
        val tappedLevel = cells[index]
        val currentSel = selectedIdx

        if (currentSel == null) {
            if (tappedLevel > 0) {
                selectedIdx = index
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            return
        }

        if (currentSel == index) {
            selectedIdx = null
            return
        }

        val selLevel = cells[currentSel]
        when {
            tappedLevel == 0 -> {
                // Move cat cleanly to empty basket
                cells[index] = selLevel
                cells[currentSel] = 0
                selectedIdx = null
            }
            tappedLevel == selLevel && selLevel < CAT_MAX_LEVEL -> {
                // MERGE! LVx + LVx = LV(x+1) with sparkling glow (NO money popup!)
                val nextLevel = selLevel + 1
                cells[index] = nextLevel
                cells[currentSel] = 0
                selectedIdx = null
                glowingIdx = index
                totalMerges += 1
                if (nextLevel > bestLevel) bestLevel = nextLevel
                mergeBanner = "LV$selLevel + LV$selLevel = LV$nextLevel!"
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            tappedLevel > 0 -> {
                selectedIdx = index
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFFF1F2), Color(0xFFFFE4E6), Color(0xFFFEF3C7))
                )
            )
            .testTag("cat_merge_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .padding(top = topInset + 8.dp, bottom = bottomInset + 14.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Clean header: Back | Title | Restart (ZERO money, ZERO coins, ZERO withdraw!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(PureWhite)
                        .testTag("cat_merge_back_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color(0xFF9F1239))
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isHindi) "बिल्ली मिलाओ" else "Cat Merge",
                        color = Color(0xFF881337),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp
                    )
                    Text(
                        text = if (isHindi) "सिर्फ मजे के लिए • LV1 + LV1 = LV2" else "Just for fun • LV1 + LV1 = LV2",
                        color = Color(0xFFBE123C),
                        fontFamily = fontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = { resetGame() },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(PureWhite)
                        .testTag("cat_merge_reset_btn")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Restart", tint = Color(0xFF9F1239))
                }
            }

            // Fun level progress pills (NO ₹, NO coins!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(PureWhite)
                        .border(2.dp, Color(0xFFFDA4AF), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = if (isHindi) "सबसे बड़ी: LV$bestLevel" else "Best: LV$bestLevel",
                        color = Color(0xFF881337),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.5.sp,
                        modifier = Modifier.testTag("cat_merge_best_level")
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(PureWhite)
                        .border(2.dp, Color(0xFFFCD34D), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.Pets, contentDescription = null, tint = Color(0xFFEC4899), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = if (isHindi) "मिलाई: $totalMerges" else "Merges: $totalMerges",
                        color = Color(0xFF881337),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.5.sp
                    )
                }
            }

            // 4 x 4 Cozy Cat Merge Board
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .shadow(12.dp, RoundedCornerShape(26.dp))
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFFFDE68A).copy(alpha = 0.72f))
                    .border(4.dp, Color(0xFFF59E0B).copy(alpha = 0.55f), RoundedCornerShape(26.dp))
                    .padding(10.dp)
                    .testTag("cat_merge_board"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (r in 0 until 4) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (c in 0 until 4) {
                                val idx = r * 4 + c
                                val level = cells[idx]
                                val isSel = selectedIdx == idx
                                val isGlow = glowingIdx == idx
                                val scale by animateFloatAsState(
                                    targetValue = when {
                                        isGlow -> 1.16f
                                        isSel -> 1.07f
                                        else -> 1f
                                    },
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
                                    label = "cat_scale_$idx"
                                )

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .graphicsLayer { scaleX = scale; scaleY = scale }
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(
                                            if (level > 0) CAT_TIERS[level - 1].bgTint
                                            else Color(0xFFFFFBEB).copy(alpha = 0.75f)
                                        )
                                        .border(
                                            width = if (isSel || isGlow) 3.dp else 1.5.dp,
                                            color = when {
                                                isGlow -> Color(0xFFFACC15)
                                                isSel -> Color(0xFFE11D48)
                                                else -> Color(0xFFFCD34D).copy(alpha = 0.7f)
                                            },
                                            shape = RoundedCornerShape(18.dp)
                                        )
                                        .clickable { onCellTap(idx) }
                                        .testTag("cat_cell_$idx"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (level > 0) {
                                        val tier = CAT_TIERS[level - 1]
                                        CuteCatVector(tier = tier, modifier = Modifier.fillMaxSize(0.76f))
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(bottom = 3.dp)
                                                .clip(RoundedCornerShape(50.dp))
                                                .background(tier.badgeColor)
                                                .padding(horizontal = 7.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = "LV${tier.level}",
                                                color = PureWhite,
                                                fontFamily = PoppinsFontFamily,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 9.5.sp
                                            )
                                        }
                                    }

                                    // Sparkling glow ring when 2 cats merge!
                                    if (isGlow) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            val ctr = Offset(size.width / 2f, size.height / 2f)
                                            val rad = size.minDimension * 0.44f
                                            for (k in 0 until 8) {
                                                val a = k * PI / 4.0
                                                drawLine(
                                                    color = Color(0xFFFACC15),
                                                    start = Offset(ctr.x + (cos(a) * rad * 0.55f).toFloat(), ctr.y + (sin(a) * rad * 0.55f).toFloat()),
                                                    end = Offset(ctr.x + (cos(a) * rad).toFloat(), ctr.y + (sin(a) * rad).toFloat()),
                                                    strokeWidth = 4.5f,
                                                    cap = StrokeCap.Round
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Pure-fun sparkle badge on merge (ZERO money, ZERO ₹ popup!)
                androidx.compose.animation.AnimatedVisibility(
                    visible = mergeBanner != null,
                    enter = scaleIn() + fadeIn(),
                    exit = scaleOut() + fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(Color(0xFFBE123C))
                            .border(2.5.dp, Color(0xFFFDE047), RoundedCornerShape(50.dp))
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                            .testTag("cat_merge_glow_banner")
                    ) {
                        Text(
                            text = mergeBanner.orEmpty(),
                            color = Color(0xFFFEF08A),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )
                    }
                }
            }

            // Helpful one-line tip & big "+ New Cat" button (NO money cost!)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isHindi) "2 एक जैसी बिल्ली पर बारी-बारी टैप करो और नई बड़ी बिल्ली बनाओ!" else "Tap 2 matching cats to merge into a bigger cat!",
                    color = Color(0xFF9F1239),
                    fontFamily = fontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = { spawnNewCat() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48), contentColor = PureWhite),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("cat_merge_spawn_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = if (isHindi) "नई बिल्ली लाओ" else "New Cat",
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun CuteCatVector(tier: CatTier, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height
        val cx = w * 0.5f; val cy = h * 0.54f

        // Ears
        val leftEar = Path().apply {
            moveTo(cx - w * 0.34f, cy - h * 0.04f)
            lineTo(cx - w * 0.28f, h * 0.14f)
            lineTo(cx - w * 0.06f, cy - h * 0.24f)
            close()
        }
        val rightEar = Path().apply {
            moveTo(cx + w * 0.34f, cy - h * 0.04f)
            lineTo(cx + w * 0.28f, h * 0.14f)
            lineTo(cx + w * 0.06f, cy - h * 0.24f)
            close()
        }
        drawPath(leftEar, tier.furColor)
        drawPath(rightEar, tier.furColor)
        drawPath(leftEar, Color(0xFF5D4037), style = Stroke(width = 2.5f))
        drawPath(rightEar, Color(0xFF5D4037), style = Stroke(width = 2.5f))
        drawCircle(tier.earInner, w * 0.09f, Offset(cx - w * 0.21f, h * 0.27f))
        drawCircle(tier.earInner, w * 0.09f, Offset(cx + w * 0.21f, h * 0.27f))

        // Cute round head
        drawOval(tier.furColor, Offset(cx - w * 0.36f, cy - h * 0.28f), Size(w * 0.72f, h * 0.58f))
        drawOval(Color(0xFF5D4037), Offset(cx - w * 0.36f, cy - h * 0.28f), Size(w * 0.72f, h * 0.58f), style = Stroke(width = 2.6f))

        // Optional Bow or Royal Crown for higher evolved cats!
        if (tier.hasCrown) {
            val crown = Path().apply {
                moveTo(cx - w * 0.16f, h * 0.22f)
                lineTo(cx - w * 0.18f, h * 0.06f)
                lineTo(cx - w * 0.06f, h * 0.15f)
                lineTo(cx, h * 0.02f)
                lineTo(cx + w * 0.06f, h * 0.15f)
                lineTo(cx + w * 0.18f, h * 0.06f)
                lineTo(cx + w * 0.16f, h * 0.22f)
                close()
            }
            drawPath(crown, Color(0xFFFACC15))
            drawPath(crown, Color(0xFFB45309), style = Stroke(width = 2f))
        }
        if (tier.hasBow) {
            drawCircle(Color(0xFFEC4899), w * 0.08f, Offset(cx - w * 0.14f, h * 0.27f))
            drawCircle(Color(0xFFEC4899), w * 0.08f, Offset(cx + w * 0.14f, h * 0.27f))
            drawCircle(Color(0xFFFCE7F3), w * 0.05f, Offset(cx, h * 0.27f))
        }

        // Sparkling eyes & rosy cheeks
        drawCircle(Color(0xFF1F2937), w * 0.06f, Offset(cx - w * 0.14f, cy - h * 0.03f))
        drawCircle(Color(0xFF1F2937), w * 0.06f, Offset(cx + w * 0.14f, cy - h * 0.03f))
        drawCircle(Color.White, w * 0.022f, Offset(cx - w * 0.155f, cy - h * 0.05f))
        drawCircle(Color.White, w * 0.022f, Offset(cx + w * 0.125f, cy - h * 0.05f))
        drawCircle(Color(0xFFF472B6).copy(alpha = 0.55f), w * 0.065f, Offset(cx - w * 0.22f, cy + h * 0.07f))
        drawCircle(Color(0xFFF472B6).copy(alpha = 0.55f), w * 0.065f, Offset(cx + w * 0.22f, cy + h * 0.07f))

        // Tiny pink nose + whiskers
        drawOval(Color(0xFFEC4899), Offset(cx - w * 0.05f, cy + h * 0.05f), Size(w * 0.10f, h * 0.07f))
        drawLine(Color(0xFF5D4037), Offset(cx - w * 0.24f, cy + h * 0.06f), Offset(cx - w * 0.42f, cy + h * 0.02f), 2.2f)
        drawLine(Color(0xFF5D4037), Offset(cx + w * 0.24f, cy + h * 0.06f), Offset(cx + w * 0.42f, cy + h * 0.02f), 2.2f)
    }
}
