package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import java.util.Locale

internal data class RedeemDiamondTier(
    val id: String,
    val diamonds: Int,
    val coinCost: Int,
    val coinCostLabel: String,
    val artLevel: Int
)

internal data class RechargeDiamondTier(
    val id: String,
    val diamonds: Int,
    val diamondsLabel: String,
    val coinBonusLabel: String,
    val discountLabel: String,
    val originalPriceUsd: String,
    val priceUsd: String,
    val isHot: Boolean = false
)

internal val REDEEM_DIAMOND_TIERS = listOf(
    RedeemDiamondTier("rd_200", 200, 2_000, "2,000", 0),
    RedeemDiamondTier("rd_2000", 2_000, 16_000, "16,000", 1),
    RedeemDiamondTier("rd_7000", 7_000, 50_000, "50,000", 2),
    RedeemDiamondTier("rd_50000", 50_000, 300_000, "3,00,000", 3),
    RedeemDiamondTier("rd_88000", 88_000, 500_000, "5,00,000", 4),
    RedeemDiamondTier("rd_240000", 240_000, 1_000_000, "1M", 5),
    RedeemDiamondTier("rd_500000", 500_000, 2_000_000, "2M", 6)
)

internal val RECHARGE_DIAMOND_TIERS = listOf(
    RechargeDiamondTier("rc_3200", 3_200, "3,200", "5,600", "2% off", "$0.25", "$0.19", isHot = true),
    RechargeDiamondTier("rc_17400", 17_400, "17,400", "36,000", "3% off", "$1.10", "$0.99"),
    RechargeDiamondTier("rc_88400", 88_400, "88,400", "1,80,000", "4% off", "$5.25", "$4.99"),
    RechargeDiamondTier("rc_361600", 361_600, "3,61,600", "7,17,600", "5% off", "$20.99", "$19.99")
)

private val WalletCardCreamStart = Color(0xFFFFF8E1)
private val WalletCardCreamMid = Color(0xFFFFF0C2)
private val WalletCardCreamEnd = Color(0xFFFFF9E6)
private val WalletFreezeStrip = Color(0xFFF9E5C0)
private val WalletBrownTitle = Color(0xFF78350F)
private val WalletBrownMuted = Color(0xFF92400E)
private val WalletYellowBtnBorder = Color(0xFFF5C400)
private val WalletYellowBtnText = Color(0xFFD99A00)
private val WalletHotRed = Color(0xFFFF5A5F)
private val WalletSectionDivider = Color(0xFFF1F3F5)

internal fun formatWalletNumber(amount: Int): String {
    return String.format(Locale.US, "%,d", amount)
}

@Composable
internal fun WalletCurrencyGreenTabs(
    selectedTab: String,
    diamondBalance: Int,
    coinBalance: Int,
    onSelectTab: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        WalletGreenTabButton(
            label = "Coins",
            value = formatClubCoins(coinBalance),
            isSelected = selectedTab == "Coins",
            isDiamond = false,
            testTag = "wallet_coins_btn",
            onClick = { onSelectTab("Coins") },
            modifier = Modifier.weight(1f)
        )
        WalletGreenTabButton(
            label = "Diamonds",
            value = formatClubCoins(diamondBalance),
            isSelected = selectedTab == "Diamonds",
            isDiamond = true,
            testTag = "wallet_diamonds_btn",
            onClick = { onSelectTab("Diamonds") },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun WalletGreenTabButton(
    label: String,
    value: String,
    isSelected: Boolean,
    isDiamond: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isSelected) {
                    Brush.verticalGradient(listOf(Color(0xFF22C55E), Color(0xFF16A34A)))
                } else {
                    Brush.verticalGradient(listOf(Color(0xFF16A34A), Color(0xFF15803D)))
                }
            )
            .border(
                width = if (isSelected) 2.dp else 1.2.dp,
                color = if (isSelected) Color(0xFFBBF7D0) else Color(0xFF4ADE80).copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = if (isDiamond) Icons.Rounded.Diamond else Icons.Rounded.MonetizationOn,
                    contentDescription = label,
                    tint = PureWhite,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = label,
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
            Text(
                text = value,
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            )
        }
    }
}

