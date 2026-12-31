package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

private val HubGold = Color(0xFFFACC15)
private val HubDark = Color(0xFF1F2937)
private val HubMuted = Color(0xFF8C919C)
private val HubDivider = Color(0xFFF2F3F6)

/**
 * Friends | Following | Followers | Groups Hub (00:07 – 00:22 of video).
 */
@Composable
fun FriendsHubScreen(
    initialTab: Int = 0,
    adminGroups: List<ClubGroupItem>,
    onBack: () -> Unit,
    onOpenCreateGroup: () -> Unit,
    onOpenFindGroups: () -> Unit,
    onOpenGroupChat: (ClubGroupItem) -> Unit,
    onNotify: (String) -> Unit,
    onInviteFriendToRoom: (SavedFriendEntry) -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var activeTab by remember { mutableIntStateOf(initialTab) }
    val followStates = remember { mutableStateListOf<String>() }
    val unfollowStates = remember { mutableStateListOf<String>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(top = topInset, bottom = bottomInset)
            .testTag("friends_hub_screen")
    ) {
        // White top bar with Back arrow + 4 tabs: Friends | Following | Followers | Groups
        Row(
            modifier = Modifier.fillMaxWidth().height(54.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = HubDark)
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState())
                    .padding(end = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("Friends", "Following", "Followers", "Groups").forEachIndexed { idx, label ->
                    val selected = activeTab == idx
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { activeTab = idx }
                            .padding(vertical = 8.dp)
                            .testTag("friends_tab_$label")
                    ) {
                        Text(
                            text = label,
                            color = if (selected) HubGold else HubMuted,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
                            fontSize = 15.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .background(if (selected) HubGold else Color.Transparent)
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = HubDivider)

        when (activeTab) {
            0 -> {
                // FRIENDS TAB
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        HubActionRow(
                            iconBg = HubGold,
                            icon = { Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = PureWhite, modifier = Modifier.size(26.dp)) },
                            title = "Add New Friends",
                            onClick = { onNotify("Share Punjab Club with friends to connect!") }
                        )
                        HorizontalDivider(color = HubDivider, modifier = Modifier.padding(start = 78.dp))
                    }
                    item {
                        HubActionRow(
                            iconBg = Color(0xFFFDE047),
                            icon = { Icon(Icons.Rounded.SentimentSatisfiedAlt, contentDescription = null, tint = HubDark, modifier = Modifier.size(30.dp)) },
                            title = "Punjab Club",
                            onClick = { onNotify("Official Punjab Club Team") }
                        )
                        HorizontalDivider(color = HubDivider, modifier = Modifier.padding(start = 78.dp))
                    }
                    item {
                        Text(
                            text = "Haven't chatted for ages:",
                            color = HubMuted,
                            fontSize = 12.5.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                    items(MessagesSampleData.defaultFriends, key = { it.id }) { user ->
                        SocialUserRow(user = user, buttonLabel = "Friends", isYellowBtn = false) {
                            onNotify("Say Hi to ${user.name}!")
                        }
                    }
                }
            }
            1 -> {
                // FOLLOWING TAB
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNotify("Status updates coming soon!") }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(0xFF0EA5E9)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.ChatBubble, contentDescription = null, tint = PureWhite, modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Status", color = HubDark, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("View the status of the people you followed", color = HubMuted, fontSize = 12.sp)
                            }
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = HubMuted)
                        }
                        Box(modifier = Modifier.fillMaxWidth().background(Color(0xFFF6F7F9)).padding(horizontal = 16.dp, vertical = 8.dp)) {
                            Text("You have followed ${MessagesSampleData.defaultFollowing.size} users", color = HubMuted, fontSize = 12.5.sp)
                        }
                    }
                    items(MessagesSampleData.defaultFollowing, key = { it.id }) { user ->
                        val isUnfollowed = user.id in unfollowStates
                        SocialUserRow(
                            user = user,
                            buttonLabel = if (isUnfollowed) "+ Follow" else user.relationship,
                            isYellowBtn = isUnfollowed
                        ) {
                            if (isUnfollowed) unfollowStates.remove(user.id) else unfollowStates.add(user.id)
                        }
                    }
                }
            }
            2 -> {
                // FOLLOWERS TAB
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().background(Color(0xFFF6F7F9)).padding(horizontal = 16.dp, vertical = 8.dp)) {
                            Text("${MessagesSampleData.defaultFollowers.size} followers", color = HubMuted, fontSize = 12.5.sp)
                        }
                    }
                    items(MessagesSampleData.defaultFollowers, key = { it.id }) { user ->
                        val followedNow = user.id in followStates || user.relationship == "Friends"
                        SocialUserRow(
                            user = user,
                            buttonLabel = if (followedNow) "Friends" else "+ Follow",
                            isYellowBtn = !followedNow
                        ) {
                            if (!followedNow) followStates.add(user.id)
                            else onNotify("Already friends with ${user.name}")
                        }
                    }
                }
            }
            else -> {
                // GROUPS TAB (00:21 – 00:22)
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        HubActionRow(
                            iconBg = HubGold,
                            icon = { Icon(Icons.Rounded.Groups, contentDescription = null, tint = PureWhite, modifier = Modifier.size(28.dp)) },
                            title = "Create group",
                            testTag = "groups_create_btn",
                            onClick = onOpenCreateGroup
                        )
                        HorizontalDivider(color = HubDivider, modifier = Modifier.padding(start = 78.dp))
                    }
                    item {
                        HubActionRow(
                            iconBg = Color(0xFF818CF8),
                            icon = { Icon(Icons.Rounded.Explore, contentDescription = null, tint = PureWhite, modifier = Modifier.size(28.dp)) },
                            title = "Find groups",
                            testTag = "groups_find_btn",
                            onClick = onOpenFindGroups
                        )
                    }
                    item {
                        Box(modifier = Modifier.fillMaxWidth().background(Color(0xFFF6F7F9)).padding(horizontal = 16.dp, vertical = 8.dp)) {
                            Text("My admin groups", color = HubMuted, fontSize = 12.5.sp)
                        }
                    }
                    items(adminGroups, key = { it.id }) { group ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenGroupChat(group) }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("admin_group_${group.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(50.dp).clip(RoundedCornerShape(10.dp)).background(group.bgTint),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(group.name.take(3), color = PureWhite, fontWeight = FontWeight.Black, fontSize = 14.sp)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(group.name, color = HubDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("ID: ${group.groupCode}", color = HubMuted, fontSize = 12.5.sp)
                            }
                        }
                        HorizontalDivider(color = HubDivider, modifier = Modifier.padding(start = 80.dp))
                    }
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF6F7F9))
                                .padding(vertical = 22.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Total of ${adminGroups.size} groups", color = HubMuted, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Create group screen (00:24 – 00:27 of video).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateGroupScreen(
    onBack: () -> Unit,
    onCreate: (name: String, theme: String, isPublic: Boolean) -> Unit
) {
    BackHandler(onBack = onBack)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var groupName by remember { mutableStateOf("") }
    var isPublic by remember { mutableStateOf(true) }
    var selectedTheme by remember { mutableStateOf("Friends") }
    val themes = listOf("Make friends", "Fans", "Games", "Hobbies", "Student", "Friends", "Other")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(top = topInset, bottom = bottomInset + 16.dp)
            .testTag("create_group_screen")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(54.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = HubDark)
            }
            Text("Create group", color = HubDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        }
        HorizontalDivider(color = HubDivider)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Yellow group avatar box + small camera icon
            Box(modifier = Modifier.size(92.dp)) {
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(HubGold),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = PureWhite, modifier = Modifier.size(48.dp))
                }
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(Color(0xFF4B5563))
                        .border(2.dp, PureWhite, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = PureWhite, modifier = Modifier.size(14.dp))
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Group name + Public toggle pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (groupName.isEmpty()) {
                        Text("Group name", color = Color(0xFFD1D5DB), fontSize = 17.sp)
                    }
                    BasicTextField(
                        value = groupName,
                        onValueChange = { if (it.length <= 28) groupName = it },
                        textStyle = TextStyle(color = HubDark, fontFamily = PoppinsFontFamily, fontSize = 17.sp, fontWeight = FontWeight.Bold),
                        cursorBrush = SolidColor(HubGold),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("create_group_name_input")
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(50.dp))
                        .clickable { isPublic = !isPublic }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (isPublic) Icons.Rounded.Public else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = HubMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(if (isPublic) "Public" else "Private", color = HubDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = HubDivider)

            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = "Channel theme",
                color = HubMuted,
                fontSize = 14.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                themes.forEach { theme ->
                    val active = selectedTheme == theme
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(if (active) Color(0xFFFEF9C3) else PureWhite)
                            .border(1.dp, if (active) HubGold else Color(0xFFE5E7EB), RoundedCornerShape(50.dp))
                            .clickable { selectedTheme = theme }
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = theme,
                            color = if (active) Color(0xFF92400E) else HubDark,
                            fontSize = 14.sp,
                            fontWeight = if (active) FontWeight.Black else FontWeight.Bold
                        )
                    }
                }
            }
        }

        Button(
            onClick = {
                val finalName = groupName.trim().ifEmpty { "My Party Group" }
                onCreate(finalName, selectedTheme, isPublic)
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (groupName.isNotBlank()) HubGold else Color(0xFFFEF08A),
                contentColor = if (groupName.isNotBlank()) HubDark else PureWhite
            ),
            shape = RoundedCornerShape(50.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(50.dp)
                .testTag("create_group_submit_btn")
        ) {
            Text("CREATE GROUP", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp)
        }
    }
}

