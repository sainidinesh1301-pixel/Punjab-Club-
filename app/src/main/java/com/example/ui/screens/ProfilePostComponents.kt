package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily

/**
 * Post card matching the user's reference screenshot:
 * - Header: Circular DP with decorative gold/pink ring, bold name, right-aligned muted "Just now"
 * - Optional caption text
 * - Large full-width photo when imagePath is present
 * - Action bar below: Heart Like button + count, Comment button + count, Delete icon
 */
@Composable
fun ProfilePostCard(
    post: UserPostItem,
    displayName: String,
    avatarPath: String?,
    avatarRes: Int,
    isHindi: Boolean,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fontFamily = brandFontFamily(isHindi)
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(PureWhite)
            .testTag("profile_post_card_${post.id}")
    ) {
        // Header row: DP with ornate border ring + Name + right-aligned "Just now"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(
                            listOf(Color(0xFFFFD600), Color(0xFFEC4899), Color(0xFFF59E0B))
                        ),
                        shape = CircleShape
                    )
                    .padding(2.5.dp)
            ) {
                ProfileImage(
                    path = avatarPath,
                    fallbackRes = avatarRes,
                    contentDescription = displayName,
                    modifier = Modifier
                        .size(39.dp)
                        .clip(CircleShape)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = displayName,
                color = MeTextDark,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = post.timestampLabel.ifBlank { "Just now" },
                color = MeTextMuted,
                fontFamily = PoppinsFontFamily,
                fontSize = 12.5.sp
            )
        }

        // Large full-width photo
        if (!post.imagePath.isNullOrBlank()) {
            ProfileImage(
                path = post.imagePath,
                fallbackRes = avatarRes,
                contentDescription = post.text.ifBlank { "Post photo" },
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 270.dp, max = 380.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFFF3F4F6))
                    .testTag("profile_post_image_${post.id}")
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        // Caption right below photo (matches video 00:15 "New recent profile cover uploaded")
        if (post.text.isNotBlank()) {
            Text(
                text = post.text,
                color = MeTextDark,
                fontFamily = fontFamily,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
            )
        }

        // Like, Comment & Share Action Bar (matches video 00:15-00:16)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50.dp))
                    .clickable(onClick = onToggleLike)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("post_like_btn_${post.id}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (post.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Like post",
                    tint = if (post.isLiked) Color(0xFFEF4444) else Color(0xFF6B7280),
                    modifier = Modifier.size(21.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (post.likes > 0) "${post.likes}" else if (isHindi) "लाइक" else "Like",
                    color = if (post.isLiked) Color(0xFFEF4444) else Color(0xFF4B5563),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50.dp))
                    .clickable(onClick = onOpenComments)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("post_comment_btn_${post.id}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChatBubbleOutline,
                    contentDescription = "Comments",
                    tint = Color(0xFF6B7280),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (post.comments.isNotEmpty()) "${post.comments.size}" else if (isHindi) "कमेंट" else "Comment",
                    color = Color(0xFF4B5563),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    val shareText = buildString {
                        append("$displayName on Punjab Club")
                        if (post.text.isNotBlank()) append(": ${post.text}")
                    }
                    runCatching {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share post"))
                    }
                },
                modifier = Modifier.testTag("post_share_btn_${post.id}")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Reply,
                    contentDescription = "Share post",
                    tint = Color(0xFF6B7280),
                    modifier = Modifier.size(21.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("post_delete_btn_${post.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete post",
                    tint = Color(0xFF9CA3AF),
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        HorizontalDivider(color = MeDivider, thickness = 1.dp)
    }
}

/**
 * Interactive Comments Dialog for viewing and posting persisted comments on a post.
 */
@Composable
fun PostCommentsDialog(
    post: UserPostItem,
    isHindi: Boolean,
    onDismiss: () -> Unit,
    onSubmitComment: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val fontFamily = brandFontFamily(isHindi)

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
                .padding(horizontal = 18.dp)
                .heightIn(min = 260.dp, max = 480.dp)
                .testTag("post_comments_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 6.dp, top = 8.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isHindi) "कमेंट्स (${post.comments.size})" else "Comments (${post.comments.size})",
                        color = MeTextDark,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("comments_dialog_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close comments",
                            tint = Color(0xFF6B7280)
                        )
                    }
                }

                HorizontalDivider(color = MeDivider, thickness = 1.dp)

                if (post.comments.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isHindi) "पहला कमेंट लिखें!" else "Be the first to comment!",
                            color = MeTextMuted,
                            fontFamily = fontFamily,
                            fontSize = 13.5.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(post.comments, key = { it.id }) { comment ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFF9FAFB))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = comment.author,
                                        color = MeTextDark,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    )
                                    Text(
                                        text = comment.timestampLabel,
                                        color = MeTextMuted,
                                        fontSize = 10.5.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = comment.text,
                                    color = Color(0xFF374151),
                                    fontFamily = fontFamily,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MeDivider, thickness = 1.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { if (it.length <= 200) draft = it },
                        placeholder = {
                            Text(
                                text = if (isHindi) "कमेंट लिखें..." else "Write a comment...",
                                fontSize = 13.sp
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("comment_input_field")
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = {
                            val clean = draft.trim()
                            if (clean.isNotEmpty()) {
                                onSubmitComment(clean)
                                draft = ""
                            }
                        },
                        modifier = Modifier.testTag("comment_send_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send comment",
                            tint = Color(0xFF1D9BF0)
                        )
                    }
                }
            }
        }
    }
}
