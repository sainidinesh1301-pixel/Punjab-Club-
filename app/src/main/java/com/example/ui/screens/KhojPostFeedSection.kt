package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily

private val PostFeedBg = Color(0xFFFFFFFF)
private val PostFeedDivider = Color(0xFFF0F1F5)
private val PostTextDark = Color(0xFF141824)
private val PostTextMuted = Color(0xFF6B7280)
private val PostBlue = Color(0xFF1A8CFF)
private val PostYellow = Color(0xFFFFC400)
private val PostYellowText = Color(0xFFE5A400)

/**
 * Khoj -> "Post" tab feed displaying posts across ALL Punjab Club IDs.
 * Every post strictly displays its author's avatar photo, display name, and ID badge (`ID: xxxxxx`),
 * and tapping the author opens their isolated profile showing ONLY that ID's posts.
 */
@Composable
fun KhojPostFeedSection(
    isHindi: Boolean,
    onOpenMemberProfile: (ClubMemberIdentity) -> Unit,
    onOpenCreatePost: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val fontFamily = brandFontFamily(isHindi)

    val allPosts by ClubPostsStore.observe(context).collectAsState()
    val profile by UserProfileStore.observe(context).collectAsState()
    val currentUserId = profile.userId.ifBlank { OWNER_USER_ID }

    var commentTargetPost by remember { mutableStateOf<ClubPostEntry?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(PostFeedBg)
            .testTag("khoj_post_feed_section")
    ) {
        // Header strip showing All-IDs feed count & quick "+ Post" action
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF8FAFC))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isHindi) "सभी ID की पोस्ट (${allPosts.size})" else "All IDs Posts (${allPosts.size})",
                    color = PostTextDark,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp
                )
                Text(
                    text = if (isHindi) "नाम व फ़ोटो पर टैप करके ID प्रोफ़ाइल देखें" else "Tap any name/photo to see only that ID's posts",
                    color = PostTextMuted,
                    fontFamily = fontFamily,
                    fontSize = 11.sp
                )
            }
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50.dp))
                    .background(PostBlue)
                    .clickable(onClick = onOpenCreatePost)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .testTag("khoj_post_create_btn"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isHindi) "नई पोस्ट" else "New Post",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    maxLines = 1
                )
            }
        }
        HorizontalDivider(color = PostFeedDivider, thickness = 1.dp)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("khoj_all_posts_list"),
            contentPadding = PaddingValues(top = 4.dp, bottom = 92.dp)
        ) {
            items(allPosts, key = { it.id }) { post ->
                KhojPostItemCard(
                    post = post,
                    profile = profile,
                    isHindi = isHindi,
                    badgeLabel = null,
                    badgeColor = PostYellow,
                    onOpenMemberProfile = onOpenMemberProfile,
                    onOpenComments = { commentTargetPost = it },
                    onNotify = onNotify
                )
                HorizontalDivider(color = PostFeedDivider, thickness = 1.dp)
            }
        }
    }

    val activeCommentPost = commentTargetPost?.let { target ->
        allPosts.firstOrNull { it.id == target.id }
    }
    if (activeCommentPost != null) {
        PostCommentsDialog(
            post = UserPostItem(
                id = activeCommentPost.id,
                text = activeCommentPost.caption,
                timestampLabel = activeCommentPost.timestampLabel,
                likes = activeCommentPost.likes,
                isLiked = activeCommentPost.isLiked,
                imagePath = activeCommentPost.imagePath,
                comments = activeCommentPost.comments
            ),
            isHindi = isHindi,
            onDismiss = { commentTargetPost = null },
            onSubmitComment = { txt ->
                ClubPostsStore.addComment(context, activeCommentPost.id, profile.nickname, txt)
                onNotify(if (isHindi) "कमेंट जुड़ गया!" else "Comment added!")
            }
        )
    }
}

