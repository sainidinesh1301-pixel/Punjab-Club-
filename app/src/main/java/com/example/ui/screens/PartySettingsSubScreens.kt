package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

private val SubYellow = Color(0xFFFACC15)
private val SubDark = Color(0xFF1F2937)
private val SubMuted = Color(0xFF8C919C)
private val SubDivider = Color(0xFFF3F4F6)
private val SubSoftBg = Color(0xFFF5F6F8)
private val SubRedRemove = Color(0xFFFF3B30)

enum class RoomPermissionOption(val label: String) {
    ANYONE("Anyone can enter"),
    GROUP_MEMBERS("Group members can enter"),
    PASSWORD("Password required"),
    FOLLOWERS("Followers of a room member can enter")
}

data class RoomAdminUser(
    val id: String,
    val name: String,
    val ageSign: String,
    @DrawableRes val avatarRes: Int
)

val DEFAULT_ROOM_ADMINS = listOf(
    RoomAdminUser("a1", "Sonu", "126, Mars", R.drawable.img_khwaish_avatar_1797768513415),
    RoomAdminUser("a2", "रद..", "Mars", R.drawable.img_khwaish_holi_dance_1797768514090),
    RoomAdminUser("a3", "POOJA", "26, Mars", R.drawable.img_clay_luna_avatar_1797745380585),
    RoomAdminUser("a4", "ed!sh...", "26, Mars", R.drawable.img_opponent_fox_1797738286452),
    RoomAdminUser("a5", "SONI SAINI", "40, Mars", R.drawable.img_opponent_panda_1797738286384)
)

private val CANDIDATE_ADMINS = listOf(
    RoomAdminUser("c1", "Aman_PB", "24, Mars", R.drawable.img_player_avatar_1797738287552),
    RoomAdminUser("c2", "Simran_K", "23, Mars", R.drawable.img_opponent_tiger_1797738288025),
    RoomAdminUser("c3", "Rohan_99", "25, Mars", R.drawable.img_khwaish_avatar_1797768513415)
)

/** 2. "Room Frame" screen matching the video (00:28 - 00:32) */
@Composable
fun RoomFrameScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E0E10))
            .padding(top = topInset, bottom = bottomInset)
            .testTag("room_frame_screen")
    ) {
        // Dark header + big square preview box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF1F1A18), Color(0xFF2B221D), Color(0xFF0E0E10)))
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
                }
                Text(
                    text = "Room Frame",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 18.dp)
                    .size(104.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFD1D5DB)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Groups,
                    contentDescription = "Room Frame Preview",
                    tint = PureWhite,
                    modifier = Modifier.size(62.dp)
                )
            }
        }

        // Lower dark empty state matching video
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF000000))
                .padding(16.dp)
        ) {
            Text(
                text = "Room Frame",
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.weight(1f))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF262626)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Inventory2,
                        contentDescription = null,
                        tint = Color(0xFF6B7280),
                        modifier = Modifier.size(40.dp)
                    )
                }
                Text(
                    text = "It is empty here",
                    color = Color(0xFF9CA3AF),
                    fontFamily = PoppinsFontFamily,
                    fontSize = 13.5.sp
                )
            }
            Spacer(modifier = Modifier.weight(1.4f))
        }
    }
}