@Composable
internal fun WalletBalanceBannerCard(
    title: String,
    balance: Int,
    approxUsdLabel: String?,
    isDiamondCard: Boolean,
    onInfoClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onFreezeInfoClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    listOf(WalletCardCreamStart, WalletCardCreamMid, WalletCardCreamEnd)
                )
            )
            .border(1.dp, Color(0xFFF6D98C), RoundedCornerShape(14.dp))
            .testTag(if (isDiamondCard) "wallet_diamonds_banner" else "wallet_coins_banner")
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        color = WalletBrownTitle,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    WalletQuestionIcon(
                        color = WalletBrownMuted,
                        onClick = onInfoClick,
                        contentDescription = "$title info"
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onHistoryClick)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("wallet_history_btn")
                ) {
                    Text(
                        text = "History",
                        color = WalletBrownMuted,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = WalletBrownMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isDiamondCard) {
                    WalletDiamondTierArtwork(level = 0, sizeDp = 38.dp)
                } else {
                    WalletGoldCoinIcon(sizeDp = 38.dp)
                }
                Text(
                    text = formatWalletNumber(balance),
                    color = Color(0xFF1F1D1A),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp
                )
            }

            if (approxUsdLabel != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = approxUsdLabel,
                    color = Color(0xFF3A3022),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(WalletFreezeStrip.copy(alpha = 0.72f))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "To Freeze 0",
                color = WalletBrownTitle,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp
            )
            WalletQuestionIcon(
                color = WalletBrownMuted,
                onClick = onFreezeInfoClick,
                contentDescription = "Freeze balance info"
            )
        }
    }
}

@Composable
private fun WalletQuestionIcon(
    color: Color,
    onClick: () -> Unit,
    contentDescription: String
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(18.dp)
            .clip(CircleShape)
            .border(1.3.dp, color.copy(alpha = 0.75f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "?",
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 11.sp
        )
    }
}

@Composable
internal fun WalletRedeemDiamondsSection(
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onSelectTier: (RedeemDiamondTier) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clickable(onClick = onToggleExpanded)
                .padding(horizontal = 16.dp)
                .testTag("wallet_redeem_header"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Redeem Diamonds",
                color = Color(0xFF1F2937),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
            Icon(
                imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse Redeem Diamonds" else "Expand Redeem Diamonds",
                tint = Color(0xFF4B5563),
                modifier = Modifier.size(24.dp)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                REDEEM_DIAMOND_TIERS.forEach { tier ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectTier(tier) }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("wallet_redeem_${tier.diamonds}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WalletDiamondTierArtwork(level = tier.artLevel, sizeDp = 46.dp)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = tier.diamonds.toString(),
                            color = Color(0xFF1F2937),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            modifier = Modifier.weight(1f)
                        )
                        // Yellow-bordered pill button on right with coin icon + cost
                        Row(
                            modifier = Modifier
                                .width(114.dp)
                                .height(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(PureWhite)
                                .border(1.5.dp, WalletYellowBtnBorder, RoundedCornerShape(8.dp)),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            WalletGoldCoinIcon(sizeDp = 17.dp)
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = tier.coinCostLabel,
                                color = WalletYellowBtnText,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp
                            )
                        }
                    }
                    HorizontalDivider(
                        color = WalletSectionDivider,
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun WalletRechargeDiamondsSection(
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onSelectTier: (RechargeDiamondTier) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clickable(onClick = onToggleExpanded)
                .padding(horizontal = 16.dp)
                .testTag("wallet_recharge_header"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recharge Diamonds",
                color = Color(0xFF1F2937),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
            Icon(
                imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse Recharge Diamonds" else "Expand Recharge Diamonds",
                tint = Color(0xFF4B5563),
                modifier = Modifier.size(24.dp)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Warm VIP Wealth notice strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFFFF3DC), Color(0xFFFFF8EA))
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(22.dp)
                        )
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                    Text(
                        text = "Recharging Diamonds will also earn you VIP Wealth Values",
                        color = Color(0xFF2B2419),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }

                RECHARGE_DIAMOND_TIERS.forEach { tier ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectTier(tier) }
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("wallet_recharge_${tier.diamonds}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WalletDiamondTierArtwork(level = 5, sizeDp = 50.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = tier.diamondsLabel,
                                    color = Color(0xFF1F2937),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp
                                )
                                if (tier.isHot) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50.dp))
                                            .background(WalletHotRed)
                                            .padding(horizontal = 6.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "HOT",
                                            color = PureWhite,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 0.3.sp
                                        )
                                    }
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50.dp))
                                    .border(0.8.dp, Color(0xFFFCA5A5).copy(alpha = 0.7f), RoundedCornerShape(50.dp))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFFFFE4E6), Color(0xFFFCA5A5).copy(alpha = 0.85f))
                                            )
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    WalletGoldCoinIcon(sizeDp = 12.dp)
                                    Text(
                                        text = tier.coinBonusLabel,
                                        color = Color(0xFF991B1B),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = tier.discountLabel,
                                    color = Color(0xFFDC2626),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .background(Color(0xFFFFF7ED))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        // Yellow-bordered $ price button on right
                        Column(
                            modifier = Modifier
                                .width(106.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(PureWhite)
                                .border(1.5.dp, WalletYellowBtnBorder, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = tier.originalPriceUsd,
                                color = Color(0xFF9CA3AF),
                                fontSize = 10.5.sp,
                                textDecoration = TextDecoration.LineThrough,
                                lineHeight = 12.sp
                            )
                            Text(
                                text = tier.priceUsd,
                                color = WalletYellowBtnText,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                lineHeight = 17.sp
                            )
                        }
                    }
                    HorizontalDivider(
                        color = WalletSectionDivider,
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun WalletGoldCoinIcon(sizeDp: Dp = 24.dp) {
    Canvas(modifier = Modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val r = minOf(w, h) * 0.46f
        val center = Offset(w / 2f, h / 2f)

        // Outer golden rim
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF176), Color(0xFFFFC107), Color(0xFFE69500)),
                center = Offset(w * 0.35f, h * 0.3f),
                radius = r * 1.4f
            ),
            radius = r,
            center = center
        )
        // Inner embossed ring
        drawCircle(
            color = Color(0xFFD97706).copy(alpha = 0.55f),
            radius = r * 0.72f,
            center = center,
            style = Stroke(width = maxOf(1.2f, w * 0.06f))
        )
        // Subtle inner shine
        drawCircle(
            color = Color.White.copy(alpha = 0.45f),
            radius = r * 0.22f,
            center = Offset(w * 0.34f, h * 0.32f)
        )
        // Small center star/diamond glint
        val d = r * 0.28f
        val path = Path().apply {
            moveTo(center.x, center.y - d)
            lineTo(center.x + d * 0.8f, center.y)
            lineTo(center.x, center.y + d)
            lineTo(center.x - d * 0.8f, center.y)
            close()
        }
        drawPath(path, color = Color(0xFFFFFBEB).copy(alpha = 0.9f))
    }
}

