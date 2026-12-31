package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay

private val ChDark = Color(0xFF111827)
private val ChMuted = Color(0xFF6B7280)
private val ChGold = Color(0xFFF59E0B)
private val ChGreen = Color(0xFF10B981)
private val ChDivider = Color(0xFFF3F4F6)

/**
 * Main Channel screen containing:
 * - Channel Header (Photo, Name, ID, Member count, Online count)
 * - Top Events strip
 * - Interactive Chat feed with "I am new here Hello everyone" welcome cards + "Welcome" button
 * - Composer with "Send a message...", Emoji drawer, Play (voice note) button
 * - Channel Zone tab (photo/video posts with likes, comments, and upload)
 * - Navigation to Channel Settings
 */
@Composable
fun ChannelMainScreen(
    playerName: String,
    isHindi: Boolean,
    onBack: () -> Unit,
    onOpenPartyRoom: () -> Unit,
    onNotify: (String) -> Unit
) {
    var inSettings by remember { mutableStateOf(false) }
    var selectedChannelTab by remember { mutableIntStateOf(0) } // 0 = Chat, 1 = Zone (Posts)
    var showEventDetails by remember { mutableStateOf<ChannelEvent?>(null) }
    var showInviteDialog by remember { mutableStateOf(false) }
    var showCreatePostDialog by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    BackHandler {
        if (inSettings) inSettings = false else onBack()
    }

    if (inSettings) {
        ChannelSettingsScreen(
            playerName = playerName,
            isHindi = isHindi,
            onBack = { inSettings = false },
            onNotify = onNotify
        )
        return
    }

    val theme = ChannelRepository.activeTheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(top = topInset, bottom = bottomInset)
            .testTag("channel_main_screen")
    ) {
        // --- CHANNEL TOP HEADER ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(theme.primaryColor, theme.secondaryColor)))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Navigation top row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("channel_top_back_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showInviteDialog = true },
                            modifier = Modifier.testTag("channel_top_invite_btn")
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = "Invite to Channel", tint = PureWhite)
                        }
                        IconButton(
                            onClick = { inSettings = true },
                            modifier = Modifier.testTag("channel_top_settings_btn")
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Channel Settings", tint = PureWhite)
                        }
                    }
                }

                // Channel Identity Card (Photo, Name, ID, Member counts)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(2.dp, PureWhite, RoundedCornerShape(16.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_khwaish_avatar_1797768513415),
                            contentDescription = ChannelRepository.channelName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = ChannelRepository.channelName,
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(ChGold)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("Lv. 5 VIP", color = PureWhite, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        // Channel ID + Copy
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.clickable {
                                clipboard.setText(AnnotatedString(ChannelRepository.channelId))
                                onNotify("Channel ID copied: ${ChannelRepository.channelId}")
                            }
                        ) {
                            Text("ID: ${ChannelRepository.channelId}", color = PureWhite.copy(alpha = 0.85f), fontSize = 12.sp)
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy ID", tint = PureWhite.copy(alpha = 0.85f), modifier = Modifier.size(13.dp))
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Member Count & Online Count
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.Groups, contentDescription = null, tint = PureWhite, modifier = Modifier.size(14.dp))
                                Text("${ChannelRepository.memberCount} in channel", color = PureWhite, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(ChGreen))
                                Text("${ChannelRepository.onlineCount} Online", color = PureWhite, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // --- TOP EVENTS STRIP ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFFEF3C7))
                .clickable { showEventDetails = ChannelRepository.events.first() }
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .testTag("channel_events_strip"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("🔥", fontSize = 14.sp)
                Text(
                    text = "Events:",
                    color = Color(0xFFB45309),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Text(
                    text = ChannelRepository.events.first().title,
                    color = Color(0xFF92400E),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "View Events", tint = Color(0xFFB45309), modifier = Modifier.size(18.dp))
        }

        // --- BILLBOARD WELCOME BANNER ---
        if (ChannelRepository.billboardText.isNotBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(theme.cardBgColor)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Campaign, contentDescription = "Billboard", tint = theme.primaryColor, modifier = Modifier.size(18.dp))
                Text(
                    text = ChannelRepository.billboardText,
                    color = ChDark,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // --- SUB TABS: CHAT vs CHANNEL ZONE ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhite)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            listOf(0 to "Chat", 1 to "Channel Zone").forEach { (idx, title) ->
                val selected = selectedChannelTab == idx
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { selectedChannelTab = idx }
                        .padding(vertical = 4.dp)
                        .testTag("channel_tab_$title")
                ) {
                    Text(
                        text = title,
                        color = if (selected) theme.primaryColor else ChMuted,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(26.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(50.dp))
                            .background(if (selected) theme.primaryColor else Color.Transparent)
                    )
                }
            }
        }
        HorizontalDivider(color = ChDivider)

        // --- TAB CONTENT ---
        if (selectedChannelTab == 0) {
            // Chat Tab
            ChannelChatTabContent(
                playerName = playerName,
                isHindi = isHindi,
                onOpenPartyRoom = onOpenPartyRoom,
                onNotify = onNotify,
                modifier = Modifier.weight(1f)
            )
        } else {
            // Channel Zone Tab (Photo & Video Posts)
            ChannelZoneTabContent(
                playerName = playerName,
                onOpenCreatePost = { showCreatePostDialog = true },
                onNotify = onNotify,
                modifier = Modifier.weight(1f)
            )
        }
    }

    // Event Details Modal
    if (showEventDetails != null) {
        val ev = showEventDetails!!
        AlertDialog(
            onDismissRequest = { showEventDetails = null },
            confirmButton = {
                Button(
                    onClick = {
                        showEventDetails = null
                        onOpenPartyRoom()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = theme.primaryColor)
                ) {
                    Text("Join Event Party", color = PureWhite, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEventDetails = null }) { Text("Close") }
            },
            title = { Text(ev.title, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tag: ${ev.tag} • ${ev.timeText}", color = ChGold, fontWeight = FontWeight.Bold)
                    Text("Participate with channel members to win exclusive channel badges and coins pool!")
                }
            }
        )
    }

    // Invite Friend Modal
    if (showInviteDialog) {
        InviteFriendDialog(
            onDismiss = { showInviteDialog = false },
            onInvite = { friendName ->
                ChannelRepository.inviteFriend(friendName)
                showInviteDialog = false
                onNotify("$friendName added to Channel!")
            }
        )
    }

    // Create Zone Post Modal
    if (showCreatePostDialog) {
        CreateZonePostDialog(
            playerName = playerName,
            onDismiss = { showCreatePostDialog = false },
            onPost = { caption, isVideo ->
                ChannelRepository.addPost(playerName, caption, isVideo)
                showCreatePostDialog = false
                onNotify("Post uploaded to Channel Zone!")
            }
        )
    }
}

