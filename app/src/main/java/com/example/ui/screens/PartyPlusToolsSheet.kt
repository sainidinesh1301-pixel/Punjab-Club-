package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BackHand
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditCalendar
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HowToVote
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Weekend
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily
import kotlin.random.Random

private val SheetDarkBg = Color(0xFF1D212A)
private val CircleDarkBg = Color(0xFF2B303B)
private val ToolCircleBg = Color(0xFF333844)
private val ActiveYellowBar = Color(0xFFFACC15)
private val RedDotColor = Color(0xFFEF4444)

data class PartyRoomThemePalette(
    val id: Int,
    val labelHi: String,
    val labelEn: String,
    val top: Color,
    val mid: Color,
    val bottom: Color,
    val glow: Color
)

val PARTY_ROOM_THEMES = listOf(
    PartyRoomThemePalette(0, "डीजे नाइट", "DJ Night", Color(0xFF3E1F08), Color(0xFF6B2D0E), Color(0xFF281205), Color(0xFFFF6D00)),
    PartyRoomThemePalette(1, "तारों भरी रात", "Cosmic Night", Color(0xFF0A0F24), Color(0xFF172554), Color(0xFF090D1A), Color(0xFF3B82F6)),
    PartyRoomThemePalette(2, "रॉयल पर्पल", "Royal Purple", Color(0xFF2E1065), Color(0xFF581C87), Color(0xFF1E1B4B), Color(0xFFEC4899)),
    PartyRoomThemePalette(3, "हरा गार्डन", "Emerald Club", Color(0xFF064E3B), Color(0xFF065F46), Color(0xFF022C22), Color(0xFF34D399))
)

/**
 * Exact "+" Tools Bottom Sheet matching the user's screenshot:
 * Tabs: टूल केंद्र | टेम्पलेट | उपयोगकर्ता केंद्र
 * Play Center (9 items) + Tools (7 items) with working interactive actions!
 */
