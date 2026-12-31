package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily
import kotlinx.coroutines.delay

private sealed class MsgOverlay {
    data object None : MsgOverlay()
    data class FriendsHub(val tab: Int) : MsgOverlay()
    data object CreateGroup : MsgOverlay()
    data object FindGroups : MsgOverlay()
    data class GroupChat(val group: ClubGroupItem) : MsgOverlay()
    data object GroupZone : MsgOverlay()
    data object ChannelHub : MsgOverlay()
}

private val MsgDark = Color(0xFF1F2937)
private val MsgMuted = Color(0xFF8C919C)
private val MsgDivider = Color(0xFFF3F4F6)
private val MsgRedBadge = Color(0xFFFF3B5C)
private val MsgGold = Color(0xFFFACC15)

/**
 * Complete Messages / संदेश hub matching the user's screen recording:
 * - Main Inbox list (People, Search, + actions)
 * - Friends / Following / Followers / Groups
 * - Create group & Find groups
 * - Group chat (hii (1)) with Party sheet, Group zone, and Invite sheet
 */
@Composable
fun MessagesMainHubScreen(
    isHindi: Boolean,
    playerName: String,
    onOpenPartyRoom: (LiveStreamCard) -> Unit,
    onInviteFriendToRoom: (SavedFriendEntry) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var overlay by remember { mutableStateOf<MsgOverlay>(MsgOverlay.None) }
    var lastGroup by remember { mutableStateOf(MessagesSampleData.defaultAdminGroups.first()) }
    var searchOpen by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    var toast by remember { mutableStateOf<String?>(null) }
    val adminGroups = remember { mutableStateListOf(*MessagesSampleData.defaultAdminGroups.toTypedArray()) }

    LaunchedEffect(toast) {
        if (toast != null) {
            delay(2000L)
            toast = null
        }
    }

    val visibleConversations = remember(searchText) {
        val q = searchText.trim().lowercase()
        if (q.isEmpty()) MessagesSampleData.defaultConversations
        else MessagesSampleData.defaultConversations.filter {
            it.title.lowercase().contains(q) || it.preview.lowercase().contains(q)
        }
    }

    Box(modifier = modifier.fillMaxSize().background(PureWhite)) {
        Column(modifier = Modifier.fillMaxSize().testTag("messages_main_hub")) {
            // Crisp white top header matching 00:00 – 00:05
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (searchOpen) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50.dp))
                            .background(Color(0xFFF3F4F6))
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                    ) {
                        if (searchText.isEmpty()) {
                            Text(if (isHindi) "संदेश खोजें..." else "Search messages...", color = MsgMuted, fontSize = 14.sp)
                        }
                        BasicTextField(
                            value = searchText,
                            onValueChange = { searchText = it },
                            singleLine = true,
                            textStyle = TextStyle(color = MsgDark, fontSize = 14.sp),
                            cursorBrush = SolidColor(MsgGold),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    IconButton(onClick = { searchOpen = false; searchText = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close search", tint = MsgDark)
                    }
                } else {
                    Text(
                        text = if (isHindi) "संदेश" else "Messages",
                        color = MsgDark,
                        fontFamily = brandFontFamily(isHindi),
                        fontWeight = FontWeight.Black,
                        fontSize = 23.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { overlay = MsgOverlay.FriendsHub(0) },
                            modifier = Modifier.testTag("messages_top_friends_btn")
                        ) {
                            Icon(Icons.Rounded.People, contentDescription = "Friends", tint = MsgDark, modifier = Modifier.size(25.dp))
                        }
                        IconButton(
                            onClick = { searchOpen = true },
                            modifier = Modifier.testTag("messages_top_search_btn")
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = "Search", tint = MsgDark, modifier = Modifier.size(25.dp))
                        }
                        IconButton(
                            onClick = { overlay = MsgOverlay.CreateGroup },
                            modifier = Modifier.testTag("messages_top_plus_btn")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Create Group", tint = MsgDark, modifier = Modifier.size(26.dp))
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("messages_inbox_list"),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                // Prominent Pinned Channel Card at top of Messages tab
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { overlay = MsgOverlay.ChannelHub }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFEEF2FF), Color(0xFFFAF5FF))
                                ),
                                RoundedCornerShape(16.dp)
                            )
                            .border(1.5.dp, Color(0xFFE0E7FF), RoundedCornerShape(16.dp))
                            .padding(12.dp)
                            .testTag("inbox_pinned_channel_card"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(2.dp, Color(0xFF4F46E5), RoundedCornerShape(14.dp))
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
                                    color = MsgDark,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF4F46E5))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text("Channel", color = PureWhite, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "ID: ${ChannelRepository.channelId} • ${ChannelRepository.memberCount} members (🟢 ${ChannelRepository.onlineCount} online)",
                                color = Color(0xFF4F46E5),
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Tap to open Channel Chat, Events & Zone",
                                color = MsgMuted,
                                fontSize = 11.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .height(19.dp)
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(MsgRedBadge)
                                    .padding(horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("2", color = PureWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MsgMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                items(visibleConversations, key = { it.id }) { item ->
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    when (item.id) {
                                        "channel_riyaz" -> overlay = MsgOverlay.ChannelHub
                                        "hii" -> {
                                            lastGroup = adminGroups.first()
                                            overlay = MsgOverlay.GroupChat(lastGroup)
                                        }
                                        "strangers" -> {
                                            overlay = MsgOverlay.GroupChat(
                                                ClubGroupItem("strangers", "Stranger Messages", "pc_strangers", bgTint = Color(0xFFD946EF))
                                            )
                                        }
                                        "visitors" -> overlay = MsgOverlay.FriendsHub(2)
                                        else -> overlay = MsgOverlay.GroupChat(
                                            ClubGroupItem(item.id, item.title, "pc_${item.id}", bgTint = item.bgTint)
                                        )
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("msg_row_${item.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ConversationAvatar(item)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    color = MsgDark,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = item.preview,
                                    color = MsgMuted,
                                    fontFamily = brandFontFamily(isHindi),
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(item.timeLabel, color = Color(0xFFB0B5BE), fontSize = 11.sp)
                                if (item.unreadCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .height(19.dp)
                                            .clip(RoundedCornerShape(50.dp))
                                            .background(MsgRedBadge)
                                            .padding(horizontal = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("${item.unreadCount}", color = PureWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(19.dp))
                                }
                            }
                        }
                        HorizontalDivider(color = MsgDivider, modifier = Modifier.padding(start = 82.dp))
                    }
                }
            }
        }

        // Sub-screen navigation overlay matching every screen in the video!
        when (val current = overlay) {
            MsgOverlay.None -> Unit
            is MsgOverlay.FriendsHub -> {
                FriendsHubScreen(
                    initialTab = current.tab,
                    adminGroups = adminGroups,
                    onBack = { overlay = MsgOverlay.None },
                    onOpenCreateGroup = { overlay = MsgOverlay.CreateGroup },
                    onOpenFindGroups = { overlay = MsgOverlay.FindGroups },
                    onOpenGroupChat = { grp ->
                        lastGroup = grp
                        overlay = MsgOverlay.GroupChat(grp)
                    },
                    onNotify = { toast = it },
                    onInviteFriendToRoom = onInviteFriendToRoom
                )
            }
            MsgOverlay.CreateGroup -> {
                CreateGroupScreen(
                    onBack = { overlay = MsgOverlay.FriendsHub(3) },
                    onCreate = { name, theme, isPublic ->
                        val newGroup = ClubGroupItem(
                            id = "g_${System.currentTimeMillis()}",
                            name = name,
                            groupCode = "pc${(100000..999999).random()}",
                            theme = theme,
                            isPublic = isPublic,
                            bgTint = Color(0xFFF472B6)
                        )
                        adminGroups.add(0, newGroup)
                        lastGroup = newGroup
                        overlay = MsgOverlay.GroupChat(newGroup)
                        toast = "Group \"$name\" created!"
                    }
                )
            }
            MsgOverlay.FindGroups -> {
                FindGroupsScreen(
                    onBack = { overlay = MsgOverlay.FriendsHub(3) },
                    onOpenCreateGroup = { overlay = MsgOverlay.CreateGroup },
                    onNotify = { toast = it }
                )
            }
            is MsgOverlay.GroupChat -> {
                GroupChatRoomScreen(
                    group = current.group,
                    isHindi = isHindi,
                    playerName = playerName,
                    onBack = { overlay = MsgOverlay.None },
                    onOpenGroupZone = { overlay = MsgOverlay.GroupZone },
                    onOpenPartyRoom = {
                        onOpenPartyRoom(
                            LiveStreamCard(
                                id = "party_${current.group.id}",
                                hostName = "afvv4819",
                                roomTitle = current.group.name,
                                viewerCount = 1,
                                coverRes = R.drawable.img_khwaish_holi_dance_1797768514090,
                                avatarRes = R.drawable.img_khwaish_avatar_1797768513415
                            )
                        )
                    },
                    onNotify = { toast = it }
                )
            }
            MsgOverlay.GroupZone -> {
                GroupZoneScreen(
                    onBack = { overlay = MsgOverlay.GroupChat(lastGroup) },
                    onNotify = { toast = it }
                )
            }
            is MsgOverlay.ChannelHub -> {
                ChannelMainScreen(
                    playerName = playerName,
                    isHindi = isHindi,
                    onBack = { overlay = MsgOverlay.None },
                    onOpenPartyRoom = {
                        onOpenPartyRoom(
                            LiveStreamCard(
                                id = "party_channel",
                                hostName = "Dinesh",
                                roomTitle = ChannelRepository.channelName,
                                viewerCount = ChannelRepository.onlineCount,
                                coverRes = R.drawable.img_khwaish_holi_dance_1797768514090,
                                avatarRes = R.drawable.img_player_avatar_1797738287552
                            )
                        )
                    },
                    onNotify = { toast = it }
                )
            }
        }

        // Transient feedback pill
        AnimatedVisibility(
            visible = toast != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 64.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFF1F2937).copy(alpha = 0.92f))
                    .padding(horizontal = 16.dp, vertical = 7.dp)
            ) {
                Text(toast.orEmpty(), color = PureWhite, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ConversationAvatar(item: MsgConversation) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(if (item.isChatRoomSquare) RoundedCornerShape(12.dp) else CircleShape)
            .background(item.bgTint),
        contentAlignment = Alignment.Center
    ) {
        when {
            item.avatarRes != null -> Image(
                painter = painterResource(id = item.avatarRes),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            item.isStrangerIcon -> Icon(Icons.Rounded.Groups, contentDescription = null, tint = PureWhite, modifier = Modifier.size(30.dp))
            item.isEyeIcon -> Icon(Icons.Rounded.Visibility, contentDescription = null, tint = PureWhite, modifier = Modifier.size(28.dp))
            item.isEmojiSmiley -> Icon(Icons.Rounded.SentimentSatisfiedAlt, contentDescription = null, tint = MsgDark, modifier = Modifier.size(32.dp))
            item.isHeartDiamond -> Icon(Icons.Rounded.Favorite, contentDescription = null, tint = PureWhite, modifier = Modifier.size(26.dp))
            item.isChatRoomSquare -> Text(item.title.take(3), color = PureWhite, fontWeight = FontWeight.Black, fontSize = 14.sp)
            item.letterIcon != null -> Text(item.letterIcon, color = PureWhite, fontWeight = FontWeight.Black, fontSize = 22.sp)
        }
    }
}

/**
 * Group Chat Room ("hii (1)") matching 00:55 – 01:11 of video!
 * Includes Party ▸ blue-purple sheet, Group Zone button, Invite sheet, and working composer.
 */
@Composable
fun GroupChatRoomScreen(
    group: ClubGroupItem,
    isHindi: Boolean,
    playerName: String,
    onBack: () -> Unit,
    onOpenGroupZone: () -> Unit,
    onOpenPartyRoom: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val listState = rememberLazyListState()
    val messages = remember(group.id) { mutableStateListOf(*MessagesSampleData.initialGroupMessages.toTypedArray()) }

    var draft by remember { mutableStateOf("") }
    var showPartySheet by remember { mutableStateOf(false) }
    var showInviteSheet by remember { mutableStateOf(false) }
    var showEmojiBar by remember { mutableStateOf(false) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    fun sendMsg(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        messages.add(
            GroupChatMsg(
                id = (messages.maxOfOrNull { it.id } ?: 0) + 1,
                sender = playerName.ifBlank { "You" },
                text = clean,
                isMine = true
            )
        )
        draft = ""
        showEmojiBar = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6))
            .testTag("group_chat_room_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(top = topInset)) {
            // Top white header matching 00:55
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .background(PureWhite)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MsgDark)
                }
                Box(
                    modifier = Modifier.size(30.dp).clip(RoundedCornerShape(6.dp)).background(group.bgTint),
                    contentAlignment = Alignment.Center
                ) {
                    Text(group.name.take(3), color = PureWhite, fontSize = 9.sp, fontWeight = FontWeight.Black)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("${group.name} (1)", color = MsgDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MsgMuted, modifier = Modifier.size(18.dp))
                }
                // Saturn / Zone icon -> opens Group zone (01:05)
                IconButton(
                    onClick = onOpenGroupZone,
                    modifier = Modifier.testTag("group_chat_zone_btn")
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = "Group Zone", tint = MsgDark, modifier = Modifier.size(24.dp))
                }
                // Right-pointing Share arrow -> opens Invite sheet (01:08)
                IconButton(
                    onClick = { showInviteSheet = true },
                    modifier = Modifier.testTag("group_chat_share_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Reply,
                        contentDescription = "Invite",
                        tint = MsgDark,
                        modifier = Modifier.size(24.dp).graphicsLayer { scaleX = -1f }
                    )
                }
            }
            HorizontalDivider(color = MsgDivider)

            // Floating "Party ▸" pill button right below top bar (00:56)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF3F4F6))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(PureWhite)
                        .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(50.dp))
                        .clickable { showPartySheet = true }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("group_chat_party_pill"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text("Party", color = MsgDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MsgDark, modifier = Modifier.size(16.dp))
                }
            }

            // Messages feed
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (msg.timestamp != null) {
                            Text(
                                text = msg.timestamp,
                                color = Color(0xFF9CA3AF),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                            )
                        }
                        when {
                            msg.isRoomInvite -> {
                                // Exact chat room invite card matching 00:56!
                                Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                                    Text(msg.sender, color = MsgMuted, fontSize = 11.5.sp, modifier = Modifier.padding(end = 44.dp, bottom = 3.dp))
                                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.End) {
                                        Column(
                                            modifier = Modifier
                                                .width(248.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(PureWhite)
                                                .clickable(onClick = onOpenPartyRoom)
                                                .padding(10.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(msg.text, color = MsgDark, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                                Box(
                                                    modifier = Modifier.size(22.dp).clip(CircleShape).background(Color(0xFFFF2E63)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Image(
                                                    painter = painterResource(id = R.drawable.img_khwaish_avatar_1797768513415),
                                                    contentDescription = null,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp))
                                                )
                                                Column {
                                                    Text(msg.inviteRoomName, color = MsgDark, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                    Text("रूम में प्रवेश करने के लिए टैप करें", color = MsgMuted, fontSize = 11.sp)
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Image(
                                            painter = painterResource(id = R.drawable.img_khwaish_avatar_1797768513415),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(34.dp).clip(CircleShape)
                                        )
                                    }
                                }
                            }
                            msg.isGameInviteExpired -> {
                                Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                                    Text(msg.sender, color = MsgMuted, fontSize = 11.5.sp, modifier = Modifier.padding(end = 44.dp, bottom = 3.dp))
                                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.End) {
                                        Row(
                                            modifier = Modifier
                                                .width(248.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(PureWhite)
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF7F1D1D)),
                                                contentAlignment = Alignment.Center
                                            ) { Text("HIT", color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Black) }
                                            Column {
                                                Text("KNIFE HIT", color = MsgDark, fontWeight = FontWeight.Black, fontSize = 13.5.sp)
                                                Text(msg.text, color = MsgMuted, fontSize = 11.sp)
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Image(
                                            painter = painterResource(id = R.drawable.img_khwaish_avatar_1797768513415),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(34.dp).clip(CircleShape)
                                        )
                                    }
                                }
                            }
                            msg.isNewMemberCard -> {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = PureWhite,
                                    shadowElevation = 1.dp,
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Brush.verticalGradient(listOf(Color(0xFFFFFBEB), Color(0xFFFEF3C7))))
                                            .padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Image(
                                                painter = painterResource(id = R.drawable.img_opponent_fox_1797738286452),
                                                contentDescription = msg.sender,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.size(42.dp).clip(CircleShape).border(1.5.dp, MsgGold, CircleShape)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text(msg.sender, color = MsgDark, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(Color(0xFF22C55E))
                                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                                    ) {
                                                        Text("New Member", color = PureWhite, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                                Text("👋 ${msg.text}", color = Color(0xFF92400E), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            }
                                        }

                                        Button(
                                            onClick = {
                                                val idx = messages.indexOfFirst { it.id == msg.id }
                                                if (idx != -1) {
                                                    messages[idx] = msg.copy(welcomed = true)
                                                    messages.add(
                                                        GroupChatMsg(
                                                            id = (messages.maxOfOrNull { it.id } ?: 0) + 1,
                                                            sender = playerName.ifBlank { "You" },
                                                            text = "👋 Welcome @${msg.sender}! Glad to have you here! 🎉❤️",
                                                            isMine = true
                                                        )
                                                    )
                                                    onNotify("You welcomed ${msg.sender}! ❤️")
                                                }
                                            },
                                            enabled = !msg.welcomed,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (msg.welcomed) Color(0xFF10B981) else Color(0xFFF59E0B),
                                                contentColor = PureWhite
                                            ),
                                            shape = RoundedCornerShape(50.dp),
                                            modifier = Modifier.fillMaxWidth().height(38.dp).testTag("welcome_button_${msg.id}")
                                        ) {
                                            if (msg.welcomed) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = PureWhite, modifier = Modifier.size(15.dp))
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
                            msg.isVoiceNote -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (msg.isMine) Arrangement.End else Arrangement.Start
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (msg.isMine) MsgGold else PureWhite)
                                            .clickable { onNotify("Playing voice note (${msg.voiceDurationSec}s)...") }
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.size(30.dp).clip(CircleShape).background(if (msg.isMine) PureWhite.copy(alpha = 0.35f) else Color(0xFFE5E7EB)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play voice note", tint = MsgDark, modifier = Modifier.size(20.dp))
                                        }
                                        Column {
                                            Text(msg.text, color = MsgDark, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                            Text("0:0${msg.voiceDurationSec} • Voice Note", color = MsgMuted, fontSize = 10.5.sp)
                                        }
                                    }
                                }
                            }
                            else -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (msg.isMine) Arrangement.End else Arrangement.Start
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (msg.isMine) MsgGold else PureWhite)
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Text(msg.text, color = MsgDark, fontSize = 13.5.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Safety reminder text matching 00:57
            Text(
                text = "For your safety and privacy, please do not disclose your personal information, including phone number and other contact details to other users.",
                color = Color(0xFFB0B5BE),
                fontSize = 10.5.sp,
                lineHeight = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
            )

            // Quick phrases & emojis row when smiley tapped
            if (showEmojiBar) {
                Column(modifier = Modifier.fillMaxWidth().background(PureWhite).padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("❤️", "😂", "👍", "🔥", "🎉", "🥳", "💃", "👑").forEach { emoji ->
                            Text(
                                text = emoji,
                                fontSize = 22.sp,
                                modifier = Modifier
                                    .clickable { draft += emoji }
                                    .padding(4.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf("Hi!", "Haha", "Love", "Op!", "Clap", "Party", "Thanks").forEach { phrase ->
                            Text(
                                text = phrase,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MsgDark,
                                modifier = Modifier.clickable { sendMsg(phrase) }.padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Bottom composer bar: Play Button | Send a message... 😊 | Send
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite)
                    .padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = bottomInset + 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Play Button for audio voice message as requested!
                IconButton(
                    onClick = {
                        messages.add(
                            GroupChatMsg(
                                id = (messages.maxOfOrNull { it.id } ?: 0) + 1,
                                sender = playerName.ifBlank { "You" },
                                text = "Voice message (4s)",
                                isVoiceNote = true,
                                voiceDurationSec = 4,
                                isMine = true
                            )
                        )
                        onNotify("Voice message sent!")
                    },
                    modifier = Modifier.testTag("chat_composer_play_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFEF3C7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play / Voice Note", tint = Color(0xFFB45309), modifier = Modifier.size(24.dp))
                    }
                }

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
                            textStyle = TextStyle(color = MsgDark, fontSize = 13.5.sp),
                            cursorBrush = SolidColor(MsgGold),
                            modifier = Modifier.fillMaxWidth().testTag("chat_input_field")
                        )
                    }
                    IconButton(onClick = { showEmojiBar = !showEmojiBar }) {
                        Icon(Icons.Rounded.SentimentSatisfiedAlt, contentDescription = "Emoji", tint = MsgMuted, modifier = Modifier.size(24.dp))
                    }
                }

                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) sendMsg(draft) else showInviteSheet = true
                    },
                    modifier = Modifier.testTag("chat_send_button")
                ) {
                    Icon(
                        imageVector = if (draft.isNotBlank()) Icons.AutoMirrored.Rounded.Send else Icons.Rounded.AddCircleOutline,
                        contentDescription = if (draft.isNotBlank()) "Send" else "More",
                        tint = if (draft.isNotBlank()) MsgGold else MsgMuted,
                        modifier = Modifier.size(25.dp)
                    )
                }
            }
        }

        // Exact blue-purple "Party" top-sheet matching 01:01 – 01:03!
        if (showPartySheet) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable { showPartySheet = false }
                    .testTag("group_party_sheet"),
                contentAlignment = Alignment.TopCenter
            ) {
                Surface(
                    shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                    color = PureWhite,
                    modifier = Modifier.fillMaxWidth().clickable(enabled = false) {}
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(listOf(Color(0xFF312E81), Color(0xFF4F46E5), Color(0xFF60A5FA)))
                                )
                                .padding(top = topInset + 14.dp, start = 16.dp, end = 16.dp, bottom = 18.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Party", color = PureWhite, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 22.sp)
                                    IconButton(onClick = { showPartySheet = false }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PureWhite)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { showPartySheet = false; showInviteSheet = true }) {
                                        Box(
                                            modifier = Modifier.size(46.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)),
                                            contentAlignment = Alignment.Center
                                        ) { Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = PureWhite) }
                                        Text("Invite", color = PureWhite, fontSize = 11.sp)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_khwaish_avatar_1797768513415),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(46.dp).clip(CircleShape).border(2.dp, PureWhite, CircleShape)
                                        )
                                        Text("afvv48...", color = PureWhite, fontSize = 11.sp)
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Current team-up games", color = PureWhite.copy(alpha = 0.9f), fontSize = 12.5.sp)
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = MsgGold, modifier = Modifier.size(22.dp))
                                }
                                Button(
                                    onClick = { showPartySheet = false; onNotify("Create team-up game ready!") },
                                    colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = MsgDark),
                                    shape = RoundedCornerShape(50.dp),
                                    modifier = Modifier.fillMaxWidth().height(44.dp)
                                ) {
                                    Text("+ Create a new game", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                        }

                        // "Family streamer room list" blue bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.horizontalGradient(listOf(Color(0xFF4F46E5), Color(0xFF38BDF8))))
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text("Family streamer room list", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        // Chat Room dashed card + purple "+ Create chat room" button
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.5.dp, Color(0xFFD1D5DB), RoundedCornerShape(14.dp))
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Chat Room", color = MsgDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 19.sp)
                            Text("Sing, chat or play games with other users here!", color = MsgMuted, fontSize = 12.5.sp, textAlign = TextAlign.Center)
                            Button(
                                onClick = {
                                    showPartySheet = false
                                    onOpenPartyRoom()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED), contentColor = PureWhite),
                                shape = RoundedCornerShape(50.dp),
                                modifier = Modifier.height(44.dp).testTag("party_create_chat_room_btn")
                            ) {
                                Text("+ Create chat room", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }

        if (showInviteSheet) {
            PartyInviteSheet(
                roomTitle = group.name,
                isHindi = isHindi,
                onDismiss = { showInviteSheet = false },
                onNotify = onNotify,
                onShareToRoomChat = { text -> sendMsg(text) }
            )
        }
    }
}
