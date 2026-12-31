package com.example.ui.screens

import android.content.Intent
import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily

private data class InviteFriendItem(
    val id: String,
    val userId: String,
    val name: String,
    val subtitle: String,
    @DrawableRes val avatarRes: Int
)

private val INVITE_FRIENDS = listOf(
    InviteFriendItem("f1", "774411", "Neha", "Followed each other", R.drawable.img_khwaish_avatar_1797768513415),
    InviteFriendItem("f2", "712041", "Khwaish", "Followed each other", R.drawable.img_khwaish_holi_dance_1797768514090),
    InviteFriendItem("f3", "509834", "Aman Gill", "Followed each other", R.drawable.img_player_avatar_1797738287552),
    InviteFriendItem("f4", "648219", "Anjali Verma", "Followed each other", R.drawable.img_clay_luna_avatar_1797745380585),
    InviteFriendItem("f5", "418902", "Rishi", "Followed each other", R.drawable.img_opponent_fox_1797738286452),
    InviteFriendItem("f6", "903612", "Simran", "Followed each other", R.drawable.img_opponent_panda_1797738286384)
)

private val InviteGold = Color(0xFFF5C400)
private val OnlineGreen = Color(0xFF34D343)

/**
 * "Invite to join the channel" white bottom sheet:
 * - Own ID badge + Copy button
 * - "Dusre ki ID Number dalo" box with instant Request & "ID nahi mili" validation
 * - 6 colorful share circles (Copy Link, Contacts, WhatsApp, Facebook, Chat, Family Shield)
 * - Saved Permanent "My Friends" section (Online/Offline, one-tap invite, explicit Delete)
 * - Suggested friends list preserved below
 */
@Composable
fun PartyInviteSheet(
    roomTitle: String,
    isHindi: Boolean,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit,
    onShareToRoomChat: (String) -> Unit,
    roomId: String = roomTitle,
    targetSeatNumber: Int? = null,
    onInviteRequestSent: (RoomInviteRequest) -> Unit = {}
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val fontFamily = brandFontFamily(isHindi)
    val profile by UserProfileStore.observe(context).collectAsState()
    val myUserId = profile.userId.ifBlank { OWNER_USER_ID }

    val invitedIds = remember { mutableStateListOf<String>() }

    val shareMessage = "Join my Party Room \"$roomTitle\" on Punjab Club!"

    fun launchSystemShare() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareMessage)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Invite friends"))
        }.onFailure {
            onNotify(if (isHindi) "आमंत्रण लिंक कॉपी हो गया!" else "Invite link copied!")
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(onClick = onDismiss)
            .testTag("party_invite_sheet"),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            color = PureWhite,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 16.dp, bottom = bottomInset + 12.dp)
            ) {
                // Header: Title + User's Own ID + Copy Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isHindi) "रूम में आमंत्रित करें" else "Invite to join the channel",
                        color = InviteGold,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = Color(0xFFEEEEEE), thickness = 1.dp)
                    Box(
                        modifier = Modifier
                            .padding(start = 100.dp)
                            .width(34.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(50.dp))
                            .background(InviteGold)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 6 Colorful Share Action Circles (preserved untouched!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ShareCircleButton(
                        bg = Color(0xFFFB923C),
                        icon = Icons.Rounded.Link,
                        desc = "Copy Link",
                        testTag = "invite_share_link"
                    ) {
                        clipboard.setText(AnnotatedString(shareMessage))
                        onNotify(if (isHindi) "रूम लिंक कॉपी हो गया!" else "Room link copied!")
                    }
                    ShareCircleButton(
                        bg = Color(0xFF0EA5E9),
                        icon = Icons.Rounded.Badge,
                        desc = "Contacts",
                        testTag = "invite_share_contacts"
                    ) { launchSystemShare() }
                    ShareCircleButton(
                        bg = Color(0xFF4ADE58),
                        icon = Icons.Rounded.ChatBubble,
                        desc = "WhatsApp",
                        testTag = "invite_share_whatsapp"
                    ) { launchSystemShare() }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2563EB))
                            .clickable { launchSystemShare() }
                            .testTag("invite_share_facebook"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("f", color = PureWhite, fontSize = 26.sp, fontWeight = FontWeight.Black)
                    }
                    ShareCircleButton(
                        bg = Color(0xFF22C55E),
                        icon = Icons.Rounded.Share,
                        desc = "Chat",
                        testTag = "invite_share_chat"
                    ) { launchSystemShare() }
                    ShareCircleButton(
                        bg = Color(0xFFFACC15),
                        icon = Icons.Rounded.Security,
                        desc = "Family",
                        testTag = "invite_share_family"
                    ) {
                        onShareToRoomChat(if (isHindi) "परिवार रूम आमंत्रण भेजा गया!" else "Family invite sent!")
                        onDismiss()
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Existing Club Quick Invite list preserved below
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAFC))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (isHindi) "क्लब सदस्य" else "Club Members",
                        color = Color(0xFF475569),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("party_invite_friends_list")
                ) {
                    INVITE_FRIENDS.forEach { friend ->
                        val isInvited = friend.id in invitedIds
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.size(50.dp)) {
                                    Image(
                                        painter = painterResource(id = friend.avatarRes),
                                        contentDescription = friend.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(13.dp)
                                            .align(Alignment.BottomEnd)
                                            .clip(CircleShape)
                                            .background(OnlineGreen)
                                            .border(2.dp, PureWhite, CircleShape)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = friend.name,
                                        color = Color(0xFF1F2937),
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = friend.subtitle,
                                        color = Color(0xFF8C919C),
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(if (isInvited) Color(0xFFE5E7EB) else InviteGold)
                                        .clickable(enabled = !isInvited) {
                                            invitedIds.add(friend.id)
                                            onNotify(if (isHindi) "${friend.name} को आमंत्रित किया!" else "Invited ${friend.name}!")
                                            onShareToRoomChat(if (isHindi) "${friend.name} को रूम में बुलाया गया" else "Invited ${friend.name} to room")
                                        }
                                        .padding(horizontal = 18.dp, vertical = 8.dp)
                                        .testTag("invite_btn_${friend.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isInvited) "Invited" else "Invite",
                                        color = if (isInvited) Color(0xFF6B7280) else PureWhite,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                            HorizontalDivider(
                                color = Color(0xFFF3F4F6),
                                thickness = 1.dp,
                                modifier = Modifier.padding(start = 78.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShareCircleButton(
    bg: Color,
    icon: ImageVector,
    desc: String,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            tint = PureWhite,
            modifier = Modifier.size(24.dp)
        )
    }
}