/**
 * Progressive golden diamond, pouch & treasure chest artworks matching the wallet tiers.
 * 0: single diamond, 1: pair, 2: pile, 3: purple pouch, 4: overflowing pouch, 5: chest, 6: glowing chest.
 */
@Composable
internal fun WalletDiamondTierArtwork(level: Int, sizeDp: Dp = 46.dp) {
    Canvas(modifier = Modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        when (level) {
            0 -> drawGoldGem(cx = w * 0.5f, cy = h * 0.52f, rw = w * 0.38f, rh = h * 0.36f)
            1 -> {
                drawGoldGem(cx = w * 0.34f, cy = h * 0.58f, rw = w * 0.26f, rh = h * 0.24f)
                drawGoldGem(cx = w * 0.64f, cy = h * 0.46f, rw = w * 0.3f, rh = h * 0.28f)
            }
            2 -> {
                drawGoldGem(cx = w * 0.28f, cy = h * 0.66f, rw = w * 0.2f, rh = h * 0.18f)
                drawGoldGem(cx = w * 0.72f, cy = h * 0.64f, rw = w * 0.2f, rh = h * 0.18f)
                drawGoldGem(cx = w * 0.5f, cy = h * 0.68f, rw = w * 0.22f, rh = h * 0.2f)
                drawGoldGem(cx = w * 0.42f, cy = h * 0.44f, rw = w * 0.22f, rh = h * 0.2f)
                drawGoldGem(cx = w * 0.62f, cy = h * 0.42f, rw = w * 0.18f, rh = h * 0.17f)
            }
            3, 4 -> {
                // Soft purple gem pouch
                drawOval(
                    brush = Brush.verticalGradient(listOf(Color(0xFFA855F7), Color(0xFF7E22CE))),
                    topLeft = Offset(w * 0.2f, h * 0.36f),
                    size = Size(w * 0.6f, h * 0.52f)
                )
                // Gold drawstring collar
                drawRoundRect(
                    color = Color(0xFFF59E0B),
                    topLeft = Offset(w * 0.32f, h * 0.31f),
                    size = Size(w * 0.36f, h * 0.11f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                // Overflowing gems
                drawGoldGem(cx = w * 0.42f, cy = h * 0.28f, rw = w * 0.16f, rh = h * 0.14f)
                drawGoldGem(cx = w * 0.58f, cy = h * 0.26f, rw = w * 0.16f, rh = h * 0.14f)
                if (level == 4) {
                    drawGoldGem(cx = w * 0.5f, cy = h * 0.18f, rw = w * 0.15f, rh = h * 0.13f)
                    drawGoldGem(cx = w * 0.22f, cy = h * 0.78f, rw = w * 0.13f, rh = h * 0.11f)
                    drawGoldGem(cx = w * 0.78f, cy = h * 0.78f, rw = w * 0.13f, rh = h * 0.11f)
                }
            }
            else -> {
                if (level >= 6) {
                    // Warm glow aura behind royal chest
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFD54F).copy(alpha = 0.55f), Color.Transparent),
                            center = Offset(w * 0.5f, h * 0.45f),
                            radius = w * 0.55f
                        ),
                        radius = w * 0.55f,
                        center = Offset(w * 0.5f, h * 0.45f)
                    )
                }
                // Overflowing top gems
                drawGoldGem(cx = w * 0.34f, cy = h * 0.32f, rw = w * 0.16f, rh = h * 0.14f)
                drawGoldGem(cx = w * 0.66f, cy = h * 0.32f, rw = w * 0.16f, rh = h * 0.14f)
                drawGoldGem(cx = w * 0.5f, cy = h * 0.26f, rw = w * 0.2f, rh = h * 0.16f)
                // Purple & gold treasure chest body
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF9333EA), Color(0xFF581C87))),
                    topLeft = Offset(w * 0.14f, h * 0.42f),
                    size = Size(w * 0.72f, h * 0.44f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                // Gold chest trim
                drawRoundRect(
                    color = Color(0xFFFACC15),
                    topLeft = Offset(w * 0.14f, h * 0.42f),
                    size = Size(w * 0.72f, h * 0.44f),
                    cornerRadius = CornerRadius(10f, 10f),
                    style = Stroke(width = maxOf(2.5f, w * 0.055f))
                )
                // Center clasp
                drawRoundRect(
                    color = Color(0xFFFDE047),
                    topLeft = Offset(w * 0.43f, h * 0.54f),
                    size = Size(w * 0.14f, h * 0.16f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                // Corner spilled gems
                drawGoldGem(cx = w * 0.14f, cy = h * 0.8f, rw = w * 0.13f, rh = h * 0.11f)
                drawGoldGem(cx = w * 0.86f, cy = h * 0.8f, rw = w * 0.13f, rh = h * 0.11f)
            }
        }
    }
}

