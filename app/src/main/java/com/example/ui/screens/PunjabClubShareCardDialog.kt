package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

private val SharePinkHeader = Color(0xFFFF7A8F)
private val SharePinkLightBlock = Color(0xFFFFA3B1)
private val SharePinkDarkBlock = Color(0xFFEF5E78)
private val ShareWhatsAppGreen = Color(0xFF4AD954)
private val ShareFacebookBlue = Color(0xFF2873FF)
private val ShareSnapchatYellow = Color(0xFFFFFC00)
private val ShareLinkOrange = Color(0xFFFFA81C)
private val ShareMoreGray = Color(0xFFBFC1C5)

/**
 * Centered Share Card matching the user's screenshot:
 * - Soft pink top header strip with geometric 3D prism shapes
 * - Overlapping circular DP
 * - Display name (P R Saini) & ID:820590
 * - "- Share Your Punjab Club Card With Friends -"
 * - 5 round buttons: WhatsApp, Facebook, Snapchat, Link Copy, More (...)
 */
@Composable
fun PunjabClubShareCardDialog(
    displayName: String,
    userId: String,
    avatarPath: String?,
    avatarRes: Int,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val profileLink = "https://punjabclub.app/u/$userId"
    val shareMessage = "Add me on Punjab Club! $displayName (ID:$userId)\n$profileLink"

    fun launchShareIntent(targetPackage: String?, fallbackLabel: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareMessage)
            if (targetPackage != null) {
                setPackage(targetPackage)
            }
        }
        val launched = runCatching {
            if (targetPackage != null) {
                context.startActivity(intent)
            } else {
                context.startActivity(Intent.createChooser(intent, "Share Punjab Club Card"))
            }
            true
        }.getOrDefault(false)

        if (!launched) {
            if (targetPackage != null) {
                val chooser = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareMessage)
                }
                val fallbackLaunched = runCatching {
                    context.startActivity(Intent.createChooser(chooser, "Share via $fallbackLabel"))
                    true
                }.getOrDefault(false)
                if (!fallbackLaunched) {
                    clipboard.setText(AnnotatedString(profileLink))
                    onNotify("Profile link copied!")
                }
            } else {
                clipboard.setText(AnnotatedString(profileLink))
                onNotify("Profile link copied!")
            }
        }
        onDismiss()
    }

    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(98f)
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(onClick = onDismiss)
            .testTag("share_card_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = PureWhite,
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .widthIn(max = 336.dp)
                .clickable(enabled = false) {}
                .testTag("punjab_share_card")
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top pink header strip with tilted 3D cube shapes matching screenshot
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(82.dp)
                            .background(SharePinkHeader)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Left tilted 3D block
                            val leftTop = Path().apply {
                                moveTo(w * 0.04f, h * 0.92f)
                                lineTo(w * 0.24f, h * 0.28f)
                                lineTo(w * 0.36f, h * 0.48f)
                                lineTo(w * 0.16f, h * 1.0f)
                                close()
                            }
                            drawPath(leftTop, color = SharePinkLightBlock.copy(alpha = 0.85f))

                            val leftSide = Path().apply {
                                moveTo(w * 0.16f, h * 1.0f)
                                lineTo(w * 0.36f, h * 0.48f)
                                lineTo(w * 0.34f, h * 0.95f)
                                close()
                            }
                            drawPath(leftSide, color = SharePinkDarkBlock.copy(alpha = 0.72f))

                            // Right top hanging 3D diamond/cube
                            val rightLeft = Path().apply {
                                moveTo(w * 0.77f, 0f)
                                lineTo(w * 0.85f, 0f)
                                lineTo(w * 0.85f, h * 0.46f)
                                lineTo(w * 0.77f, h * 0.22f)
                                close()
                            }
                            drawPath(rightLeft, color = SharePinkLightBlock.copy(alpha = 0.75f))

                            val rightSide = Path().apply {
                                moveTo(w * 0.85f, 0f)
                                lineTo(w * 0.93f, 0f)
                                lineTo(w * 0.93f, h * 0.22f)
                                lineTo(w * 0.85f, h * 0.46f)
                                close()
                            }
                            drawPath(rightSide, color = SharePinkDarkBlock.copy(alpha = 0.65f))
                        }
                    }

                    // Space for overlapping circular DP bottom half
                    Spacer(modifier = Modifier.height(60.dp))

                    // Name
                    Text(
                        text = displayName,
                        color = Color(0xFF1F2430),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .testTag("share_card_name")
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // ID:820590
                    Text(
                        text = "ID:$userId",
                        color = Color(0xFF1F2430),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("share_card_id")
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // "- Share Your Punjab Club Card With Friends -"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(8.dp)
                                .height(1.5.dp)
                                .background(Color(0xFFC5C9D1))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Share Your Punjab Club Card With Friends",
                            color = Color(0xFF8C919C),
                            fontFamily = PoppinsFontFamily,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .width(8.dp)
                                .height(1.5.dp)
                                .background(Color(0xFFC5C9D1))
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 5 Round Share Buttons row matching screenshot
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1. WhatsApp
                        ShareCircleAction(
                            bgColor = ShareWhatsAppGreen,
                            contentDescription = "Share on WhatsApp",
                            testTag = "share_btn_whatsapp",
                            onClick = { launchShareIntent("com.whatsapp", "WhatsApp") }
                        ) {
                            WhatsAppGlyph(modifier = Modifier.size(25.dp))
                        }

                        // 2. Facebook
                        ShareCircleAction(
                            bgColor = ShareFacebookBlue,
                            contentDescription = "Share on Facebook",
                            testTag = "share_btn_facebook",
                            onClick = { launchShareIntent("com.facebook.katana", "Facebook") }
                        ) {
                            Text(
                                text = "f",
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 27.sp,
                                modifier = Modifier.offset(y = 2.dp)
                            )
                        }

                        // 3. Snapchat
                        ShareCircleAction(
                            bgColor = ShareSnapchatYellow,
                            contentDescription = "Share on Snapchat",
                            testTag = "share_btn_snapchat",
                            onClick = { launchShareIntent("com.snapchat.android", "Snapchat") }
                        ) {
                            SnapchatGhostGlyph(modifier = Modifier.size(25.dp))
                        }

                        // 4. Copy Link
                        ShareCircleAction(
                            bgColor = ShareLinkOrange,
                            contentDescription = "Copy profile link",
                            testTag = "share_btn_copy_link",
                            onClick = {
                                clipboard.setText(AnnotatedString(profileLink))
                                onNotify("Profile link copied!")
                                onDismiss()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Link,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(25.dp)
                            )
                        }

                        // 5. More (...)
                        ShareCircleAction(
                            bgColor = ShareMoreGray,
                            contentDescription = "More share options",
                            testTag = "share_btn_more",
                            onClick = { launchShareIntent(null, "More") }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreHoriz,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))
                }

                // Centered Overlapping Circular DP straddling the pink header edge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = 26.dp)
                        .size(96.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(PureWhite)
                ) {
                    ProfileImage(
                        path = avatarPath,
                        fallbackRes = avatarRes,
                        contentDescription = displayName,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
private fun ShareCircleAction(
    bgColor: Color,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(46.dp)
            .clip(CircleShape)
            .background(bgColor)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun WhatsAppGlyph(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.11f
        // Outer speech bubble circle
        drawCircle(
            color = Color.White,
            radius = w * 0.38f,
            center = androidx.compose.ui.geometry.Offset(w * 0.52f, h * 0.48f),
            style = Stroke(width = stroke)
        )
        // Small bottom-left speech tail
        val tail = Path().apply {
            moveTo(w * 0.25f, h * 0.72f)
            lineTo(w * 0.16f, h * 0.88f)
            lineTo(w * 0.36f, h * 0.80f)
            close()
        }
        drawPath(tail, color = Color.White)
        // Phone handset curve inside
        val phone = Path().apply {
            moveTo(w * 0.38f, h * 0.34f)
            cubicTo(w * 0.36f, h * 0.48f, w * 0.52f, h * 0.63f, w * 0.66f, h * 0.60f)
        }
        drawPath(
            path = phone,
            color = Color.White,
            style = Stroke(width = stroke * 1.15f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun SnapchatGhostGlyph(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val ghost = Path().apply {
            moveTo(w * 0.50f, h * 0.14f)
            cubicTo(w * 0.68f, h * 0.14f, w * 0.71f, h * 0.34f, w * 0.70f, h * 0.46f)
            quadraticTo(w * 0.76f, h * 0.44f, w * 0.79f, h * 0.49f)
            quadraticTo(w * 0.78f, h * 0.54f, w * 0.71f, h * 0.56f)
            cubicTo(w * 0.75f, h * 0.66f, w * 0.82f, h * 0.70f, w * 0.86f, h * 0.72f)
            quadraticTo(w * 0.85f, h * 0.78f, w * 0.74f, h * 0.79f)
            quadraticTo(w * 0.66f, h * 0.87f, w * 0.50f, h * 0.84f)
            quadraticTo(w * 0.34f, h * 0.87f, w * 0.26f, h * 0.79f)
            quadraticTo(w * 0.15f, h * 0.78f, w * 0.14f, h * 0.72f)
            cubicTo(w * 0.18f, h * 0.70f, w * 0.25f, h * 0.66f, w * 0.29f, h * 0.56f)
            quadraticTo(w * 0.22f, h * 0.54f, w * 0.21f, h * 0.49f)
            quadraticTo(w * 0.24f, h * 0.44f, w * 0.30f, h * 0.46f)
            cubicTo(w * 0.29f, h * 0.34f, w * 0.32f, h * 0.14f, w * 0.50f, h * 0.14f)
            close()
        }
        drawPath(ghost, color = Color.White)
        drawPath(ghost, color = Color(0xFF1F2430), style = Stroke(width = w * 0.06f, join = StrokeJoin.Round))
    }
}
