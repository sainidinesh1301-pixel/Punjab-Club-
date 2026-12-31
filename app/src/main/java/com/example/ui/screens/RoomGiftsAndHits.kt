package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.ui.components.COINS_PER_DIAMOND
import com.example.ui.components.DiamondCoinExchangePanel
import com.example.ui.components.GoldCoinIcon
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily
import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

data class ClubGiftItem(
    val id: String,
    val name: String,
    val shortLabel: String,
    val price: Int,
    val emoji: String,
    val accent: Color,
    val isDiamond: Boolean = false
)

data class SeatHitItem(
    val id: String,
    val emoji: String,
    val label: String,
    val accent: Color
)

data class ActiveGiftShow(
    val id: Long,
    val gift: ClubGiftItem,
    val senderName: String,
    val targetSeat: Int
)

data class ActiveSeatHitShow(
    val id: Long,
    val item: SeatHitItem,
    val senderName: String,
    val targetSeat: Int
)

val PUNJAB_CLUB_FINAL_DIAMOND_GIFTS = listOf(
    ClubGiftItem("rose_f", "Rose", "Rose", 10, "", Color(0xFFFF4081), isDiamond = true),
    ClubGiftItem("kiss_f", "Kiss", "Kiss", 10, "", Color(0xFFFF1744), isDiamond = true),
    ClubGiftItem("ice_cream_f", "Ice Cream", "Ice Cream", 10, "", Color(0xFFFFAB91), isDiamond = true),
    ClubGiftItem("cupid_arrow_f", "Cupid Arrow", "Cupid", 15, "", Color(0xFFF50057), isDiamond = true),
    ClubGiftItem("orange_juice_f", "Orange Juice", "Juice", 15, "", Color(0xFFFF9100), isDiamond = true),
    ClubGiftItem("letter_balloon_f", "Letter Balloon", "Letter", 20, "", Color(0xFFFF80AB), isDiamond = true),
    ClubGiftItem("landmine_f", "Landmine", "Landmine", 50, "", Color(0xFFFF7043), isDiamond = true),
    ClubGiftItem("garden_f", "Garden", "Garden", 100, "", Color(0xFFF48FB1), isDiamond = true),
    ClubGiftItem("colors_india_f", "Colors Of India", "India", 200, "", Color(0xFF40C4FF), isDiamond = true),
    ClubGiftItem("motor_boat_f", "Motor Boat", "Boat", 250, "", Color(0xFF00E5FF), isDiamond = true),
    ClubGiftItem("marry_me_f", "Marry Me", "Marry Me", 800, "", Color(0xFFEA80FC), isDiamond = true),
    ClubGiftItem("bounty_time_f", "Bounty Time", "Bounty", 1200, "", Color(0xFFFFD54F), isDiamond = true)
)

val PUNJAB_CLUB_PUNJABI_DIAMOND_GIFTS = listOf(
    ClubGiftItem("dil_love", "Dil Love", "Dil", 15, "", Color(0xFFFF1744), isDiamond = true),
    ClubGiftItem("punjabi_dhol", "Punjabi Dhol", "Dhol", 25, "", Color(0xFFFF9100), isDiamond = true),
    ClubGiftItem("gold_coins_rain", "Gold Coins Rain", "Coins", 80, "", Color(0xFFFFD54F), isDiamond = true),
    ClubGiftItem("grand_fireworks", "Grand Fireworks", "Fireworks", 90, "", Color(0xFF40C4FF), isDiamond = true),
    ClubGiftItem("royal_pagdi", "Royal Pagdi", "Pagdi", 200, "", Color(0xFFFFAB00), isDiamond = true)
)

val PUNJAB_CLUB_LUXURY_DIAMOND_GIFTS = listOf(
    ClubGiftItem("doughnut", "Doughnut", "Doughnut", 5, "", Color(0xFFFF80AB), isDiamond = true),
    ClubGiftItem("pani_puri", "Pani Puri", "Pani Puri", 400, "", Color(0xFF4CAF50), isDiamond = true),
    ClubGiftItem("big_eye_cat", "Big Eye Cat", "Big Eye Cat", 100, "", Color(0xFFFFE082), isDiamond = true),
    ClubGiftItem("love_castle", "Love Castle", "Love Castle", 500, "", Color(0xFFEA80FC), isDiamond = true),
    ClubGiftItem("fantasy_castle", "Fantasy Castle", "Fantasy", 1000, "", Color(0xFF69F0AE), isDiamond = true)
)

val PUNJAB_CLUB_DIAMOND_GIFTS = listOf(
    ClubGiftItem("rose_bouquet", "Rose Bouquet", "Rose", 5, "", Color(0xFFFF4081), isDiamond = true),
    ClubGiftItem("diamond_ring", "Diamond Ring", "Ring", 50, "", Color(0xFF40C4FF), isDiamond = true),
    ClubGiftItem("butterfly_fairy", "Butterfly Fairy", "Butterfly", 60, "", Color(0xFFB388FF), isDiamond = true),
    ClubGiftItem("golden_throne", "Golden Throne", "Throne", 120, "", Color(0xFFFFD54F), isDiamond = true),
    ClubGiftItem("private_jet", "Private Jet", "Jet", 150, "", Color(0xFF69F0AE), isDiamond = true)
)

val PUNJAB_CLUB_GIFTS = listOf(
    ClubGiftItem("crown", "Crown King", "Crown", 1000, "", Color(0xFFFFD54F)),
    ClubGiftItem("sher", "Sher Entry", "Sher", 2000, "", Color(0xFFFF9800)),
    ClubGiftItem("car", "Sports Car", "Car", 1500, "", Color(0xFF40C4FF)),
    ClubGiftItem("taj", "Taj Mahal", "Taj", 5000, "", Color(0xFFE040FB)),
    ClubGiftItem("bomb_blast", "Bomb Blast", "Bomb", 500, "", Color(0xFFFF5252))
)

val PUNJAB_SEAT_HITS = listOf(
    SeatHitItem("tamatar", "", "Tamatar", Color(0xFFE53935)),
    SeatHitItem("anda", "", "Anda", Color(0xFFFFECB3)),
    SeatHitItem("chappal", "", "Chappal", Color(0xFF42A5F5)),
    SeatHitItem("bomb", "", "Bomb", Color(0xFFFF7043))
)

