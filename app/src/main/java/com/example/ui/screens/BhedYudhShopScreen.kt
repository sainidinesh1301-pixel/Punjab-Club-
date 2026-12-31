package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BhedSkinAnimal
import com.example.data.BhedYudhCatalog
import com.example.ui.components.BhedPalette
import com.example.ui.components.CuteSheepSprite
import com.example.ui.components.GoldCoinIcon
import com.example.ui.components.SkinShopRibbonBanner
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

/**
 * Full-screen SKIN SHOP entry route shown when tapping PUNJAB BHED YUDH from Home.
 * Renders the dimmed live green farm field backdrop with the exact Hago wooden-frame SKIN SHOP modal!
 */
@Composable
fun BhedYudhShopScreen(
    isHindi: Boolean,
    coins: Int,
    unlockedIds: Set<String>,
    equippedId: String,
    onEquipSkin: (String) -> Unit,
    onDrawRandom: () -> Unit,
    onStartGame: () -> Unit,
    onOpenBonus: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(modifier = modifier.fillMaxSize()) {
        // Subtle green farm sky + lanes preview behind the modal (just like the video 00:00!)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val skyH = size.height * 0.20f
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(BhedPalette.SkyTop, BhedPalette.SkyBottom),
                    startY = 0f,
                    endY = skyH
                ),
                size = Size(size.width, skyH)
            )
            // Soft hills
            drawOval(BhedPalette.HillLight, Offset(-size.width * 0.1f, skyH - 34f), Size(size.width * 0.65f, 80f))
            drawOval(BhedPalette.HillDark, Offset(size.width * 0.35f, skyH - 42f), Size(size.width * 0.75f, 90f))
            // 5 grass lanes
            val laneW = size.width / 5f
            for (i in 0 until 5) {
                drawRect(
                    color = if (i % 2 == 0) BhedPalette.LaneLight else BhedPalette.LaneDark,
                    topLeft = Offset(i * laneW, skyH),
                    size = Size(laneW, size.height - skyH)
                )
            }
        }

        // Top-left back & top-right green mic icons (matches video top corners)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topInset + 8.dp, start = 12.dp, end = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.35f))
                    .testTag("bhed_shop_back")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF00C853)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Mic, contentDescription = "Voice", tint = PureWhite, modifier = Modifier.size(20.dp))
            }
        }

        // Reusable exact wooden-frame SKIN SHOP modal!
        BhedSkinShopModalOverlay(
            coins = coins,
            unlockedIds = unlockedIds,
            equippedId = equippedId,
            showPlayButton = true,
            isHindi = isHindi,
            onEquipSkin = onEquipSkin,
            onDrawRandom = onDrawRandom,
            onCoinPillClick = onOpenBonus,
            onCloseOrPlay = onStartGame
        )
    }
}

/**
 * Exact wooden-frame Hago-style SKIN SHOP modal overlay.
 * Used both as the initial shop screen AND directly inside the live Bhed Yudh battle when tapping SHOP!
 */
