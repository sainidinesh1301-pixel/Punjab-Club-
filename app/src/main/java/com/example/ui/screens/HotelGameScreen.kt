package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.InkBlack
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

// Rich 2.5D HAGO Hotel palette matching every video frame!
private val LawnTop = Color(0xFF56BF38)
private val LawnBottom = Color(0xFF43A328)
private val LawnShadow = Color(0xFF2E7D1B)

private val TreeDark = Color(0xFF166F33)
private val TreeMid = Color(0xFF29A243)
private val TreeLight = Color(0xFF5FD361)
private val TrunkDark = Color(0xFF5D4037)
private val TrunkLight = Color(0xFF8D6E63)

private val TileLight = Color(0xFFAADAF0)
private val TileDark = Color(0xFF8FC8E2)
private val TileBevel = Color(0xFF7BB8D6)

private val CarpetBorder = Color(0xFF0A7DAA)
private val CarpetBody = Color(0xFF169FD2)
private val CarpetLightBand = Color(0xFF25B3E3)
private val CarpetStar = Color(0xFF66EEFF)

private val WallFrontA = Color(0xFF7ED0F2)
private val WallFrontB = Color(0xFF62BCE4)
private val WallCapCream = Color(0xFFFFD8A8)
private val WallCapShade = Color(0xFFE8BA82)
private val WallBaseShadow = Color(0xFF263238)
private val DoorWood = Color(0xFF5E361E)
private val DoorWoodLight = Color(0xFF8A522E)

private val ParquetLight = Color(0xFFF2A65A)
private val ParquetMid = Color(0xFFE09143)
private val ParquetDark = Color(0xFFC4772C)

private val BedCoral = Color(0xFFF46936)
private val BedCoralDark = Color(0xFFBF461B)
private val BedBlanket = Color(0xFF7BA9CC)
private val BedBlanketTop = Color(0xFF9BC5E3)
private val BedBlanketFold = Color(0xFFEBF5FC)
private val BedPillow = Color(0xFFFFFFFF)
private val BedPillowShade = Color(0xFFDDEBF5)

private val NightOrange = Color(0xFFEC7A24)
private val NightOrangeTop = Color(0xFFFF9E4A)
private val NightOrangeDark = Color(0xFFB85610)

private val SofaTan = Color(0xFFD5B596)
private val SofaTanShade = Color(0xFFB89575)
private val SofaArm = Color(0xFFF46B25)
private val SofaArmDark = Color(0xFFC44D12)

private val DeskFront = Color(0xFFC8783A)
private val DeskTop = Color(0xFFE7A160)
private val DeskDark = Color(0xFF8A4B1D)
private val DeskWhiteTop = Color(0xFFF7FAFC)

private val BinYellow = Color(0xFFFBD82C)
private val BinYellowDark = Color(0xFFC7A010)
private val BinInside = Color(0xFF2C3E50)

private val BellRed = Color(0xFFDC2436)
private val BellRedDark = Color(0xFF991221)
private val BellGold = Color(0xFFFFD83B)
private val BellHair = Color(0xFF5D3A24)
private val Skin = Color(0xFFFFCBB3)
private val SkinShade = Color(0xFFEDB195)

private val CashGreen = Color(0xFF4EC738)
private val CashDark = Color(0xFF288218)
private val DiamondCyan = Color(0xFF2CE0FF)
private val DiamondBlue = Color(0xFF0288D1)

// Cozy 2.5D world coordinate space
private const val WORLD_W = 1040f
private const val WORLD_H = 1520f

private enum class RoomStatus25 { LOCKED, READY, OCCUPIED, DIRTY }

private data class CleanTask25(
    val id: Int,
    val wx: Float,
    val wy: Float,
    val kind: Int, // 0=broom/bed, 1=towel/paper, 2=window/curtain
    val done: Boolean = false
)

private data class HotelRoom25(
    val id: Int,
    val label: String,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val doorY: Float,
    val unlockStars: Int,
    val status: RoomStatus25,
    val tasks: List<CleanTask25>,
    val stayProgress: Float = 0f,
    val guestShirt: Color = Color(0xFF8E24AA),
    val guestHasHat: Boolean = false
) {
    val isLeftRoom: Boolean get() = right < 350f
    val bedX: Float get() = if (isLeftRoom) right - (right - left) * 0.42f else left + (right - left) * 0.42f
    val bedY: Float get() = top + 166f
    val nightX: Float get() = if (isLeftRoom) left + 88f else right - 88f
    val nightY: Float get() = top + 118f
}

private data class GuestActor(
    val id: Int,
    val shirtColor: Color,
    val hatColor: Color?,
    val hairColor: Color,
    val hasPonytail: Boolean = false
)

private data class WalkingGuest(
    val id: Int,
    var wx: Float,
    var wy: Float,
    val targetRoomId: Int,
    val shirtColor: Color,
    val hatColor: Color?,
    val hairColor: Color,
    val hasPonytail: Boolean,
    var stage: Int = 0 // 0=walk up carpet to doorY, 1=walk right into room bed
)

private data class CashStack25(
    val id: Int,
    val wx: Float,
    val wy: Float,
    val amount: Int
)

private data class PopText25(
    val id: Long,
    val text: String,
    val wx: Float,
    val wy: Float,
    val color: Color,
    val age: Float = 0f
)

private fun buildRooms25(): List<HotelRoom25> = listOf(
    // RIGHT SIDE ROOMS (101 & 102)
    HotelRoom25(
        id = 101,
        label = "101",
        left = 484f,
        top = 260f,
        right = 870f,
        bottom = 550f,
        doorY = 445f,
        unlockStars = 0,
        status = RoomStatus25.READY,
        tasks = emptyList()
    ),
    HotelRoom25(
        id = 102,
        label = "102",
        left = 484f,
        top = 568f,
        right = 870f,
        bottom = 860f,
        doorY = 755f,
        unlockStars = 0,
        status = RoomStatus25.DIRTY,
        tasks = listOf(
            CleanTask25(1, 566f, 725f, 0),
            CleanTask25(2, 795f, 685f, 1),
            CleanTask25(3, 815f, 795f, 2)
        )
    ),
    // LEFT SIDE ROOMS (201 & 202 — 4 rooms total!)
    HotelRoom25(
        id = 201,
        label = "201",
        left = -100f,
        top = 260f,
        right = 286f,
        bottom = 550f,
        doorY = 445f,
        unlockStars = 0,
        status = RoomStatus25.READY,
        tasks = emptyList()
    ),
    HotelRoom25(
        id = 202,
        label = "202",
        left = -100f,
        top = 568f,
        right = 286f,
        bottom = 860f,
        doorY = 755f,
        unlockStars = 30,
        status = RoomStatus25.LOCKED,
        tasks = emptyList()
    )
)