@Composable
internal fun KhojPostItemCard(
    post: ClubPostEntry,
    profile: UserProfileData,
    isHindi: Boolean,
    badgeLabel: String? = null,
    badgeColor: Color = PostYellow,
    showFollowButton: Boolean = true,
    onOpenMemberProfile: (ClubMemberIdentity) -> Unit,
    onOpenComments: (ClubPostEntry) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val fontFamily = brandFontFamily(isHindi)
    val currentUserId = profile.userId.ifBlank { OWNER_USER_ID }

    val isSelfPost = post.authorUserId.trim() == currentUserId.trim()
    val shownName = if (isSelfPost) profile.nickname.ifBlank { post.authorName } else post.authorName
    val shownAvatarPath = if (isSelfPost) profile.avatarPath else post.authorAvatarPath
    val shownAvatarRes = if (isSelfPost) profile.avatarRes else post.authorAvatarRes
    val isFollowing = !isSelfPost && UserProfileStore.isFollowing(profile, shownName)

    val memberIdentity = ClubMemberIdentity(
        userId = post.authorUserId,
        name = shownName,
        avatarPath = shownAvatarPath,
        avatarRes = shownAvatarRes
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PostFeedBg)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("khoj_post_card_${post.authorUserId}_${post.id}")
    ) {
        // Author header: DP photo + Name + ID badge (clickable -> that ID's isolated Profile)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onOpenMemberProfile(memberIdentity) }
                    .padding(vertical = 2.dp)
                    .testTag("khoj_post_author_${post.authorUserId}_${post.id}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileImage(
                    path = shownAvatarPath,
                    fallbackRes = shownAvatarRes,
                    contentDescription = "$shownName avatar",
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, badgeColor, CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = shownName,
                            color = PostTextDark,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (!badgeLabel.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(badgeColor.copy(alpha = 0.14f))
                                    .padding(horizontal = 7.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = badgeLabel,
                                    color = badgeColor,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFEEF2FF))
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "ID: ${post.authorUserId}",
                                color = Color(0xFF4338CA),
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            )
                        }
                        Text(
                            text = post.timestampLabel,
                            color = PostTextMuted,
                            fontFamily = fontFamily,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            if (isSelfPost) {
                IconButton(
                    onClick = {
                        ClubPostsStore.deletePost(context, post.id)
                        onNotify(if (isHindi) "पोस्ट हट गई" else "Post deleted")
                    },
                    modifier = Modifier.testTag("khoj_post_delete_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete post",
                        tint = PostTextMuted
                    )
                }
            } else if (showFollowButton) {
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50.dp))
                        .background(if (isFollowing) Color(0xFFF3F4F8) else PureWhite)
                        .border(
                            width = 1.5.dp,
                            color = if (isFollowing) Color(0xFFD5D9E4) else PostYellow,
                            shape = RoundedCornerShape(50.dp)
                        )
                        .clickable {
                            val nowFollowing = UserProfileStore.toggleFollowUser(context, shownName)
                            onNotify(
                                if (nowFollowing) "$shownName ko Follow kar liya!"
                                else "$shownName ko Unfollow kiya"
                            )
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("khoj_post_follow_${post.authorUserId}_${post.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (isFollowing) Icons.Rounded.Check else Icons.Rounded.PersonAdd,
                        contentDescription = null,
                        tint = if (isFollowing) PostTextMuted else PostYellowText,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (isFollowing) "Following" else "Follow",
                        color = if (isFollowing) PostTextMuted else PostYellowText,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Post Photo
        if (!post.imagePath.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            ProfileImage(
                path = post.imagePath,
                fallbackRes = shownAvatarRes,
                contentDescription = "$shownName post photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 210.dp, max = 330.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF3F4F6))
                    .clickable { onOpenMemberProfile(memberIdentity) }
                    .testTag("khoj_post_image_${post.id}")
            )
        }

        // Caption
        if (post.caption.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = post.caption,
                color = PostTextDark,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }

        // Actions: Like, Comment, Share
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50.dp))
                    .clickable {
                        ClubPostsStore.toggleLike(context, post.id)
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .testTag("khoj_post_like_${post.id}")
            ) {
                Icon(
                    imageVector = if (post.isLiked) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
                    contentDescription = "Like",
                    tint = if (post.isLiked) PostBlue else PostTextDark,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "${post.likes}",
                    color = if (post.isLiked) PostBlue else PostTextDark,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50.dp))
                    .clickable { onOpenComments(post) }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .testTag("khoj_post_comment_${post.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = "Comments",
                    tint = PostTextDark,
                    modifier = Modifier.size(20.dp)
                )
                if (post.comments.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "${post.comments.size}",
                        color = PostTextDark,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            IconButton(
                onClick = {
                    val shareText = "$shownName (ID:${post.authorUserId}) on Punjab Club: ${post.caption}"
                    runCatching {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share post"))
                    }.onFailure { onNotify("Share ready!") }
                },
                modifier = Modifier.testTag("khoj_post_share_${post.id}")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Reply,
                    contentDescription = "Share",
                    tint = PostTextDark,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
