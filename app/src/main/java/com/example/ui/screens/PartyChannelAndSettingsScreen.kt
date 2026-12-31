package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

private val SettingsYellow = Color(0xFFFACC15)
private val TextDark = Color(0xFF1F2937)
private val TextMuted = Color(0xFF8C919C)
private val DividerGray = Color(0xFFF3F4F6)
private val CardSoftBg = Color(0xFFF6F7F9)

/**
 * Full-screen white Party / Data / Settings flow opened from the top-right 3-line menu (≡):
 * 1. "Party" tab: From the channel + Party & Live in the channel + "+ Create Party"
 * 2. "Data" tab: Today's party data (GMT+5.5) -> Beans, Gift senders, Charisma
 * 3. Gear icon (⚙) -> Full Room Settings screen matching the user's screen recording!
 */
@Composable
fun PartyChannelAndSettingsScreen(
    roomTitle: String,
    hostName: String,
    hostAvatarRes: Int,
    onlineCount: Int,
    billboardText: String,
    activeThemeIndex: Int,
    giftCount: Int,
    allSeatsLocked: Boolean,
    isHindi: Boolean,
    isAdmin: Boolean = true,
    canManageThemes: Boolean = false,
    onBack: () -> Unit,
    onOpenEditTitle: () -> Unit,
    onOpenBillboard: () -> Unit,
    onSelectTheme: (Int) -> Unit,
    onOpenInvite: () -> Unit,
    onToggleAllSeatsLock: (Boolean) -> Unit,
    onClearChat: () -> Unit,
    onCloseRoom: () -> Unit,
    onNotify: (String) -> Unit,
    roomKey: String = "default_room",
    currentUserName: String = "",
    selectedBgId: String = "among_us",
    onSelectReadyBg: (RoomBgCatalogItem) -> Unit = {},
    onSelectUploadedBg: (UploadedRoomBg) -> Unit = {}
) {
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Party, 1 = Data
    var showRoomSettings by remember { mutableStateOf(false) }
    var showChannelScreen by remember { mutableStateOf(false) }

    BackHandler {
        if (showChannelScreen) showChannelScreen = false
        else if (showRoomSettings) showRoomSettings = false
        else onBack()
    }

    if (showChannelScreen) {
        ChannelMainScreen(
            playerName = currentUserName,
            isHindi = isHindi,
            onBack = { showChannelScreen = false },
            onOpenPartyRoom = {
                showChannelScreen = false
                onBack()
            },
            onNotify = onNotify
        )
        return
    }

    if (showRoomSettings) {
        PartyRoomSettingsFullScreen(
            roomTitle = roomTitle,
            hostName = hostName,
            hostAvatarRes = hostAvatarRes,
            billboardText = billboardText,
            activeThemeIndex = activeThemeIndex,
            allSeatsLocked = allSeatsLocked,
            isHindi = isHindi,
            canManageThemes = canManageThemes,
            roomKey = roomKey,
            currentUserName = currentUserName,
            selectedBgId = selectedBgId,
            onBack = { showRoomSettings = false },
            onOpenInvite = onOpenInvite,
            onOpenEditTitle = onOpenEditTitle,
            onOpenBillboard = onOpenBillboard,
            onSelectTheme = onSelectTheme,
            onSelectReadyBg = onSelectReadyBg,
            onSelectUploadedBg = onSelectUploadedBg,
            onToggleAllSeatsLock = onToggleAllSeatsLock,
            onClearChat = onClearChat,
            onCloseRoom = onCloseRoom,
            onNotify = onNotify
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(top = topInset, bottom = bottomInset)
            .testTag("party_channel_screen")
    ) {
        // White Top Bar: Back arrow | Party | Data | Settings Gear (⚙)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("party_channel_back")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextDark)
            }

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(22.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(0 to "Party", 1 to "Data").forEach { (idx, label) ->
                    val selected = activeTab == idx
                    Text(
                        text = label,
                        color = if (selected) TextDark else TextMuted,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
                        fontSize = if (selected) 20.sp else 16.sp,
                        modifier = Modifier
                            .clickable { activeTab = idx }
                            .padding(vertical = 8.dp)
                            .testTag("party_channel_tab_$label")
                    )
                }
            }

            // Role pill: Admin (gold) or Member (locked)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(if (isAdmin) Color(0xFFFEF3C7) else Color(0xFFF3F4F6))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = if (isAdmin) "Admin" else "Member",
                    color = if (isAdmin) Color(0xFFB45309) else TextMuted,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp
                )
            }

            // Gear Settings icon (ONLY Admin can open Room Settings!)
            IconButton(
                onClick = {
                    if (isAdmin) {
                        showRoomSettings = true
                    } else {
                        onNotify(
                            if (isHindi) "सिर्फ एडमिन ($hostName) ही सेटिंग्स खोल सकता है!"
                            else "Only Admin ($hostName) can open Room Settings!"
                        )
                    }
                },
                modifier = Modifier.testTag("party_channel_settings_gear")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = if (isAdmin) "Room Settings" else "Admin Only Settings",
                    tint = if (isAdmin) TextDark else TextMuted.copy(alpha = 0.55f),
                    modifier = Modifier.size(25.dp)
                )
            }
        }

        HorizontalDivider(color = DividerGray, thickness = 1.dp)

        if (activeTab == 0) {
            // ===== PARTY TAB =====
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Section 1: From the channel
                Text(
                    text = "From the channel",
                    color = TextDark,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CardSoftBg)
                        .clickable { showChannelScreen = true }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFDCDFE5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Groups, contentDescription = null, tint = PureWhite, modifier = Modifier.size(28.dp))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Riyaz 's channel", color = TextDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("10 in the channel", color = TextMuted, fontSize = 12.5.sp)
                    }
                }

                // Section 2: Party & Live in the channel
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF4ADE58)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = PureWhite, modifier = Modifier.size(15.dp))
                    }
                    Text(
                        text = "Party & Live in the channel",
                        color = TextDark,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp
                    )
                }

                // Current active room card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, DividerGray, RoundedCornerShape(14.dp))
                        .background(PureWhite)
                        .clickable(onClick = onBack)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = hostAvatarRes),
                        contentDescription = hostName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(54.dp).clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(roomTitle, color = TextDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(hostName, color = TextMuted, fontSize = 12.5.sp, maxLines = 1)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(SettingsYellow)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Current room", color = PureWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("$onlineCount", color = TextDark, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Online", color = TextMuted, fontSize = 11.sp)
                    }
                }

                // Secondary waiting room card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, DividerGray, RoundedCornerShape(14.dp))
                        .background(PureWhite)
                        .clickable { onNotify("Waiting for host to start!") }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(54.dp).clip(CircleShape).background(Color(0xFFECEEF2)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color(0xFF22C55E), modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("uthjj", color = TextDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Waiting to start", color = TextMuted, fontSize = 12.5.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("0", color = TextDark, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Online", color = TextMuted, fontSize = 11.sp)
                    }
                }

                // Full-width "+ Create Party" pill button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardSoftBg)
                        .clickable {
                            onOpenEditTitle()
                            onNotify("Create or rename your Party Room!")
                        }
                        .testTag("party_create_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = TextDark, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Create Party", color = TextDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                }
            }
        } else {
            // ===== DATA TAB =====
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    text = "Today's party data(GMT+5.5)",
                    color = TextDark,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp
                )
                PartyDataRow("Beans", if (giftCount > 0) "${giftCount * 10}" else "...") {
                    onNotify("Today's Beans: ${giftCount * 10}")
                }
                PartyDataRow("Gift senders", if (giftCount > 0) "$giftCount" else "...") {
                    onNotify("Today's Gift senders: $giftCount")
                }
                PartyDataRow("Charisma", if (giftCount > 0) "${giftCount * 25}" else "...") {
                    onNotify("Today's Charisma: ${giftCount * 25}")
                }
            }
        }
    }
}

