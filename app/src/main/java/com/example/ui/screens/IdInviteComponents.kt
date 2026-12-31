package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MeetingRoom
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily

private val OnlineDotGreen = Color(0xFF22C55E)
private val OfflineDotGray = Color(0xFF9CA3AF)

/**
 * Compact top ID pill with Copy button for both Light (Lobby/Profile) and Dark (Room) headers.
 */
@Composable
fun TopUserIdCopyBadge(
    userId: String,
    darkSurface: Boolean = false,
    testTagPrefix: String = "top_user_id",
    onCopied: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val cleanId = userId.ifBlank { OWNER_USER_ID }
    val bgColor = if (darkSurface) Color.Black.copy(alpha = 0.56f) else Color(0xFFF3F4F6)
    val borderColor = if (darkSurface) ClubYellow.copy(alpha = 0.65f) else Color(0xFFD5D9E4)
    val textColor = if (darkSurface) PureWhite else Color(0xFF141824)
    val accentColor = if (darkSurface) ClubYellow else Color(0xFF0A1A8A)

    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(50.dp))
            .clickable {
                clipboard.setText(AnnotatedString(cleanId))
                onCopied("ID $cleanId copy ho gayi!")
            }
            .padding(start = 10.dp, end = 8.dp, top = 5.dp, bottom = 5.dp)
            .testTag("${testTagPrefix}_copy_btn"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = "ID: $cleanId",
            color = textColor,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.5.sp,
            maxLines = 1,
            softWrap = false
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50.dp))
                .background(accentColor.copy(alpha = if (darkSurface) 0.22f else 0.12f))
                .padding(horizontal = 6.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Copy ID $cleanId",
                    tint = accentColor,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "Copy",
                    color = accentColor,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

/**
 * Floating Accept / Reject Room Invite Request card shown when a request is sent to an ID.
 */
@Composable
fun RoomInviteRequestPopup(
    request: RoomInviteRequest,
    isHindi: Boolean,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fontFamily = brandFontFamily(isHindi)
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF131B36),
            tonalElevation = 10.dp,
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .border(1.5.dp, ClubYellow.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
                .testTag("room_invite_request_popup")
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFF59E0B), Color(0xFFFACC15))
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isHindi) "रूम आमंत्रण अनुरोध" else "ROOM INVITE REQUEST",
                        color = Color(0xFF1E1B4B),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(54.dp)) {
                        ProfileImage(
                            path = request.toAvatarPath,
                            fallbackRes = request.toAvatarRes,
                            contentDescription = request.toUserName,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .border(2.dp, ClubYellow, CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(if (request.toIsOnline) OnlineDotGreen else OfflineDotGray)
                                .border(2.dp, Color(0xFF131B36), CircleShape)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = request.toUserName,
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "ID: ${request.toUserId} • ${if (request.toIsOnline) "Online" else "Offline"}",
                            color = ClubYellow,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                Text(
                    text = if (isHindi) {
                        "${request.fromUserName} (ID: ${request.fromUserId}) ने \"${request.roomTitle}\" रूम की सीट पर बुलाया है।"
                    } else {
                        "${request.fromUserName} (ID: ${request.fromUserId}) ne \"${request.roomTitle}\" room me bulaya hai."
                    },
                    color = PureWhite.copy(alpha = 0.90f),
                    fontFamily = fontFamily,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onReject,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDC2626),
                            contentColor = PureWhite
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("invite_request_reject_btn")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Reject", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                    }
                    Button(
                        onClick = onAccept,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF16A34A),
                            contentColor = PureWhite
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("invite_request_accept_btn")
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Accept", fontWeight = FontWeight.Black, fontSize = 13.5.sp)
                    }
                }
            }
        }
    }
}

/**
 * Reusable Saved Permanent Friend row with Online/Offline status, one-tap Room Invite (no ID re-entry),
 * and explicit Delete button.
 */
