package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily
import kotlin.math.abs

data class SeatProfileTarget(
    val seatNumber: Int?, // null if opened from chat/user list
    val userName: String,
    val avatarRes: Int,
    val isSeatLocked: Boolean = false,
    val isMuted: Boolean = false,
    val isAdmin: Boolean = false,
    val isHost: Boolean = false,
    val userId: String? = null
)

/**
 * Room DP Bottom Profile Sheet matching the user's video (00:06):
 * - Overlapping circular DP with soft glowing wing ring
 * - Display name + Role badge • Gender/Age • Location
 * - Followers | Followed row
 * - 3 pastel stat cards: VIP level | Contribution | Charisma
 * - Gift Wall (0/3306) row with gift previews
 * - Medals (Already activated 0 medals) row with medal badges
 * - Big yellow-orange SEND GIFT pill button
 * - Bottom bar:
 *   - For self: Edit Profile (opens full EditProfileScreen!) + Leave Seat
 *   - For other users: Leave & Lock | Leave Seat | Remove/Make Admin | Turn Off/Mute (+ @ & manage icons)
 */
@Composable
fun UserSeatProfileSheet(
    target: SeatProfileTarget,
    isHindi: Boolean,
    currentUserName: String = "P R Saini",
    onDismiss: () -> Unit,
    onMentionInChat: (String) -> Unit = {},
    onOpenChat: (SeatProfileTarget) -> Unit = {},
    onOpenGiftForUser: (SeatProfileTarget) -> Unit = {},
    onOpenSeatHitForUser: (SeatProfileTarget) -> Unit = {},
    onLeaveAndLock: (SeatProfileTarget) -> Unit = {},
    onLeaveSeat: (SeatProfileTarget) -> Unit = {},
    onToggleAdmin: (SeatProfileTarget) -> Unit = {},
    onToggleMute: (SeatProfileTarget) -> Unit = {},
    onMuteDuration: (SeatProfileTarget, String) -> Unit = { _, _ -> },
    onBlockUser: (SeatProfileTarget) -> Unit = {},
    onReportUser: (SeatProfileTarget, String) -> Unit = { _, _ -> },
    onEditProfile: () -> Unit = {},
    onViewFullProfile: () -> Unit = onEditProfile
) {
    val context = LocalContext.current
    val fontFamily = brandFontFamily(isHindi)
    val savedProfile by UserProfileStore.observe(context).collectAsState()
    val allClubPosts by ClubPostsStore.observe(context).collectAsState()
    var showUserSettings by remember(target.userName) { mutableStateOf(false) }
    var followersDialogTab by remember(target.userName) { mutableStateOf<Int?>(null) }
    var showMemberPostsDialog by remember(target.userName) { mutableStateOf(false) }

    val isSelf = UserProfileStore.isSelfUser(target.userName, currentUserName, savedProfile.nickname)
    val displayName = if (isSelf) savedProfile.nickname.ifBlank { target.userName } else target.userName
    val displayAvatarPath = if (isSelf) savedProfile.avatarPath else null
    val displayAvatarRes = if (isSelf) savedProfile.avatarRes else target.avatarRes
    val memberIdentity = remember(displayName, isSelf, savedProfile, target.userId) {
        if (isSelf) {
            ClubMemberIdentity(
                userId = savedProfile.userId.ifBlank { OWNER_USER_ID },
                name = displayName,
                avatarPath = savedProfile.avatarPath,
                avatarRes = savedProfile.avatarRes
            )
        } else {
            val base = ClubPostsStore.resolveIdentity(context, displayName, displayName, displayAvatarRes)
            if (!target.userId.isNullOrBlank()) base.copy(userId = target.userId) else base
        }
    }
    val memberOnlyPosts = remember(allClubPosts, memberIdentity.userId) {
        ClubPostsStore.postsForUser(allClubPosts, memberIdentity.userId)
    }
    val isFollowingTarget = !isSelf && UserProfileStore.isFollowing(savedProfile, displayName)

    val seed = remember(displayName) { abs(displayName.hashCode()) }
    val vipNum = if (isSelf) 0 else (seed % 5) + 1
    val contribution = if (isSelf) 0 else 180 + (seed % 650)
    val charisma = if (isSelf) 0 else 220 + (seed % 700)
    val baseOtherFollowers = 18 + (seed % 210)
    val followersCount = if (isSelf) savedProfile.followersCount else baseOtherFollowers + (if (isFollowingTarget) 1 else 0)
    val followedCount = if (isSelf) savedProfile.followedCount else 10 + (seed % 95)
    val giftWallCount = if (isSelf) 0 else 12 + (seed % 180)
    val age = if (isSelf) UserProfileStore.computeAge(savedProfile.birthday) else 20 + (seed % 10)
    val isFemale = if (isSelf) savedProfile.gender.equals("Female", ignoreCase = true) else (seed % 2 == 0)
    val locationLabel = if (isSelf) savedProfile.hometown.ifBlank { "Mars" } else "Punjab"

    BackHandler(enabled = !showUserSettings && followersDialogTab == null && !showMemberPostsDialog, onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(85f)
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(onClick = onDismiss)
            .testTag("user_seat_profile_sheet"),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {}
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = PureWhite,
                tonalElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 52.dp)
                    .navigationBarsPadding()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top bar inside card: only for other users show @ and manage icons
                        if (!isSelf) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFF3F4F6))
                                        .clickable { showUserSettings = true }
                                        .testTag("profile_btn_manage"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ManageAccounts,
                                        contentDescription = "User Settings",
                                        tint = Color(0xFF4B5563),
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFF3F4F6))
                                        .clickable { onMentionInChat("@$displayName ") }
                                        .testTag("profile_btn_mention"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AlternateEmail,
                                        contentDescription = "Mention in chat",
                                        tint = Color(0xFF4B5563),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        } else {
                            Spacer(modifier = Modifier.height(52.dp))
                        }

                        // Name (tapping self name opens full Main Profile like video 00:03 -> 00:11)
                        Text(
                            text = displayName,
                            color = Color(0xFF1F2430),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 19.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .clickable(enabled = isSelf) { onViewFullProfile() }
                                .testTag("seat_profile_name")
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        // Subtitle row: Role • Age/Gender • Location matching video 00:06
                        val roleLabel = when {
                            target.isHost -> "Channel Host"
                            target.isAdmin -> "Admin"
                            else -> "Member"
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFA855F7)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WorkspacePremium,
                                        contentDescription = null,
                                        tint = PureWhite,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = roleLabel,
                                    color = Color(0xFF4B5563),
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 12.sp
                                )
                            }
                            Text("•", color = Color(0xFFD1D5DB))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isFemale) Icons.Rounded.Female else Icons.Rounded.Male,
                                    contentDescription = null,
                                    tint = if (isFemale) Color(0xFFEC4899) else Color(0xFF0284C7),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "$age",
                                    color = Color(0xFF4B5563),
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 12.sp
                                )
                            }
                            Text("•", color = Color(0xFFD1D5DB))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = Color(0xFFF97316),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = locationLabel,
                                    color = Color(0xFF4B5563),
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Clickable Followers | Followed row opening FollowersListDialog
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { followersDialogTab = 0 }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                    .testTag("seat_profile_followers_btn")
                            ) {
                                Text(
                                    text = "$followersCount Followers",
                                    color = Color(0xFF374151),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "Open followers list",
                                    tint = Color(0xFF9CA3AF),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(14.dp)
                                    .background(Color(0xFFE5E7EB))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { followersDialogTab = 1 }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                    .testTag("seat_profile_followed_btn")
                            ) {
                                Text(
                                    text = "$followedCount Followed",
                                    color = Color(0xFF374151),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "Open following list",
                                    tint = Color(0xFF9CA3AF),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // 3 Pastel Stat Cards: VIP level | Contribution | Charisma (video 00:06)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SeatProfileMiniCard(
                                bgColor = Color(0xFFF3F4F8),
                                icon = Icons.Rounded.Shield,
                                iconColor = Color(0xFF94A3B8),
                                label = "VIP level",
                                value = "vip.$vipNum",
                                valueColor = Color(0xFF6B7280),
                                modifier = Modifier.weight(1f)
                            )
                            SeatProfileMiniCard(
                                bgColor = Color(0xFFECFDF5),
                                icon = Icons.Rounded.WorkspacePremium,
                                iconColor = Color(0xFF22C55E),
                                label = "Contribute",
                                value = "$contribution",
                                valueColor = Color(0xFF15803D),
                                modifier = Modifier.weight(1f)
                            )
                            SeatProfileMiniCard(
                                bgColor = Color(0xFFFFFBEB),
                                icon = Icons.Rounded.Star,
                                iconColor = Color(0xFFF59E0B),
                                label = "Charisma",
                                value = "$charisma",
                                valueColor = Color(0xFFD97706),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Gift Wall Row matching video 00:06
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenGiftForUser(target) }
                                .padding(vertical = 8.dp, horizontal = 2.dp)
                                .testTag("seat_profile_gift_wall"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Gift Wall",
                                    color = Color(0xFF1F2430),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "($giftWallCount/3306)",
                                    color = Color(0xFF9CA3AF),
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 11.5.sp
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MiniGiftBadge(color = Color(0xFFFECDD3), iconTint = Color(0xFFE11D48), icon = Icons.Rounded.CardGiftcard)
                                MiniGiftBadge(color = Color(0xFFFDE68A), iconTint = Color(0xFFD97706), icon = Icons.Rounded.Cake)
                                MiniGiftBadge(color = Color(0xFFFBCFE8), iconTint = Color(0xFFDB2777), icon = Icons.Rounded.Star)
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color(0xFF9CA3AF),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        HorizontalDivider(color = Color(0xFFF3F4F6), thickness = 1.dp)

                        // Medals Row matching video 00:06
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 2.dp)
                                .testTag("seat_profile_medals"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Medals",
                                    color = Color(0xFF1F2430),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Already activated 0 medals",
                                    color = Color(0xFF9CA3AF),
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 11.5.sp
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                repeat(3) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFF3F4F6))
                                            .border(1.dp, Color(0xFFE5E7EB), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MilitaryTech,
                                            contentDescription = null,
                                            tint = Color(0xFFB0B6C2),
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color(0xFF9CA3AF),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        HorizontalDivider(color = Color(0xFFF3F4F6), thickness = 1.dp)

                        // ID-isolated Posts row: strictly shows ONLY this ID's posts
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showMemberPostsDialog = true }
                                .padding(vertical = 10.dp, horizontal = 2.dp)
                                .testTag("seat_profile_posts_row"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Posts (${memberOnlyPosts.size})",
                                    color = Color(0xFF1F2430),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "ID: ${memberIdentity.userId} ki sabhi posts dekhein",
                                    color = Color(0xFF9CA3AF),
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 11.5.sp
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "View posts",
                                tint = Color(0xFF9CA3AF),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Action CTA row: Follow + Yellow-Orange SEND GIFT (or full-width SEND GIFT for self)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!isSelf) {
                                Box(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(if (isFollowingTarget) Color(0xFFF3F4F6) else Color(0xFF1D9BF0))
                                        .border(
                                            width = 1.dp,
                                            color = if (isFollowingTarget) Color(0xFFE5E7EB) else Color(0xFF1D9BF0),
                                            shape = RoundedCornerShape(50.dp)
                                        )
                                        .clickable {
                                            UserProfileStore.toggleFollowUser(context, displayName)
                                        }
                                        .padding(horizontal = 20.dp)
                                        .testTag("profile_btn_follow"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (isFollowingTarget) Icons.Rounded.Check else Icons.Rounded.Add,
                                            contentDescription = if (isFollowingTarget) "Following" else "Follow",
                                            tint = if (isFollowingTarget) Color(0xFF4B5563) else PureWhite,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = if (isFollowingTarget) "Following" else "Follow",
                                            color = if (isFollowingTarget) Color(0xFF4B5563) else PureWhite,
                                            fontFamily = PoppinsFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFFFFD600), Color(0xFFFF9800))
                                        )
                                    )
                                    .clickable { onOpenGiftForUser(target) }
                                    .testTag("profile_btn_send_gift"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.CardGiftcard,
                                        contentDescription = null,
                                        tint = PureWhite,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "SEND GIFT",
                                        color = PureWhite,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp,
                                        letterSpacing = 0.5.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Bottom Action Bar
                    HorizontalDivider(color = Color(0xFFE5E7EB), thickness = 1.dp)

                    if (isSelf) {
                        // Self: Leave | Turn Off (matches video 00:04-00:07) + Edit Profile
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFAFAFA))
                                .padding(vertical = 8.dp, horizontal = 8.dp)
                                .testTag("profile_self_bottom_bar"),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            SeatProfileActionBtn(
                                icon = Icons.AutoMirrored.Rounded.ExitToApp,
                                label = "Leave",
                                tint = Color(0xFF374151),
                                testTag = "profile_opt_leave",
                                onClick = { onLeaveSeat(target) },
                                modifier = Modifier.weight(1f)
                            )
                            SeatProfileActionBtn(
                                icon = if (target.isMuted) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                                label = if (target.isMuted) "Unmute" else "Turn Off",
                                tint = if (target.isMuted) Color(0xFFDC2626) else Color(0xFF374151),
                                testTag = "profile_opt_toggle_mute",
                                onClick = { onToggleMute(target) },
                                modifier = Modifier.weight(1f)
                            )
                            SeatProfileActionBtn(
                                icon = Icons.Rounded.Edit,
                                label = if (isHindi) "प्रोफाइल बदलें" else "Edit Profile",
                                tint = Color(0xFF1F2430),
                                testTag = "profile_btn_edit_profile",
                                onClick = { onEditProfile() },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        // Other users: Full options bar matching app functionality
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFAFAFA))
                                .padding(vertical = 8.dp, horizontal = 4.dp)
                                .testTag("profile_bottom_4_options"),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            SeatProfileActionBtn(
                                icon = Icons.Rounded.ChatBubble,
                                label = "Chat",
                                tint = Color(0xFF374151),
                                testTag = "profile_btn_chat",
                                onClick = { onOpenChat(target) },
                                modifier = Modifier.weight(1f)
                            )
                            SeatProfileActionBtn(
                                icon = if (target.isSeatLocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                label = if (target.isSeatLocked) "Unlock" else "Lock",
                                tint = Color(0xFF374151),
                                testTag = "profile_opt_leave_lock",
                                onClick = { onLeaveAndLock(target) },
                                modifier = Modifier.weight(1f)
                            )
                            SeatProfileActionBtn(
                                icon = if (target.isAdmin) Icons.Rounded.PersonOff else Icons.Rounded.PersonAdd,
                                label = if (target.isAdmin) "Remove Admin" else "Make Admin",
                                tint = if (target.isAdmin) Color(0xFFD97706) else Color(0xFF374151),
                                testTag = "profile_opt_toggle_admin",
                                onClick = { onToggleAdmin(target) },
                                modifier = Modifier.weight(1f)
                            )
                            SeatProfileActionBtn(
                                icon = if (target.isMuted) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                                label = if (target.isMuted) "Unmute" else "Turn Off",
                                tint = if (target.isMuted) Color(0xFFDC2626) else Color(0xFF374151),
                                testTag = "profile_opt_toggle_mute",
                                onClick = { onToggleMute(target) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Overlapping Circular DP with Soft Wing Frame (tapping opens full Main Profile like video 00:03 -> 00:11)
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .size(110.dp)
                    .clickable {
                        if (isSelf) onViewFullProfile()
                    }
                    .testTag("seat_profile_avatar_tap"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val leftWing = Path().apply {
                        moveTo(cx - 38f, cy + 22f)
                        cubicTo(cx - 88f, cy + 10f, cx - 102f, cy - 30f, cx - 60f, cy - 60f)
                        cubicTo(cx - 46f, cy - 26f, cx - 42f, cy - 8f, cx - 38f, cy + 22f)
                    }
                    drawPath(leftWing, color = Color(0xFFFDE68A).copy(alpha = 0.7f))
                    drawPath(leftWing, color = Color(0xFFD97706).copy(alpha = 0.85f), style = Stroke(2.5f, cap = StrokeCap.Round))
                    val rightWing = Path().apply {
                        moveTo(cx + 38f, cy + 22f)
                        cubicTo(cx + 88f, cy + 10f, cx + 102f, cy - 30f, cx + 60f, cy - 60f)
                        cubicTo(cx + 46f, cy - 26f, cx + 42f, cy - 8f, cx + 38f, cy + 22f)
                    }
                    drawPath(rightWing, color = Color(0xFFFDE68A).copy(alpha = 0.7f))
                    drawPath(rightWing, color = Color(0xFFD97706).copy(alpha = 0.85f), style = Stroke(2.5f, cap = StrokeCap.Round))
                }
                ProfileImage(
                    path = displayAvatarPath,
                    fallbackRes = displayAvatarRes,
                    contentDescription = displayName,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .border(3.dp, Color(0xFFF59E0B), CircleShape)
                        .border(1.5.dp, PureWhite, CircleShape)
                )
            }
        }
    }

    if (showUserSettings) {
        UserManageSettingsScreen(
            target = target,
            isHindi = isHindi,
            onBack = { showUserSettings = false },
            onToggleAdmin = onToggleAdmin,
            onMuteDuration = onMuteDuration,
            onConfirmBlock = { user ->
                showUserSettings = false
                onBlockUser(user)
            },
            onReport = { user, reason ->
                onReportUser(user, reason)
            }
        )
    }

    val currentFollowersTab = followersDialogTab
    if (currentFollowersTab != null) {
        FollowersListDialog(
            initialTab = currentFollowersTab,
            isHindi = isHindi,
            extraUserName = if (!isSelf) displayName else null,
            onDismiss = { followersDialogTab = null }
        )
    }

    if (showMemberPostsDialog) {
        ClubMemberProfileDialog(
            member = memberIdentity,
            isHindi = isHindi,
            onDismiss = { showMemberPostsDialog = false }
        )
    }
}

@Composable
private fun SeatProfileMiniCard(
    bgColor: Color,
    icon: ImageVector,
    iconColor: Color,
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Column {
            Text(
                text = label,
                color = Color(0xFF6B7280),
                fontSize = 9.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                color = valueColor,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 12.5.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MiniGiftBadge(color: Color, iconTint: Color, icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun SeatProfileActionBtn(
    icon: ImageVector,
    label: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 2.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            color = tint,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