@Composable
fun PartyPlusToolsSheet(
    isHindi: Boolean,
    queueEnabled: Boolean,
    musicEnabled: Boolean,
    allSeatsLocked: Boolean,
    safeModeEnabled: Boolean,
    activeThemeIndex: Int,
    counterValue: Int,
    currentSeatCount: Int,
    onDismiss: () -> Unit,
    onOpenSeatLayoutPicker: () -> Unit,
    onToggleQueue: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleAllSeatsLock: (Boolean) -> Unit,
    onToggleSafeMode: (Boolean) -> Unit,
    onSelectTheme: (Int) -> Unit,
    onApplyTemplate: (String) -> Unit,
    onEditRoomName: () -> Unit,
    onOpenRules: () -> Unit,
    onClearChat: () -> Unit,
    onLeaveRoom: () -> Unit,
    onPostEvent: (String, Boolean) -> Unit,
    onUpdateCounter: (Int) -> Unit,
    onStartCrazyPk: () -> Unit = {},
    senderName: String = "P R Saini",
    activeCustomTheme: CustomRoomThemeItem? = null,
    savedCustomThemes: List<CustomRoomThemeItem> = emptyList(),
    onApplyCustomTheme: (CustomRoomThemeItem) -> Unit = {},
    onRemoveCustomTheme: (CustomRoomThemeItem) -> Unit = {},
    onClearCustomTheme: () -> Unit = {},
    onOpenPunjabHub: () -> Unit = {},
    canManageThemes: Boolean = false
) {
    val fontFamily = brandFontFamily(isHindi)
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Tool Center, 1 = Templates, 2 = User Center
    var toastInside by remember { mutableStateOf<String?>(null) }
    val effectiveTab = activeTab

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.48f))
            .clickable(onClick = onDismiss)
            .testTag("party_plus_tools_sheet"),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = SheetDarkBg,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp, bottom = bottomInset + 16.dp)
            ) {
                // Header Tabs: Tool Center | Templates | User Center
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(22.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val tabs: List<Pair<Int, String>> = listOf(
                            0 to "Tool Center",
                            1 to "Templates",
                            2 to "User Center"
                        )
                        tabs.forEach { (tabId, label) ->
                            val selected = effectiveTab == tabId
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { activeTab = tabId }
                                    .padding(vertical = 4.dp)
                                    .testTag("party_plus_tab_$tabId")
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) PureWhite else Color(0xFF9CA3AF),
                                    fontFamily = fontFamily,
                                    fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
                                    fontSize = 15.5.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .height(3.5.dp)
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(if (selected) ActiveYellowBar else Color.Transparent)
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color(0xFFD1D5DB), modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Subtle feedback line inside sheet when toggled
                if (toastInside != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF374151))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(toastInside.orEmpty(), color = ClubYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp)
                ) {
                    when (effectiveTab) {
                        0 -> {
                            // ===== SECTION 1: Play Center =====
                            SectionLabel("Play Center", fontFamily)
                            Spacer(modifier = Modifier.height(10.dp))

                            // Row 1 (5 items matching screenshot)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                PlayCenterTile(
                                    label = if (isHindi) "नीलामी काउंटर" else "Auction",
                                    bgColors = listOf(Color(0xFF1E3A8A), Color(0xFF0EA5E9)),
                                    isHindi = isHindi,
                                    modifier = Modifier.weight(1f),
                                    testTag = "tool_auction_counter"
                                ) {
                                    val bid = (counterValue + 1) * 10
                                    onUpdateCounter(counterValue + 1)
                                    onPostEvent(if (isHindi) "नीलामी काउंटर शुरू! अगली बोली: $bid" else "Auction started! Next bid: $bid", true)
                                    onDismiss()
                                }
                                PlayCenterTile(
                                    label = if (isHindi) "काउंटर" else "Counter",
                                    bgColors = listOf(Color(0xFFF97316), Color(0xFFFBBF24)),
                                    isHindi = isHindi,
                                    modifier = Modifier.weight(1f),
                                    testTag = "tool_counter"
                                ) {
                                    val next = counterValue + 1
                                    onUpdateCounter(next)
                                    onPostEvent(if (isHindi) "काउंटर बढ़कर $next हो गया!" else "Counter updated to $next!", true)
                                    onDismiss()
                                }
                                PlayCenterTile(
                                    label = if (isHindi) "ट्रुथ और डेयर" else "Truth or Dare",
                                    bgColors = listOf(Color(0xFF6B21A8), Color(0xFFEC4899)),
                                    isHindi = isHindi,
                                    modifier = Modifier.weight(1f),
                                    testTag = "tool_truth_dare"
                                ) {
                                    val prompts = listOf(
                                        "ट्रुथ: आपका सबसे पसंदीदा गाना कौन सा है?",
                                        "डेयर: चैट में 3 मजेदार संदेश भेजो!",
                                        "ट्रुथ: सबसे अच्छे दोस्त का नाम बताओ!",
                                        "डेयर: अपनी सबसे अच्छी शायरी सुनाओ!"
                                    )
                                    onPostEvent(prompts.random(), true)
                                    onDismiss()
                                }
                                PlayCenterTile(
                                    label = if (isHindi) "पास द बॉम्ब" else "Pass Bomb",
                                    bgColors = listOf(Color(0xFFBE123C), Color(0xFFFB7185)),
                                    isHindi = isHindi,
                                    modifier = Modifier.weight(1f),
                                    testTag = "tool_pass_bomb"
                                ) {
                                    val sec = Random.nextInt(5, 16)
                                    onPostEvent(if (isHindi) "पास द बॉम्ब शुरू! $sec सेकंड में किसी और को पास करो!" else "Pass the Bomb! $sec seconds left!", true)
                                    onDismiss()
                                }
                                PlayCenterTile(
                                    label = if (isHindi) "फ़्रैन बॉक्स" else "Fun Box",
                                    bgColors = listOf(Color(0xFFB45309), Color(0xFFFDE047)),
                                    isHindi = isHindi,
                                    modifier = Modifier.weight(1f),
                                    testTag = "tool_fun_box"
                                ) {
                                    val prizes = listOf("गुलाब", "पार्टी पॉप", "कूल स्टाइल", "रॉयल क्राउन", "दिल")
                                    onPostEvent(if (isHindi) "फ़्रैन बॉक्स से निकला: ${prizes.random()}!" else "Fun Box opened: ${prizes.random()}!", true)
                                    onDismiss()
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Row 2 (4 items + 1 empty slot matching screenshot)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                PlayCenterTile(
                                    label = if (isHindi) "व्हील चुनौती" else "Challenge",
                                    bgColors = listOf(Color(0xFF7E22CE), Color(0xFFA855F7)),
                                    isHindi = isHindi,
                                    modifier = Modifier.weight(1f),
                                    testTag = "tool_wheel_challenge"
                                ) {
                                    onPostEvent(if (isHindi) "नई चुनौती: आज का बेस्ट सिंगर कौन बनेगा?" else "Anchor Challenge started!", true)
                                    onDismiss()
                                }
                                PlayCenterTile(
                                    label = "Party Wheel",
                                    bgColors = listOf(Color(0xFF1D4ED8), Color(0xFF38BDF8)),
                                    isHindi = isHindi,
                                    modifier = Modifier.weight(1f),
                                    testTag = "tool_party_wheel"
                                ) {
                                    val pick = listOf("गाना गाओ", "जोक सुनाओ", "डांस करो", "सबको Hi बोलो", "सेल्फ़ी पोज़").random()
                                    onPostEvent("Party Wheel: $pick", true)
                                    onDismiss()
                                }
                                PlayCenterTile(
                                    label = if (isHindi) "PK बैटल (6v6)" else "Crazy PK",
                                    bgColors = listOf(Color(0xFFDC2626), Color(0xFF2563EB)),
                                    isHindi = isHindi,
                                    modifier = Modifier.weight(1f),
                                    testTag = "tool_room_war"
                                ) {
                                    onStartCrazyPk()
                                    onPostEvent(if (isHindi) "Crazy PK Battle (6v6 • सीट 1 = एडमिन) शुरू हो गया!" else "Crazy PK Battle (6v6 • Seat 1 = Admin) started!", true)
                                    onDismiss()
                                }
                                PlayCenterTile(
                                    label = if (isHindi) "वोट" else "Vote",
                                    bgColors = listOf(Color(0xFFDB2777), Color(0xFFFBBF24)),
                                    isHindi = isHindi,
                                    modifier = Modifier.weight(1f),
                                    testTag = "tool_vote"
                                ) {
                                    onPostEvent(if (isHindi) "वोटिंग शुरू! चैट में 1 या 2 लिखकर वोट करें!" else "Poll started! Reply 1 or 2 to vote!", true)
                                    onDismiss()
                                }
                                Spacer(modifier = Modifier.weight(1f))
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // ===== SECTION 2: Tools =====
                            SectionLabel("Tools", fontFamily)
                            Spacer(modifier = Modifier.height(10.dp))

                            // Row 1 (5 tools matching video: Room seat, Enable queue, Music, Room Background, Income)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                UtilityToolTile(
                                    label = "Room seat",
                                    icon = Icons.Rounded.Chair,
                                    isHindi = isHindi,
                                    badgeText = "$currentSeatCount",
                                    badgeColor = Color(0xFF0EA5E9),
                                    modifier = Modifier.weight(1f),
                                    testTag = "tool_room_seat"
                                ) {
                                    onDismiss()
                                    onOpenSeatLayoutPicker()
                                }
                                UtilityToolTile(
                                    label = "Enable queue",
                                    icon = Icons.Rounded.BackHand,
                                    isHindi = isHindi,
                                    badgeText = if (queueEnabled) "ON" else "OFF",
                                    badgeColor = if (queueEnabled) Color(0xFF16A34A) else Color(0xFF4B5563),
                                    modifier = Modifier.weight(1f),
                                    testTag = "tool_queue_toggle"
                                ) {
                                    onToggleQueue()
                                    toastInside = if (!queueEnabled) "Queue enabled" else "Queue disabled"
                                }
                                UtilityToolTile(
                                    label = "Music",
                                    icon = Icons.Rounded.MusicNote,
                                    isHindi = isHindi,
                                    badgeText = if (musicEnabled) "ON" else null,
                                    badgeColor = Color(0xFF2563EB),
                                    modifier = Modifier.weight(1f),
                                    testTag = "tool_music_toggle"
                                ) {
                                    onDismiss()
                                    onToggleMusic()
                                }
                                UtilityToolTile(
                                    label = "Room Background",
                                    icon = Icons.Rounded.Palette,
                                    isHindi = isHindi,
                                    badgeText = if (activeCustomTheme != null) activeCustomTheme.type.name else null,
                                    badgeColor = Color(0xFFFF4081),
                                    showRedDot = activeCustomTheme == null,
                                    modifier = Modifier.weight(1f),
                                    testTag = "tool_room_bg"
                                ) {
                                    activeTab = 1
                                }
                                UtilityToolTile(
                                    label = "Income",
                                    icon = Icons.Rounded.ReceiptLong,
                                    isHindi = isHindi,
                                    modifier = Modifier.weight(1f),
                                    testTag = "tool_room_stats"
                                ) {
                                    onPostEvent("Room Income: Lv.1 Heart • Active Party Room!", false)
                                    onDismiss()
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Row 2 (2 tools matching video: Share Family, Theme Room)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                UtilityToolTile(
                                    label = "Share Family",
                                    icon = Icons.Rounded.Security,
                                    isHindi = isHindi,
                                    modifier = Modifier.weight(1f),
                                    testTag = "tool_share_family"
                                ) {
                                    onPostEvent(
                                        "Family: ${FamilyConstants.FAMILY_NAME} (Silver Family) • ID: ${FamilyConstants.FAMILY_ID} • ${FamilyConstants.DEFAULT_BILLBOARD}",
                                        false
                                    )
                                    onDismiss()
                                }
                                UtilityToolTile(
                                    label = "Theme Room",
                                    icon = Icons.Rounded.Home,
                                    isHindi = isHindi,
                                    showRedDot = true,
                                    modifier = Modifier.weight(1f),
                                    testTag = "tool_theme_room"
                                ) {
                                    activeTab = 1
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                Spacer(modifier = Modifier.weight(1f))
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }

                        1 -> {
                            // ===== TEMPLATES & ROOM BACKGROUND TAB =====
                            if (canManageThemes) {
                                SectionLabel(if (isHindi) "GIF / Photo थीम" else "GIF / Photo Theme", fontFamily)
                                Spacer(modifier = Modifier.height(10.dp))
                                PartyGifPhotoThemeSection(
                                    senderName = senderName,
                                    activeTheme = activeCustomTheme,
                                    savedThemes = savedCustomThemes,
                                    onApplyTheme = { item ->
                                        onApplyCustomTheme(item)
                                    },
                                    onRemoveTheme = { item ->
                                        onRemoveCustomTheme(item)
                                    },
                                    onClearActiveTheme = {
                                        onClearCustomTheme()
                                    },
                                    canManageThemes = canManageThemes
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                            }
                            SectionLabel(if (isHindi) "रूम कलर थीम" else "Color Themes", fontFamily)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PARTY_ROOM_THEMES.forEach { theme ->
                                    val selected = activeCustomTheme == null && theme.id == activeThemeIndex
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Brush.verticalGradient(listOf(theme.top, theme.mid)))
                                            .border(if (selected) 2.5.dp else 1.dp, if (selected) ClubYellow else Color.White.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                                            .clickable {
                                                onSelectTheme(theme.id)
                                                toastInside = "${if (isHindi) theme.labelHi else theme.labelEn} थीम लागू!"
                                            }
                                            .padding(vertical = 12.dp, horizontal = 4.dp)
                                    ) {
                                        Text(
                                            text = if (isHindi) theme.labelHi else theme.labelEn,
                                            color = PureWhite,
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            SectionLabel(if (isHindi) "पार्टी टेम्पलेट" else "Party Templates", fontFamily)
                            Spacer(modifier = Modifier.height(10.dp))
                            val templates = listOf(
                                if (isHindi) "सिंगिंग नाइट" else "Singing Night",
                                if (isHindi) "लुडो दोस्ती रूम" else "Ludo Friends",
                                if (isHindi) "चाय और गपशप" else "Chai & Chat",
                                if (isHindi) "मजेदार क्विज़ रूम" else "Fun Quiz Room"
                            )
                            templates.forEach { title ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(ToolCircleBg)
                                        .clickable {
                                            onApplyTemplate(title)
                                            onDismiss()
                                        }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(title, color = PureWhite, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                    Text(if (isHindi) "लगाएँ" else "Apply", color = ClubYellow, fontWeight = FontWeight.Black, fontSize = 12.sp)
                                }
                            }
                        }

                        else -> {
                            // ===== USER CENTER TAB =====
                            SectionLabel(if (isHindi) "उपयोगकर्ता केंद्र" else "User Center", fontFamily)
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(if (isHindi) "सीट क्र.2–क्र.$currentSeatCount लॉक करें" else "Lock seats NO.2–NO.$currentSeatCount", color = PureWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Switch(
                                    checked = allSeatsLocked,
                                    onCheckedChange = onToggleAllSeatsLock,
                                    colors = SwitchDefaults.colors(checkedThumbColor = ClubYellow)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = Color(0xFF22C55E), modifier = Modifier.size(18.dp))
                                    Text(if (isHindi) "सेफ रूम फ़िल्टर" else "Safe Room Filter", color = PureWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                                Switch(
                                    checked = safeModeEnabled,
                                    onCheckedChange = onToggleSafeMode,
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF22C55E))
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { onDismiss(); onEditRoomName() },
                                    colors = ButtonDefaults.buttonColors(containerColor = ToolCircleBg),
                                    modifier = Modifier.weight(1f).height(46.dp)
                                ) {
                                    Icon(Icons.Rounded.EditCalendar, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isHindi) "नाम बदलें" else "Edit Name", fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = { onDismiss(); onOpenRules() },
                                    colors = ButtonDefaults.buttonColors(containerColor = ToolCircleBg),
                                    modifier = Modifier.weight(1f).height(46.dp)
                                ) { Text(if (isHindi) "नियम" else "Rules", fontWeight = FontWeight.Bold) }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { onClearChat(); onDismiss() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                                    modifier = Modifier.weight(1f).height(46.dp)
                                ) { Text(if (isHindi) "चैट साफ़ करें" else "Clear Chat", fontWeight = FontWeight.Bold) }
                                Button(
                                    onClick = { onDismiss(); onLeaveRoom() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                    modifier = Modifier.weight(1f).height(46.dp)
                                ) { Text(if (isHindi) "बाहर निकलें" else "Leave", fontWeight = FontWeight.Bold) }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    onDismiss()
                                    onOpenPunjabHub()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFFFD700),
                                    contentColor = Color(0xFF1F1600)
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("tool_open_punjab_hub")
                            ) {
                                Text(
                                    text = if (canManageThemes) {
                                        "PUNJAB CLUB HUB (Theme • Diamonds • VIP)"
                                    } else {
                                        "PUNJAB CLUB HUB (Diamonds • VIP)"
                                    },
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.5.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String, fontFamily: androidx.compose.ui.text.font.FontFamily) {
    Text(
        text = text,
        color = PureWhite,
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.5.sp,
        modifier = Modifier.padding(horizontal = 8.dp)
    )
}

@Composable
private fun PlayCenterTile(
    label: String,
    bgColors: List<Color>,
    isHindi: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(CircleDarkBg),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(bgColors)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label.take(2).uppercase(),
                    color = PureWhite,
                    fontFamily = brandFontFamily(isHindi),
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = Color(0xFFB5BAC5),
            fontFamily = brandFontFamily(isHindi),
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            lineHeight = 13.sp,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun UtilityToolTile(
    label: String,
    icon: ImageVector,
    isHindi: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    badgeColor: Color = Color(0xFF4B5563),
    showRedDot: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag(testTag)
    ) {
        Box(modifier = Modifier.size(54.dp), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(ToolCircleBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = PureWhite, modifier = Modifier.size(26.dp))
            }
            if (badgeText != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .clip(RoundedCornerShape(50.dp))
                        .background(badgeColor)
                        .border(1.dp, SheetDarkBg, RoundedCornerShape(50.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(badgeText, color = PureWhite, fontSize = 8.sp, fontWeight = FontWeight.Black)
                }
            } else if (showRedDot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-1).dp, y = 2.dp)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(RedDotColor)
                        .border(1.dp, SheetDarkBg, CircleShape)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = Color(0xFFB5BAC5),
            fontFamily = brandFontFamily(isHindi),
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            lineHeight = 13.sp,
            overflow = TextOverflow.Ellipsis
        )
    }
}