/**
 * Find groups screen (00:30 – 00:39 of video).
 */
@Composable
fun FindGroupsScreen(
    onBack: () -> Unit,
    onOpenCreateGroup: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var activeTab by remember { mutableStateOf("Recommend") }
    val joinedIds = remember { mutableStateListOf<String>() }
    val tabs = listOf("Recommend", "New", "Make friends", "Games", "Fans")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(top = topInset, bottom = bottomInset)
            .testTag("find_groups_screen")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(54.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = HubDark)
            }
            Text("Find groups", color = HubDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, modifier = Modifier.weight(1f))
            IconButton(onClick = { onNotify("Search groups...") }) {
                Icon(Icons.Rounded.Search, contentDescription = "Search", tint = HubDark)
            }
            IconButton(onClick = onOpenCreateGroup) {
                Icon(Icons.Rounded.Groups, contentDescription = "Create Group", tint = HubGold)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            tabs.forEach { tab ->
                val selected = activeTab == tab
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { activeTab = tab }
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        text = tab,
                        color = if (selected) HubDark else HubMuted,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(50.dp))
                            .background(if (selected) HubGold else Color.Transparent)
                    )
                }
            }
        }
        HorizontalDivider(color = HubDivider)

        val list = MessagesSampleData.discoverGroups.filter { it.category == activeTab }
        if (list.isEmpty()) {
            // Exact blue open box empty state matching 00:33 – 00:35!
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier.size(96.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFFE0F2FE)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(54.dp))
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text("It is empty here", color = HubMuted, fontSize = 14.sp)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(list, key = { it.id }) { g ->
                    val joined = g.id in joinedIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(50.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFFD1D5DB)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Groups, contentDescription = null, tint = PureWhite, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(g.name, color = HubDark, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${g.membersText} members", color = HubMuted, fontSize = 11.5.sp)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(g.tagColor)
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    Text(g.tag, color = HubDark, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(if (joined) Color(0xFFE5E7EB) else HubGold)
                                .clickable {
                                    if (!joined) {
                                        joinedIds.add(g.id)
                                        onNotify("Joined ${g.name}!")
                                    }
                                }
                                .padding(horizontal = 18.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = if (joined) "JOINED" else "JOIN",
                                color = if (joined) HubMuted else PureWhite,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp
                            )
                        }
                    }
                    HorizontalDivider(color = HubDivider, modifier = Modifier.padding(start = 78.dp))
                }
            }
        }
    }
}

