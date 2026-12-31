package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay

data class CreatorReel(
    val id: String,
    val authorUserId: String,
    val creatorName: String,
    val caption: String,
    val captionHindi: String,
    val timeAgo: String,
    val timeAgoHindi: String,
    val videoRes: Int,
    val avatarRes: Int,
    val baseLikesLabel: String,
    val likedLabel: String,
    val commentCount: Int,
    val isVideo: Boolean = false,
    val collageRes: List<Int> = emptyList(),
    val showAuthorHeaderOnSquare: Boolean = true
)

private val FeedBg = Color(0xFFFFFFFF)
private val FeedDivider = Color(0xFFF0F1F5)
private val FeedTextPrimary = Color(0xFF141824)
private val HagoBlue = Color(0xFF1A8CFF)
private val HagoYellow = Color(0xFFFFC400)

/**
 * Khoj / Discover Hub with 4 completely distinct top tabs:
 * 0 = Following (Sirf follow kiye hue logon ki post)
 * 1 = Varg      (Sirf category aur category rooms — koi social post nahi)
 * 2 = Dost      (Sirf Doston ki post)
 * 3 = Post      (Sabhi ID ki post, naam aur photo ke saath; kisi ID par tap -> sirf usi ID ki post)
 */
@Composable
fun FollowingScreen(
    isHindi: Boolean,
    followedIds: Set<String>,
    onToggleFollow: (String) -> Unit,
    onOpenCreatePost: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    // 0 = Following, 1 = Varg, 2 = Dost, 3 = Post
    var activeSubTab by remember { mutableIntStateOf(0) }
    var toastMsg by remember { mutableStateOf<String?>(null) }
    var showNotifications by remember { mutableStateOf(false) }
    var showCreatePostDialog by remember { mutableStateOf(false) }
    var selectedMemberProfile by remember { mutableStateOf<ClubMemberIdentity?>(null) }

    val allPosts by ClubPostsStore.observe(context).collectAsState()
    val likedPosts = remember(allPosts) {
        allPosts.filter { it.isLiked }.map { p ->
            CreatorReel(
                id = p.id.toString(),
                authorUserId = p.authorUserId,
                creatorName = p.authorName,
                caption = p.caption,
                captionHindi = p.caption,
                timeAgo = p.timestampLabel,
                timeAgoHindi = p.timestampLabel,
                videoRes = p.authorAvatarRes,
                avatarRes = p.authorAvatarRes,
                baseLikesLabel = "${p.likes}",
                likedLabel = "${p.likes}",
                commentCount = p.comments.size,
                isVideo = p.isVideo
            )
        }
    }

    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            delay(2000L)
            toastMsg = null
        }
    }

    if (showNotifications) {
        LikedPostsScreen(
            likedPosts = likedPosts,
            isHindi = isHindi,
            onUnlike = { postId ->
                postId.toLongOrNull()?.let { ClubPostsStore.toggleLike(context, it) }
            },
            onBack = { showNotifications = false },
            modifier = modifier
        )
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(FeedBg)
            .testTag("following_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top 4-tab bar: Following | Varg | Dost | Post + Bell
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FeedBg)
                    .padding(top = topInset + 8.dp, bottom = 6.dp, start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val tabs = listOf(
                        Triple(0, "Following", "tab_following"),
                        Triple(1, "Varg", "tab_square"),
                        Triple(2, "Dost", "tab_friends"),
                        Triple(3, "Post", "tab_post")
                    )
                    tabs.forEach { (idx, label, tag) ->
                        val isSelected = activeSubTab == idx
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { activeSubTab = idx }
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                .testTag(tag)
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) HagoYellow else FeedTextPrimary,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                fontSize = if (isSelected) 16.sp else 14.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(if (idx == 0) 48.dp else 34.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(if (isSelected) HagoYellow else Color.Transparent)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { showNotifications = true },
                    modifier = Modifier.testTag("following_bell_button")
                ) {
                    if (likedPosts.isNotEmpty()) {
                        BadgedBox(
                            badge = {
                                Badge(containerColor = HagoBlue) {
                                    Text(
                                        text = "${likedPosts.size}",
                                        color = PureWhite,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Liked posts",
                                tint = FeedTextPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = "Liked posts",
                            tint = FeedTextPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = FeedDivider, thickness = 1.dp)

            when (activeSubTab) {
                0 -> KhojFollowingPostsSection(
                    isHindi = isHindi,
                    followedCreatorIds = followedIds,
                    onToggleFollowId = onToggleFollow,
                    onOpenMemberProfile = { identity -> selectedMemberProfile = identity },
                    onNotify = { msg -> toastMsg = msg },
                    modifier = Modifier.weight(1f)
                )
                1 -> KhojVargCategoriesSection(
                    isHindi = isHindi,
                    onOpenMemberProfile = { identity -> selectedMemberProfile = identity },
                    onNotify = { msg -> toastMsg = msg },
                    modifier = Modifier.weight(1f)
                )
                2 -> KhojDostPostsSection(
                    isHindi = isHindi,
                    onOpenMemberProfile = { identity -> selectedMemberProfile = identity },
                    onNotify = { msg -> toastMsg = msg },
                    modifier = Modifier.weight(1f)
                )
                else -> KhojPostFeedSection(
                    isHindi = isHindi,
                    onOpenMemberProfile = { identity -> selectedMemberProfile = identity },
                    onOpenCreatePost = { showCreatePostDialog = true },
                    onNotify = { msg -> toastMsg = msg },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Camera post FAB strictly on the "Post" (All IDs) page
        if (activeSubTab == 3) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 18.dp)
                    .minimumInteractiveComponentSize()
                    .shadow(6.dp, RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp))
                    .clip(RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp))
                    .background(HagoBlue)
                    .clickable { showCreatePostDialog = true }
                    .padding(start = 18.dp, end = 20.dp, top = 12.dp, bottom = 12.dp)
                    .testTag("following_camera_fab"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoCamera,
                    contentDescription = if (isHindi) "नई पोस्ट डालें" else "Create post",
                    tint = PureWhite,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        if (showCreatePostDialog) {
            CreateClubPostDialog(
                isHindi = isHindi,
                onDismiss = { showCreatePostDialog = false },
                onPosted = { identity ->
                    showCreatePostDialog = false
                    activeSubTab = 3
                    toastMsg = "${identity.name} (ID:${identity.userId}) ki post lag gayi!"
                }
            )
        }

        val memberToShow = selectedMemberProfile
        if (memberToShow != null) {
            ClubMemberProfileDialog(
                member = memberToShow,
                isHindi = isHindi,
                onDismiss = { selectedMemberProfile = null }
            )
        }

        AnimatedVisibility(
            visible = toastMsg != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = topInset + 58.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFF1A237E).copy(alpha = 0.94f))
                    .border(1.5.dp, ClubYellow, RoundedCornerShape(50.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = toastMsg.orEmpty(),
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}
