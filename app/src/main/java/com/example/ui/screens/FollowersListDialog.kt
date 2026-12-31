package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlin.math.abs

/**
 * Interactive Followers / Following modal list shared by Main Profile & Room Profile sheet.
 * Tapping "Follow" toggles to "Following" and persists via [UserProfileStore].
 */
@Composable
fun FollowersListDialog(
    initialTab: Int = 0, // 0 = Followers, 1 = Following
    isHindi: Boolean = false,
    extraUserName: String? = null,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val profile by UserProfileStore.observe(context).collectAsState()
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }

    val directoryMembers = remember(profile.followedUsers, extraUserName) {
        val base = DEFAULT_CLUB_DIRECTORY.toMutableList()
        val extraCandidates = buildList {
            if (!extraUserName.isNullOrBlank()) add(extraUserName)
            addAll(profile.followedUsers)
        }
        extraCandidates.forEach { name ->
            if (base.none { it.name.equals(name, ignoreCase = true) }) {
                val seed = abs(name.hashCode())
                val avatar = when (seed % 4) {
                    0 -> R.drawable.img_player_avatar_1797738287552
                    1 -> R.drawable.img_khwaish_avatar_1797768513415
                    2 -> R.drawable.family_radhe_krishna_avatar_1798135342608
                    else -> R.drawable.img_punjab_club_sher_hero
                }
                base.add(
                    SocialMember(
                        name = name,
                        userId = "${100000 + (seed % 899999)}",
                        avatarRes = avatar
                    )
                )
            }
        }
        base
    }

    val followingMembers = remember(directoryMembers, profile.followedUsers) {
        directoryMembers.filter { UserProfileStore.isFollowing(profile, it.name) }
    }

    val visibleList = if (activeTab == 0) DEFAULT_CLUB_FOLLOWERS else followingMembers

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PureWhite,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .heightIn(min = 320.dp, max = 500.dp)
                .testTag("followers_list_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header Tabs + Close Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(22.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FollowDialogTab(
                            title = if (isHindi) "फ़ॉलोअर्स (${DEFAULT_CLUB_FOLLOWERS.size})" else "Followers (${DEFAULT_CLUB_FOLLOWERS.size})",
                            selected = activeTab == 0,
                            testTag = "follow_tab_followers",
                            onClick = { activeTab = 0 }
                        )
                        FollowDialogTab(
                            title = if (isHindi) "फ़ॉलोइंग (${followingMembers.size})" else "Following (${followingMembers.size})",
                            selected = activeTab == 1,
                            testTag = "follow_tab_following",
                            onClick = { activeTab = 1 }
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("follow_dialog_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF6B7280)
                        )
                    }
                }

                HorizontalDivider(color = MeDivider, thickness = 1.dp)

                if (visibleList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isHindi) "अभी कोई नहीं है" else "No users yet",
                            color = MeTextMuted,
                            fontFamily = PoppinsFontFamily,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .padding(vertical = 6.dp)
                    ) {
                        items(visibleList, key = { "${activeTab}_${it.name}" }) { member ->
                            val isFollowing = UserProfileStore.isFollowing(profile, member.name)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProfileImage(
                                    path = null,
                                    fallbackRes = member.avatarRes,
                                    contentDescription = member.name,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .border(1.5.dp, Color(0xFFF3F4F6), CircleShape)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = member.name,
                                        color = MeTextDark,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "ID: ${member.userId}",
                                        color = MeTextMuted,
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 12.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(if (isFollowing) Color(0xFFF3F4F6) else MeYellow)
                                        .border(
                                            width = 1.dp,
                                            color = if (isFollowing) Color(0xFFE5E7EB) else MeGoldBorder,
                                            shape = RoundedCornerShape(50.dp)
                                        )
                                        .clickable {
                                            val nowFollowing = UserProfileStore.toggleFollowUser(context, member.name)
                                            onNotify(
                                                if (nowFollowing) "Following ${member.name}"
                                                else "Unfollowed ${member.name}"
                                            )
                                        }
                                        .padding(horizontal = 16.dp, vertical = 7.dp)
                                        .testTag("follow_toggle_${member.name.lowercase().replace(' ', '_')}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isFollowing) "Following" else "Follow",
                                        color = if (isFollowing) Color(0xFF6B7280) else MeTextDark,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FollowDialogTab(
    title: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
            .testTag(testTag)
    ) {
        Text(
            text = title,
            color = if (selected) MeTextDark else MeTextMuted,
            fontFamily = PoppinsFontFamily,
            fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (selected) MeYellow else Color.Transparent)
        )
    }
}