/**
 * Channel Chat Tab with messages feed, "I am new here Hello everyone" welcome card,
 * and composer with Play (voice note) button.
 */
@Composable
private fun ChannelChatTabContent(
    playerName: String,
    isHindi: Boolean,
    onOpenPartyRoom: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    var draft by remember { mutableStateOf("") }
    var showEmojiDrawer by remember { mutableStateOf(false) }
    var isPlayingVoiceId by remember { mutableIntStateOf(-1) }
    val theme = ChannelRepository.activeTheme

    LaunchedEffect(ChannelRepository.channelMessages.size) {
        if (ChannelRepository.channelMessages.isNotEmpty()) {
            listState.animateScrollToItem(ChannelRepository.channelMessages.size - 1)
        }
    }

    LaunchedEffect(isPlayingVoiceId) {
        if (isPlayingVoiceId != -1) {
            delay(3000L)
            isPlayingVoiceId = -1
        }
    }

    Column(modifier = modifier.fillMaxSize().background(Color(0xFFF9FAFB))) {
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 10.dp)
        ) {
            items(ChannelRepository.channelMessages, key = { it.id }) { msg ->
                when {
                    msg.isNewMemberCard -> {
                        // "I am new here Hello everyone" Card + interactive "Welcome" Button!
                        NewMemberWelcomeCard(
                            msg = msg,
                            playerName = playerName,
                            onWelcome = {
                                ChannelRepository.welcomeMember(msg.id, playerName)
                                onNotify("You welcomed ${msg.senderName}! ❤️")
                            }
                        )
                    }
                    msg.isVoiceNote -> {
                        // Voice Note bubble with Play button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (msg.isMine) Arrangement.End else Arrangement.Start
                        ) {
                            VoiceNoteBubble(
                                msg = msg,
                                isPlaying = isPlayingVoiceId == msg.id,
                                onTogglePlay = {
                                    isPlayingVoiceId = if (isPlayingVoiceId == msg.id) -1 else msg.id
                                    onNotify(if (isPlayingVoiceId == msg.id) "Playing voice note..." else "Paused")
                                }
                            )
                        }
                    }
                    else -> {
                        // Standard Chat Bubble
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (msg.isMine) Arrangement.End else Arrangement.Start
                        ) {
                            StandardChatBubble(msg = msg)
                        }
                    }
                }
            }
        }

        // Quick Emojis drawer
        if (showEmojiDrawer) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite)
                    .border(1.dp, ChDivider)
                    .padding(vertical = 8.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("❤️", "😂", "🔥", "🎉", "👍", "🥳", "💃", "👑").forEach { emoji ->
                    Text(
                        text = emoji,
                        fontSize = 24.sp,
                        modifier = Modifier
                            .clickable {
                                draft += emoji
                                showEmojiDrawer = false
                            }
                            .padding(4.dp)
                    )
                }
            }
        }

        // --- COMPOSER BAR (Send a message..., Emoji, Play Button, Send) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhite)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Play Button: sends or previews audio voice note!
            IconButton(
                onClick = {
                    ChannelRepository.sendVoice(playerName, (3..8).random())
                    onNotify("Voice note sent to channel!")
                },
                modifier = Modifier.testTag("channel_composer_play_btn")
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEEF2FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Play / Send Voice", tint = theme.primaryColor, modifier = Modifier.size(24.dp))
                }
            }

            // Input pill
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFFF3F4F6))
                    .padding(start = 14.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (draft.isEmpty()) {
                        Text("Send a message...", color = Color(0xFF9CA3AF), fontSize = 13.5.sp)
                    }
                    BasicTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        singleLine = true,
                        textStyle = TextStyle(color = ChDark, fontSize = 13.5.sp),
                        cursorBrush = SolidColor(theme.primaryColor),
                        modifier = Modifier.fillMaxWidth().testTag("channel_message_input")
                    )
                }

                IconButton(onClick = { showEmojiDrawer = !showEmojiDrawer }) {
                    Icon(Icons.Rounded.SentimentSatisfiedAlt, contentDescription = "Emoji", tint = ChMuted, modifier = Modifier.size(22.dp))
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Send Button
            IconButton(
                onClick = {
                    if (draft.isNotBlank()) {
                        ChannelRepository.sendText(playerName, draft, isMine = true)
                        draft = ""
                        showEmojiDrawer = false
                    } else {
                        onNotify("Type a message or tap Play for voice note!")
                    }
                },
                modifier = Modifier.testTag("channel_send_btn")
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (draft.isNotBlank()) theme.primaryColor else Color(0xFFE5E7EB)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send",
                        tint = if (draft.isNotBlank()) PureWhite else ChMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * "I am new here Hello everyone" Welcome Card matching video apps
 * with prominent interactive "Welcome" button.
 */
@Composable
private fun NewMemberWelcomeCard(
    msg: ChannelChatMsg,
    playerName: String,
    onWelcome: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(Color(0xFFFFFBEB), Color(0xFFFEF3C7)))
                )
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(2.dp, ChGold, CircleShape)
                ) {
                    if (msg.senderAvatarRes != null) {
                        Image(
                            painter = painterResource(id = msg.senderAvatarRes),
                            contentDescription = msg.senderName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize().background(ChGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(msg.senderName.take(1), color = PureWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = msg.senderName,
                            color = ChDark,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF22C55E))
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text("New Member", color = PureWhite, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(
                        text = "👋 ${msg.text}",
                        color = Color(0xFF92400E),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            // Interactive Welcome Button
            Button(
                onClick = onWelcome,
                enabled = !msg.welcomed,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (msg.welcomed) Color(0xFF10B981) else Color(0xFFF59E0B),
                    contentColor = PureWhite
                ),
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .testTag("welcome_btn_${msg.id}")
            ) {
                if (msg.welcomed) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                        Text("Welcomed ❤️", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("👋", fontSize = 14.sp)
                        Text("Welcome", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                    }
                }
            }
        }
    }
}

/**
 * Voice Note bubble with Play icon and animated sound bars.
 */
@Composable
private fun VoiceNoteBubble(
    msg: ChannelChatMsg,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit
) {
    val theme = ChannelRepository.activeTheme
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (msg.isMine) theme.primaryColor else PureWhite)
            .border(1.dp, if (msg.isMine) Color.Transparent else ChDivider, RoundedCornerShape(16.dp))
            .clickable(onClick = onTogglePlay)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(if (msg.isMine) PureWhite.copy(alpha = 0.25f) else Color(0xFFEEF2FF)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow,
                contentDescription = "Play voice note",
                tint = if (msg.isMine) PureWhite else theme.primaryColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Column {
            Text(
                text = if (isPlaying) "Playing... (${msg.voiceDurationSec}s)" else "Voice message (${msg.voiceDurationSec}s)",
                color = if (msg.isMine) PureWhite else ChDark,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                repeat(12) { idx ->
                    val barH = if (isPlaying) (8 + (idx % 4) * 4).dp else 8.dp
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(barH)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (msg.isMine) PureWhite.copy(alpha = 0.7f) else theme.primaryColor.copy(alpha = 0.6f))
                    )
                }
            }
        }
    }
}