/**
 * Shared in-session demo coins & diamonds balance for gifting inside Party & Live rooms.
 */
object ClubRoomDemoWallet {
    var coins by mutableIntStateOf(1600)
    var diamonds by mutableIntStateOf(207)
    @Volatile
    var onPersist: ((coins: Int, diamonds: Int) -> Unit)? = null

    fun persist() {
        onPersist?.invoke(coins, diamonds)
    }

    fun buyCoinsWithDiamonds(diamondCost: Int, coinReward: Int): Boolean {
        if (diamondCost <= 0 || coinReward <= 0 || diamonds < diamondCost) return false
        diamonds -= diamondCost
        coins += coinReward
        persist()
        return true
    }

    fun buyDiamondsWithCoins(coinCost: Int, diamondReward: Int): Boolean {
        if (coinCost <= 0 || diamondReward <= 0 || coins < coinCost) return false
        coins -= coinCost
        diamonds += diamondReward
        persist()
        return true
    }
}

/**
 * Tracks session gift combo meter shown in the floating banner above the gift panel.
 */
object ClubGiftComboTracker {
    var sentCount by mutableIntStateOf(0)
}

/**
 * Persists daily 10 Free Love Heart gifts (resets automatically every new calendar day).
 */
object FreeGiftStore {
    const val FREE_LOVE_HEART_ID = "love_heart_free"
    const val DAILY_FREE_LIMIT = 10
    private const val PREFS_NAME = "punjab_club_free_gifts_prefs"
    private const val KEY_DATE = "free_gift_date_key"
    private const val KEY_REMAINING = "free_gift_remaining"

    private val _remainingFlow = MutableStateFlow(DAILY_FREE_LIMIT)
    @Volatile
    private var lastLoadedDateKey: String? = null

    private fun todayKey(): String {
        val cal = Calendar.getInstance()
        return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
    }

    fun observe(context: Context): StateFlow<Int> {
        refreshForToday(context.applicationContext)
        return _remainingFlow.asStateFlow()
    }

    fun remaining(context: Context): Int {
        refreshForToday(context.applicationContext)
        return _remainingFlow.value
    }

    fun consume(context: Context, count: Int): Boolean {
        val appCtx = context.applicationContext
        refreshForToday(appCtx)
        val current = _remainingFlow.value
        if (count <= 0 || current < count) return false
        val next = (current - count).coerceAtLeast(0)
        val today = todayKey()
        appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_DATE, today)
            .putInt(KEY_REMAINING, next)
            .apply()
        lastLoadedDateKey = today
        _remainingFlow.value = next
        return true
    }

    private fun refreshForToday(context: Context) {
        val today = todayKey()
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedDate = prefs.getString(KEY_DATE, null)
        if (savedDate != today) {
            prefs.edit()
                .putString(KEY_DATE, today)
                .putInt(KEY_REMAINING, DAILY_FREE_LIMIT)
                .apply()
            lastLoadedDateKey = today
            _remainingFlow.value = DAILY_FREE_LIMIT
        } else if (lastLoadedDateKey != today) {
            lastLoadedDateKey = today
            _remainingFlow.value = prefs.getInt(KEY_REMAINING, DAILY_FREE_LIMIT).coerceIn(0, DAILY_FREE_LIMIT)
        }
    }
}

private enum class GiftSortOrder(val label: String) {
    DEFAULT("Default order"),
    PRICE_ASC("Low to High"),
    PRICE_DESC("High to Low")
}

private val MAIN_GIFT_CATEGORY_TABS = listOf(
    GiftCategoryTab.ACTIVITY,
    GiftCategoryTab.CLASSIC,
    GiftCategoryTab.FAMILY,
    GiftCategoryTab.FLYING,
    GiftCategoryTab.SURPRISE,
    GiftCategoryTab.HAND_DRAWN,
    GiftCategoryTab.ULTRA_STAR,
    GiftCategoryTab.RELATIONSHIP,
    GiftCategoryTab.FAME,
    GiftCategoryTab.PRIVILEGE,
    GiftCategoryTab.FILTERS
)

private val GIFT_SEND_QUANTITIES = listOf(19, 9, 3, 1)

fun formatClubCoins(amount: Int): String {
    return NumberFormat.getIntegerInstance(Locale.US).format(amount)
}