/** 3. "Administrator" screen with Edit/Cancel, Search, Channel Host, Add/Remove (5/5) (00:34 - 00:42) */
@Composable
fun AdministratorScreen(
    hostName: String,
    hostAvatarRes: Int,
    admins: List<RoomAdminUser>,
    onAddAdmin: (RoomAdminUser) -> Unit,
    onRemoveAdmin: (String) -> Unit,
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var editMode by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var showPermissionsInfo by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }

    val filteredAdmins = remember(admins, search) {
        if (search.isBlank()) admins else admins.filter { it.name.contains(search.trim(), ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(top = topInset, bottom = bottomInset)
            .testTag("administrator_screen")
    ) {
        // Top Bar: Back | Administrator | Edit / Cancel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = SubDark)
            }
            Text(
                text = "Administrator",
                color = SubDark,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = { editMode = !editMode },
                modifier = Modifier.testTag("admin_edit_toggle")
            ) {
                Text(
                    text = if (editMode) "Cancel" else "Edit",
                    color = SubDark,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp
                )
            }
        }

        // Search online users bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SubSoftBg)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = SubMuted, modifier = Modifier.size(19.dp))
            BasicTextField(
                value = search,
                onValueChange = { search = it },
                singleLine = true,
                textStyle = TextStyle(color = SubDark, fontSize = 14.sp, fontFamily = PoppinsFontFamily),
                cursorBrush = SolidColor(SubYellow),
                decorationBox = { inner ->
                    if (search.isEmpty()) Text("Search online users", color = SubMuted, fontSize = 14.sp)
                    inner()
                },
                modifier = Modifier.weight(1f)
            )
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                Text(
                    text = "Channel Host",
                    color = SubMuted,
                    fontFamily = PoppinsFontFamily,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
                AdminRowItem(
                    name = hostName,
                    ageSign = "26, Mars",
                    avatarRes = hostAvatarRes,
                    showRemove = false,
                    onRemove = {}
                )
                HorizontalDivider(color = SubDivider, thickness = 1.dp)
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Administrator (${admins.size}/5)",
                        color = SubMuted,
                        fontFamily = PoppinsFontFamily,
                        fontSize = 13.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.clickable { showPermissionsInfo = true }
                    ) {
                        Text("Permissions", color = SubDark, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        Icon(Icons.Rounded.HelpOutline, contentDescription = "Permissions", tint = SubMuted, modifier = Modifier.size(16.dp))
                    }
                }

                // "+ Add Administrator" row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (admins.size >= 5) {
                                onNotify("Administrator limit reached (5/5). Tap Edit to remove one.")
                            } else {
                                showAddDialog = true
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("add_admin_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF3F4F6))
                            .border(1.5.dp, Color(0xFFD1D5DB), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add Admin",
                            tint = if (admins.size >= 5) Color(0xFFCBD5E1) else SubDark
                        )
                    }
                    Text(
                        text = "Add Administrator",
                        color = if (admins.size >= 5) Color(0xFFB0B5BE) else SubDark,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                HorizontalDivider(color = SubDivider, thickness = 1.dp)
            }

            items(filteredAdmins, key = { it.id }) { admin ->
                AdminRowItem(
                    name = admin.name,
                    ageSign = admin.ageSign,
                    avatarRes = admin.avatarRes,
                    showRemove = editMode,
                    onRemove = {
                        onRemoveAdmin(admin.id)
                        onNotify("${admin.name} removed from Administrators")
                    }
                )
                HorizontalDivider(color = SubDivider, thickness = 1.dp, modifier = Modifier.padding(start = 72.dp))
            }
        }
    }

    if (showPermissionsInfo) {
        AlertDialog(
            onDismissRequest = { showPermissionsInfo = false },
            containerColor = PureWhite,
            title = { Text("Administrator Permissions", color = SubDark, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Text(
                    "• Lock / unlock seats\n• Play background music\n• Mute or manage chat\n• Edit room billboard & theme\n• Maximum 5 administrators per room.",
                    color = Color(0xFF4B5563),
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showPermissionsInfo = false }) {
                    Text("Got it", color = Color(0xFFEAB308), fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showAddDialog) {
        val available = CANDIDATE_ADMINS.filter { c -> admins.none { it.name == c.name } }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = PureWhite,
            title = { Text("Add Administrator", color = SubDark, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (available.isEmpty()) {
                        Text("All online members are already added.", color = SubMuted, fontSize = 13.sp)
                    } else {
                        available.forEach { candidate ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SubSoftBg)
                                    .clickable {
                                        onAddAdmin(candidate.copy(id = "a_${System.currentTimeMillis()}"))
                                        showAddDialog = false
                                        onNotify("${candidate.name} added as Administrator!")
                                    }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Image(
                                    painter = painterResource(candidate.avatarRes),
                                    contentDescription = candidate.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(36.dp).clip(CircleShape)
                                )
                                Text(candidate.name, color = SubDark, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFFEAB308))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Close", color = SubMuted, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun AdminRowItem(
    name: String,
    ageSign: String,
    @DrawableRes avatarRes: Int,
    showRemove: Boolean,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(
            painter = painterResource(avatarRes),
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(46.dp).clip(CircleShape)
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(name, color = SubDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFF472B6)),
                    contentAlignment = Alignment.Center
                ) { Text("F", color = PureWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF9333EA)),
                    contentAlignment = Alignment.Center
                ) { Text("A", color = PureWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                Text(ageSign, color = SubMuted, fontSize = 12.sp)
            }
        }
        if (showRemove) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(SubRedRemove)
                    .clickable(onClick = onRemove)
                    .testTag("admin_remove_$name"),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Remove Admin", tint = PureWhite, modifier = Modifier.size(18.dp))
            }
        }
    }
}

/** 4. "Room Permission Settings" + "Lock the channel" 4-digit PIN dialog (00:47 - 01:05) */
@Composable
fun RoomPermissionSettingsScreen(
    selectedOption: RoomPermissionOption,
    onSelectOption: (RoomPermissionOption, String?) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var showPinDialog by remember { mutableStateOf(false) }
    var pinCode by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(top = topInset, bottom = bottomInset)
            .testTag("room_permission_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            SubScreenTopBar(title = "Room Permission Settings", onBack = onBack)
            HorizontalDivider(color = SubDivider, thickness = 1.dp)

            RoomPermissionOption.entries.forEach { option ->
                val selected = option == selectedOption
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (option == RoomPermissionOption.PASSWORD) {
                                pinCode = ""
                                showPinDialog = true
                            } else {
                                onSelectOption(option, null)
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                        .testTag("perm_opt_${option.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    YellowRadioCircle(selected = selected)
                    Text(
                        text = option.label,
                        color = SubDark,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                HorizontalDivider(color = SubDivider, thickness = 1.dp)
            }
        }

        // Exact white "Lock the channel" 4-digit PIN dialog matching video (00:53 - 00:59)
        if (showPinDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable { showPinDialog = false },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp)
                        .clickable(enabled = false) {}
                        .testTag("lock_channel_pin_dialog")
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Lock the channel",
                                color = SubDark,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                modifier = Modifier.align(Alignment.Center)
                            )
                            IconButton(
                                onClick = { showPinDialog = false },
                                modifier = Modifier.align(Alignment.CenterEnd).size(28.dp)
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = SubMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Please set the room password.\nScreen recording will not be allowed in private room",
                            color = SubMuted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 17.sp
                        )
                        Spacer(modifier = Modifier.height(18.dp))

                        // 4 grey PIN boxes backed by a numeric BasicTextField
                        BasicTextField(
                            value = pinCode,
                            onValueChange = { raw ->
                                pinCode = raw.filter { it.isDigit() }.take(4)
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            cursorBrush = SolidColor(Color.Transparent),
                            decorationBox = {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    repeat(4) { idx ->
                                        val char = pinCode.getOrNull(idx)
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFFECEEF2))
                                                .border(
                                                    width = if (idx == pinCode.length) 1.5.dp else 0.dp,
                                                    color = if (idx == pinCode.length) SubYellow else Color.Transparent,
                                                    shape = RoundedCornerShape(8.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = char?.toString().orEmpty(),
                                                color = SubDark,
                                                fontFamily = PoppinsFontFamily,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 20.sp
                                            )
                                        }
                                    }
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = {
                                if (pinCode.length == 4) {
                                    onSelectOption(RoomPermissionOption.PASSWORD, pinCode)
                                    showPinDialog = false
                                }
                            },
                            enabled = pinCode.length == 4,
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SubYellow,
                                contentColor = SubDark,
                                disabledContainerColor = Color(0xFFD5D8DE),
                                disabledContentColor = PureWhite
                            ),
                            modifier = Modifier.fillMaxWidth(0.75f).height(44.dp).testTag("lock_channel_confirm_btn")
                        ) {
                            Text("Confirm", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                        }
                    }
                }
            }
        }
    }
}

