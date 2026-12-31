package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

private val SaveGold = Color(0xFFFDD13B)
private val AttemptRed = Color(0xFFEF4444)

/**
 * Exact white Edit Announcement + SAVE card matching the user's screenshot:
 * - Multiline "Edit" input (max 500 chars) with gold cursor
 * - Right-aligned live counter (0/500)
 * - Full-width yellow SAVE pill button
 * - Radio circle + "3 notification attempts left today" + helper text
 */
@Composable
fun PartyAnnouncementDialog(
    initialText: String,
    attemptsLeft: Int,
    onDismiss: () -> Unit,
    onSave: (text: String, notifyMembers: Boolean) -> Unit
) {
    var draft by remember { mutableStateOf(initialText) }
    var notifyEnabled by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.48f))
            .clickable(onClick = onDismiss)
            .padding(horizontal = 16.dp, vertical = 72.dp)
            .testTag("party_announcement_dialog"),
        contentAlignment = Alignment.TopCenter
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = PureWhite,
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 20.dp)
            ) {
                // Multiline "Edit" text box with gold vertical cursor
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                ) {
                    if (draft.isEmpty()) {
                        Text(
                            text = "Edit",
                            color = Color(0xFFD1D5DB),
                            fontFamily = PoppinsFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    BasicTextField(
                        value = draft,
                        onValueChange = { if (it.length <= 500) draft = it },
                        textStyle = TextStyle(
                            color = Color(0xFF1F2937),
                            fontFamily = PoppinsFontFamily,
                            fontSize = 17.sp,
                            lineHeight = 23.sp
                        ),
                        cursorBrush = SolidColor(SaveGold),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("party_announcement_input")
                    )
                }

                // Right-aligned live counter (0/500)
                Text(
                    text = "${draft.length}/500",
                    color = Color(0xFF4B5563),
                    fontFamily = PoppinsFontFamily,
                    fontSize = 14.sp,
                    modifier = Modifier.align(Alignment.End)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Bright yellow full-width SAVE pill button
                Button(
                    onClick = { onSave(draft.trim(), notifyEnabled && attemptsLeft > 0) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaveGold,
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("party_announcement_save_btn")
                ) {
                    Text(
                        text = "SAVE",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp,
                        letterSpacing = 0.8.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Radio toggle + "3 notification attempts left today"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = attemptsLeft > 0) {
                            notifyEnabled = !notifyEnabled
                        }
                        .testTag("party_announcement_notify_toggle"),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(if (notifyEnabled) SaveGold else Color.Transparent)
                            .border(
                                width = 1.5.dp,
                                color = if (notifyEnabled) SaveGold else Color(0xFFC4C8D0),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (notifyEnabled) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = AttemptRed, fontWeight = FontWeight.Bold)) {
                                    append("$attemptsLeft")
                                }
                                withStyle(SpanStyle(color = Color(0xFF9CA3AF))) {
                                    append(" notification attempts left today")
                                }
                            },
                            fontFamily = PoppinsFontFamily,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "After enable, members who currently are not in the channel will receive a notification.",
                            color = Color(0xFF6B7280),
                            fontFamily = PoppinsFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}