@Composable
fun ClubGiftAndHitSheet(
    isHindi: Boolean,
    senderName: String,
    seatCount: Int,
    initialTab: Int = 0, // 0 = Gifts, 1 = Seat Hit
    initialSeat: Int = 2,
    onDismiss: () -> Unit,
    onSendGift: (gift: ClubGiftItem, targetSeat: Int) -> Unit,
    onHitSeat: (item: SeatHitItem, targetSeat: Int) -> Unit,
    onOpenPkBattle: (() -> Unit)? = null
) {
    val fontFamily = brandFontFamily(isHindi)
    val context = LocalContext.current
    val profile by UserProfileStore.observe(context).collectAsState()
    val isOwnerAccount = remember(profile.userId, profile.nickname) {
        SellerStore.isOwnerAccount(context, profile.userId, profile.nickname)
    }
    val freeRemaining by FreeGiftStore.observe(context).collectAsState()
    val maxSeats = seatCount.coerceAtLeast(8)
    val activeTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    val targetSeat = remember(initialSeat, maxSeats) { initialSeat.coerceIn(1, maxSeats) }

    var selectedCategory by remember { mutableStateOf(GiftCategoryTab.CLASSIC) }
    var sortOrder by remember { mutableStateOf(GiftSortOrder.DEFAULT) }
    var selectedQty by remember { mutableIntStateOf(1) }
    var showQtyMenu by remember { mutableStateOf(false) }

    val baseEntries = OLA_STYLE_GIFT_CATEGORIES[selectedCategory]
        ?: OLA_STYLE_GIFT_CATEGORIES[GiftCategoryTab.CLASSIC].orEmpty()

    val displayedEntries = remember(selectedCategory, sortOrder, baseEntries) {
        when (sortOrder) {
            GiftSortOrder.DEFAULT -> baseEntries
            GiftSortOrder.PRICE_ASC -> baseEntries.sortedBy { it.item.price }
            GiftSortOrder.PRICE_DESC -> baseEntries.sortedByDescending { it.item.price }
        }
    }

    var selectedGiftId by remember(selectedCategory) {
        mutableStateOf(displayedEntries.firstOrNull()?.item?.id ?: "pani_puri")
    }
    val selectedEntry = displayedEntries.find { it.item.id == selectedGiftId }
        ?: displayedEntries.firstOrNull()

    // Hand-drawn strokes for the Hand-drawn tab interactive canvas
    val handDrawnPaths = remember { mutableStateListOf<List<Offset>>() }
    var activeStrokePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var handDrawnNotice by remember { mutableStateOf<String?>(null) }

    var showLowCoinsDialog by remember { mutableStateOf(false) }
    var lowBalanceIsDiamond by remember { mutableStateOf(true) }
    var showRechargeDialog by remember { mutableStateOf(false) }
    val diamonds = ClubRoomDemoWallet.diamonds

    LaunchedEffect(handDrawnNotice) {
        if (handDrawnNotice != null) {
            delay(2200L)
            handDrawnNotice = null
        }
    }

    // Continuous smooth animation clock shared across all gifts in the panel
    val infiniteTransition = rememberInfiniteTransition(label = "gift_panel_anim")
    val animPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gift_art_phase"
    )

    // Light scrim at the top so the 8 room seats above stay completely visible!
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(60f)
            .background(Color.Black.copy(alpha = 0.22f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .clickable(enabled = false) {},
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (activeTab == 0) {
                // Interactive Hand-drawn pad directly above the gift panel when Hand-drawn tab is active
                if (selectedCategory == GiftCategoryTab.HAND_DRAWN) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .height(140.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xD9101420))
                            .clickable(enabled = false) {}
                            .pointerInput(Unit) {
                                detectTapGestures { pos ->
                                    handDrawnPaths.add(listOf(pos, Offset(pos.x + 2f, pos.y + 2f)))
                                }
                            }
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { start ->
                                        activeStrokePoints = listOf(start)
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        activeStrokePoints = activeStrokePoints + change.position
                                    },
                                    onDragEnd = {
                                        if (activeStrokePoints.isNotEmpty()) {
                                            handDrawnPaths.add(activeStrokePoints)
                                            activeStrokePoints = emptyList()
                                        }
                                    },
                                    onDragCancel = {
                                        activeStrokePoints = emptyList()
                                    }
                                )
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.42f),
                                style = Stroke(
                                    width = 3f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                                ),
                                cornerRadius = CornerRadius(24f, 24f)
                            )
                            val strokeColor = selectedEntry?.item?.accent ?: Color(0xFFFF80AB)
                            handDrawnPaths.forEach { pts ->
                                if (pts.size >= 2) {
                                    val p = Path().apply {
                                        moveTo(pts.first().x, pts.first().y)
                                        for (i in 1 until pts.size) {
                                            lineTo(pts[i].x, pts[i].y)
                                        }
                                    }
                                    drawPath(
                                        path = p,
                                        color = strokeColor,
                                        style = Stroke(width = 9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                    )
                                }
                            }
                            if (activeStrokePoints.size >= 2) {
                                val p = Path().apply {
                                    moveTo(activeStrokePoints.first().x, activeStrokePoints.first().y)
                                    for (i in 1 until activeStrokePoints.size) {
                                        lineTo(activeStrokePoints[i].x, activeStrokePoints[i].y)
                                    }
                                }
                                drawPath(
                                    path = p,
                                    color = PureWhite,
                                    style = Stroke(width = 9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                        }
                        Text(
                            text = handDrawnNotice
                                ?: "Paint in the central area. Must paint at least 5 to gift! (${handDrawnPaths.size}/5)",
                            color = if (handDrawnNotice != null) Color(0xFFFFD54F) else PureWhite.copy(alpha = 0.72f),
                            fontFamily = PoppinsFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 8.dp, start = 12.dp, end = 44.dp)
                        )
                        if (handDrawnPaths.isNotEmpty()) {
                            IconButton(
                                onClick = { handDrawnPaths.clear() },
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Clear drawing",
                                    tint = PureWhite.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }

                // Floating notice banner (e.g. Free gift remaining or daily limit reached)
                if (selectedCategory != GiftCategoryTab.HAND_DRAWN && handDrawnNotice != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color(0xEE181A22))
                                .border(1.dp, Color(0xFFFFD54F).copy(alpha = 0.6f), RoundedCornerShape(50.dp))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                                .testTag("gift_notice_banner")
                        ) {
                            Text(
                                text = handDrawnNotice.orEmpty(),
                                color = Color(0xFFFFD54F),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Floating combo progress bar right above the dark gift panel
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xE81C2133), Color(0xE8241C3A))
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isHindi) {
                            "3 से ज़्यादा गिफ्ट भेजकर इफेक्ट बढ़ाएं!"
                        } else {
                            "Send more than 3 gifts to level up gift effects!"
                        },
                        color = PureWhite.copy(alpha = 0.92f),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val shownCount = ClubGiftComboTracker.sentCount.coerceAtMost(19)
                        Text(
                            text = "$shownCount/19",
                            color = Color(0xFF40C4FF),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                        listOf(
                            Triple(GiftArtKind.CROWN, "x3", Color(0xFFFFD54F)),
                            Triple(GiftArtKind.RING, "x9", Color(0xFFFF80AB)),
                            Triple(GiftArtKind.CASTLE, "x19", Color(0xFF7C4DFF))
                        ).forEachIndexed { idx, (kind, badge, clr) ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                AnimatedGiftArtwork(
                                    artKind = kind,
                                    accent = clr,
                                    phase = animPhase + idx * 0.9f,
                                    size = 20.dp
                                )
                                Text(
                                    text = badge,
                                    color = clr,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.5.sp
                                )
                            }
                        }
                    }
                }
            }

            // Bottom half dark Ola-style gift panel (keeps top seats completely visible)
            Surface(
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
                color = Color(0xFF14151B),
                tonalElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 10.dp)
                ) {
                    if (activeTab == 0) {
                        // 1. Horizontal Category Bar (11 categories + Parcel pill on right)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LazyRow(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                items(MAIN_GIFT_CATEGORY_TABS) { tab ->
                                    val isTabSelected = tab == selectedCategory
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clickable { selectedCategory = tab }
                                            .padding(horizontal = 2.dp, vertical = 6.dp)
                                            .testTag("gift_category_${tab.name.lowercase()}")
                                    ) {
                                        Text(
                                            text = tab.label,
                                            color = if (isTabSelected) PureWhite else PureWhite.copy(alpha = 0.65f),
                                            fontFamily = PoppinsFontFamily,
                                            fontWeight = if (isTabSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                            fontSize = 15.sp,
                                            maxLines = 1
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(24.dp)
                                                .height(3.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(
                                                    if (isTabSelected) Color(0xFF1CC569) else Color.Transparent
                                                )
                                        )
                                    }
                                }
                            }

                            // Trailing Parcel pill button matching screenshot red circle (enlarged!)
                            val isParcelSelected = selectedCategory == GiftCategoryTab.PARCEL
                            Row(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(
                                        if (isParcelSelected) Color(0xFF1CC569) else Color(0xFF1B1E28)
                                    )
                                    .border(
                                        width = 1.8.dp,
                                        color = if (isParcelSelected) Color(0xFF1CC569) else Color(0xFFC6FF00),
                                        shape = RoundedCornerShape(50.dp)
                                    )
                                    .clickable { selectedCategory = GiftCategoryTab.PARCEL }
                                    .padding(horizontal = 16.dp, vertical = 9.dp)
                                    .testTag("gift_category_parcel"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Canvas(modifier = Modifier.size(18.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    // Handle
                                    drawRoundRect(
                                        color = Color(0xFFFACC15),
                                        topLeft = Offset(w * 0.28f, h * 0.08f),
                                        size = Size(w * 0.44f, h * 0.28f),
                                        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                                        style = Stroke(width = 2.4f)
                                    )
                                    // Bag body
                                    drawRoundRect(
                                        color = Color(0xFFFACC15),
                                        topLeft = Offset(w * 0.10f, h * 0.26f),
                                        size = Size(w * 0.80f, h * 0.64f),
                                        cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
                                    )
                                    // Pocket clasp
                                    drawRoundRect(
                                        color = Color(0xFF854D0E),
                                        topLeft = Offset(w * 0.30f, h * 0.56f),
                                        size = Size(w * 0.40f, h * 0.20f),
                                        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                                    )
                                }
                                Text(
                                    text = GiftCategoryTab.PARCEL.label,
                                    color = if (isParcelSelected) PureWhite else Color(0xFFC6FF00),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.5.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        // Thin divider
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(0.8.dp)
                                .background(Color.White.copy(alpha = 0.08f))
                        )

                        // 2. Sort row ("Default order v")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        sortOrder = when (sortOrder) {
                                            GiftSortOrder.DEFAULT -> GiftSortOrder.PRICE_ASC
                                            GiftSortOrder.PRICE_ASC -> GiftSortOrder.PRICE_DESC
                                            GiftSortOrder.PRICE_DESC -> GiftSortOrder.DEFAULT
                                        }
                                    }
                                    .padding(horizontal = 4.dp, vertical = 4.dp)
                                    .testTag("gift_sort_toggle")
                            ) {
                                Text(
                                    text = sortOrder.label,
                                    color = PureWhite.copy(alpha = 0.72f),
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDropDown,
                                    contentDescription = "Sort gifts",
                                    tint = PureWhite.copy(alpha = 0.72f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // 3. Large 3-Column Animated Gift Grid (shows Love Bomb, Love Heart Free, Golden Soccer big!)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 248.dp, max = 290.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            displayedEntries.chunked(3).forEachIndexed { rowIdx, rowGifts ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowGifts.forEachIndexed { colIdx, entry ->
                                        val flatIdx = rowIdx * 3 + colIdx
                                        val isSelected = selectedEntry?.item?.id == entry.item.id
                                        OlaGiftGridCard(
                                            entry = entry,
                                            isSelected = isSelected,
                                            animPhase = animPhase + flatIdx * 0.45f,
                                            freeRemaining = if (entry.item.id == FreeGiftStore.FREE_LOVE_HEART_ID) freeRemaining else null,
                                            onClick = { selectedGiftId = entry.item.id },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("club_gift_${entry.item.id}")
                                        )
                                    }
                                    repeat(3 - rowGifts.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // 4. Enlarged Pinned Bottom Bar: Left Diamond 207 pill | Right 1^ Qty selector + Bright Send button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Bottom-Left: Large Yellow Diamond balance (tapping opens Recharge modal)
                            Row(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFF232633))
                                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                                    .clickable { showRechargeDialog = true }
                                    .padding(horizontal = 16.dp)
                                    .testTag("gift_sheet_bottom_balance_pill"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                SmallDiamondGemIcon(sizeDp = 22)
                                Text(
                                    text = formatClubCoins(diamonds),
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "Recharge diamonds",
                                    tint = PureWhite.copy(alpha = 0.80f),
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            // Bottom-Right: Enlarged Quantity Selector pill (1, 3, 9, 19) + Bright Send button
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(0.dp)
                            ) {
                                Box {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp))
                                            .background(Color(0xFF262936))
                                            .border(
                                                1.5.dp,
                                                Color(0xFF84CC16),
                                                RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp)
                                            )
                                            .clickable { showQtyMenu = true }
                                            .padding(horizontal = 18.dp)
                                            .testTag("gift_quantity_selector")
                                    ) {
                                        Text(
                                            text = "$selectedQty",
                                            color = PureWhite,
                                            fontFamily = PoppinsFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.KeyboardArrowUp,
                                            contentDescription = "Choose gift quantity",
                                            tint = PureWhite.copy(alpha = 0.90f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = showQtyMenu,
                                        onDismissRequest = { showQtyMenu = false },
                                        modifier = Modifier
                                            .background(Color(0xFF222430))
                                            .width(68.dp)
                                    ) {
                                        GIFT_SEND_QUANTITIES.forEach { qtyOption ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = "$qtyOption",
                                                        color = if (qtyOption == selectedQty) Color(0xFF1CC569) else PureWhite,
                                                        fontFamily = PoppinsFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                },
                                                onClick = {
                                                    selectedQty = qtyOption
                                                    showQtyMenu = false
                                                },
                                                modifier = Modifier.testTag("gift_qty_option_$qtyOption")
                                            )
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFFA3F72E), Color(0xFF4ADE80))
                                            )
                                        )
                                        .clickable {
                                            val chosen = selectedEntry?.item ?: return@clickable
                                            if (selectedCategory == GiftCategoryTab.HAND_DRAWN && handDrawnPaths.size < 5) {
                                                handDrawnNotice = "Paint at least 5 strokes in the box!"
                                                return@clickable
                                            }
                                            val isFreeGift = chosen.id == FreeGiftStore.FREE_LOVE_HEART_ID || chosen.price == 0
                                            if (isFreeGift) {
                                                val available = FreeGiftStore.remaining(context)
                                                when {
                                                    available <= 0 -> {
                                                        handDrawnNotice = if (isHindi) {
                                                            "आज के 10 Free gift खत्म! कल फिर 10 मिलेंगे।"
                                                        } else {
                                                            "Today's 10 Free gifts used! Come back tomorrow."
                                                        }
                                                    }
                                                    available < selectedQty -> {
                                                        handDrawnNotice = if (isHindi) {
                                                            "सिर्फ $available Free gift बचे हैं!"
                                                        } else {
                                                            "Only $available Free gifts left today!"
                                                        }
                                                    }
                                                    else -> {
                                                        FreeGiftStore.consume(context, selectedQty)
                                                        ClubGiftComboTracker.sentCount += selectedQty
                                                        val leftAfter = FreeGiftStore.remaining(context)
                                                        handDrawnNotice = if (isHindi) {
                                                            "Free gift भेजा गया! आज $leftAfter/10 बचे"
                                                        } else {
                                                            "Free gift sent! $leftAfter/10 left today"
                                                        }
                                                        val displayGift = chosen.copy(
                                                            name = if (selectedQty > 1) "${chosen.name} x$selectedQty" else chosen.name,
                                                            shortLabel = if (selectedQty > 1) "${chosen.shortLabel} x$selectedQty" else chosen.shortLabel,
                                                            price = 0
                                                        )
                                                        onSendGift(displayGift, targetSeat)
                                                    }
                                                }
                                                return@clickable
                                            }
                                            val totalCost = chosen.price * selectedQty
                                            if (ClubRoomDemoWallet.diamonds < totalCost) {
                                                lowBalanceIsDiamond = true
                                                showLowCoinsDialog = true
                                            } else {
                                                ClubRoomDemoWallet.diamonds -= totalCost
                                                ClubRoomDemoWallet.persist()
                                                ClubGiftComboTracker.sentCount += selectedQty
                                                if (selectedCategory == GiftCategoryTab.HAND_DRAWN) {
                                                    handDrawnPaths.clear()
                                                }
                                                val displayGift = chosen.copy(
                                                    name = if (selectedQty > 1) "${chosen.name} x$selectedQty" else chosen.name,
                                                    shortLabel = if (selectedQty > 1) "${chosen.shortLabel} x$selectedQty" else chosen.shortLabel,
                                                    price = totalCost
                                                )
                                                onSendGift(displayGift, targetSeat)
                                            }
                                        }
                                        .padding(horizontal = 28.dp)
                                        .testTag("gift_send_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isHindi) "भेजें" else "Send",
                                        color = Color(0xFF091B09),
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 17.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    } else {
                        // Seat Hit prank mode (preserving seat-tap prank actions cleanly without Seat 1 / Seat 2 selector row)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isHindi) "सीट $targetSeat पर मस्ती" else "Seat $targetSeat Fun Hit",
                                color = PureWhite,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("club_gift_sheet_close")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close",
                                    tint = PureWhite.copy(alpha = 0.85f)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PUNJAB_SEAT_HITS.forEach { hit ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(hit.accent.copy(alpha = 0.18f))
                                        .border(1.2.dp, hit.accent.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                                        .clickable { onHitSeat(hit, targetSeat) }
                                        .padding(vertical = 18.dp, horizontal = 4.dp)
                                        .testTag("club_seat_hit_${hit.id}")
                                ) {
                                    Text(
                                        text = hit.label,
                                        color = PureWhite,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRechargeDialog) {
        ClubRoomRechargeDialog(
            isHindi = isHindi,
            onDismiss = { showRechargeDialog = false }
        )
    }

    if (showLowCoinsDialog) {
        val blockDiamondRefill = lowBalanceIsDiamond && !isOwnerAccount
        AlertDialog(
            onDismissRequest = { showLowCoinsDialog = false },
            containerColor = Color(0xFF1E1B26),
            title = {
                Text(
                    text = if (lowBalanceIsDiamond) {
                        "Diamond khatam ho gaye ji!"
                    } else {
                        "Coins khatam ho gaye ji!"
                    },
                    color = if (lowBalanceIsDiamond) Color(0xFF80D8FF) else ClubYellow,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp
                )
            },
            text = {
                Text(
                    text = if (blockDiamondRefill) {
                        "Seller se Diamond lein ya Badli (Coins → Diamond) se badal lein ji!"
                    } else {
                        "Recharge karo ji!\n\n(Note: Real billing is not connected in this preview, so you can refill free demo ${if (lowBalanceIsDiamond) "diamonds" else "coins"} to keep testing.)"
                    },
                    color = PureWhite.copy(alpha = 0.88f),
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                if (blockDiamondRefill) {
                    Button(
                        onClick = {
                            showLowCoinsDialog = false
                            showRechargeDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF40C4FF),
                            contentColor = Color(0xFF141418)
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("club_open_badli_from_low_diamonds")
                    ) {
                        Text(
                            text = "Badli Kholo",
                            fontWeight = FontWeight.Black
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            if (lowBalanceIsDiamond) {
                                ClubRoomDemoWallet.diamonds = 10000
                            } else {
                                ClubRoomDemoWallet.coins = 10000
                            }
                            ClubRoomDemoWallet.persist()
                            showLowCoinsDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (lowBalanceIsDiamond) Color(0xFF40C4FF) else ClubYellow,
                            contentColor = Color(0xFF141418)
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("club_refill_demo_coins")
                    ) {
                        Text(
                            text = if (lowBalanceIsDiamond) "Refill Demo Diamonds" else "Refill Demo Coins",
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLowCoinsDialog = false },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("OK", color = PureWhite.copy(alpha = 0.8f), fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun OlaGiftGridCard(
    entry: CatalogGiftEntry,
    isSelected: Boolean,
    animPhase: Float,
    freeRemaining: Int? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gift = entry.item
    val isFreeGift = gift.price == 0 || freeRemaining != null
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isSelected) Color(0xFF252B3D) else Color(0xFF191C26)
            )
            .border(
                width = if (isSelected) 2.dp else 0.9.dp,
                color = if (isSelected) Color(0xFF84CC16) else Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 5.dp)
    ) {
        if (entry.badge != null) {
            val badgeBg = when (entry.badge) {
                "NEW" -> Color(0xFFFF2E54)
                "FREE" -> Color(0xFF1CC569)
                else -> Color(0xFFFFB300)
            }
            val badgeFg = if (entry.badge == "NEW" || entry.badge == "FREE") PureWhite else Color(0xFF1E1400)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 3.dp, top = 2.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(badgeBg)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = entry.badge,
                    color = badgeFg,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.5.sp,
                    maxLines = 1
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(contentAlignment = Alignment.Center) {
                AnimatedGiftArtwork(
                    artKind = entry.artStyle,
                    accent = gift.accent,
                    phase = animPhase,
                    size = 72.dp,
                    modifier = Modifier.scale(if (isSelected) 1.07f else 1f)
                )
                if (freeRemaining != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .clip(RoundedCornerShape(50.dp))
                            .background(
                                if (freeRemaining > 0) Color(0xFF4B5563).copy(alpha = 0.94f)
                                else Color(0xFFB91C1C).copy(alpha = 0.94f)
                            )
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                            .testTag("free_gift_count_badge")
                    ) {
                        Text(
                            text = "x$freeRemaining",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = gift.shortLabel,
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(3.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                SmallDiamondGemIcon(sizeDp = 15)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isFreeGift) "Free" else formatClubCoins(gift.price),
                    color = if (isFreeGift) Color(0xFF4ADE80) else Color(0xFFFFE082),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SmallDiamondGemIcon(sizeDp: Int) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.22f, h * 0.14f)
            lineTo(w * 0.78f, h * 0.14f)
            lineTo(w * 0.96f, h * 0.42f)
            lineTo(w * 0.50f, h * 0.94f)
            lineTo(w * 0.04f, h * 0.42f)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                listOf(Color(0xFFFFF59D), Color(0xFFFFCA28), Color(0xFFFF8F00))
            )
        )
    }
}

@Composable
fun FullScreenGiftAnimationOverlay(
    show: ActiveGiftShow?,
    onFinished: () -> Unit
) {
    LaunchedEffect(show?.id) {
        if (show != null) {
            delay(3800L)
            onFinished()
        }
    }

    AnimatedVisibility(
        visible = show != null,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(260)),
        modifier = Modifier
            .fillMaxSize()
            .zIndex(95f)
    ) {
        val current = show ?: return@AnimatedVisibility
        val catalogEntry = remember(current.gift.id) {
            OLA_STYLE_GIFT_CATEGORIES.values.flatten().find { it.item.id == current.gift.id }
        }
        val artStyle = catalogEntry?.artStyle ?: GiftArtKind.HEART
        val comboTag = remember(current.gift.name) {
            Regex("""x(19|9|3)\b""").find(current.gift.name)?.value
        }

        // Master 0 -> 1 flight timeline:
        // 0.00..0.24: Pop-in burst in center screen
        // 0.24..0.64: Grand sparkling showcase in center
        // 0.64..1.00: Soars up directly toward the recipient's top seat with comet tail!
        val flightProgress = remember(current.id) { Animatable(0f) }
        LaunchedEffect(current.id) {
            flightProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 3600, easing = LinearEasing)
            )
        }

        val infinite = rememberInfiniteTransition(label = "gift_show_spark")
        val artPhase by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "gift_show_art_phase"
        )
        val pulse by infinite.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(
                animation = tween(480, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "gift_show_pulse"
        )

        val t = flightProgress.value
        val seatIndex = current.targetSeat.coerceIn(1, 8)
        val targetSeatXFraction = 0.08f + ((seatIndex - 1) / 7f) * 0.84f
        val flyFrac = ((t - 0.64f) / 0.36f).coerceIn(0f, 1f)
        val easedFly = FastOutSlowInEasing.transform(flyFrac)

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            current.gift.accent.copy(alpha = 0.44f * (1f - easedFly * 0.65f)),
                            Color(0xB8090B14),
                            Color(0xCC040509)
                        )
                    )
                )
                .clickable(onClick = onFinished)
                .testTag("fullscreen_gift_overlay")
        ) {
            val wPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
            val hPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

            val curXFraction = 0.50f + (targetSeatXFraction - 0.50f) * easedFly
            val curYFraction = 0.46f + (0.12f - 0.46f) * easedFly
            val popScale = when {
                t < 0.16f -> (t / 0.16f) * 1.15f
                t < 0.24f -> 1.15f - ((t - 0.16f) / 0.08f) * 0.15f
                t >= 0.64f -> 1f - easedFly * 0.58f
                else -> 1f
            }

            // Full-screen firework rays, burst rings, and comet trail canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(wPx * curXFraction, hPx * curYFraction)
                val accent = current.gift.accent

                // Expanding shockwave rings during showcase & arrival
                val ringRadius = (t * 2.2f % 1f) * wPx * 0.52f
                drawCircle(
                    color = accent.copy(alpha = (1f - (ringRadius / (wPx * 0.55f))).coerceIn(0f, 0.55f)),
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = 6f)
                )

                // Sunburst golden & accent beams
                for (ray in 0 until 12) {
                    val angle = artPhase + ray * (PI.toFloat() / 6f)
                    val len = wPx * 0.36f * (0.65f + 0.35f * sin(artPhase * 2f + ray))
                    drawLine(
                        color = if (ray % 2 == 0) accent.copy(alpha = 0.28f) else Color(0xFFFFD54F).copy(alpha = 0.24f),
                        start = center,
                        end = Offset(center.x + cos(angle) * len, center.y + sin(angle) * len),
                        strokeWidth = 5f,
                        cap = StrokeCap.Round
                    )
                }

                // 24 confetti / firework sparkles orbiting & radiating across the screen
                for (p in 0 until 24) {
                    val a = artPhase * (if (p % 2 == 0) 1.3f else -0.9f) + p * 0.2618f
                    val dist = wPx * (0.14f + 0.34f * ((p * 0.37f + t * 1.4f) % 1f))
                    val px = center.x + cos(a) * dist
                    val py = center.y + sin(a) * dist
                    val pColor = when (p % 3) {
                        0 -> Color(0xFFFFD54F)
                        1 -> accent
                        else -> PureWhite
                    }
                    drawCircle(
                        color = pColor.copy(alpha = 0.85f),
                        radius = 4f + (p % 4) * 2.2f,
                        center = Offset(px, py)
                    )
                }

                // Comet trail behind the flying gift as it rockets toward the target seat
                if (easedFly > 0.02f) {
                    val startPt = Offset(wPx * 0.50f, hPx * 0.46f)
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, accent.copy(alpha = 0.7f), Color(0xFFFFF59D)),
                            start = startPt,
                            end = center
                        ),
                        start = startPt,
                        end = center,
                        strokeWidth = 14f,
                        cap = StrokeCap.Round
                    )
                }

                // Seat arrival burst glow ring at the top seat!
                if (easedFly > 0.55f) {
                    val hitGlow = ((easedFly - 0.55f) / 0.45f).coerceIn(0f, 1f)
                    drawCircle(
                        color = Color(0xFFFFD54F).copy(alpha = (1f - hitGlow) * 0.8f),
                        radius = 42f + hitGlow * 120f,
                        center = Offset(wPx * targetSeatXFraction, hPx * 0.12f),
                        style = Stroke(width = 8f)
                    )
                }
            }

            // Flying & scaling main Animated Gift Artwork
            val boxSizePx = with(androidx.compose.ui.platform.LocalDensity.current) { 188.dp.toPx() }
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (wPx * curXFraction - boxSizePx / 2f).roundToInt(),
                            y = (hPx * curYFraction - boxSizePx / 2f).roundToInt()
                        )
                    }
                    .size(188.dp)
                    .scale(popScale * pulse),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(172.dp)
                        .clip(CircleShape)
                        .background(current.gift.accent.copy(alpha = 0.24f))
                        .border(2.dp, Color(0xFFFFD54F).copy(alpha = 0.78f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedGiftArtwork(
                        artKind = artStyle,
                        accent = current.gift.accent,
                        phase = artPhase,
                        size = 136.dp
                    )
                }
            }

            // Center announcement banner (fades cleanly as the gift rockets to the seat)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 96.dp)
                    .alpha((1f - easedFly * 1.15f).coerceIn(0f, 1f))
            ) {
                if (comboTag != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFFF9100), Color(0xFFFF2E54))
                                )
                            )
                            .padding(horizontal = 18.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "COMBO $comboTag",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Text(
                    text = current.gift.name,
                    color = ClubYellow,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 26.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.62f),
                    modifier = Modifier.border(
                        1.dp,
                        current.gift.accent.copy(alpha = 0.55f),
                        RoundedCornerShape(16.dp)
                    )
                ) {
                    Text(
                        text = "${current.senderName} ne Seat ${current.targetSeat} wale ko ${current.gift.name} bheja!\nBache hue Diamond: ${formatClubCoins(ClubRoomDemoWallet.diamonds)}",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        lineHeight = 22.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}


@Composable
fun FullScreenSeatHitOverlay(
    show: ActiveSeatHitShow?,
    onFinished: () -> Unit
) {
    LaunchedEffect(show?.id) {
        if (show != null) {
            delay(3000L)
            onFinished()
        }
    }

    AnimatedVisibility(
        visible = show != null,
        enter = fadeIn(tween(140)),
        exit = fadeOut(tween(240)),
        modifier = Modifier
            .fillMaxSize()
            .zIndex(96f)
    ) {
        val current = show ?: return@AnimatedVisibility
        val scaleAnim = remember(current.id) { Animatable(0.15f) }
        val spinAnim = remember(current.id) { Animatable(-28f) }

        LaunchedEffect(current.id) {
            scaleAnim.animateTo(
                targetValue = 1.05f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
            spinAnim.animateTo(0f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }

        val infinite = rememberInfiniteTransition(label = "hit_wobble")
        val wobble by infinite.animateFloat(
            initialValue = -7f,
            targetValue = 7f,
            animationSpec = infiniteRepeatable(
                animation = tween(160, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "hit_wobble_deg"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(onClick = onFinished)
                .testTag("fullscreen_seat_hit_overlay"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .scale(scaleAnim.value)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFE53935),
                    shadowElevation = 8.dp
                ) {
                    Text(
                        text = "${current.senderName} ne Seat ${current.targetSeat} wale ko ${current.item.label} mara!",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        lineHeight = 25.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

/**
 * Punjab Club Wallet Recharge modal opened directly by tapping Diamond or Coin balance in Gift sheet.
 * Allows instant refill of demo diamonds & coins with live real-time balance updates.
 */
@Composable
fun ClubRoomRechargeDialog(
    isHindi: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val profile by UserProfileStore.observe(context).collectAsState()
    val isOwnerAccount = remember(profile.userId, profile.nickname) {
        SellerStore.isOwnerAccount(context, profile.userId, profile.nickname)
    }
    var toastNotice by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(toastNotice) {
        if (toastNotice != null) {
            delay(2200L)
            toastNotice = null
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF161520),
        tonalElevation = 12.dp,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isHindi) "वॉलेट रिचार्ज" else "Wallet Recharge",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("recharge_dialog_close")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = PureWhite.copy(alpha = 0.8f)
                    )
                }
            }
        },
        text = {
            var selectedRechargeTab by remember { mutableIntStateOf(0) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Current live balance card - clicking switches tab
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF281F0E), Color(0xFF1E1728))
                            )
                        )
                        .border(1.2.dp, Color(0xFFFFD54F).copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { selectedRechargeTab = 0 }
                    ) {
                        Text(
                            text = if (isHindi) "मेरे डायमंड" else "My Diamonds",
                            color = Color(0xFFFFE082),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = formatClubCoins(ClubRoomDemoWallet.diamonds),
                                color = Color(0xFFFFD54F),
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(28.dp)
                            .background(Color.White.copy(alpha = 0.2f))
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { selectedRechargeTab = 1 }
                    ) {
                        Text(
                            text = if (isHindi) "मेरे कॉइन्स" else "My Coins",
                            color = ClubYellow,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = formatClubCoins(ClubRoomDemoWallet.coins),
                                color = ClubYellow,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                        }
                    }
                }

                // ============ DEDICATED GREEN TABS: DIAMONDS & COINS ============
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Diamonds Tab (GREEN)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selectedRechargeTab == 0) Color(0xFF16A34A) else Color(0xFF14532D).copy(alpha = 0.45f)
                            )
                            .border(
                                width = if (selectedRechargeTab == 0) 2.dp else 1.dp,
                                color = if (selectedRechargeTab == 0) Color(0xFF4ADE80) else Color(0xFF22C55E).copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedRechargeTab = 0 }
                            .testTag("recharge_tab_diamonds"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SmallDiamondGemIcon(sizeDp = 18)
                            Text(
                                text = if (isHindi) "डायमंड्स" else "Diamonds",
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = if (selectedRechargeTab == 0) FontWeight.Black else FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }
                    }

                    // Coins Tab (GREEN)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selectedRechargeTab == 1) Color(0xFF16A34A) else Color(0xFF14532D).copy(alpha = 0.45f)
                            )
                            .border(
                                width = if (selectedRechargeTab == 1) 2.dp else 1.dp,
                                color = if (selectedRechargeTab == 1) Color(0xFF4ADE80) else Color(0xFF22C55E).copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedRechargeTab = 1 }
                            .testTag("recharge_tab_coins"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GoldCoinIcon(size = 18.dp)
                            Text(
                                text = if (isHindi) "कॉइन्स" else "Coins",
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = if (selectedRechargeTab == 1) FontWeight.Black else FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                }

                if (toastNotice != null) {
                    Text(
                        text = toastNotice!!,
                        color = Color(0xFF69F0AE),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1B3826))
                            .padding(vertical = 4.dp, horizontal = 8.dp)
                    )
                }

                // Section: Diamonds Refill Packs (when Diamonds tab active)
                if (selectedRechargeTab == 0) {
                    if (isOwnerAccount) {
                        Text(
                            text = if (isHindi) "डायमंड रिचार्ज पैक्स" else "Diamond Recharge Packs",
                            color = Color(0xFFFFD54F),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )

                        val diamondPacks = listOf(
                            1000 to "₹100",
                            5000 to "₹500",
                            10000 to "₹1,000",
                            50000 to "₹5,000",
                            100000 to "₹10,000"
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            diamondPacks.forEach { (amount, inrRate) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF222030))
                                        .border(1.dp, Color(0xFFFFD54F).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        ClubRoomDemoWallet.diamonds += amount
                                        ClubRoomDemoWallet.persist()
                                        toastNotice = "+${formatClubCoins(amount)} Diamonds Safaltapoorvak Jud Gaye Ji!"
                                    }
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                                    .testTag("recharge_pack_diamond_$amount"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "+${formatClubCoins(amount)} Diamonds",
                                        color = PureWhite,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(Color(0xFF2B2108))
                                        .border(1.2.dp, ClubYellow, RoundedCornerShape(50.dp))
                                        .padding(horizontal = 14.dp, vertical = 5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = inrRate,
                                        color = ClubYellow,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = if (isHindi) {
                            "डायमंड लेने के लिए आधिकारिक सेलर से संपर्क करें या बदली से बदलें।"
                        } else {
                            "Diamond lene ke liye official Seller se sampark karein ya Badli se badlein."
                        },
                        color = PureWhite.copy(alpha = 0.78f),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF222030))
                            .border(1.dp, Color(0xFF40C4FF).copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("non_owner_diamond_notice")
                    )
                }
                }

                // Section: Coin Refill Packs (when Coins tab active)
                if (selectedRechargeTab == 1) {
                    Text(
                        text = if (isHindi) "कॉइन रिचार्ज पैक्स" else "Coin Recharge Packs",
                        color = ClubYellow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    val coinPacks = listOf(10000, 50000, 100000)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        coinPacks.forEach { amount ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF262018))
                                    .border(1.2.dp, ClubYellow.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        ClubRoomDemoWallet.coins += amount
                                        ClubRoomDemoWallet.persist()
                                        toastNotice = "+${formatClubCoins(amount)} Coins Safaltapoorvak Jud Gaye Ji!"
                                    }
                                    .padding(vertical = 10.dp, horizontal = 4.dp)
                                    .testTag("recharge_pack_coin_$amount"),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "+${formatClubCoins(amount)}",
                                        color = ClubYellow,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 0: Two-way Badli (10 Diamond <-> 1000 Coins) for ALL IDs
                DiamondCoinExchangePanel(
                    diamonds = ClubRoomDemoWallet.diamonds,
                    coins = ClubRoomDemoWallet.coins,
                    onDiamondToCoins = { diamondAmount ->
                        val rewardCoins = diamondAmount * COINS_PER_DIAMOND
                        val ok = ClubRoomDemoWallet.buyCoinsWithDiamonds(diamondAmount, rewardCoins)
                        toastNotice = if (ok) {
                            "Badli safal! -$diamondAmount 💎 → +$rewardCoins Coins"
                        } else {
                            "Balance kam hai"
                        }
                        ok
                    },
                    onCoinsToDiamond = { coinAmount ->
                        val rewardDiamonds = coinAmount / COINS_PER_DIAMOND
                        val ok = ClubRoomDemoWallet.buyDiamondsWithCoins(coinAmount, rewardDiamonds)
                        toastNotice = if (ok) {
                            "Badli safal! -$coinAmount Coins → +$rewardDiamonds 💎"
                        } else {
                            "Balance kam hai"
                        }
                        ok
                    }
                )

                // Official Admin VIP Recharge Note
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF1E1724))
                        .border(1.dp, Color(0xFFAB47BC).copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "VIP Official Recharge / वीआईपी रिचार्ज",
                        color = Color(0xFFCE93D8),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Dinesh Saini Ji UPI: sainidinesh1301@okhdfcbank\n(Head: Rishi Saini 2023702660 | Anuj Saini 2081878495)",
                        color = PureWhite.copy(alpha = 0.78f),
                        fontSize = 10.5.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB300), contentColor = Color.Black),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("recharge_dialog_done")
            ) {
                Text(
                    text = if (isHindi) "पूर्ण (बंद करें)" else "Done",
                    fontWeight = FontWeight.Black
                )
            }
        }
    )
}