@Composable
fun SavedFriendRowCard(
    friend: SavedFriendEntry,
    inviteLabel: String = "Invite",
    onInviteClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onInviteClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("saved_friend_row_${friend.userId}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(50.dp)) {
            ProfileImage(
                path = friend.avatarPath,
                fallbackRes = friend.avatarRes,
                contentDescription = friend.name,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, if (friend.isOnline) OnlineDotGreen else Color(0xFFD1D5DB), CircleShape)
            )
            Box(
                modifier = Modifier
                    .size(13.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(if (friend.isOnline) OnlineDotGreen else OfflineDotGray)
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
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "ID: ${friend.userId}",
                    color = Color(0xFF4B5563),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(if (friend.isOnline) Color(0xFFDCFCE7) else Color(0xFFF3F4F6))
                        .padding(horizontal = 7.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = if (friend.isOnline) "● Online" else "● Offline",
                        color = if (friend.isOnline) Color(0xFF15803D) else Color(0xFF6B7280),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(50.dp))
                .background(Color(0xFF16A34A))
                .clickable(onClick = onInviteClick)
                .padding(horizontal = 13.dp, vertical = 7.dp)
                .testTag("saved_friend_invite_${friend.userId}"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = inviteLabel,
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }

        IconButton(
            onClick = onDeleteClick,
            modifier = Modifier.testTag("saved_friend_delete_${friend.userId}")
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Delete friend ${friend.name}",
                tint = Color(0xFFDC2626),
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

/**
 * Full "My Friends" modal sheet opened from Lobby / Me / Messages.
 * Displays permanently saved friends with Online/Offline status, one-tap Room Invite, and Delete.
 */
@Composable
fun MyFriendsModalSheet(
    myUserId: String,
    friends: List<SavedFriendEntry>,
    isHindi: Boolean,
    onDismiss: () -> Unit,
    onInviteFriendToRoom: (SavedFriendEntry) -> Unit,
    onDeleteFriend: (SavedFriendEntry) -> Unit,
    onCopiedId: (String) -> Unit
) {
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val fontFamily = brandFontFamily(isHindi)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(94f)
            .background(Color.Black.copy(alpha = 0.50f))
            .clickable(onClick = onDismiss)
            .testTag("my_friends_modal_sheet"),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            color = PureWhite,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = bottomInset + 14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.People,
                            contentDescription = null,
                            tint = Color(0xFF0A1A8A),
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = "My Friends (${friends.size})",
                                color = Color(0xFF141824),
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 17.sp
                            )
                            Text(
                                text = if (isHindi) "Friend par tap karein aur seedha Room Invite bhejein" else "Tap any Friend to send Room Invite directly",
                                color = Color(0xFF6B7280),
                                fontFamily = fontFamily,
                                fontSize = 11.sp
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("my_friends_close_btn")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color(0xFF6B7280))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TopUserIdCopyBadge(
                        userId = myUserId,
                        darkSurface = false,
                        testTagPrefix = "my_friends_user_id",
                        onCopied = onCopiedId
                    )
                    val onlineCount = friends.count { it.isOnline }
                    Text(
                        text = "$onlineCount Online • ${friends.size - onlineCount} Offline",
                        color = Color(0xFF15803D),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Color(0xFFF3F4F6))

                if (friends.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonAdd,
                            contentDescription = null,
                            tint = Color(0xFF9CA3AF),
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = if (isHindi) "Abhi My Friends khali hai" else "No saved friends yet",
                            color = Color(0xFF1F2937),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (isHindi) {
                                "Kisi bhi Room me Invite dabakar dusre ki ID Number dalo. Accept hote hi wo hamesha ke liye yahan save ho jayega."
                            } else {
                                "Room me Invite dabakar ID Number dalo. Accept hote hi wo hamesha ke liye My Friends me save ho jayega."
                            },
                            color = Color(0xFF6B7280),
                            fontFamily = fontFamily,
                            fontSize = 12.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp)
                            .testTag("my_friends_saved_list"),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(friends, key = { it.userId }) { friend ->
                            SavedFriendRowCard(
                                friend = friend,
                                inviteLabel = "Room Invite",
                                onInviteClick = { onInviteFriendToRoom(friend) },
                                onDeleteClick = { onDeleteFriend(friend) }
                            )
                            HorizontalDivider(
                                color = Color(0xFFF3F4F6),
                                modifier = Modifier.padding(start = 78.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
