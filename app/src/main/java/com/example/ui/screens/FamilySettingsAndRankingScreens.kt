package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FilterFrames
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SmartToy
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.material3.RadioButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

// =========================================================================
// 1. FAMILY SETTINGS SCREEN (All 10 requested controls + Admin theme guard)
// =========================================================================
@Composable
fun FamilySettingsScreen(
    state: FamilyStateHolder,
    currentUserName: String,
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val canManageThemes = remember(currentUserName) { ThemeAdminAccess.canManageThemes(currentUserName) }
    val canManageMembers = remember(currentUserName, state.members.size) { state.canManageMembers() }

    var showAssessmentDialog by remember { mutableStateOf(false) }
    var showBillboardDialog by remember { mutableStateOf(false) }
    var showNicknameDialog by remember { mutableStateOf(false) }
    var showFrameDialog by remember { mutableStateOf(false) }
    var showChannelMgmtDialog by remember { mutableStateOf(false) }
    var showChannelThemeDialog by remember { mutableStateOf(false) }

    var draftBillboard by remember(state.billboard) { mutableStateOf(state.billboard) }
    var draftNickname by remember(state.myNickname) { mutableStateOf(state.myNickname) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FamilyBgSoft)
            .testTag("family_settings_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhite)
                .padding(top = topInset + 4.dp, bottom = 6.dp, start = 4.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("family_settings_back_btn")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = FamilyTextDark)
            }
            Text(
                text = "Family Settings",
                color = FamilyTextDark,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 17.sp
            )
        }
        HorizontalDivider(color = Color(0xFFE5E7EB), thickness = 1.dp)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(shape = RoundedCornerShape(16.dp), color = PureWhite, modifier = Modifier.fillMaxWidth()) {
                Column {
                    FamilySettingsNavRow(
                        icon = Icons.Rounded.Assessment,
                        iconTint = Color(0xFF2563EB),
                        title = "Family Assessment",
                        value = "Silver • Active"
                    ) { showAssessmentDialog = true }
                    HorizontalDivider(color = Color(0xFFF3F4F6))

                    FamilySettingsNavRow(
                        icon = Icons.Rounded.Campaign,
                        iconTint = Color(0xFFD97706),
                        title = "Billboard",
                        value = state.billboard
                    ) {
                        if (canManageMembers) {
                            draftBillboard = state.billboard
                            showBillboardDialog = true
                        } else onNotify("Only Head & Admin can edit Billboard")
                    }
                    HorizontalDivider(color = Color(0xFFF3F4F6))

                    FamilySettingsSwitchRow(
                        icon = Icons.Rounded.Lock,
                        iconTint = Color(0xFFDC2626),
                        title = "Restriction",
                        subtitle = "Require approval for new joins (member count stays Unlimited)",
                        checked = state.joinRestrictionEnabled
                    ) {
                        state.setJoinRestriction(it)
                        onNotify(if (it) "Join approval ON" else "Anyone can join freely (Unlimited)")
                    }
                }
            }

            Surface(shape = RoundedCornerShape(16.dp), color = PureWhite, modifier = Modifier.fillMaxWidth()) {
                Column {
                    FamilySettingsSwitchRow(
                        icon = Icons.Rounded.Public,
                        iconTint = Color(0xFF0EA5E9),
                        title = "Channel Type (${if (state.isPrivateChannel) "Private" else "Public"})",
                        subtitle = if (state.isPrivateChannel) "Invite-only family channel" else "Open public family channel",
                        checked = state.isPrivateChannel
                    ) {
                        state.updatePrivateChannel(it)
                        onNotify("Channel set to ${if (it) "Private" else "Public"}")
                    }
                    HorizontalDivider(color = Color(0xFFF3F4F6))

                    // Channel theme — respects Anuj & Rishi theme admin rule strictly!
                    if (canManageThemes) {
                        FamilySettingsNavRow(
                            icon = Icons.Rounded.Palette,
                            iconTint = Color(0xFFEC4899),
                            title = "Channel theme",
                            value = state.channelThemeName
                        ) { showChannelThemeDialog = true }
                        HorizontalDivider(color = Color(0xFFF3F4F6))
                    }

                    FamilySettingsNavRow(
                        icon = Icons.Rounded.ManageAccounts,
                        iconTint = Color(0xFF6D28D9),
                        title = "Channel Management",
                        value = if (state.muteAllInChannel) "Mute all" else "Free talk"
                    ) { showChannelMgmtDialog = true }
                }
            }

            Surface(shape = RoundedCornerShape(16.dp), color = PureWhite, modifier = Modifier.fillMaxWidth()) {
                Column {
                    FamilySettingsSwitchRow(
                        icon = Icons.Rounded.SmartToy,
                        iconTint = Color(0xFF16A34A),
                        title = "Robot",
                        subtitle = "Auto-welcome new members in Kanhaiya ki Nagri",
                        checked = state.robotEnabled
                    ) {
                        state.setRobot(it)
                        onNotify(if (it) "Family Robot ON" else "Family Robot OFF")
                    }
                    HorizontalDivider(color = Color(0xFFF3F4F6))

                    FamilySettingsSwitchRow(
                        icon = Icons.Rounded.DoNotDisturbOn,
                        iconTint = Color(0xFF64748B),
                        title = "Do Not Disturb",
                        subtitle = "Silence family room notifications",
                        checked = state.dndEnabled
                    ) {
                        state.setDnd(it)
                        onNotify(if (it) "Do Not Disturb ON" else "Do Not Disturb OFF")
                    }
                    HorizontalDivider(color = Color(0xFFF3F4F6))

                    FamilySettingsNavRow(
                        icon = Icons.Rounded.Badge,
                        iconTint = Color(0xFF0284C7),
                        title = "My nickname",
                        value = state.myNickname
                    ) {
                        draftNickname = state.myNickname
                        showNicknameDialog = true
                    }
                    HorizontalDivider(color = Color(0xFFF3F4F6))

                    FamilySettingsNavRow(
                        icon = Icons.Rounded.FilterFrames,
                        iconTint = Color(0xFFEAB308),
                        title = "Room Frame",
                        value = state.selectedRoomFrame
                    ) { showFrameDialog = true }
                }
            }
        }
    }

    if (showAssessmentDialog) {
        AlertDialog(
            onDismissRequest = { showAssessmentDialog = false },
            title = { Text("Family Assessment", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${FamilyConstants.FAMILY_NAME} (${FamilyConstants.FAMILY_ID})", fontWeight = FontWeight.Bold)
                    Text("Tier: ${FamilyConstants.FAMILY_TIER} • Rank #144", color = FamilyRoyal, fontWeight = FontWeight.Bold)
                    Text("Total Members: ${state.totalMembersCount} (Unlimited)")
                    Text("Quarterly Contribution: 474,800")
                    Text("Assessment Status: PASSED", color = Color(0xFF16A34A), fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                TextButton(onClick = { showAssessmentDialog = false }) { Text("OK", fontWeight = FontWeight.Bold) }
            }
        )
    }

    if (showBillboardDialog) {
        AlertDialog(
            onDismissRequest = { showBillboardDialog = false },
            title = { Text("Billboard", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black) },
            text = {
                OutlinedTextField(
                    value = draftBillboard,
                    onValueChange = { draftBillboard = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        state.updateBillboard(draftBillboard)
                        onNotify("Billboard saved!")
                        showBillboardDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FamilyRoyal)
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showBillboardDialog = false }) { Text("Cancel") } }
        )
    }

    if (showNicknameDialog) {
        AlertDialog(
            onDismissRequest = { showNicknameDialog = false },
            title = { Text("My nickname", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black) },
            text = {
                OutlinedTextField(
                    value = draftNickname,
                    onValueChange = { draftNickname = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        state.updateNickname(draftNickname)
                        onNotify("Nickname updated!")
                        showNicknameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FamilyRoyal)
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showNicknameDialog = false }) { Text("Cancel") } }
        )
    }

    if (showFrameDialog) {
        AlertDialog(
            onDismissRequest = { showFrameDialog = false },
            title = { Text("Room Frame", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black) },
            text = {
                Column {
                    FAMILY_ROOM_FRAMES.forEach { frame ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    state.updateRoomFrame(frame)
                                    onNotify("Room Frame: $frame")
                                    showFrameDialog = false
                                }
                                .padding(vertical = 6.dp)
                        ) {
                            RadioButton(selected = state.selectedRoomFrame == frame, onClick = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(frame, fontFamily = PoppinsFontFamily, fontSize = 13.5.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFrameDialog = false }) { Text("Close") }
            }
        )
    }

    if (showChannelMgmtDialog) {
        AlertDialog(
            onDismissRequest = { showChannelMgmtDialog = false },
            title = { Text("Channel Management", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black) },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Mute all text in channel", fontFamily = PoppinsFontFamily, fontSize = 13.5.sp)
                    Switch(
                        checked = state.muteAllInChannel,
                        onCheckedChange = {
                            state.setChannelMuteAll(it)
                            onNotify(if (it) "Channel muted for members" else "Free talk enabled")
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = FamilyGold)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showChannelMgmtDialog = false }) { Text("Done", fontWeight = FontWeight.Bold) }
            }
        )
    }

    if (showChannelThemeDialog && canManageThemes) {
        val themes = listOf("Vrindavan Dusk", "Silver Lotus", "Royal Peacock", "Golden Temple")
        AlertDialog(
            onDismissRequest = { showChannelThemeDialog = false },
            title = { Text("Channel theme", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black) },
            text = {
                Column {
                    themes.forEach { theme ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    state.updateChannelTheme(theme)
                                    onNotify("Channel theme: $theme")
                                    showChannelThemeDialog = false
                                }
                                .padding(vertical = 6.dp)
                        ) {
                            RadioButton(selected = state.channelThemeName == theme, onClick = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(theme, fontFamily = PoppinsFontFamily, fontSize = 13.5.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showChannelThemeDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun FamilySettingsNavRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(22.dp))
        Text(
            text = title,
            color = FamilyTextDark,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            color = FamilyTextMuted,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 6.dp)
        )
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = FamilyTextMuted)
    }
}

@Composable
private fun FamilySettingsSwitchRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = FamilyTextDark,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                text = subtitle,
                color = FamilyTextMuted,
                fontSize = 11.sp,
                lineHeight = 14.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureWhite,
                checkedTrackColor = FamilyRoyal
            )
        )
    }
}

