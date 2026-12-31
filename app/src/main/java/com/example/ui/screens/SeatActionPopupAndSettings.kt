package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.EventSeat
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily

/**
 * Compact dark floating popup menu shown when tapping an empty or locked seat
 * in Party Room or Live Room:
 * - Locked seat:   आमंत्रण (Invite), अनलॉक (Unlock)
 * - Unlocked seat: आमंत्रण (Invite), लॉक (Lock), बैठें / बदलें (Sit / Switch Seat)
 */
@Composable
fun CompactSeatPopupMenu(
    seatNumber: Int,
    isLocked: Boolean,
    isUserAlreadySeated: Boolean,
    canToggleLock: Boolean,
    isHindi: Boolean,
    onDismiss: () -> Unit,
    onInvite: () -> Unit,
    onToggleLock: () -> Unit,
    onSitOrSwitch: () -> Unit
) {
    val fontFamily = brandFontFamily(isHindi)

    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(80f)
            .background(Color.Black.copy(alpha = 0.28f))
            .clickable(onClick = onDismiss)
            .testTag("compact_seat_popup_backdrop"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF24252B),
            tonalElevation = 8.dp,
            shadowElevation = 12.dp,
            modifier = Modifier
                .widthIn(min = 188.dp, max = 230.dp)
                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                .clickable(enabled = false) {}
                .testTag("compact_seat_popup_menu")
        ) {
            Column(
                modifier = Modifier.padding(vertical = 6.dp)
            ) {
                Text(
                    text = if (isHindi) "सीट क्र.$seatNumber" else "Seat NO.$seatNumber",
                    color = Color.White.copy(alpha = 0.52f),
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )

                SeatPopupMenuItem(
                    icon = Icons.Rounded.AddCircleOutline,
                    label = if (isHindi) "आमंत्रण" else "Invite",
                    testTag = "seat_popup_invite",
                    onClick = onInvite
                )

                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.08f),
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                if (canToggleLock) {
                    SeatPopupMenuItem(
                        icon = if (isLocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                        label = if (isLocked) {
                            if (isHindi) "अनलॉक" else "Unlock"
                        } else {
                            if (isHindi) "लॉक" else "Lock"
                        },
                        testTag = "seat_popup_lock_toggle",
                        onClick = onToggleLock
                    )
                } else if (isLocked) {
                    SeatPopupMenuItem(
                        icon = Icons.Rounded.Lock,
                        label = if (isHindi) "लॉक (सिर्फ एडमिन)" else "Locked (Admin only)",
                        tint = Color(0xFFFDE68A),
                        testTag = "seat_popup_locked_notice",
                        onClick = onToggleLock
                    )
                }

                if (!isLocked) {
                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.08f),
                        thickness = 0.5.dp,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    SeatPopupMenuItem(
                        icon = Icons.Rounded.EventSeat,
                        label = if (isUserAlreadySeated) {
                            if (isHindi) "बदलें" else "Switch Seat"
                        } else {
                            if (isHindi) "बैठें" else "Take Seat"
                        },
                        testTag = "seat_popup_sit_switch",
                        onClick = onSitOrSwitch
                    )
                }
            }
        }
    }
}

@Composable
private fun SeatPopupMenuItem(
    icon: ImageVector,
    label: String,
    tint: Color = PureWhite,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            color = tint,
            fontWeight = FontWeight.Bold,
            fontSize = 14.5.sp,
            maxLines = 1
        )
    }
}

/**
 * Full white "← सेटिंग" screen opened from the 👤⚙ icon next to @ in UserSeatProfileSheet:
 * 1. व्यवस्थापक (Admin yellow toggle)
 * 2. रूम को मूक करें > (opens ← मूक सेटिंग्स: 10 मिनट / 1 घंटे / 12 घंटे / 24 घंटे)
 * 3. ब्लाक करें (confirmation dialog with exact Hindi copy)
 * 4. रिपोर्ट (bottom sheet: एक समस्या की रिपोर्ट करें / बाल सामग्री की रिपोर्ट करें / रद्द करें)
 */