/**
 * Group Zone screen (01:05 – 01:06 of video).
 */
@Composable
fun GroupZoneScreen(
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var showBanner by remember { mutableStateOf(true) }
    var activeTab by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(top = topInset, bottom = bottomInset)
            .testTag("group_zone_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().height(54.dp).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = HubDark)
                }
                Text("Group zone", color = HubDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, modifier = Modifier.weight(1f))
                IconButton(onClick = { onNotify("Zone settings updated") }) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = HubDark)
                }
                IconButton(onClick = { onNotify("No new notifications") }) {
                    Icon(Icons.Rounded.Notifications, contentDescription = "Notifications", tint = HubDark)
                }
            }

            if (showBanner) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFFBEB))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(18.dp))
                    Text(
                        text = "Congrats! You got the permission to manage posts in the group.",
                        color = Color(0xFFD97706),
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Dismiss",
                        tint = HubMuted,
                        modifier = Modifier.size(18.dp).clickable { showBanner = false }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                listOf("POSTS", "DIGEST").forEachIndexed { idx, label ->
                    val active = activeTab == idx
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { activeTab = idx }
                    ) {
                        Text(label, color = if (active) HubGold else HubMuted, fontWeight = FontWeight.Black, fontSize = 13.5.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(modifier = Modifier.width(34.dp).height(3.dp).background(if (active) HubGold else Color.Transparent))
                    }
                }
            }
            HorizontalDivider(color = HubDivider)

            // Blue scroll illustration + yellow "Send Post" button matching 01:06!
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier.size(94.dp).clip(RoundedCornerShape(22.dp)).background(Color(0xFFE0F2FE)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Description, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(52.dp))
                }
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = { onNotify("Post composer ready!") },
                    colors = ButtonDefaults.buttonColors(containerColor = HubGold, contentColor = PureWhite),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier.height(46.dp).padding(horizontal = 12.dp)
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Send Post", fontWeight = FontWeight.Black, fontSize = 14.5.sp)
                }
            }
        }

        FloatingActionButton(
            onClick = { onNotify("New post draft opened!") },
            containerColor = Color(0xFF3B82F6),
            contentColor = PureWhite,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        ) {
            Icon(Icons.Rounded.Edit, contentDescription = "Write Post")
        }
    }
}

