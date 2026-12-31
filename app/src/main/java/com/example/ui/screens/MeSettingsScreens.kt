package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

private enum class MeSettingsSubRoute {
    MAIN,
    NOTIFICATIONS,
    BLOCK_LIST,
    PRIVACY
}

/**
 * Complete "Settings" screen inside the Me tab matching every single screen & dialog
 * from the user's screen recording (00:16 - 00:40):
 * - Matching Gender (All / Female / Male radio dialog)
 * - Language (English / हिन्दी "OK & Restart" dialog — switches app language!)
 * - Message Notification -> Manage Notifications screen
 * - Block List -> empty state screen
 * - Privacy -> 4 privacy toggles + Permission Settings
 * - Storage Management - Downloaded Games
 * - Clear Cache (28.05M -> 0.00M)
 * - About Us (Punjab Club)
 * - Sign Out confirmation dialog (FEEDBACK / SIGN OUT)
 */
@Composable
fun MeSettingsFullScreen(
    isHindi: Boolean,
    onSetLanguage: (Boolean) -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    var subRoute by remember { mutableStateOf(MeSettingsSubRoute.MAIN) }
    var matchingGender by remember { mutableStateOf("All") }
    var cacheSizeLabel by remember { mutableStateOf("28.05M") }

    var showGenderDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var draftIsHindi by remember(isHindi) { mutableStateOf(isHindi) }
    var showStorageDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    // Notification toggles
    var muteAllNotif by remember { mutableStateOf(false) }
    var friendsMsgNotif by remember { mutableStateOf(true) }
    var invitesNotif by remember { mutableStateOf(true) }
    var chatRoomNotif by remember { mutableStateOf(true) }

    // Privacy toggles
    var hideLocation by remember { mutableStateOf(false) }
    var dontRecFriends by remember { mutableStateOf(false) }
    var dontRecNewFriends by remember { mutableStateOf(false) }
    var dontNotifySeat by remember { mutableStateOf(false) }

    BackHandler {
        if (subRoute != MeSettingsSubRoute.MAIN) subRoute = MeSettingsSubRoute.MAIN else onBack()
    }

    when (subRoute) {
        MeSettingsSubRoute.NOTIFICATIONS -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PureWhite)
                    .padding(top = topInset)
                    .testTag("manage_notifications_screen")
            ) {
                MeSubTopBar("Manage Notifications") { subRoute = MeSettingsSubRoute.MAIN }
                HorizontalDivider(color = MeDivider, thickness = 1.dp)
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    MeSwitchRow("Mute Notifications", null, muteAllNotif) {
                        muteAllNotif = it
                        if (it) {
                            friendsMsgNotif = false; invitesNotif = false; chatRoomNotif = false
                        }
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(10.dp).background(Color(0xFFF5F6F8)))
                    MeSwitchRow(
                        "Friends Message",
                        "After disable, you will not receive notifications of your friends' messages",
                        friendsMsgNotif && !muteAllNotif
                    ) { friendsMsgNotif = it; if (it) muteAllNotif = false }
                    HorizontalDivider(color = MeDivider, thickness = 1.dp)
                    MeSwitchRow(
                        "Invitations/ Friend requests",
                        "After disable, you will not receive notifications of game invitations/friend requests",
                        invitesNotif && !muteAllNotif
                    ) { invitesNotif = it; if (it) muteAllNotif = false }
                    HorizontalDivider(color = MeDivider, thickness = 1.dp)
                    MeSwitchRow(
                        "Chat Room Messages",
                        "After disable, you will not be notified of all notifications from any chat rooms",
                        chatRoomNotif && !muteAllNotif
                    ) { chatRoomNotif = it; if (it) muteAllNotif = false }
                    Box(modifier = Modifier.fillMaxWidth().height(10.dp).background(Color(0xFFF5F6F8)))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                runCatching {
                                    val i = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                    }
                                    context.startActivity(i)
                                }.onFailure { onNotify("Open Android Settings → Notifications") }
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("System Notifications", color = MeTextDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 16.5.sp)
                            Text("Manage System Notifications", color = MeTextMuted, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MeTextMuted)
                    }
                }
            }
            return
        }
        MeSettingsSubRoute.BLOCK_LIST -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PureWhite)
                    .padding(top = topInset)
                    .testTag("block_list_screen")
            ) {
                MeSubTopBar("Block List") { subRoute = MeSettingsSubRoute.MAIN }
                HorizontalDivider(color = MeDivider, thickness = 1.dp)
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Block, contentDescription = null, tint = Color(0xFFD1D5DB), modifier = Modifier.size(64.dp))
                        Text("No blocked users", color = MeTextMuted, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                    }
                }
            }
            return
        }
        MeSettingsSubRoute.PRIVACY -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PureWhite)
                    .padding(top = topInset)
                    .testTag("me_privacy_screen")
            ) {
                MeSubTopBar("Privacy") { subRoute = MeSettingsSubRoute.MAIN }
                HorizontalDivider(color = MeDivider, thickness = 1.dp)
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    MeSwitchRow("Hide Location in Profile", "After turning it on, your location won't show in Profile", hideLocation) { hideLocation = it }
                    HorizontalDivider(color = MeDivider, thickness = 1.dp)
                    MeSwitchRow("Don't Recommend Me to My Friends", "After turning it on, you won't be recommended to your Facebook and Contacts friends", dontRecFriends) { dontRecFriends = it }
                    HorizontalDivider(color = MeDivider, thickness = 1.dp)
                    MeSwitchRow("Don't Recommend Me to New Friends", "When it is on, you won't be recommended to any new friends", dontRecNewFriends) { dontRecNewFriends = it }
                    HorizontalDivider(color = MeDivider, thickness = 1.dp)
                    MeSwitchRow("Don't notify my followers when I am taking a seat in chat room", "When it is on, your followers won't be notified when you have taken a seat in chat room", dontNotifySeat) { dontNotifySeat = it }
                    Box(modifier = Modifier.fillMaxWidth().height(10.dp).background(Color(0xFFF5F6F8)))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                runCatching {
                                    val i = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = Uri.fromParts("package", context.packageName, null)
                                    }
                                    context.startActivity(i)
                                }.onFailure { onNotify("Open Android App Permissions") }
                            }
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Permission Settings", color = MeTextDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 16.5.sp, modifier = Modifier.weight(1f))
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MeTextMuted)
                    }
                }
            }
            return
        }
        MeSettingsSubRoute.MAIN -> Unit
    }

    // Main Settings List matching video (00:16 - 00:20)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(top = topInset)
            .testTag("me_settings_screen")
    ) {
        MeSubTopBar("Settings", onBack = onBack)
        HorizontalDivider(color = MeDivider, thickness = 1.dp)

        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            MeSettingsNavRow("Matching Gender", matchingGender, "me_set_gender") { showGenderDialog = true }
            HorizontalDivider(color = MeDivider, thickness = 1.dp)
            MeSettingsNavRow("Language", if (isHindi) "हिन्दी" else "English", "me_set_language") {
                draftIsHindi = isHindi
                showLanguageDialog = true
            }
            HorizontalDivider(color = MeDivider, thickness = 1.dp)
            MeSettingsNavRow("Message Notification", null, "me_set_notif") { subRoute = MeSettingsSubRoute.NOTIFICATIONS }
            HorizontalDivider(color = MeDivider, thickness = 1.dp)
            MeSettingsNavRow("Block List", null, "me_set_block") { subRoute = MeSettingsSubRoute.BLOCK_LIST }
            HorizontalDivider(color = MeDivider, thickness = 1.dp)
            MeSettingsNavRow("Privacy", null, "me_set_privacy") { subRoute = MeSettingsSubRoute.PRIVACY }
            HorizontalDivider(color = MeDivider, thickness = 1.dp)
            MeSettingsNavRow("Storage Management - Downloaded Games", null, "me_set_storage") { showStorageDialog = true }
            HorizontalDivider(color = MeDivider, thickness = 1.dp)
            MeSettingsNavRow("Clear Cache", cacheSizeLabel, "me_set_cache") {
                cacheSizeLabel = "0.00M"
                onNotify("Cache cleared!")
            }
            HorizontalDivider(color = MeDivider, thickness = 1.dp)
            MeSettingsNavRow("About Us", null, "me_set_about") { showAboutDialog = true }
            Box(modifier = Modifier.fillMaxWidth().height(10.dp).background(Color(0xFFF5F6F8)))

            // Yellow "Sign Out" row matching video
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showSignOutDialog = true }
                    .padding(horizontal = 16.dp, vertical = 18.dp)
                    .testTag("me_sign_out_btn")
            ) {
                Text("Sign Out", color = Color(0xFFEAB308), fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 17.sp)
            }
        }
    }

    // Matching Gender Radio Dialog (00:22)
    if (showGenderDialog) {
        AlertDialog(
            onDismissRequest = { showGenderDialog = false },
            containerColor = PureWhite,
            shape = RoundedCornerShape(14.dp),
            title = { Text("Matching Gender", color = MeTextDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 19.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    listOf("All", "Female", "Male").forEach { opt ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    matchingGender = opt
                                    showGenderDialog = false
                                    onNotify("Matching Gender: $opt")
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            MeYellowRadio(selected = matchingGender == opt)
                            Text(opt, color = MeTextDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.5.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGenderDialog = false }) {
                    Text("CANCEL", color = Color(0xFFEAB308), fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Switch Language Dialog (00:24) — Punjab Club branding!
    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = PureWhite,
            shape = RoundedCornerShape(14.dp),
            title = { Text("Switch Language", color = MeTextDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 19.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Punjab Club will restart after applying the change", color = MeTextMuted, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    listOf(false to "English", true to "हिन्दी").forEach { (hindi, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { draftIsHindi = hindi }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            MeYellowRadio(selected = draftIsHindi == hindi)
                            Text(label, color = MeTextDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.5.sp)
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text("Cancel", color = MeTextMuted, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSetLanguage(draftIsHindi)
                        showLanguageDialog = false
                        onNotify(if (draftIsHindi) "भाषा हिन्दी में बदल गई!" else "Language set to English!")
                    }
                ) {
                    Text("OK & Restart", color = Color(0xFFEAB308), fontWeight = FontWeight.ExtraBold)
                }
            }
        )
    }

    if (showStorageDialog) {
        AlertDialog(
            onDismissRequest = { showStorageDialog = false },
            containerColor = PureWhite,
            title = { Text("Downloaded Games", color = MeTextDark, fontWeight = FontWeight.Black, fontSize = 18.sp) },
            text = {
                Text("All Punjab Club mini-games are built-in and ready offline.\n\n• Ludo Chat Room: 6.2 MB\n• Bhed Yudh: 4.8 MB\n• Cat Merge & Pop: 5.4 MB\n• Total Cache: $cacheSizeLabel", color = Color(0xFF4B5563), fontWeight = FontWeight.Bold, fontSize = 14.5.sp, lineHeight = 22.sp)
            },
            confirmButton = {
                TextButton(onClick = { showStorageDialog = false }) {
                    Text("OK", color = Color(0xFFEAB308), fontWeight = FontWeight.ExtraBold)
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = PureWhite,
            title = { Text("About Punjab Club", color = MeTextDark, fontWeight = FontWeight.Black, fontSize = 19.sp) },
            text = { Text("Punjab Club\nSocial Games, Live & Voice Party Rooms\nVersion 1.0", color = Color(0xFF4B5563), fontWeight = FontWeight.Bold, fontSize = 14.5.sp, lineHeight = 22.sp) },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("OK", color = Color(0xFFEAB308), fontWeight = FontWeight.ExtraBold)
                }
            }
        )
    }

    // Sign Out Confirmation Dialog (00:37 - 00:40)
    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            containerColor = PureWhite,
            shape = RoundedCornerShape(14.dp),
            text = {
                Text("Send us feedback if you meet any issues. Still want to logout?", color = MeTextDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, lineHeight = 23.sp)
            },
            dismissButton = {
                TextButton(onClick = {
                    showSignOutDialog = false
                    onNotify("Feedback option opened — thank you!")
                }) { Text("FEEDBACK", color = Color(0xFFEAB308), fontWeight = FontWeight.ExtraBold) }
            },
            confirmButton = {
                TextButton(onClick = {
                    showSignOutDialog = false
                    onLogout()
                }, modifier = Modifier.testTag("me_sign_out_confirm")) {
                    Text("SIGN OUT", color = Color(0xFFEAB308), fontWeight = FontWeight.ExtraBold)
                }
            }
        )
    }
}

@Composable
private fun MeSubTopBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MeTextDark)
        }
        Text(title, color = MeTextDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 21.sp)
    }
}

@Composable
private fun MeSettingsNavRow(title: String, trailing: String?, testTag: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = MeTextDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 16.5.sp, modifier = Modifier.weight(1f))
        if (trailing != null) {
            Text(trailing, color = MeTextMuted, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
            Spacer(modifier = Modifier.width(4.dp))
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = Color(0xFFB0B5BE))
    }
}

@Composable
private fun MeSwitchRow(title: String, subtitle: String?, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, color = MeTextDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 16.5.sp)
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(subtitle, color = MeTextMuted, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureWhite,
                checkedTrackColor = MeYellow,
                uncheckedThumbColor = PureWhite,
                uncheckedTrackColor = Color(0xFFE5E7EB)
            )
        )
    }
}

@Composable
private fun MeYellowRadio(selected: Boolean) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .border(2.dp, if (selected) MeYellow else Color(0xFFD1D5DB), CircleShape)
            .background(if (selected) MeYellow else Color.Transparent)
    )
}