private fun DrawScope.drawGoldGem(cx: Float, cy: Float, rw: Float, rh: Float) {
    val outer = Path().apply {
        moveTo(cx - rw * 0.55f, cy - rh * 0.65f)
        lineTo(cx + rw * 0.55f, cy - rh * 0.65f)
        lineTo(cx + rw, cy - rh * 0.12f)
        lineTo(cx, cy + rh)
        lineTo(cx - rw, cy - rh * 0.12f)
        close()
    }
    drawPath(
        path = outer,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFFF59D), Color(0xFFFFB300), Color(0xFFEA580C)),
            startY = cy - rh,
            endY = cy + rh
        )
    )
    // Bright top facet
    val topFacet = Path().apply {
        moveTo(cx - rw * 0.52f, cy - rh * 0.62f)
        lineTo(cx + rw * 0.52f, cy - rh * 0.62f)
        lineTo(cx + rw * 0.34f, cy - rh * 0.12f)
        lineTo(cx - rw * 0.34f, cy - rh * 0.12f)
        close()
    }
    drawPath(topFacet, color = Color(0xFFFFFDE7).copy(alpha = 0.78f))
    // Center bottom facet
    val midFacet = Path().apply {
        moveTo(cx - rw * 0.34f, cy - rh * 0.12f)
        lineTo(cx + rw * 0.34f, cy - rh * 0.12f)
        lineTo(cx, cy + rh * 0.92f)
        close()
    }
    drawPath(midFacet, color = Color(0xFFFFCA28).copy(alpha = 0.85f))
}