// =========================================================================
// 2. DAILY & QUARTERLY RANKING SCREEN (My Family pinned at #144)
// =========================================================================
@Composable
fun FamilyRankingScreen(
    myMembersCount: Int,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Daily ranking, 1 = Quarterly ranking
    val rankings = remember(activeTab, myMembersCount) {
        buildFamilyRankings(isDaily = activeTab == 0, myMembersCount = myMembersCount)
    }
    val myEntry = rankings.firstOrNull { it.isMyFamily }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FamilyBgSoft)
            .testTag("family_ranking_screen")
    ) {
        // Royal Gradient Header + Tabs
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF1E1B4B), FamilyRoyal)))
                .padding(top = topInset + 4.dp, bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("family_ranking_back_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
                }
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = FamilyGold, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Family Ranking",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(0 to "Daily ranking", 1 to "Quarterly ranking").forEach { (idx, label) ->
                    val selected = activeTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(50.dp))
                            .background(if (selected) FamilyGold else Color.White.copy(alpha = 0.14f))
                            .clickable { activeTab = idx }
                            .testTag("family_rank_tab_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (selected) Color(0xFF1F1600) else PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.5.sp
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(rankings, key = { "${activeTab}_${it.rank}" }) { entry ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (entry.isMyFamily) Color(0xFFFFFBEB) else PureWhite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (entry.isMyFamily) 2.dp else 0.dp,
                            color = if (entry.isMyFamily) FamilyGold else Color.Transparent,
                            shape = RoundedCornerShape(14.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    when (entry.rank) {
                                        1 -> Color(0xFFFACC15)
                                        2 -> Color(0xFFCBD5E1)
                                        3 -> Color(0xFFCD7F32)
                                        else -> if (entry.isMyFamily) FamilyRoyal else Color(0xFFF3F4F6)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${entry.rank}",
                                color = when {
                                    entry.rank in 1..3 -> Color(0xFF0F172A)
                                    entry.isMyFamily -> PureWhite
                                    else -> FamilyTextDark
                                },
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.5.sp
                            )
                        }
                        if (entry.isMyFamily) {
                            Image(
                                painter = painterResource(id = R.drawable.family_radhe_krishna_avatar_1798135342608),
                                contentDescription = entry.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.name,
                                color = FamilyTextDark,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${entry.tierLabel} • ${entry.membersCount} members",
                                color = FamilyTextMuted,
                                fontSize = 11.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatFamilyNumber(entry.points),
                                color = FamilyRoyal,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = if (activeTab == 0) "Today" else "Quarter",
                                color = FamilyTextMuted,
                                fontSize = 9.5.sp
                            )
                        }
                    }
                }
            }
        }

        // Sticky Bottom Bar pinning Jai Shri Radhe Krishna at #144
        if (myEntry != null) {
            Surface(
                color = PureWhite,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("family_my_rank_sticky_bar")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF1E1B4B), FamilyRoyal)))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "#${myEntry.rank}",
                        color = FamilyGold,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                    Image(
                        painter = painterResource(id = R.drawable.family_radhe_krishna_avatar_1798135342608),
                        contentDescription = myEntry.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(2.dp, FamilyGold, CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = myEntry.name,
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "ID: ${myEntry.id} • ${myEntry.tierLabel} • ${myEntry.membersCount} members",
                            color = PureWhite.copy(alpha = 0.86f),
                            fontSize = 10.5.sp,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = formatFamilyNumber(myEntry.points),
                        color = FamilyGold,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