/** 5. "Room Management" + "Text Restrictions" + "Shut down room" confirmation (01:18 - 01:36) */
@Composable
fun RoomManagementScreen(
    allowAdminMusic: Boolean,
    muteAllText: Boolean,
    onToggleAdminMusic: (Boolean) -> Unit,
    onChangeMuteAllText: (Boolean) -> Unit,
    onShutDownRoom: () -> Unit,
    onBack: () -> Unit
) {
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var showTextRestrictions by remember { mutableStateOf(false) }
    var showShutdownDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (showTextRestrictions) showTextRestrictions = false else onBack()
    }

    if (showTextRestrictions) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(PureWhite)
                .padding(top = topInset, bottom = bottomInset)
                .testTag("text_restrictions_screen")
        ) {
            SubScreenTopBar(title = "Text Restrictions", onBack = { showTextRestrictions = false })
            HorizontalDivider(color = SubDivider, thickness = 1.dp)

            listOf(false to "Free to talk", true to "Mute all").forEach { (isMute, label) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onChangeMuteAllText(isMute) }
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                        .testTag("text_restrict_${if (isMute) "mute" else "free"}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    YellowRadioCircle(selected = muteAllText == isMute)
                    Text(
                        text = label,
                        color = SubDark,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = if (muteAllText == isMute) FontWeight.Black else FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                HorizontalDivider(color = SubDivider, thickness = 1.dp)
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(top = topInset, bottom = bottomInset)
            .testTag("room_management_screen")
    ) {
        SubScreenTopBar(title = "Room Management", onBack = onBack)
        HorizontalDivider(color = SubDivider, thickness = 1.dp)

        // Switch row: Allow administrator to play background music
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Allow administrator to play background music",
                color = SubDark,
                fontFamily = PoppinsFontFamily,
                fontSize = 14.5.sp,
                modifier = Modifier.weight(1f).padding(end = 10.dp)
            )
            Switch(
                checked = allowAdminMusic,
                onCheckedChange = onToggleAdminMusic,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PureWhite,
                    checkedTrackColor = SubYellow,
                    uncheckedThumbColor = PureWhite,
                    uncheckedTrackColor = Color(0xFFE5E7EB)
                )
            )
        }

        // Section divider strip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF7F8FA))
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text("Text Settings", color = SubMuted, fontFamily = PoppinsFontFamily, fontSize = 12.5.sp)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showTextRestrictions = true }
                .padding(horizontal = 16.dp, vertical = 15.dp)
                .testTag("rm_text_restrictions_row"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Text Restrictions", color = SubDark, fontFamily = PoppinsFontFamily, fontSize = 15.sp, modifier = Modifier.weight(1f))
            Text(
                text = if (muteAllText) "Mute all" else "Free to talk",
                color = SubMuted,
                fontFamily = PoppinsFontFamily,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = SubMuted)
        }
        HorizontalDivider(color = SubDivider, thickness = 1.dp)

        // Yellow "Shut down room" button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showShutdownDialog = true }
                .padding(horizontal = 16.dp, vertical = 18.dp)
                .testTag("rm_shut_down_btn")
        ) {
            Text(
                text = "Shut down room",
                color = Color(0xFFEAB308),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }

    // Exact white "Shut down room" confirmation dialog matching video (01:30 - 01:35)
    if (showShutdownDialog) {
        AlertDialog(
            onDismissRequest = { showShutdownDialog = false },
            containerColor = PureWhite,
            shape = RoundedCornerShape(16.dp),
            text = {
                Text(
                    text = "Once it is shut down, the data of the current room will be cleared and the current room cannot be used again. Are you sure you want to shut it down?",
                    color = SubDark,
                    fontFamily = PoppinsFontFamily,
                    fontSize = 14.5.sp,
                    lineHeight = 21.sp
                )
            },
            dismissButton = {
                TextButton(onClick = { showShutdownDialog = false }) {
                    Text("CANCEL", color = SubMuted, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showShutdownDialog = false
                        onShutDownRoom()
                    },
                    modifier = Modifier.testTag("rm_shutdown_confirm")
                ) {
                    Text("Got it", color = Color(0xFFEAB308), fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun SubScreenTopBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = SubDark)
        }
        Text(
            text = title,
            color = SubDark,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
    }
}

@Composable
private fun YellowRadioCircle(selected: Boolean) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .border(2.dp, if (selected) SubYellow else Color(0xFFD1D5DB), CircleShape)
            .background(if (selected) SubYellow else Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(SubYellow)
            )
        }
    }
}