@Composable
fun HotelGameScreen(
    isHindi: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val haptics = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    // Exact video HUD values
    var stars by remember { mutableIntStateOf(12) }
    var progressValue by remember { mutableIntStateOf(84) }
    var cash by remember { mutableIntStateOf(15) }
    var diamonds by remember { mutableIntStateOf(0) }
    val calendarDay = 7

    var speedBoostSec by remember { mutableIntStateOf(0) }
    var showSuperProps by remember { mutableStateOf(false) }
    var speedUpgradeBought by remember { mutableStateOf(false) }

    val rooms = remember { mutableStateListOf<HotelRoom25>().apply { addAll(buildRooms25()) } }
    val queue = remember {
        mutableStateListOf(
            GuestActor(1, Color(0xFF1E88E5), null, Color(0xFF5D4037)),
            GuestActor(2, Color(0xFFFB8C00), Color(0xFFFFCA28), Color(0xFF3E2723)),
            GuestActor(3, Color(0xFF8E24AA), null, Color(0xFF212121), hasPonytail = true),
            GuestActor(4, Color(0xFF2E7D32), Color(0xFFFFB300), Color(0xFF3E2723))
        )
    }
    val walkingGuests = remember { mutableStateListOf<WalkingGuest>() }
    var nextGuestId by remember { mutableIntStateOf(5) }
    var guestSpawnAcc by remember { mutableFloatStateOf(0f) }

    val cashStacks = remember {
        mutableStateListOf(
            CashStack25(1, 200f, 1135f, 15),
            CashStack25(2, 248f, 1152f, 15)
        )
    }
    var nextCashId by remember { mutableIntStateOf(3) }

    val popTexts = remember { mutableStateListOf<PopText25>() }
    var popSeq by remember { mutableIntStateOf(1) }
    var toastText by remember { mutableStateOf<String?>(null) }

    // Bellboy state — starts right in the sunny blue diamond lobby near Reception!
    var bellX by remember { mutableFloatStateOf(385f) }
    var bellY by remember { mutableFloatStateOf(955f) }
    var walkPhase by remember { mutableFloatStateOf(0f) }
    var facingX by remember { mutableFloatStateOf(0f) }
    var carryingTrash by remember { mutableStateOf(false) }
    var worldTime by remember { mutableFloatStateOf(0f) }

    // Smooth camera following Bellboy
    var camX by remember { mutableFloatStateOf(460f) }
    var camY by remember { mutableFloatStateOf(880f) }

    // Translucent floating white virtual joystick (exact match to video!)
    var joyActive by remember { mutableStateOf(false) }
    var joyOrigin by remember { mutableStateOf(Offset.Zero) }
    var joyKnob by remember { mutableStateOf(Offset.Zero) }
    var joyDx by remember { mutableFloatStateOf(0f) }
    var joyDy by remember { mutableFloatStateOf(0f) }
    var tapTarget by remember { mutableStateOf<Offset?>(null) }

    fun addPop(text: String, wx: Float, wy: Float, color: Color) {
        popTexts.add(PopText25((popSeq++).toLong(), text, wx, wy, color))
    }

    fun showToast(msg: String) {
        toastText = msg
    }

    fun serveFrontGuest() {
        if (queue.isEmpty()) {
            showToast("Line khali hai — guest aa rahe hain!")
            return
        }
        val readyRoom = rooms.firstOrNull { r ->
            r.status == RoomStatus25.READY && walkingGuests.none { it.targetRoomId == r.id }
        }
        if (readyRoom == null) {
            val dirtyExists = rooms.any { it.status == RoomStatus25.DIRTY }
            showToast(if (dirtyExists) "Pehle Room 102 saaf karo ji!" else "Saare kamre bhare hain!")
            return
        }
        val g = queue.removeAt(0)
        // Spawn a real walking guest that walks up the blue star carpet into the room!
        walkingGuests.add(
            WalkingGuest(
                id = g.id,
                wx = 385f,
                wy = 1165f,
                targetRoomId = readyRoom.id,
                shirtColor = g.shirtColor,
                hatColor = g.hatColor,
                hairColor = g.hairColor,
                hasPonytail = g.hasPonytail,
                stage = 0
            )
        )
        // Drop shiny green cash stacks beside Reception!
        cashStacks.add(CashStack25(nextCashId++, 175f + Random.nextFloat() * 88f, 1110f + Random.nextFloat() * 60f, 20))
        stars += 1
        progressValue += 6
        addPop("Room ${readyRoom.label}!", 385f, 1020f, ClubYellow)
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        showToast("Guest Room ${readyRoom.label} ja raha hai!")
    }

    LaunchedEffect(speedBoostSec > 0) {
        while (speedBoostSec > 0) {
            delay(1000L)
            speedBoostSec -= 1
        }
    }

    LaunchedEffect(toastText) {
        if (toastText != null) {
            delay(2200L)
            toastText = null
        }
    }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        val shirts = listOf(Color(0xFF1E88E5), Color(0xFFFB8C00), Color(0xFF8E24AA), Color(0xFF2E7D32), Color(0xFFE91E63))
        val hats = listOf(null, Color(0xFFFFCA28), null, Color(0xFFFFB300))

        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                    worldTime += dt
                    val speedMult = if (speedBoostSec > 0) 1.6f else 1.0f
                    val moveSpeed = 300f * speedMult

                    // 1. Bellboy movement
                    var mx = 0f
                    var my = 0f
                    if (joyActive && (abs(joyDx) > 0.06f || abs(joyDy) > 0.06f)) {
                        mx = joyDx
                        my = joyDy
                        tapTarget = null
                    } else if (tapTarget != null) {
                        val t = tapTarget!!
                        val dx = t.x - bellX
                        val dy = t.y - bellY
                        val dist = hypot(dx, dy)
                        if (dist > 10f) {
                            mx = dx / dist
                            my = dy / dist
                        } else {
                            tapTarget = null
                        }
                    }

                    if (mx != 0f || my != 0f) {
                        bellX = (bellX + mx * moveSpeed * dt).coerceIn(-68f, 845f)
                        bellY = (bellY + my * moveSpeed * dt).coerceIn(275f, 1045f)
                        walkPhase += dt * 15f * speedMult
                        facingX = mx
                    }

                    camX += (bellX.coerceIn(290f, 480f) - camX) * (dt * 4.5f).coerceAtMost(1f)
                    camY += (bellY.coerceIn(540f, 790f) - camY) * (dt * 4.5f).coerceAtMost(1f)

                    // 2. Collect green cash bundles
                    for (i in cashStacks.indices.reversed()) {
                        val cb = cashStacks[i]
                        if (hypot(bellX - cb.wx, bellY - cb.wy) < 66f) {
                            cash += cb.amount
                            addPop("+${cb.amount}", cb.wx, cb.wy - 22f, Color(0xFF76FF03))
                            cashStacks.removeAt(i)
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }

                    // 3. Upgrade pad "+85" on blue carpet
                    if (!speedUpgradeBought && hypot(bellX - 385f, bellY - 620f) < 58f) {
                        if (cash >= 85) {
                            cash -= 85
                            speedUpgradeBought = true
                            speedBoostSec = maxOf(speedBoostSec, 60)
                            addPop("SPEED +60%!", 385f, 580f, ClubYellow)
                            showToast("Super Speed +60% chalu!")
                        }
                    }

                    // 4. Dump trash into yellow recycle bin
                    if (carryingTrash && hypot(bellX - 522f, bellY - 898f) < 76f) {
                        carryingTrash = false
                        cash += 20
                        stars += 1
                        progressValue += 4
                        addPop("Saaf! +20", 522f, 855f, ClubYellow)
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }

                    // 5. Auto-clean room tasks when Bellboy walks near
                    for (i in rooms.indices) {
                        val r = rooms[i]
                        if (r.status == RoomStatus25.DIRTY) {
                            var changed = false
                            val nextTasks = r.tasks.map { ts ->
                                if (!ts.done && hypot(bellX - ts.wx, bellY - ts.wy) < 74f) {
                                    changed = true
                                    carryingTrash = true
                                    cash += 12
                                    progressValue += 3
                                    addPop("+12", ts.wx, ts.wy - 28f, ClubYellow)
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    ts.copy(done = true)
                                } else ts
                            }
                            if (changed) {
                                if (nextTasks.all { it.done }) {
                                    stars += 3
                                    cash += 35
                                    progressValue += 8
                                    addPop("+3 Star!", r.bedX, r.top + 85f, ClubYellow)
                                    showToast("Room ${r.label} bilkul saaf! +3 Star")
                                    rooms[i] = r.copy(status = RoomStatus25.READY, tasks = emptyList())
                                    // Auto-unlock any locked room once star target is met
                                    for (j in rooms.indices) {
                                        val lr = rooms[j]
                                        if (lr.status == RoomStatus25.LOCKED && stars >= lr.unlockStars) {
                                            rooms[j] = lr.copy(status = RoomStatus25.READY, tasks = emptyList())
                                            diamonds += 2
                                            cash += 100
                                            addPop("Room ${lr.label} Khul Gaya! +2", (lr.left + lr.right) / 2f, lr.top + 100f, ClubYellow)
                                            showToast("Badhai ji! Room ${lr.label} khul gaya!")
                                        }
                                    }
                                } else {
                                    rooms[i] = r.copy(tasks = nextTasks)
                                }
                            }
                        } else if (r.status == RoomStatus25.OCCUPIED) {
                            val nextStay = r.stayProgress + dt * 0.11f
                            if (nextStay >= 1f) {
                                cash += 45
                                stars += 2
                                progressValue += 5
                                addPop("+45  +2 Star", r.bedX, r.top + 85f, ClubYellow)
                                cashStacks.add(CashStack25(nextCashId++, 175f + Random.nextFloat() * 88f, 1110f + Random.nextFloat() * 60f, 25))
                                showToast("Room ${r.label} khali hua! Saaf karo!")
                                rooms[i] = r.copy(
                                    status = RoomStatus25.DIRTY,
                                    stayProgress = 0f,
                                    tasks = listOf(
                                        CleanTask25(1, r.bedX - 55f, r.top + 170f, 0),
                                        CleanTask25(2, r.right - 85f, r.top + 135f, 1),
                                        CleanTask25(3, r.right - 68f, r.bottom - 65f, 2)
                                    )
                                )
                            } else {
                                rooms[i] = r.copy(stayProgress = nextStay)
                            }
                        }
                    }

                    // 6. Animate walking guests walking from Reception up the blue carpet into their room!
                    for (i in walkingGuests.indices.reversed()) {
                        val wg = walkingGuests[i]
                        val targetRoom = rooms.find { it.id == wg.targetRoomId }
                        if (targetRoom == null) {
                            walkingGuests.removeAt(i)
                            continue
                        }
                        val gSpeed = 215f
                        if (wg.stage == 0) {
                            val dy = targetRoom.doorY - wg.wy
                            if (abs(dy) <= gSpeed * dt) {
                                wg.wy = targetRoom.doorY
                                wg.stage = 1
                            } else {
                                wg.wy += (if (dy > 0) 1f else -1f) * gSpeed * dt
                            }
                        } else {
                            val dx = targetRoom.bedX - wg.wx
                            val dy = targetRoom.bedY - wg.wy
                            val d = hypot(dx, dy)
                            if (d <= gSpeed * dt) {
                                val rIdx = rooms.indexOfFirst { it.id == targetRoom.id }
                                if (rIdx != -1) {
                                    rooms[rIdx] = rooms[rIdx].copy(
                                        status = RoomStatus25.OCCUPIED,
                                        stayProgress = 0f,
                                        guestShirt = wg.shirtColor,
                                        guestHasHat = wg.hatColor != null
                                    )
                                }
                                walkingGuests.removeAt(i)
                            } else {
                                wg.wx += (dx / d) * gSpeed * dt
                                wg.wy += (dy / d) * gSpeed * dt
                            }
                        }
                    }

                    // 7. Auto-serve if Bellboy stands behind Reception
                    if (queue.isNotEmpty() && hypot(bellX - 385f, bellY - 1015f) < 62f) {
                        val hasReady = rooms.any { r ->
                            r.status == RoomStatus25.READY && walkingGuests.none { it.targetRoomId == r.id }
                        }
                        if (hasReady) serveFrontGuest()
                    }

                    // 8. Spawn new waiting guests
                    if (queue.size < 4) {
                        guestSpawnAcc += dt
                        if (guestSpawnAcc > 7f) {
                            guestSpawnAcc = 0f
                            queue.add(
                                GuestActor(
                                    id = nextGuestId++,
                                    shirtColor = shirts[nextGuestId % shirts.size],
                                    hatColor = hats[nextGuestId % hats.size],
                                    hairColor = Color(0xFF3E2723),
                                    hasPonytail = nextGuestId % 3 == 0
                                )
                            )
                        }
                    }

                    // 9. Float pop texts
                    for (i in popTexts.indices.reversed()) {
                        val p = popTexts[i]
                        val age = p.age + dt
                        if (age > 1.3f) {
                            popTexts.removeAt(i)
                        } else {
                            popTexts[i] = p.copy(wy = p.wy - dt * 62f, age = age)
                        }
                    }
                }
                lastNanos = nanos
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LawnTop)
            .testTag("hotel_game_screen")
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val worldScale = (size.width / 1060f).coerceIn(0.68f, 1.15f)
                        val wx = (offset.x - size.width / 2f) / worldScale + camX
                        val wy = (offset.y - size.height / 2f) / worldScale + camY
                        if (wy in 1005f..1200f && wx in 230f..540f) {
                            serveFrontGuest()
                            return@detectTapGestures
                        }
                        val lockedRoom = rooms.find {
                            it.status == RoomStatus25.LOCKED &&
                                wx in it.left..it.right &&
                                wy in it.top..it.bottom
                        }
                        if (lockedRoom != null) {
                            showToast("Room ${lockedRoom.label}: $stars/${lockedRoom.unlockStars} Star pe khulega!")
                            return@detectTapGestures
                        }
                        if (!speedUpgradeBought && hypot(wx - 385f, wy - 620f) < 62f) {
                            if (cash >= 85) {
                                cash -= 85
                                speedUpgradeBought = true
                                speedBoostSec = maxOf(speedBoostSec, 60)
                                showToast("Super Speed +60% chalu!")
                            } else {
                                showToast("85 Cash chahiye! Abhi $cash hai.")
                            }
                            return@detectTapGestures
                        }
                        if (wy in 380f..500f && wx in 295f..475f) {
                            showToast("Lock: $stars/30 Star pe Room 202 khulega!")
                            return@detectTapGestures
                        }
                        tapTarget = Offset(wx, wy)
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { start ->
                            joyActive = true
                            joyOrigin = start
                            joyKnob = start
                            joyDx = 0f
                            joyDy = 0f
                        },
                        onDragEnd = {
                            joyActive = false
                            joyDx = 0f
                            joyDy = 0f
                        },
                        onDragCancel = {
                            joyActive = false
                            joyDx = 0f
                            joyDy = 0f
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val delta = change.position - joyOrigin
                            val dist = hypot(delta.x, delta.y)
                            val maxR = 72f
                            if (dist > 4f) {
                                joyDx = delta.x / dist
                                joyDy = delta.y / dist
                                val c = dist.coerceAtMost(maxR)
                                joyKnob = joyOrigin + Offset(joyDx * c, joyDy * c)
                            }
                        }
                    )
                }
        ) {
            val worldScale = (size.width / 1060f).coerceIn(0.68f, 1.15f)
            drawRect(Brush.verticalGradient(listOf(LawnTop, LawnBottom)))

            translate(left = size.width / 2f, top = size.height / 2f) {
                scale(scaleX = worldScale, scaleY = worldScale, pivot = Offset.Zero) {
                    translate(left = -camX, top = -camY) {
                        // Outside lush green trees with rounded shadows on both sides of the 4-room hotel!
                        draw3DTree(-165f, 130f, 1.12f)
                        draw3DTree(165f, 120f, 1.15f)
                        draw3DTree(565f, 115f, 1.25f)
                        draw3DTree(975f, 320f, 1.10f)
                        draw3DTree(990f, 650f, 1.05f)
                        draw3DTree(965f, 995f, 0.98f)
                        draw3DTree(-210f, 520f, 1.08f)
                        draw3DTree(-205f, 920f, 1.0f)

                        // Symmetrical 4-Room Hotel outer drop shadow & cream-trimmed shell
                        drawRoundRect(
                            color = LawnShadow.copy(alpha = 0.45f),
                            topLeft = Offset(-126f, 204f),
                            size = Size(1056f, 1080f),
                            cornerRadius = CornerRadius(20f, 20f)
                        )
                        drawRoundRect(
                            color = WallFrontA,
                            topLeft = Offset(-140f, 178f),
                            size = Size(1056f, 1085f),
                            cornerRadius = CornerRadius(18f, 18f)
                        )
                        drawRect(WallCapCream, Offset(-140f, 178f), Size(1056f, 22f))
                        drawRect(WallCapShade, Offset(-140f, 198f), Size(1056f, 6f))

                        // Diagonal light-blue diamond checkerboard lobby floor!
                        drawCrispDiamondFloor(-118f, 240f, 1018f, 1002f)

                        // Iconic ocean-blue royal carpet with glowing cyan 4-point diamond stars!
                        drawGlowingStarCarpet(296f, 240f, 178f, 1230f, worldTime)

                        // Floating "12/30 ★" lock marker right on top of the royal blue carpet
                        if (stars < 30) {
                            drawCarpetLock25(385f, 445f, stars, 30, textMeasurer)
                        }

                        // Floating white dashed "+🚶 85" upgrade pad
                        if (!speedUpgradeBought) {
                            drawCarpetUpgradePad25(385f, 620f, "85", textMeasurer)
                        }

                        // Cute red-and-steel housekeeping cleaning trolley (clear of all 4 rooms & sofas!)
                        drawCleaningTrolley25(248f, 905f)

                        // Stacked red trash buckets outside bedroom walls
                        drawRedBucket25(448f, 515f)
                        drawRedBucket25(448f, 568f)

                        // ALL 4 warm herringbone orange parquet bedrooms (201, 202 left | 101, 102 right!)
                        rooms.forEach { room ->
                            draw25DBedroom(room, stars, worldTime, textMeasurer)
                        }

                        // Left lobby sofa + round newspaper table + dreamcatcher (below Room 202!)
                        drawWallDreamcatcher(98f, 872f)
                        drawBeigeOrangeSofa(98f, 945f)
                        drawRoundNewspaperTable(-40f, 955f)

                        // Right lobby sofa + yellow recycle bin filled with bottles (below Room 102!)
                        drawWallDreamcatcher(680f, 872f)
                        drawBeigeOrangeSofa(680f, 945f)
                        drawYellowTrashBin25(522f, 898f, carryingTrash)

                        // Green stacked cash bundles near Reception desk!
                        cashStacks.forEach { cs ->
                            draw3DCashStack(cs.wx, cs.wy)
                        }

                        // Walking guests heading up the blue star carpet toward their assigned room!
                        walkingGuests.forEach { wg ->
                            drawChibiGuest(wg.wx, wg.wy, wg.shirtColor, wg.hatColor, wg.hairColor, wg.hasPonytail, worldTime * 10f)
                        }

                        // Warm 2.5D wooden Reception desk with 3 white stars & orange Key badge!
                        val readyRoomFree = rooms.any { r ->
                            r.status == RoomStatus25.READY && walkingGuests.none { it.targetRoomId == r.id }
                        }
                        draw25DReception(255f, 1068f, 260f, 96f, queue.isNotEmpty() && readyRoomFree, worldTime)

                        // Guests queued neatly in line on the royal blue carpet!
                        queue.forEachIndexed { idx, g ->
                            drawChibiGuest(385f, 1196f + idx * 80f, g.shirtColor, g.hatColor, g.hairColor, g.hasPonytail, 0f)
                        }

                        // Glossy 3D red Bellboy ("laal kapde, laal topi")!
                        drawChibiBellboy(bellX, bellY, walkPhase, facingX, carryingTrash)

                        // Crisp pop texts
                        popTexts.forEach { p ->
                            val alpha = (1f - p.age / 1.3f).coerceIn(0f, 1f)
                            val lay = textMeasurer.measure(
                                p.text,
                                TextStyle(
                                    color = p.color.copy(alpha = alpha),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp
                                )
                            )
                            drawRoundRect(
                                color = Color.Black.copy(alpha = 0.55f * alpha),
                                topLeft = Offset(p.wx - lay.size.width / 2f - 10f, p.wy - 4f),
                                size = Size(lay.size.width + 20f, lay.size.height + 8f),
                                cornerRadius = CornerRadius(12f, 12f)
                            )
                            drawText(lay, topLeft = Offset(p.wx - lay.size.width / 2f, p.wy))
                        }
                    }
                }
            }

            // Floating crisp white virtual joystick ring + white thumb dot
            if (joyActive) {
                drawCircle(Color.White.copy(alpha = 0.55f), 72f, joyOrigin, style = Stroke(width = 4.5f))
                drawCircle(Color.White.copy(alpha = 0.90f), 24f, joyKnob)
            }
        }

        // EXACT GLOSSY TOP HUD (Vector Star 12, bar 84, Vector Cash 15, Vector Diamond 0, Tilted Pink Calendar 7!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topInset + 8.dp, start = 10.dp, end = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.28f))
                        .clickable { showSuperProps = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Super Props", tint = PureWhite, modifier = Modifier.size(21.dp))
                }

                // Golden Star "12" + glossy rounded white bar showing "84"
                Box(
                    modifier = Modifier
                        .weight(1.25f)
                        .height(38.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp)
                            .height(24.dp)
                            .shadow(4.dp, RoundedCornerShape(50.dp))
                            .clip(RoundedCornerShape(50.dp))
                            .background(Color.White)
                            .border(2.dp, PureWhite, RoundedCornerShape(50.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(2.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFFDCE775), Color(0xFFFFFFFF))))
                        )
                        Text(
                            text = "$progressValue",
                            color = Color(0xFF4E342E),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        )
                    }
                    // Drawn crisp 5-point golden Star icon with number "12"
                    Box(
                        modifier = Modifier.size(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val c = Offset(size.width / 2f, size.height / 2f)
                            draw5PointStar(c, size.minDimension * 0.49f, size.minDimension * 0.26f, Color(0xFFBF6E00))
                            draw5PointStar(c, size.minDimension * 0.44f, size.minDimension * 0.23f, Color(0xFFFFD52D))
                        }
                        Text(
                            text = "$stars",
                            color = Color(0xFF5D4037),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        )
                    }
                }

                // Stacked Cash & Diamond pills with crisp VECTOR icons!
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.End) {
                    VectorCurrencyPill(isCash = true, value = cash)
                    VectorCurrencyPill(isCash = false, value = diamonds)
                }

                // Top-right Close (X) button
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.46f))
                        .border(2.dp, PureWhite.copy(alpha = 0.85f), CircleShape)
                        .clickable { onBack() }
                        .testTag("hotel_back_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PureWhite, modifier = Modifier.size(21.dp))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Iconic tilted pink/cyan Calendar badge showing big orange "7"!
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .rotate(-9f)
                        .shadow(8.dp, RoundedCornerShape(13.dp))
                        .clip(RoundedCornerShape(13.dp))
                        .background(PureWhite)
                        .border(3.dp, Color(0xFFF06292), RoundedCornerShape(13.dp))
                        .width(54.dp)
                        .clickable { showSuperProps = true }
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .background(Brush.verticalGradient(listOf(Color(0xFF4DD0E1), Color(0xFF26C6DA))))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(Modifier.size(5.dp).offsetCompat(0f, 3f).clip(CircleShape).background(PureWhite))
                                Box(Modifier.size(5.dp).offsetCompat(0f, 3f).clip(CircleShape).background(PureWhite))
                            }
                        }
                        Text(
                            text = "$calendarDay",
                            color = Color(0xFFFF5722),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 25.sp,
                            modifier = Modifier.padding(vertical = 1.dp)
                        )
                    }
                }

                if (speedBoostSec > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(Color(0xFFE65100))
                            .border(2.dp, ClubYellow, RoundedCornerShape(50.dp))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "Speed +60% (${speedBoostSec}s)",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = toastText != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = topInset + 102.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFF0A7DAA).copy(alpha = 0.95f))
                    .border(2.dp, ClubYellow, RoundedCornerShape(50.dp))
                    .padding(horizontal = 18.dp, vertical = 7.dp)
            ) {
                Text(
                    text = toastText.orEmpty(),
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.5.sp
                )
            }
        }

        // Bottom crisp action pills
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .shadow(6.dp, RoundedCornerShape(50.dp))
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFF512DA8))
                    .border(2.dp, ClubYellow, RoundedCornerShape(50.dp))
                    .clickable { showSuperProps = true }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text("Speed +60%", color = ClubYellow, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 12.5.sp)
            }

            Box(
                modifier = Modifier
                    .shadow(6.dp, RoundedCornerShape(50.dp))
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFFF26835))
                    .border(2.dp, PureWhite, RoundedCornerShape(50.dp))
                    .clickable { serveFrontGuest() }
                    .padding(horizontal = 18.dp, vertical = 10.dp)
                    .testTag("hotel_assign_guest_btn")
            ) {
                Text("Room Do (${queue.size})", color = PureWhite, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 12.5.sp)
            }
        }

        // Exact "Get super props — Speed +60%" popup from end of the video (00:54)!
        if (showSuperProps) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .clickable { showSuperProps = false },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color(0xFF4527A0),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp)
                        .border(4.dp, ClubYellow, RoundedCornerShape(26.dp))
                        .clickable(enabled = false) {}
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Get super props", color = ClubYellow, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 22.sp)
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .size(124.dp)
                                .clip(CircleShape)
                                .background(Brush.radialGradient(listOf(Color(0xFF81D4FA), Color(0xFF1565C0))))
                                .border(3.dp, ClubYellow, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawChibiBellboy(size.width / 2f, size.height * 0.62f, worldTime * 10f, 0f, false)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Speed +60%", color = PureWhite, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 21.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                speedBoostSec = 180
                                showSuperProps = false
                                showToast("Speed +60% activated for 3m!")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ClubYellow, contentColor = InkBlack),
                            shape = RoundedCornerShape(50.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Receive", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { showSuperProps = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7CB342), contentColor = PureWhite),
                            shape = RoundedCornerShape(50.dp),
                            modifier = Modifier.width(140.dp).height(44.dp)
                        ) {
                            Text("NO", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}

private fun Modifier.offsetCompat(x: Float, y: Float): Modifier = this.padding(start = x.dp, top = y.dp)

@Composable
private fun VectorCurrencyPill(isCash: Boolean, value: Int) {
    Row(
        modifier = Modifier
            .shadow(3.dp, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(PureWhite)
            .border(1.5.dp, Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Canvas(modifier = Modifier.size(18.dp)) {
            if (isCash) {
                drawRoundRect(CashDark, Offset(1f, 4f), Size(16f, 11f), CornerRadius(2f, 2f))
                drawRoundRect(CashGreen, Offset(1f, 2f), Size(16f, 11f), CornerRadius(2f, 2f))
                drawRect(PureWhite, Offset(7f, 2f), Size(4f, 11f))
            } else {
                val p = Path().apply {
                    moveTo(size.width / 2f, 1f)
                    lineTo(size.width - 1f, size.height * 0.40f)
                    lineTo(size.width / 2f, size.height - 1f)
                    lineTo(1f, size.height * 0.40f)
                    close()
                }
                drawPath(p, DiamondCyan)
                drawPath(p, DiamondBlue, style = Stroke(width = 1.6f))
            }
        }
        Text(
            text = "$value",
            color = InkBlack,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 12.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.width(34.dp)
        )
    }
}

private fun DrawScope.draw5PointStar(center: Offset, outerR: Float, innerR: Float, color: Color) {
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val ang = -PI / 2.0 + i * PI / 5.0
        val x = center.x + (cos(ang) * r).toFloat()
        val y = center.y + (sin(ang) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}

private fun DrawScope.drawCrispDiamondFloor(x: Float, y: Float, w: Float, h: Float) {
    drawRect(TileDark, Offset(x, y), Size(w, h))
    val step = 56f
    var row = 0
    var cy = y
    while (cy < y + h + step) {
        var cx = x + if (row % 2 == 0) 0f else step / 2f
        while (cx < x + w + step) {
            val d = Path().apply {
                moveTo(cx, cy - step / 2f)
                lineTo(cx + step / 2f, cy)
                lineTo(cx, cy + step / 2f)
                lineTo(cx - step / 2f, cy)
                close()
            }
            drawPath(d, TileLight)
            drawPath(d, TileBevel.copy(alpha = 0.25f), style = Stroke(width = 1.2f))
            cx += step
        }
        cy += step / 2f
        row++
    }
}

private fun DrawScope.drawGlowingStarCarpet(x: Float, y: Float, w: Float, h: Float, time: Float) {
    drawRect(CarpetBorder, Offset(x, y), Size(w, h))
    drawRect(CarpetBody, Offset(x + 12f, y), Size(w - 24f, h))
    drawRect(CarpetLightBand, Offset(x + 32f, y), Size(w - 64f, h))
    var sy = y + 52f
    while (sy < y + h - 30f) {
        val cx = x + w / 2f
        val pulse = 1f + sin(time * 2.5f + sy * 0.02f) * 0.05f
        val rx = 46f * pulse
        val ry = 40f * pulse
        val star = Path().apply {
            moveTo(cx, sy - ry)
            quadraticTo(cx + 12f, sy - 12f, cx + rx, sy)
            quadraticTo(cx + 12f, sy + 12f, cx, sy + ry)
            quadraticTo(cx - 12f, sy + 12f, cx - rx, sy)
            quadraticTo(cx - 12f, sy - 12f, cx, sy - ry)
            close()
        }
        drawPath(star, CarpetStar.copy(alpha = 0.88f))
        drawCircle(CarpetStar.copy(alpha = 0.65f), 7f, Offset(cx - 50f, sy - 30f))
        drawCircle(CarpetStar.copy(alpha = 0.65f), 6f, Offset(cx + 50f, sy + 30f))
        sy += 116f
    }
}

private fun DrawScope.draw25DBedroom(
    room: HotelRoom25,
    currentStars: Int,
    time: Float,
    textMeasurer: TextMeasurer
) {
    val rw = room.right - room.left
    val rh = room.bottom - room.top
    val isLeft = room.isLeftRoom

    // Warm golden-orange herringbone / chevron parquet planks!
    drawRect(ParquetMid, Offset(room.left, room.top), Size(rw, rh))
    val plankH = 28f
    var py = room.top + 72f
    var rIdx = 0
    while (py < room.bottom) {
        var px = room.left
        var cIdx = 0
        while (px < room.right) {
            val col = when ((rIdx + cIdx) % 3) {
                0 -> ParquetLight
                1 -> ParquetMid
                else -> ParquetDark.copy(alpha = 0.85f)
            }
            val path = Path().apply {
                moveTo(px, py)
                lineTo(px + 42f, py + (if (cIdx % 2 == 0) 8f else -8f))
                lineTo(px + 42f, py + plankH + (if (cIdx % 2 == 0) 8f else -8f))
                lineTo(px, py + plankH)
                close()
            }
            drawPath(path, col)
            px += 42f
            cIdx++
        }
        py += plankH
        rIdx++
    }

    // Thick 2.5D striped sky-blue inner back wall!
    drawRect(WallFrontA, Offset(room.left, room.top), Size(rw, 78f))
    var wx = room.left
    while (wx < room.right) {
        drawRect(WallFrontB, Offset(wx, room.top), Size(22f, 78f))
        wx += 44f
    }
    drawRect(WallBaseShadow.copy(alpha = 0.14f), Offset(room.left, room.top + 74f), Size(rw, 10f))

    // Gold-framed wall painting above bed
    drawRoundRect(Color(0xFF7D5218), Offset(room.bedX - 28f, room.top + 12f), Size(56f, 48f), CornerRadius(5f, 5f))
    drawRoundRect(ClubYellow, Offset(room.bedX - 25f, room.top + 10f), Size(50f, 44f), CornerRadius(4f, 4f))
    drawRoundRect(Color(0xFFE64A19), Offset(room.bedX - 18f, room.top + 17f), Size(36f, 30f), CornerRadius(2f, 2f))

    // Window with green curtains on the outer wall (left edge for 201/202, right edge for 101/102!)
    val winX = if (isLeft) room.left else room.right - 18f
    drawRoundRect(Color(0xFF81D4FA), Offset(winX, room.top + 115f), Size(18f, 118f), CornerRadius(3f, 3f))
    drawRect(Color(0xFF7CB342), Offset(winX - 2f, room.top + 108f), Size(10f, 34f))
    drawRect(Color(0xFF7CB342), Offset(winX - 2f, room.top + 206f), Size(10f, 34f))

    // 2.5D thick cream-capped room walls + espresso wood doorway facing the blue star carpet!
    drawRect(WallCapCream, Offset(room.left - 10f, room.top - 10f), Size(rw + 20f, 16f))
    drawRect(WallCapCream, Offset(room.left - 10f, room.bottom - 6f), Size(rw + 20f, 16f))
    if (isLeft) {
        drawRect(WallCapCream, Offset(room.left - 10f, room.top - 10f), Size(16f, rh + 20f))
        drawRect(WallCapCream, Offset(room.right - 6f, room.top - 10f), Size(16f, room.doorY - 46f - room.top + 10f))
        drawRect(WallCapCream, Offset(room.right - 6f, room.doorY + 46f), Size(16f, room.bottom - (room.doorY + 46f) + 10f))
        drawRect(DoorWood, Offset(room.right - 8f, room.doorY - 48f), Size(18f, 10f))
        drawRect(DoorWood, Offset(room.right - 8f, room.doorY + 38f), Size(18f, 10f))
    } else {
        drawRect(WallCapCream, Offset(room.right - 6f, room.top - 10f), Size(16f, rh + 20f))
        drawRect(WallCapCream, Offset(room.left - 10f, room.top - 10f), Size(16f, room.doorY - 46f - room.top + 10f))
        drawRect(WallCapCream, Offset(room.left - 10f, room.doorY + 46f), Size(16f, room.bottom - (room.doorY + 46f) + 10f))
        drawRect(DoorWood, Offset(room.left - 10f, room.doorY - 48f), Size(18f, 10f))
        drawRect(DoorWood, Offset(room.left - 10f, room.doorY + 38f), Size(18f, 10f))
    }

    // Glossy 2.5D Bed (Coral orange frame + soft blue blanket + folded white trim + 2 fluffy pillows!)
    val bw = 122f
    val bh = 152f
    val bx = room.bedX - bw / 2f
    val by = room.top + 96f
    drawRoundRect(Color.Black.copy(alpha = 0.22f), Offset(bx + 8f, by + 10f), Size(bw, bh), CornerRadius(14f, 14f))
    drawRoundRect(BedCoralDark, Offset(bx - 6f, by - 12f), Size(bw + 12f, bh + 22f), CornerRadius(14f, 14f))
    drawRoundRect(BedCoral, Offset(bx - 2f, by - 6f), Size(bw + 4f, bh + 10f), CornerRadius(12f, 12f))
    drawRoundRect(BedBlanket, Offset(bx + 4f, by + 40f), Size(bw - 8f, bh - 50f), CornerRadius(10f, 10f))
    drawRoundRect(BedBlanketTop, Offset(bx + 8f, by + 44f), Size(bw - 16f, 36f), CornerRadius(8f, 8f))
    drawRect(BedBlanketFold, Offset(bx + 4f, by + 34f), Size(bw - 8f, 14f))
    // Two fluffy rounded pillows with shade
    drawRoundRect(BedPillowShade, Offset(bx + 9f, by + 9f), Size(46f, 26f), CornerRadius(9f, 9f))
    drawRoundRect(BedPillow, Offset(bx + 9f, by + 5f), Size(46f, 24f), CornerRadius(9f, 9f))
    drawRoundRect(BedPillowShade, Offset(bx + bw - 55f, by + 9f), Size(46f, 26f), CornerRadius(9f, 9f))
    drawRoundRect(BedPillow, Offset(bx + bw - 55f, by + 5f), Size(46f, 24f), CornerRadius(9f, 9f))

    // Chunky 2.5D orange wooden nightstand beside bed!
    drawRoundRect(Color.Black.copy(alpha = 0.18f), Offset(room.nightX - 24f, room.nightY + 12f), Size(58f, 58f), CornerRadius(8f, 8f))
    drawRoundRect(NightOrangeDark, Offset(room.nightX - 28f, room.nightY + 16f), Size(56f, 52f), CornerRadius(8f, 8f))
    drawRoundRect(NightOrange, Offset(room.nightX - 28f, room.nightY + 6f), Size(56f, 48f), CornerRadius(8f, 8f))
    drawRoundRect(NightOrangeTop, Offset(room.nightX - 28f, room.nightY), Size(56f, 42f), CornerRadius(8f, 8f))
    drawCircle(Color(0xFF4E342E), 4f, Offset(room.nightX, room.nightY + 52f))

    // Sleeping guest inside occupied room + crisp green stay bar
    if (room.status == RoomStatus25.OCCUPIED) {
        drawChibiGuest(room.bedX, by + 76f, room.guestShirt, if (room.guestHasHat) Color(0xFFFFCA28) else null, Color(0xFF3E2723), false, 0f)
        drawRoundRect(Color.Black.copy(alpha = 0.5f), Offset(room.left + 32f, room.bottom - 30f), Size(rw - 64f, 13f), CornerRadius(7f, 7f))
        drawRoundRect(Color(0xFF00E676), Offset(room.left + 32f, room.bottom - 30f), Size((rw - 64f) * room.stayProgress, 13f), CornerRadius(7f, 7f))
    }

    // Crisp bouncing white-blue task icon circles with real VECTOR icons (broom/plane/sparkle!)
    room.tasks.filter { !it.done }.forEach { ts ->
        val bob = sin(time * 5f + ts.id) * 4f
        val c = Offset(ts.wx, ts.wy + bob)
        drawCircle(Color.Black.copy(alpha = 0.22f), 25f, c + Offset(2f, 4f))
        drawCircle(PureWhite, 24f, c)
        drawCircle(Color(0xFF1E88E5), 24f, c, style = Stroke(width = 4f))
        when (ts.kind) {
            0 -> {
                // Vector broom
                drawLine(Color(0xFF8D6E63), c + Offset(-8f, -10f), c + Offset(6f, 6f), strokeWidth = 4.5f, cap = StrokeCap.Round)
                drawRoundRect(Color(0xFFFFB300), c + Offset(1f, 2f), Size(14f, 10f), CornerRadius(3f, 3f))
            }
            1 -> {
                // Vector folded paper/plane
                val p = Path().apply {
                    moveTo(c.x - 10f, c.y + 4f)
                    lineTo(c.x + 11f, c.y - 9f)
                    lineTo(c.x + 3f, c.y + 11f)
                    lineTo(c.x - 2f, c.y + 3f)
                    close()
                }
                drawPath(p, Color(0xFF2196F3))
            }
            else -> {
                // Vector sparkle towel
                draw5PointStar(c, 11f, 5f, Color(0xFFFFB300))
            }
        }
    }

    // Room number badge inside top corner
    val badgeLay = textMeasurer.measure(
        room.label,
        TextStyle(color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Black, fontFamily = PoppinsFontFamily)
    )
    drawRoundRect(
        color = Color(0xFF0A7DAA),
        topLeft = Offset(room.left + 12f, room.top + 12f),
        size = Size(badgeLay.size.width + 14f, badgeLay.size.height + 6f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawText(badgeLay, topLeft = Offset(room.left + 19f, room.top + 15f))

    // Locked overlay on Room 202 showing live star progress ("🔒 12/30★")
    if (room.status == RoomStatus25.LOCKED) {
        drawRect(Color.Black.copy(alpha = 0.48f), Offset(room.left, room.top), Size(rw, rh))
        val cx = room.left + rw / 2f
        val cy = room.top + rh / 2f
        drawCarpetLock25(cx, cy, currentStars, room.unlockStars, textMeasurer)
    }
}

private fun DrawScope.drawCarpetLock25(cx: Float, cy: Float, cur: Int, target: Int, textMeasurer: TextMeasurer) {
    drawRoundRect(Color.Black.copy(alpha = 0.35f), Offset(cx - 58f, cy - 36f), Size(116f, 72f), CornerRadius(18f, 18f))
    // Crisp vector golden padlock
    drawArc(PureWhite, 180f, 180f, false, Offset(cx - 12f, cy - 28f), Size(24f, 22f), style = Stroke(width = 5f))
    drawRoundRect(PureWhite, Offset(cx - 15f, cy - 16f), Size(30f, 22f), CornerRadius(5f, 5f))
    drawCircle(Color(0xFF0A7DAA), 3.5f, Offset(cx, cy - 5f))
    val lay = textMeasurer.measure("$cur/$target", TextStyle(color = PureWhite, fontWeight = FontWeight.Black, fontSize = 15.sp, fontFamily = PoppinsFontFamily))
    drawText(lay, topLeft = Offset(cx - lay.size.width / 2f, cy + 9f))
}

private fun DrawScope.drawCarpetUpgradePad25(cx: Float, cy: Float, price: String, textMeasurer: TextMeasurer) {
    drawRoundRect(
        color = PureWhite,
        topLeft = Offset(cx - 54f, cy - 42f),
        size = Size(108f, 84f),
        cornerRadius = CornerRadius(18f, 18f),
        style = Stroke(width = 4.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 14f), 0f))
    )
    // Little white plus + walker glyph
    drawLine(PureWhite, Offset(cx - 16f, cy - 16f), Offset(cx - 4f, cy - 16f), strokeWidth = 3.5f, cap = StrokeCap.Round)
    drawLine(PureWhite, Offset(cx - 10f, cy - 22f), Offset(cx - 10f, cy - 10f), strokeWidth = 3.5f, cap = StrokeCap.Round)
    drawCircle(PureWhite, 6f, Offset(cx + 12f, cy - 22f))
    drawRoundRect(PureWhite, Offset(cx + 6f, cy - 14f), Size(12f, 14f), CornerRadius(4f, 4f))
    val lay = textMeasurer.measure(price, TextStyle(color = PureWhite, fontWeight = FontWeight.Black, fontSize = 23.sp, fontFamily = PoppinsFontFamily))
    drawText(lay, topLeft = Offset(cx - lay.size.width / 2f, cy + 4f))
}

private fun DrawScope.drawWallDreamcatcher(cx: Float, cy: Float) {
    drawCircle(Color(0xFF0288D1), 16f, Offset(cx, cy), style = Stroke(width = 3.5f))
    drawLine(Color(0xFF0288D1), Offset(cx, cy + 16f), Offset(cx, cy + 32f), strokeWidth = 2.5f)
    drawLine(Color(0xFF0288D1), Offset(cx - 10f, cy + 14f), Offset(cx - 12f, cy + 28f), strokeWidth = 2f)
    drawLine(Color(0xFF0288D1), Offset(cx + 10f, cy + 14f), Offset(cx + 12f, cy + 28f), strokeWidth = 2f)
}

private fun DrawScope.drawBeigeOrangeSofa(cx: Float, cy: Float) {
    drawRoundRect(Color.Black.copy(alpha = 0.22f), Offset(cx - 72f, cy + 12f), Size(148f, 48f), CornerRadius(12f, 12f))
    drawRoundRect(SofaArmDark, Offset(cx - 76f, cy - 12f), Size(24f, 64f), CornerRadius(8f, 8f))
    drawRoundRect(SofaArm, Offset(cx - 76f, cy - 18f), Size(24f, 58f), CornerRadius(8f, 8f))
    drawRoundRect(SofaArmDark, Offset(cx + 52f, cy - 12f), Size(24f, 64f), CornerRadius(8f, 8f))
    drawRoundRect(SofaArm, Offset(cx + 52f, cy - 18f), Size(24f, 58f), CornerRadius(8f, 8f))
    drawRoundRect(SofaTanShade, Offset(cx - 54f, cy - 28f), Size(108f, 38f), CornerRadius(10f, 10f))
    drawRoundRect(SofaTan, Offset(cx - 52f, cy + 2f), Size(50f, 42f), CornerRadius(8f, 8f))
    drawRoundRect(SofaTan, Offset(cx + 2f, cy + 2f), Size(50f, 42f), CornerRadius(8f, 8f))
}

private fun DrawScope.drawRoundNewspaperTable(cx: Float, cy: Float) {
    drawOval(Color.Black.copy(alpha = 0.18f), Offset(cx - 32f, cy - 10f), Size(64f, 50f))
    drawCircle(Color(0xFFB0BEC5), 32f, Offset(cx, cy))
    drawCircle(PureWhite, 28f, Offset(cx, cy - 2f))
    rotate(-18f, pivot = Offset(cx, cy - 2f)) {
        drawRoundRect(Color(0xFFFB8C00), Offset(cx - 16f, cy - 14f), Size(32f, 22f), CornerRadius(2f, 2f))
        drawRect(PureWhite, Offset(cx - 12f, cy - 9f), Size(24f, 4f))
        drawRect(PureWhite, Offset(cx - 12f, cy - 2f), Size(16f, 3f))
    }
}

private fun DrawScope.drawYellowTrashBin25(cx: Float, cy: Float, glowing: Boolean) {
    drawRoundRect(Color.Black.copy(alpha = 0.22f), Offset(cx - 32f, cy - 20f), Size(68f, 62f), CornerRadius(12f, 12f))
    drawRoundRect(if (glowing) ClubYellow else BinYellowDark, Offset(cx - 34f, cy - 26f), Size(68f, 58f), CornerRadius(10f, 10f))
    drawRoundRect(BinYellow, Offset(cx - 30f, cy - 24f), Size(60f, 48f), CornerRadius(8f, 8f))
    drawRoundRect(BinInside, Offset(cx - 22f, cy - 18f), Size(44f, 34f), CornerRadius(6f, 6f))
    // Colorful bottles peeking out!
    drawRoundRect(Color(0xFF66BB6A), Offset(cx - 14f, cy - 12f), Size(12f, 22f), CornerRadius(4f, 4f))
    drawCircle(Color(0xFF42A5F5), 9f, Offset(cx + 8f, cy - 2f))
    drawCircle(Color(0xFFFFEE58), 6f, Offset(cx + 2f, cy + 7f))
}

private fun DrawScope.drawRedBucket25(cx: Float, cy: Float) {
    drawCircle(Color.Black.copy(alpha = 0.2f), 19f, Offset(cx + 2f, cy + 4f))
    drawCircle(Color(0xFFB71C1C), 18f, Offset(cx, cy))
    drawCircle(Color(0xFFE53935), 15f, Offset(cx, cy))
    drawCircle(Color(0xFF90CAF9), 9f, Offset(cx, cy))
}

private fun DrawScope.drawCleaningTrolley25(cx: Float, cy: Float) {
    drawRoundRect(Color.Black.copy(alpha = 0.22f), Offset(cx - 24f, cy - 30f), Size(54f, 76f), CornerRadius(10f, 10f))
    drawRoundRect(Color(0xFFD32F2F), Offset(cx - 26f, cy - 36f), Size(52f, 72f), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xFF78909C), Offset(cx - 20f, cy - 26f), Size(40f, 46f), CornerRadius(6f, 6f))
    drawCircle(Color(0xFF4CAF50), 10f, Offset(cx, cy + 2f))
    drawRect(ClubYellow, Offset(cx - 12f, cy - 18f), Size(24f, 10f))
}

private fun DrawScope.draw25DReception(x: Float, y: Float, w: Float, h: Float, ready: Boolean, time: Float) {
    // Crisp curved white ledger top behind desk
    drawRoundRect(DeskWhiteTop, Offset(x + 26f, y - 34f), Size(w - 52f, 42f), CornerRadius(16f, 16f))
    drawRoundRect(Color.Black.copy(alpha = 0.26f), Offset(x + 6f, y + 18f), Size(w, h), CornerRadius(16f, 16f))
    drawRoundRect(DeskDark, Offset(x, y + 12f), Size(w, h), CornerRadius(16f, 16f))
    drawRoundRect(DeskFront, Offset(x, y + 20f), Size(w, h - 18f), CornerRadius(14f, 14f))
    drawRoundRect(DeskTop, Offset(x, y), Size(w, 34f), CornerRadius(12f, 12f))
    // 3 decorative glowing white fleur stars across front edge (exact frame 00:50!)
    listOf(0.22f, 0.50f, 0.78f).forEach { f ->
        draw5PointStar(Offset(x + w * f, y + h - 24f), 9f, 4f, Color(0xFFFFF8E1))
    }
    if (ready) {
        val bob = sin(time * 5.5f) * 5f
        val kc = Offset(x + w / 2f, y + 28f + bob)
        drawCircle(Color.Black.copy(alpha = 0.25f), 28f, kc + Offset(2f, 4f))
        drawCircle(Color(0xFFF26835), 26f, kc)
        drawCircle(PureWhite, 26f, kc, style = Stroke(width = 4.5f))
        // Crisp vector Key icon
        drawCircle(PureWhite, 6.5f, kc + Offset(-6f, 0f), style = Stroke(width = 3.5f))
        drawLine(PureWhite, kc + Offset(1f, 0f), kc + Offset(13f, 0f), strokeWidth = 3.8f, cap = StrokeCap.Round)
        drawLine(PureWhite, kc + Offset(10f, 0f), kc + Offset(10f, 5f), strokeWidth = 3.5f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.draw3DCashStack(cx: Float, cy: Float) {
    drawRoundRect(Color.Black.copy(alpha = 0.2f), Offset(cx - 17f, cy - 7f), Size(38f, 22f), CornerRadius(4f, 4f))
    drawRoundRect(CashDark, Offset(cx - 19f, cy - 10f), Size(38f, 22f), CornerRadius(4f, 4f))
    drawRoundRect(CashGreen, Offset(cx - 19f, cy - 16f), Size(38f, 20f), CornerRadius(4f, 4f))
    drawRect(PureWhite.copy(alpha = 0.9f), Offset(cx - 5f, cy - 16f), Size(10f, 20f))
}

private fun DrawScope.draw3DTree(cx: Float, cy: Float, s: Float) {
    drawOval(LawnShadow.copy(alpha = 0.4f), Offset(cx - 38f * s, cy + 28f * s), Size(76f * s, 26f * s))
    drawRoundRect(TrunkDark, Offset(cx - 10f * s, cy + 4f * s), Size(20f * s, 34f * s), CornerRadius(5f, 5f))
    drawRect(TrunkLight, Offset(cx - 8f * s, cy + 4f * s), Size(7f * s, 30f * s))
    drawCircle(TreeDark, 42f * s, Offset(cx, cy - 4f * s))
    drawCircle(TreeMid, 35f * s, Offset(cx - 15f * s, cy - 22f * s))
    drawCircle(TreeMid, 32f * s, Offset(cx + 18f * s, cy - 16f * s))
    drawCircle(TreeLight, 28f * s, Offset(cx + 6f * s, cy - 34f * s))
}

private fun DrawScope.drawChibiGuest(
    cx: Float,
    cy: Float,
    shirtColor: Color,
    hatColor: Color?,
    hairColor: Color,
    hasPonytail: Boolean,
    walkPhase: Float
) {
    val bob = sin(walkPhase) * 2.5f
    drawOval(Color.Black.copy(alpha = 0.24f), Offset(cx - 20f, cy + 16f), Size(40f, 13f))
    drawRoundRect(shirtColor, Offset(cx - 16f, cy - 2f + bob * 0.4f), Size(32f, 24f), CornerRadius(10f, 10f))
    drawCircle(SkinShade, 15f, Offset(cx, cy - 13f + bob * 0.4f))
    drawCircle(Skin, 14f, Offset(cx, cy - 15f + bob * 0.4f))
    if (hatColor != null) {
        drawOval(Color(0xFFBF6E00), Offset(cx - 27f, cy - 28f + bob * 0.4f), Size(54f, 28f))
        drawOval(hatColor, Offset(cx - 26f, cy - 31f + bob * 0.4f), Size(52f, 26f))
        drawOval(Color(0xFFE65100), Offset(cx - 13f, cy - 26f + bob * 0.4f), Size(26f, 16f))
    } else {
        drawArc(hairColor, 180f, 180f, true, Offset(cx - 14f, cy - 29f + bob * 0.4f), Size(28f, 20f))
        if (hasPonytail) {
            drawCircle(hairColor, 8f, Offset(cx, cy + 1f + bob * 0.4f))
        }
    }
}

private fun DrawScope.drawChibiBellboy(
    cx: Float,
    cy: Float,
    walkPhase: Float,
    facingX: Float,
    carryingTrash: Boolean
) {
    val bob = sin(walkPhase) * 3.5f
    val eyeShift = if (facingX < -0.1f) -3f else if (facingX > 0.1f) 3f else 0f

    // Grounded contact shadow
    drawOval(Color.Black.copy(alpha = 0.28f), Offset(cx - 24f, cy + 18f), Size(48f, 15f))

    // Legs & dark brown shoes
    drawRoundRect(BellRedDark, Offset(cx - 12f, cy + 8f + bob), Size(10f, 15f), CornerRadius(4f, 4f))
    drawRoundRect(BellRedDark, Offset(cx + 2f, cy + 8f - bob), Size(10f, 15f), CornerRadius(4f, 4f))

    // Swinging red bellhop arms + peachy hands
    drawRoundRect(BellRed, Offset(cx - 24f, cy - 6f - bob * 0.6f), Size(10f, 18f), CornerRadius(5f, 5f))
    drawRoundRect(BellRed, Offset(cx + 14f, cy - 6f + bob * 0.6f), Size(10f, 18f), CornerRadius(5f, 5f))
    drawCircle(Skin, 4.5f, Offset(cx - 19f, cy + 11f - bob * 0.6f))
    drawCircle(Skin, 4.5f, Offset(cx + 19f, cy + 11f + bob * 0.6f))

    // Glossy crimson double-breasted coat + gold epaulets & buttons!
    drawRoundRect(BellRedDark, Offset(cx - 18f, cy - 10f), Size(36f, 27f), CornerRadius(11f, 11f))
    drawRoundRect(BellRed, Offset(cx - 17f, cy - 12f), Size(34f, 24f), CornerRadius(10f, 10f))
    drawRoundRect(BellGold, Offset(cx - 19f, cy - 11f), Size(9f, 5f), CornerRadius(2f, 2f))
    drawRoundRect(BellGold, Offset(cx + 10f, cy - 11f), Size(9f, 5f), CornerRadius(2f, 2f))
    drawCircle(BellGold, 2.8f, Offset(cx - 4.5f, cy - 3f))
    drawCircle(BellGold, 2.8f, Offset(cx + 4.5f, cy - 3f))
    drawCircle(BellGold, 2.8f, Offset(cx - 4.5f, cy + 5f))
    drawCircle(BellGold, 2.8f, Offset(cx + 4.5f, cy + 5f))

    // Head, golden-brown hair trim & expressive eyes
    val hy = cy - 24f
    drawCircle(BellHair, 18f, Offset(cx, hy - 1f))
    drawCircle(SkinShade, 15.5f, Offset(cx, hy + 1f))
    drawCircle(Skin, 15f, Offset(cx, hy))
    drawCircle(InkBlack, 2.4f, Offset(cx - 5f + eyeShift, hy + 2f))
    drawCircle(InkBlack, 2.4f, Offset(cx + 5f + eyeShift, hy + 2f))

    // Iconic tall red bellboy pillbox cap ("laal topi") with gold band & glossy top!
    drawRoundRect(BellRedDark, Offset(cx - 15f, hy - 26f), Size(30f, 18f), CornerRadius(7f, 7f))
    drawRoundRect(BellRed, Offset(cx - 14f, hy - 28f), Size(28f, 16f), CornerRadius(6f, 6f))
    drawRect(BellGold, Offset(cx - 15f, hy - 14f), Size(30f, 5f))

    if (carryingTrash) {
        drawRoundRect(BinYellow, Offset(cx + (if (facingX < 0) -30f else 14f), cy - 8f), Size(16f, 16f), CornerRadius(4f, 4f))
    }
}