/**
 * Standard text bubble with sender role badge.
 */
@Composable
private fun StandardChatBubble(msg: ChannelChatMsg) {
    val theme = ChannelRepository.activeTheme
    Column(
        horizontalAlignment = if (msg.isMine) Alignment.End else Alignment.Start,
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        if (!msg.isMine) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(msg.senderName, color = ChMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                if (msg.senderRole != ChannelRole.MEMBER) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(msg.senderRole.badgeColor)
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(msg.senderRole.title, color = msg.senderRole.textColor, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(if (msg.isMine) theme.primaryColor else PureWhite)
                .border(1.dp, if (msg.isMine) Color.Transparent else ChDivider, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = msg.text,
                color = if (msg.isMine) PureWhite else ChDark,
                fontSize = 13.5.sp
            )
        }
    }
}

/**
 * Channel Zone Tab showing photo and video posts feed with likes & comments.
 */
@Composable
private fun ChannelZoneTabContent(
    playerName: String,
    onOpenCreatePost: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = ChannelRepository.activeTheme

    Column(modifier = modifier.fillMaxSize().background(Color(0xFFF9FAFB))) {
        // "+ Post photo/video" Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhite)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Channel Moments & Posts", color = ChDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Button(
                onClick = onOpenCreatePost,
                colors = ButtonDefaults.buttonColors(containerColor = theme.primaryColor),
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier.height(36.dp).testTag("channel_zone_create_post_btn")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Post", color = PureWhite, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            }
        }
        HorizontalDivider(color = ChDivider)

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            items(ChannelRepository.zonePosts, key = { it.id }) { post ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth().testTag("zone_post_${post.id}")
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Author header
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = post.authorAvatarRes),
                                contentDescription = post.authorName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(40.dp).clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(post.authorName, color = ChDark, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(post.timeAgo, color = ChMuted, fontSize = 11.5.sp)
                            }
                        }

                        // Caption
                        Text(post.caption, color = ChDark, fontSize = 13.5.sp, lineHeight = 19.sp)

                        // Media Image or Video preview
                        if (post.mediaRes != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            ) {
                                Image(
                                    painter = painterResource(id = post.mediaRes),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (post.isVideo) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.55f))
                                            .align(Alignment.Center)
                                            .clickable { onNotify("Playing video (${post.videoDuration.orEmpty()})") },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play video", tint = PureWhite, modifier = Modifier.size(30.dp))
                                    }
                                }
                            }
                        }

                        // Like, Comment, Share actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .clickable { ChannelRepository.toggleLike(post.id) }
                                    .padding(vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = if (post.isLikedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Like",
                                    tint = if (post.isLikedByMe) Color(0xFFEF4444) else ChMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text("${post.likesCount}", color = ChMuted, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .clickable { onNotify("Comments: ${post.commentsCount}") }
                                    .padding(vertical = 4.dp)
                            ) {
                                Icon(Icons.Rounded.ChatBubble, contentDescription = "Comments", tint = ChMuted, modifier = Modifier.size(18.dp))
                                Text("${post.commentsCount}", color = ChMuted, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }

                            IconButton(onClick = { onNotify("Post shared!") }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Rounded.Share, contentDescription = "Share", tint = ChMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Comprehensive Channel Settings screen:
 * - Member List: Host (1), Administrators (up to 8), Members
 * - Invite to Add New Member (search friend)
 * - Administrator add/remove (capped at 8)
 * - Member remove (kick)
 * - Billboard Welcome message editor
 * - Channel Type: Public vs Private
 * - Channel Theme selector
 * - Post Permission toggle
 * - Dinesh, Anuj, Rishi remain permanent Owner/Admins!
 */
@Composable
fun ChannelSettingsScreen(
    playerName: String,
    isHindi: Boolean,
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val isOwnerOrAdmin = ChannelRepository.isOwnerOrAdmin(playerName)
    val clipboard = LocalClipboardManager.current

    var showEditBillboardDialog by remember { mutableStateOf(false) }
    var showEditNameDialog by remember { mutableStateOf(false) }
    var showSearchInviteDialog by remember { mutableStateOf(false) }
    var selectedMemberTab by remember { mutableIntStateOf(0) } // 0 = All, 1 = Host/Admins, 2 = Members

    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(top = topInset, bottom = bottomInset)
            .testTag("channel_settings_screen")
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("channel_settings_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = ChDark)
            }
            Text(
                text = "Channel Settings",
                color = ChDark,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.weight(1f)
            )
        }
        HorizontalDivider(color = ChDivider)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Channel Info summary
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF9FAFB))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_khwaish_avatar_1797768513415),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(54.dp).clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(ChannelRepository.channelName, color = ChDark, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        if (isOwnerOrAdmin) {
                            Icon(
                                Icons.Rounded.Edit,
                                contentDescription = "Edit Channel Name",
                                tint = ChMuted,
                                modifier = Modifier.size(16.dp).clickable { showEditNameDialog = true }
                            )
                        }
                    }
                    Text("ID: ${ChannelRepository.channelId}", color = ChMuted, fontSize = 12.sp)
                    Text("Total Members: ${ChannelRepository.memberCount}", color = ChMuted, fontSize = 12.sp)
                }
            }

            // Invite to Add New Member Button
            Button(
                onClick = { showSearchInviteDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(46.dp).testTag("channel_settings_invite_btn")
            ) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Invite to Add New Member (Search Friend)", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
            }

            // --- MEMBERS MANAGEMENT SECTION ---
            Text("Members & Roles", color = ChDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)

            // Tabs for roles: Host (1), Admins (8), Members
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    0 to "Host (1)",
                    1 to "Admins (${ChannelRepository.administrators.size}/8)",
                    2 to "Members (${ChannelRepository.members.size})"
                ).forEach { (idx, label) ->
                    val sel = selectedMemberTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) Color(0xFFEEF2FF) else Color(0xFFF3F4F6))
                            .clickable { selectedMemberTab = idx }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (sel) Color(0xFF4F46E5) else ChMuted,
                            fontWeight = if (sel) FontWeight.Black else FontWeight.Bold,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }

            // Active member list view based on tab
            when (selectedMemberTab) {
                0 -> {
                    // Host (1)
                    val host = ChannelRepository.host
                    MemberItemRow(
                        member = host,
                        canManage = false,
                        onPromote = {},
                        onDemote = {},
                        onRemove = {}
                    )
                }
                1 -> {
                    // Administrators (up to 8)
                    ChannelRepository.administrators.forEach { admin ->
                        MemberItemRow(
                            member = admin,
                            canManage = isOwnerOrAdmin && !admin.isPermanent && !ChannelRepository.isUserPermanentOwner(admin.name),
                            onPromote = {},
                            onDemote = {
                                if (ChannelRepository.demoteAdmin(admin)) {
                                    onNotify("${admin.name} demoted to member")
                                }
                            },
                            onRemove = {
                                if (ChannelRepository.removeMember(admin)) {
                                    onNotify("${admin.name} removed from channel")
                                }
                            }
                        )
                    }
                }
                2 -> {
                    // Members
                    ChannelRepository.members.forEach { mem ->
                        MemberItemRow(
                            member = mem,
                            canManage = isOwnerOrAdmin,
                            onPromote = {
                                if (ChannelRepository.promoteToAdmin(mem)) {
                                    onNotify("${mem.name} promoted to Admin!")
                                } else {
                                    onNotify("Maximum 8 Administrators reached!")
                                }
                            },
                            onDemote = {},
                            onRemove = {
                                if (ChannelRepository.removeMember(mem)) {
                                    onNotify("${mem.name} removed from channel")
                                }
                            }
                        )
                    }
                }
            }

            HorizontalDivider(color = ChDivider)

            // --- BILLBOARD WELCOME MESSAGE ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showEditBillboardDialog = true }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Billboard Welcome Message", color = ChDark, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(ChannelRepository.billboardText, color = ChMuted, fontSize = 12.5.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Icon(Icons.Rounded.Edit, contentDescription = "Edit Billboard", tint = ChMuted, modifier = Modifier.size(18.dp))
            }

            HorizontalDivider(color = ChDivider)

            // --- CHANNEL TYPE (Public vs Private) ---
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Channel Type", color = ChDark, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        if (ChannelRepository.isPublicChannel) "Public (Anyone can discover & join)" else "Private (Invite only)",
                        color = ChMuted,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = ChannelRepository.isPublicChannel,
                    onCheckedChange = {
                        ChannelRepository.isPublicChannel = it
                        onNotify(if (it) "Channel is now Public" else "Channel is now Private")
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PureWhite,
                        checkedTrackColor = Color(0xFF4F46E5)
                    )
                )
            }

            HorizontalDivider(color = ChDivider)

            // --- CHANNEL THEME ---
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Channel Theme", color = ChDark, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ChannelRepository.themeOptions.forEach { themeOpt ->
                        val isSelected = ChannelRepository.currentThemeId == themeOpt.id
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable {
                                    ChannelRepository.currentThemeId = themeOpt.id
                                    onNotify("Theme applied: ${themeOpt.name}")
                                }
                                .padding(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(themeOpt.primaryColor, themeOpt.secondaryColor)))
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) ChGold else Color.Transparent,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = PureWhite, modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(themeOpt.name, color = if (isSelected) ChDark else ChMuted, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold)
                        }
                    }
                }
            }

            HorizontalDivider(color = ChDivider)

            // --- POST PERMISSION ---
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Post Permission", color = ChDark, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        if (ChannelRepository.postPermissionAdminsOnly) "Administrators only can post" else "All members can post",
                        color = ChMuted,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = ChannelRepository.postPermissionAdminsOnly,
                    onCheckedChange = {
                        ChannelRepository.postPermissionAdminsOnly = it
                        onNotify(if (it) "Posts restricted to Admins" else "All members can post")
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PureWhite,
                        checkedTrackColor = Color(0xFF4F46E5)
                    )
                )
            }
        }
    }

    // Edit Billboard Dialog
    if (showEditBillboardDialog) {
        var newBbText by remember { mutableStateOf(ChannelRepository.billboardText) }
        AlertDialog(
            onDismissRequest = { showEditBillboardDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        ChannelRepository.billboardText = newBbText
                        showEditBillboardDialog = false
                        onNotify("Billboard message updated!")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5))
                ) {
                    Text("Save", color = PureWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditBillboardDialog = false }) { Text("Cancel") }
            },
            title = { Text("Edit Billboard Welcome Message") },
            text = {
                OutlinedTextField(
                    value = newBbText,
                    onValueChange = { newBbText = it },
                    label = { Text("Welcome Announcement") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        )
    }

    // Edit Channel Name Dialog
    if (showEditNameDialog) {
        var newName by remember { mutableStateOf(ChannelRepository.channelName) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            ChannelRepository.channelName = newName.trim()
                            showEditNameDialog = false
                            onNotify("Channel renamed!")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5))
                ) {
                    Text("Save", color = PureWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) { Text("Cancel") }
            },
            title = { Text("Rename Channel") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Channel Name") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        )
    }

    // Search & Invite Dialog
    if (showSearchInviteDialog) {
        InviteFriendDialog(
            onDismiss = { showSearchInviteDialog = false },
            onInvite = { friendName ->
                ChannelRepository.inviteFriend(friendName)
                showSearchInviteDialog = false
                onNotify("$friendName invited to Channel!")
            }
        )
    }
}