@Composable
fun BhedSkinShopModalOverlay(
    coins: Int,
    unlockedIds: Set<String>,
    equippedId: String,
    showPlayButton: Boolean,
    isHindi: Boolean,
    onEquipSkin: (String) -> Unit,
    onDrawRandom: () -> Unit,
    onCoinPillClick: () -> Unit,
    onCloseOrPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allAnimals = BhedYudhCatalog.allAnimals
    val allLockedCount = allAnimals.count { it.id !in unlockedIds }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 390.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            // Main rich wooden rounded container
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 26.dp)
                    .shadow(18.dp, RoundedCornerShape(22.dp))
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF9C541E), BhedPalette.WoodOuter, Color(0xFF5D2E0E))
                        )
                    )
                    .border(3.5.dp, BhedPalette.WoodBorder, RoundedCornerShape(22.dp))
                    .padding(top = 34.dp, start = 16.dp, end = 16.dp, bottom = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Centered coin pill right beneath ribbon (matches video: coin icon + count!)
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .clickable(onClick = onCoinPillClick)
                        .padding(horizontal = 8.dp)
                        .testTag("bhed_shop_coins"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    GoldCoinIcon(size = 28.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$coins",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 3x3 grid of dark recessed circular wooden sockets
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (row in allAnimals.chunked(3)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            row.forEach { animal ->
                                val isUnlocked = animal.id in unlockedIds
                                val isEquipped = animal.id == equippedId
                                HagoSkinCircleSlot(
                                    animal = animal,
                                    isUnlocked = isUnlocked,
                                    isEquipped = isEquipped,
                                    onClick = { if (isUnlocked) onEquipSkin(animal.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Exact bottom white two-part button: DRAW OUT RANDOM SKIN | 🪙 40
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(54.dp)
                        .shadow(6.dp, RoundedCornerShape(10.dp))
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (allLockedCount == 0) Color(0xFFDCE775) else Color(0xFFFAFAFA))
                        .border(2.5.dp, Color(0xFFBDBDBD), RoundedCornerShape(10.dp))
                        .clickable(onClick = onDrawRandom)
                        .padding(horizontal = 10.dp)
                        .testTag("bhed_draw_random_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (allLockedCount == 0) {
                            "ALL SKINS\nUNLOCKED!"
                        } else {
                            "DRAW OUT\nRANDOM SKIN"
                        },
                        color = Color(0xFF424242),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.5.sp,
                        lineHeight = 15.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    if (allLockedCount > 0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFCECECE))
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GoldCoinIcon(size = 18.dp)
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${BhedYudhCatalog.DRAW_COST_COINS}",
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp
                            )
                        }
                    }
                }

                // When opened from Home, show a crisp green PLAY button right below!
                if (showPlayButton) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .height(48.dp)
                            .shadow(6.dp, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(BhedPalette.HpGreenTop, BhedPalette.HpGreenBottom)
                                )
                            )
                            .border(2.dp, ClubYellow, RoundedCornerShape(12.dp))
                            .clickable(onClick = onCloseOrPlay)
                            .testTag("bhed_start_game_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isHindi) "खेल शुरू करें (PLAY)" else "PLAY BHED YUDH",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }

            // Curved yellow ribbon header overlapping the top edge!
            SkinShopRibbonBanner(
                title = "SKIN SHOP",
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // Golden circular X close button overlapping the top-right corner!
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 8.dp, y = 10.dp)
                    .size(48.dp)
                    .clickable(onClick = onCloseOrPlay)
                    .testTag("bhed_shop_close_btn"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .shadow(6.dp, CircleShape)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(BhedPalette.RibbonYellowTop, BhedPalette.RibbonYellowBottom)
                            )
                        )
                        .border(2.5.dp, PureWhite, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close Shop",
                        tint = PureWhite,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HagoSkinCircleSlot(
    animal: BhedSkinAnimal,
    isUnlocked: Boolean,
    isEquipped: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isEquipped) 1.05f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "hago_skin_scale"
    )

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .scale(scale)
            .clickable(enabled = isUnlocked, onClick = onClick)
            .testTag("bhed_skin_slot_${animal.id}"),
        contentAlignment = Alignment.Center
    ) {
        // Dark brown recessed wooden circular socket
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    if (isUnlocked) {
                        Brush.radialGradient(listOf(Color(0xFF7B431B), Color(0xFF42210A)))
                    } else {
                        Brush.radialGradient(listOf(Color(0xFF5A3013), Color(0xFF331806)))
                    }
                )
                .border(
                    width = if (isEquipped) 3.dp else 2.dp,
                    color = if (isEquipped) Color(0xFF69F0AE) else Color(0xFF7A4119),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            CuteSheepSprite(
                skinId = animal.id,
                isEnemy = false,
                size = 64.dp,
                facingDown = true,
                modifier = Modifier.alpha(if (isUnlocked) 1f else 0.72f)
            )
        }

        // Exact Hago green checkmark overlapping bottom-left/center when equipped!
        if (isEquipped) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(x = (-14).dp, y = (-2).dp)
                    .size(30.dp)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color(0xFF00E676))
                    .border(2.dp, PureWhite, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Equipped",
                    tint = PureWhite,
                    modifier = Modifier.size(20.dp)
                )
            }
        } else if (!isUnlocked) {
            // Crisp silver/frosted padlock sitting right on bottom-center of the locked skin!
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 2.dp)
                    .size(28.dp)
                    .shadow(4.dp, RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFFCFD8DC), Color(0xFF78909C)))
                    )
                    .border(1.8.dp, Color(0xFF37474F), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Locked",
                    tint = PureWhite,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