@Composable
private fun HubActionRow(
    iconBg: Color,
    icon: @Composable () -> Unit,
    title: String,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(50.dp).clip(CircleShape).background(iconBg),
            contentAlignment = Alignment.Center
        ) { icon() }
        Spacer(modifier = Modifier.width(14.dp))
        Text(title, color = HubDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = HubMuted)
    }
}

@Composable
private fun SocialUserRow(
    user: SocialUser,
    buttonLabel: String,
    isYellowBtn: Boolean,
    onClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (user.avatarRes != null) {
                Image(
                    painter = painterResource(id = user.avatarRes),
                    contentDescription = user.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(48.dp).clip(CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(user.initialBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(user.initial, color = PureWhite, fontWeight = FontWeight.Black, fontSize = 18.sp)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(user.name, color = HubDark, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(user.meta, color = HubMuted, fontSize = 12.sp)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(if (isYellowBtn) HubGold else Color(0xFFF3F4F6))
                    .clickable(onClick = onClick)
                    .padding(horizontal = 16.dp, vertical = 7.dp)
            ) {
                Text(
                    text = buttonLabel,
                    color = if (isYellowBtn) PureWhite else Color(0xFF4B5563),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
            }
        }
        HorizontalDivider(color = HubDivider, modifier = Modifier.padding(start = 76.dp))
    }
}