@Composable
private fun PartyDataRow(label: String, value: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color(0xFF4B5563), fontFamily = PoppinsFontFamily, fontSize = 15.sp)
        Text(value, color = TextMuted, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

/**
 * Full-screen white Room Settings screen opened from the top-right Gear (⚙) icon
 * matching EVERY single row & switch from the user's screen recording!
 */
private enum class SettingsSubRoute {
    NONE,
    MY_BACKGROUND,
    ROOM_FRAME,
    ADMINISTRATOR,
    ROOM_PERMISSIONS,
    ROOM_MANAGEMENT
}

@Composable
private fun PartyRoomSettingsFullScreen(
    roomTitle: String,
    hostName: String,
    hostAvatarRes: Int,
    billboardText: String,
    activeThemeIndex: Int,
    allSeatsLocked: Boolean,
    isHindi: Boolean,
    canManageThemes: Boolean = false,
    onBack: () -> Unit,
    onOpenInvite: () -> Unit,
    onOpenEditTitle: () -> Unit,
    onOpenBillboard: () -> Unit,
    onSelectTheme: (Int) -> Unit,
    onToggleAllSeatsLock: (Boolean) -> Unit,
    onClearChat: () -> Unit,
    onCloseRoom: () -> Unit,
    onNotify: (String) -> Unit,
    roomKey: String = "default_room",
    currentUserName: String = "",
    selectedBgId: String = "among_us",
    onSelectReadyBg: (RoomBgCatalogItem) -> Unit = {},
    onSelectUploadedBg: (UploadedRoomBg) -> Unit = {}
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val isBgOwner = RoomBackgroundStore.isOwner(context, currentUserName) || canManageThemes

    var subRoute by remember { mutableStateOf(SettingsSubRoute.NONE) }
    var currentBgId by remember(selectedBgId) { mutableStateOf(selectedBgId) }
    var admins by remember { mutableStateOf(DEFAULT_ROOM_ADMINS) }
    var permissionOption by remember { mutableStateOf(RoomPermissionOption.ANYONE) }
    var roomPin by remember { mutableStateOf<String?>(null) }
    var allowAdminMusic by remember { mutableStateOf(true) }
    var muteAllText by remember { mutableStateOf(false) }

    var exclusiveSeats by remember { mutableStateOf(false) }
    var autoInviteUsers by remember { mutableStateOf(true) } // Yellow ON by default matching video!
    var skipEntranceFx by remember { mutableStateOf(false) }
    var muteEntranceSound by remember { mutableStateOf(false) }
    var blockVibration by remember { mutableStateOf(false) }
    var hideBroadcasts by remember { mutableStateOf(false) }

    val uploadedActiveBg = remember(currentBgId) {
        RoomBackgroundStore.resolveUploadedById(context, currentBgId)
    }

    when (subRoute) {
        SettingsSubRoute.MY_BACKGROUND -> {
            MyBackgroundGalleryScreen(
                roomKey = roomKey,
                selectedBgId = currentBgId,
                isOwner = isBgOwner,
                onSelectReadyBg = { item ->
                    currentBgId = item.id
                    RoomBackgroundStore.saveActiveBgId(context, roomKey, item.id)
                    onSelectReadyBg(item)
                    onSelectTheme(item.mappedThemeIndex)
                },
                onSelectUploadedBg = { uploaded ->
                    currentBgId = uploaded.id
                    RoomBackgroundStore.saveActiveBgId(context, roomKey, uploaded.id)
                    onSelectUploadedBg(uploaded)
                },
                onNotify = onNotify,
                onBack = { subRoute = SettingsSubRoute.NONE }
            )
            return
        }
        SettingsSubRoute.ROOM_FRAME -> {
            RoomFrameScreen(onBack = { subRoute = SettingsSubRoute.NONE })
            return
        }
        SettingsSubRoute.ADMINISTRATOR -> {
            AdministratorScreen(
                hostName = hostName,
                hostAvatarRes = hostAvatarRes,
                admins = admins,
                onAddAdmin = { added -> admins = admins + added },
                onRemoveAdmin = { id -> admins = admins.filterNot { it.id == id } },
                onBack = { subRoute = SettingsSubRoute.NONE },
                onNotify = onNotify
            )
            return
        }
        SettingsSubRoute.ROOM_PERMISSIONS -> {
            RoomPermissionSettingsScreen(
                selectedOption = permissionOption,
                onSelectOption = { opt, pin ->
                    permissionOption = opt
                    if (pin != null) roomPin = pin
                    onNotify("Modified")
                },
                onBack = { subRoute = SettingsSubRoute.NONE }
            )
            return
        }
        SettingsSubRoute.ROOM_MANAGEMENT -> {
            RoomManagementScreen(
                allowAdminMusic = allowAdminMusic,
                muteAllText = muteAllText,
                onToggleAdminMusic = {
                    allowAdminMusic = it
                    onNotify("Modified")
                },
                onChangeMuteAllText = { mute ->
                    muteAllText = mute
                    onNotify("Modified")
                },
                onShutDownRoom = {
                    onClearChat()
                    onToggleAllSeatsLock(false)
                    onCloseRoom()
                },
                onBack = { subRoute = SettingsSubRoute.NONE }
            )
            return
        }
        SettingsSubRoute.NONE -> Unit
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(top = topInset, bottom = bottomInset)
            .testTag("party_room_settings_full_screen")
    ) {
        // Header: Back arrow + Right Share arrow (↪)
        Row(
            modifier = Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextDark)
            }
            IconButton(onClick = onOpenInvite) {
                Icon(
                    imageVector = Icons.Rounded.Reply,
                    contentDescription = "Share",
                    tint = TextDark,
                    modifier = Modifier.graphicsLayer { scaleX = -1f }
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Subtle safety notice strip matching video
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFF7ED))
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Warning, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                Text(
                    text = "Never trust unknown links. Protect your personal and account safety.",
                    color = Color(0xFF6B7280),
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Cover image + Room title + ID row
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .size(74.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF8C8C8C))
                        .clickable { onNotify("Cover image selector ready!") },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, tint = PureWhite, modifier = Modifier.size(26.dp))
                    Text("Change cover", color = PureWhite, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.clickable(onClick = onOpenEditTitle)
                    ) {
                        Text(roomTitle, color = TextDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit title", tint = TextMuted, modifier = Modifier.size(16.dp))
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.clickable {
                            clipboard.setText(AnnotatedString("hfu103548"))
                            onNotify("ID hfu103548 copied!")
                        }
                    ) {
                        Text("ID: hfu103548", color = TextMuted, fontSize = 12.5.sp)
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy ID", tint = TextMuted, modifier = Modifier.size(14.dp))
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFFEF3C7))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "SVIP ≥ 4 or Ultra ≥ 4 to set dynamic cover image",
                            color = Color(0xFFD97706),
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(color = DividerGray, thickness = 1.dp)

            // Billboard
            SettingsNavRow(
                title = "Billboard",
                subtitle = billboardText.ifBlank { "WELCOME" },
                onClick = onOpenBillboard
            )
            HorizontalDivider(color = DividerGray, thickness = 1.dp)

            // Room Background row with live thumbnail preview (matching red-marked photo)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { subRoute = SettingsSubRoute.MY_BACKGROUND }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("settings_row_background"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Room Background",
                    color = TextDark,
                    fontFamily = PoppinsFontFamily,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(1f)
                )
                RoomBackgroundThumbnail(
                    selectedBgId = currentBgId,
                    uploadedBg = uploadedActiveBg
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Open Room Background", tint = TextMuted)
            }
            HorizontalDivider(color = DividerGray, thickness = 1.dp)

            SettingsNavRow("Room Frame") { subRoute = SettingsSubRoute.ROOM_FRAME }
            HorizontalDivider(color = DividerGray, thickness = 1.dp)
            SettingsNavRow("Administrator", trailingText = "${admins.size}/5") { subRoute = SettingsSubRoute.ADMINISTRATOR }
            HorizontalDivider(color = DividerGray, thickness = 1.dp)
            SettingsNavRow(
                title = "Password settings",
                trailingText = if (permissionOption == RoomPermissionOption.PASSWORD && roomPin != null) {
                    "PIN set"
                } else permissionOption.label
            ) { subRoute = SettingsSubRoute.ROOM_PERMISSIONS }
            HorizontalDivider(color = DividerGray, thickness = 1.dp)

            // Badges + 6 Toggles matching video exactly!
            Row(
                modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BadgeChip("SVIP", Color(0xFF92400E), Color(0xFFFDE68A))
                BadgeChip("Ultra", Color(0xFF9A3412), Color(0xFFFFEDD5))
            }

            SettingsSwitchRow("SVIP ≥ 1 or Ultra ≥ 1 can set exclusive seats", null, exclusiveSeats) { exclusiveSeats = it }
            HorizontalDivider(color = DividerGray, thickness = 1.dp)

            SettingsSwitchRow(
                title = "Invite users to take seats",
                subtitle = "When there is one or more empty seats in the room, automatically invite users to take seats",
                checked = autoInviteUsers
            ) { autoInviteUsers = it }
            HorizontalDivider(color = DividerGray, thickness = 1.dp)

            SettingsSwitchRow("Skip Entrance Effects of other users in Common Room", null, skipEntranceFx) { skipEntranceFx = it }
            HorizontalDivider(color = DividerGray, thickness = 1.dp)
            SettingsSwitchRow("Mute entrance effect sound", null, muteEntranceSound) { muteEntranceSound = it }
            HorizontalDivider(color = DividerGray, thickness = 1.dp)
            SettingsSwitchRow("Block the vibration effect of other's entrance effect", null, blockVibration) { blockVibration = it }
            HorizontalDivider(color = DividerGray, thickness = 1.dp)
            SettingsSwitchRow("Hide In-Room Broadcasts", null, hideBroadcasts) { hideBroadcasts = it }
            HorizontalDivider(color = DividerGray, thickness = 1.dp)

            SettingsNavRow(
                title = "Room Management",
                trailingText = if (muteAllText) "Mute all" else "Free to talk"
            ) { subRoute = SettingsSubRoute.ROOM_MANAGEMENT }
            HorizontalDivider(color = DividerGray, thickness = 1.dp)

            // Bottom Yellow "Close room" button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onCloseRoom)
                    .padding(horizontal = 16.dp, vertical = 18.dp)
                    .testTag("settings_close_room_btn")
            ) {
                Text(
                    text = "Close room",
                    color = Color(0xFFEAB308),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp
                )
            }
        }
    }
}

@Composable
private fun SettingsNavRow(
    title: String,
    subtitle: String? = null,
    trailingText: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TextDark, fontFamily = PoppinsFontFamily, fontSize = 15.sp)
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(subtitle, color = TextMuted, fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (trailingText != null) {
            Text(trailingText, color = TextMuted, fontSize = 12.5.sp, modifier = Modifier.padding(end = 6.dp))
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = TextMuted)
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = TextDark, fontFamily = PoppinsFontFamily, fontSize = 14.5.sp, lineHeight = 20.sp)
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitle, color = TextMuted, fontSize = 11.5.sp, lineHeight = 15.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureWhite,
                checkedTrackColor = SettingsYellow,
                uncheckedThumbColor = PureWhite,
                uncheckedTrackColor = Color(0xFFD1D5DB),
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun BadgeChip(label: String, textColor: Color, bgColor: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(label, color = textColor, fontSize = 10.sp, fontWeight = FontWeight.Black)
    }
}