/**
 * Single Member Item Row with Promote to Admin, Demote, or Remove options.
 */
@Composable
private fun MemberItemRow(
    member: ChannelMember,
    canManage: Boolean,
    onPromote: () -> Unit,
    onDemote: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFF9FAFB))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
        ) {
            if (member.avatarRes != null) {
                Image(
                    painter = painterResource(id = member.avatarRes),
                    contentDescription = member.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize().background(member.initialBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(member.initial ?: member.name.take(1), color = PureWhite, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(member.name, color = ChDark, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(member.role.badgeColor)
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(member.levelBadge, color = member.role.textColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
            Text(if (member.isOnline) "🟢 Online" else "Offline", color = ChMuted, fontSize = 11.sp)
        }

        if (canManage) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (member.role == ChannelRole.MEMBER) {
                    IconButton(onClick = onPromote, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.Security, contentDescription = "Promote to Admin", tint = Color(0xFF4F46E5), modifier = Modifier.size(18.dp))
                    }
                } else if (member.role == ChannelRole.ADMIN) {
                    IconButton(onClick = onDemote, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Demote to Member", tint = ChGold, modifier = Modifier.size(18.dp))
                    }
                }
                IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Remove Member", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

/**
 * Invite to Add New Member Dialog with friend search.
 */
@Composable
private fun InviteFriendDialog(
    onDismiss: () -> Unit,
    onInvite: (String) -> Unit
) {
    var searchFriendText by remember { mutableStateOf("") }
    val sampleFriends = listOf("Lisandro Master", "Liliana Avalos", "Kiran", "Yerson Fernando", "fercho", "sicario", "GK Sophie", "Clay Lunceford", "VIP PRINCE")
    val filtered = sampleFriends.filter { it.contains(searchFriendText, ignoreCase = true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            if (searchFriendText.isNotBlank() && !sampleFriends.contains(searchFriendText)) {
                Button(onClick = { onInvite(searchFriendText.trim()) }) {
                    Text("Add \"$searchFriendText\"")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
        title = { Text("Invite to Add New Member", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchFriendText,
                    onValueChange = { searchFriendText = it },
                    placeholder = { Text("Search friend by name or ID...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                LazyColumn(modifier = Modifier.height(200.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(filtered) { friend ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF3F4F6))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(friend, color = ChDark, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                            Button(
                                onClick = { onInvite(friend) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                                shape = RoundedCornerShape(50.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text("Invite", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    )
}

/**
 * Dialog to post photo or video to Channel Zone.
 */
@Composable
private fun CreateZonePostDialog(
    playerName: String,
    onDismiss: () -> Unit,
    onPost: (String, Boolean) -> Unit
) {
    var caption by remember { mutableStateOf("") }
    var isVideo by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    if (caption.isNotBlank()) {
                        onPost(caption.trim(), isVideo)
                    }
                },
                enabled = caption.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5))
            ) {
                Text("Publish Post")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        title = { Text("Post to Channel Zone", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    placeholder = { Text("What's happening in your room? Share photo or video...") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (!isVideo) Color(0xFFEEF2FF) else Color(0xFFF3F4F6))
                            .clickable { isVideo = false }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📷 Photo Post", color = if (!isVideo) Color(0xFF4F46E5) else ChMuted, fontWeight = FontWeight.Bold)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isVideo) Color(0xFFEEF2FF) else Color(0xFFF3F4F6))
                            .clickable { isVideo = true }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🎬 Video Moment", color = if (isVideo) Color(0xFF4F46E5) else ChMuted, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    )
}