@Composable
fun UserManageSettingsScreen(
    target: SeatProfileTarget,
    isHindi: Boolean,
    onBack: () -> Unit,
    onToggleAdmin: (SeatProfileTarget) -> Unit,
    onMuteDuration: (SeatProfileTarget, String) -> Unit,
    onConfirmBlock: (SeatProfileTarget) -> Unit,
    onReport: (SeatProfileTarget, String) -> Unit
) {
    val fontFamily = brandFontFamily(isHindi)
    var showMuteScreen by remember { mutableStateOf(false) }
    var selectedMuteLabel by remember { mutableStateOf<String?>(null) }
    var showBlockDialog by remember { mutableStateOf(false) }
    var showReportSheet by remember { mutableStateOf(false) }

    BackHandler {
        when {
            showReportSheet -> showReportSheet = false
            showBlockDialog -> showBlockDialog = false
            showMuteScreen -> showMuteScreen = false
            else -> onBack()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(95f)
            .background(PureWhite)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("user_manage_settings_screen")
    ) {
        if (showMuteScreen) {
            // Sub-screen: ← मूक सेटिंग्स
            val muteOptions = if (isHindi) {
                listOf("10 मिनट", "1 घंटे", "12 घंटे", "24 घंटे")
            } else {
                listOf("10 minutes", "1 hour", "12 hours", "24 hours")
            }
            Column(modifier = Modifier.fillMaxSize()) {
                SettingsTopBar(
                    title = if (isHindi) "मूक सेटिंग्स" else "Mute Settings",
                    isHindi = isHindi,
                    onBack = { showMuteScreen = false }
                )
                HorizontalDivider(color = Color(0xFFEEEEEE), thickness = 1.dp)
                Spacer(modifier = Modifier.height(6.dp))
                muteOptions.forEachIndexed { idx, option ->
                    val isSelected = selectedMuteLabel == option
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clickable {
                                selectedMuteLabel = option
                                onMuteDuration(target, option)
                                showMuteScreen = false
                            }
                            .padding(horizontal = 20.dp)
                            .testTag("mute_option_$idx"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = option,
                            color = Color(0xFF1F2430),
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp
                        )
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (isSelected) 2.dp else 1.5.dp,
                                    color = if (isSelected) Color(0xFFFACC15) else Color(0xFFD1D5DB),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFACC15))
                                )
                            }
                        }
                    }
                    HorizontalDivider(
                        color = Color(0xFFF3F4F6),
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        } else {
            // Main Screen: ← सेटिंग
            Column(modifier = Modifier.fillMaxSize()) {
                SettingsTopBar(
                    title = if (isHindi) "सेटिंग" else "Settings",
                    isHindi = isHindi,
                    onBack = onBack
                )
                HorizontalDivider(color = Color(0xFFEEEEEE), thickness = 1.dp)

                // Row 1: व्यवस्थापक (Admin yellow toggle switch)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clickable { onToggleAdmin(target) }
                        .padding(horizontal = 20.dp)
                        .testTag("user_setting_admin_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isHindi) "व्यवस्थापक" else "Admin",
                        color = Color(0xFF1F2430),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp
                    )
                    Switch(
                        checked = target.isAdmin,
                        onCheckedChange = { onToggleAdmin(target) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PureWhite,
                            checkedTrackColor = Color(0xFFFACC15),
                            checkedBorderColor = Color(0xFFEAB308),
                            uncheckedThumbColor = PureWhite,
                            uncheckedTrackColor = Color(0xFFD1D5DB),
                            uncheckedBorderColor = Color(0xFFD1D5DB)
                        ),
                        modifier = Modifier.testTag("user_setting_admin_switch")
                    )
                }
                HorizontalDivider(
                    color = Color(0xFFF3F4F6),
                    thickness = 1.dp,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                // Row 2: रूम को मूक करें >
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clickable { showMuteScreen = true }
                        .padding(horizontal = 20.dp)
                        .testTag("user_setting_mute_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isHindi) "रूम को मूक करें" else "Mute in Room",
                        color = Color(0xFF1F2430),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (target.isMuted && selectedMuteLabel != null) {
                            Text(
                                text = selectedMuteLabel!!,
                                color = Color(0xFFD97706),
                                fontFamily = fontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                        } else if (target.isMuted) {
                            Text(
                                text = if (isHindi) "मूक" else "Muted",
                                color = Color(0xFFD97706),
                                fontFamily = fontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color(0xFF9CA3AF)
                        )
                    }
                }
                HorizontalDivider(
                    color = Color(0xFFF3F4F6),
                    thickness = 1.dp,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                // Row 3: ब्लाक करें
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clickable { showBlockDialog = true }
                        .padding(horizontal = 20.dp)
                        .testTag("user_setting_block_row"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHindi) "ब्लाक करें" else "Block",
                        color = Color(0xFF1F2430),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp
                    )
                }
                HorizontalDivider(
                    color = Color(0xFFF3F4F6),
                    thickness = 1.dp,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                // Row 4: रिपोर्ट
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clickable { showReportSheet = true }
                        .padding(horizontal = 20.dp)
                        .testTag("user_setting_report_row"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHindi) "रिपोर्ट" else "Report",
                        color = Color(0xFF1F2430),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp
                    )
                }
                HorizontalDivider(
                    color = Color(0xFFF3F4F6),
                    thickness = 1.dp,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }

        // Block confirmation dialog with exact video text
        if (showBlockDialog) {
            AlertDialog(
                onDismissRequest = { showBlockDialog = false },
                containerColor = PureWhite,
                shape = RoundedCornerShape(16.dp),
                text = {
                    Text(
                        text = if (isHindi) {
                            "उपयोगकर्ता आपको निजी संदेश भेजने, आपके पोस्ट पर टिप्पणी करने/पसंद करने या आपके रूम में शामिल होने में सक्षम नहीं होगा और ब्लैकलिस्ट होने के बाद आपके रूम से निकाल दिया जाएगा।"
                        } else {
                            "This user will not be able to send you private messages, comment on/like your posts, or join your room and will be removed from your room once blacklisted."
                        },
                        color = Color(0xFF1F2430),
                        fontFamily = fontFamily,
                        fontSize = 14.5.sp,
                        lineHeight = 21.sp
                    )
                },
                dismissButton = {
                    TextButton(
                        onClick = { showBlockDialog = false },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("block_dialog_cancel")
                    ) {
                        Text(
                            text = if (isHindi) "रद्द करें" else "Cancel",
                            color = Color(0xFF6B7280),
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showBlockDialog = false
                            onConfirmBlock(target)
                        },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("block_dialog_confirm")
                    ) {
                        Text(
                            text = if (isHindi) "हाँ" else "Yes",
                            color = Color(0xFFEAB308),
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }
                }
            )
        }

        // Report bottom action sheet
        if (showReportSheet) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable { showReportSheet = false }
                    .testTag("report_bottom_sheet_backdrop"),
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    color = PureWhite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = false) {}
                        .testTag("report_bottom_sheet")
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val problemLabel = if (isHindi) "एक समस्या की रिपोर्ट करें" else "Report a problem"
                        val childSafetyLabel = if (isHindi) "बाल सामग्री की रिपोर्ट करें" else "Report child safety content"
                        val cancelLabel = if (isHindi) "रद्द करें" else "Cancel"

                        ReportSheetOption(
                            label = problemLabel,
                            color = Color(0xFF1F2430),
                            testTag = "report_opt_problem",
                            onClick = {
                                showReportSheet = false
                                onReport(target, problemLabel)
                            }
                        )
                        HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                        ReportSheetOption(
                            label = childSafetyLabel,
                            color = Color(0xFF1F2430),
                            testTag = "report_opt_child_safety",
                            onClick = {
                                showReportSheet = false
                                onReport(target, childSafetyLabel)
                            }
                        )
                        Spacer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .background(Color(0xFFF3F4F6))
                        )
                        ReportSheetOption(
                            label = cancelLabel,
                            color = Color(0xFF6B7280),
                            testTag = "report_opt_cancel",
                            onClick = { showReportSheet = false }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsTopBar(
    title: String,
    isHindi: Boolean,
    onBack: () -> Unit
) {
    val fontFamily = brandFontFamily(isHindi)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(PureWhite)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .testTag("user_settings_back")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = Color(0xFF1F2430)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            color = Color(0xFF1F2430),
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
    }
}

@Composable
private fun ReportSheetOption(
    label: String,
    color: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )
    }
}
