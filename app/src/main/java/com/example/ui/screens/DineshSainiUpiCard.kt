package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

private const val DINESH_UPI_ID = "sainidinesh1301@okhdfcbank"
private const val DINESH_PAYEE_NAME = "Dinesh Saini"
private const val DINESH_BANK_LABEL = "Union Bank of India - 2429"
private const val PREF_DINESH_USER_ID = "dinesh_last_user_id"
private const val PREF_DINESH_VIP_RECORDS = "dinesh_vip_records"

/**
 * Dinesh Saini Ji UPI & ID-Based VIP Recharge card.
 *
 * Pre-fills Dinesh Saini's payee info (`sainidinesh1301@okhdfcbank`), lets the user enter
 * a target ID, choose VIP 1 / VIP 2 / SVIP, optionally open an installed UPI app via `upi://pay`
 * intent, and records the VIP badge locally in Demo / Preview mode (honestly labeled so no
 * unverified payment is ever misrepresented as settled on a server).
 */
@Composable
fun DineshSainiUpiCard(
    vipTier: String,
    selectedVipDraft: String,
    onSelectVipDraft: (String) -> Unit,
    onVipChanged: (newTier: String, userId: String) -> Unit,
    onRemoveVip: () -> Unit,
    onStatus: (message: String, color: Color) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val prefs = remember(context) { context.getSharedPreferences("punjab_club_hub_prefs", Context.MODE_PRIVATE) }

    var userIdInput by remember { mutableStateOf(prefs.getString(PREF_DINESH_USER_ID, "") ?: "") }
    var activeVipUserId by remember { mutableStateOf(prefs.getString("vip_target_id", "") ?: "") }
    var localFeedback by remember { mutableStateOf<String?>(null) }
    var localFeedbackColor by remember { mutableStateOf(Color(0xFF15803D)) }

    // Format: "id1:VIP 2|id2:SVIP"
    var recentRecords by remember {
        val raw = prefs.getString(PREF_DINESH_VIP_RECORDS, "") ?: ""
        mutableStateOf(parseVipRecords(raw))
    }

    fun showFeedback(msg: String, color: Color) {
        localFeedback = msg
        localFeedbackColor = color
        onStatus(msg, color)
    }

    fun saveRecord(id: String, tier: String) {
        val updated = buildList {
            add(id to tier)
            recentRecords.filterNot { it.first.equals(id, ignoreCase = true) }.take(4).forEach { add(it) }
        }
        recentRecords = updated
        activeVipUserId = id
        prefs.edit()
            .putString(PREF_DINESH_USER_ID, id)
            .putString("vip_target_id", id)
            .putString("upi_id", DINESH_UPI_ID)
            .putString(PREF_DINESH_VIP_RECORDS, updated.joinToString("|") { "${it.first}:${it.second}" })
            .apply()
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Blue -> Green GPay Header Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF4285F4), Color(0xFF34A853))))
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "GPay - $DINESH_PAYEE_NAME Ji",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.24f)
                    ) {
                        Text(
                            text = "PREVIEW",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Text(
                    text = DINESH_BANK_LABEL,
                    color = PureWhite.copy(alpha = 0.94f),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )

                // White UPI & Status box
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PureWhite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "UPI ID: ",
                                color = Color(0xFF374151),
                                fontFamily = PoppinsFontFamily,
                                fontSize = 12.sp
                            )
                            Text(
                                text = DINESH_UPI_ID,
                                color = Color(0xFF111827),
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(DINESH_UPI_ID))
                                    showFeedback("UPI ID copy ho gayi Ji!", Color(0xFF15803D))
                                },
                                modifier = Modifier.testTag("dinesh_copy_upi_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "Copy UPI ID",
                                    tint = Color(0xFF2563EB),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        val statusText = if (vipTier == "NO") {
                            "Status: NO VIP"
                        } else if (activeVipUserId.isNotBlank()) {
                            "Status: $vipTier LAG GAYA (ID $activeVipUserId)"
                        } else {
                            "Status: $vipTier LAG GAYA JI!"
                        }
                        Text(
                            text = statusText,
                            color = if (vipTier == "NO") Color(0xFFDC2626) else Color(0xFF15803D),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("dinesh_vip_status")
                        )
                    }
                }
            }
        }

        // White Form Card
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = PureWhite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "1. Apni ID Likho Ji:",
                    color = Color(0xFF111827),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )

                OutlinedTextField(
                    value = userIdInput,
                    onValueChange = { userIdInput = it.take(32) },
                    placeholder = {
                        Text(
                            text = "Ex: ID 12345678",
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF4285F4),
                        unfocusedBorderColor = Color(0xFFD1D5DB),
                        focusedTextColor = Color(0xFF111827),
                        unfocusedTextColor = Color(0xFF111827)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dinesh_user_id_input")
                )

                Text(
                    text = "2. VIP Chuno Ji:",
                    color = Color(0xFF111827),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DineshVipOptionTile(
                        title = "VIP 1",
                        days = "7 Din",
                        bg = Color(0xFFFFE0B2),
                        textColor = Color(0xFF1F1600),
                        selected = selectedVipDraft == "VIP 1",
                        modifier = Modifier.weight(1f),
                        testTag = "dinesh_vip_1_btn"
                    ) {
                        onSelectVipDraft("VIP 1")
                        showFeedback("VIP 1 Chuna Gaya Ji!", Color(0xFF15803D))
                    }
                    DineshVipOptionTile(
                        title = "VIP 2",
                        days = "30 Din",
                        bg = Color(0xFFFF9800),
                        textColor = PureWhite,
                        selected = selectedVipDraft == "VIP 2",
                        modifier = Modifier.weight(1f),
                        testTag = "dinesh_vip_2_btn"
                    ) {
                        onSelectVipDraft("VIP 2")
                        showFeedback("VIP 2 Chuna Gaya Ji!", Color(0xFF15803D))
                    }
                    DineshVipOptionTile(
                        title = "SVIP",
                        days = "90 Din",
                        bg = Color(0xFFFF4081),
                        textColor = PureWhite,
                        selected = selectedVipDraft == "SVIP",
                        modifier = Modifier.weight(1f),
                        testTag = "dinesh_vip_svip_btn"
                    ) {
                        onSelectVipDraft("SVIP")
                        showFeedback("SVIP Chuna Gaya Ji!", Color(0xFF15803D))
                    }
                }

                // Primary GPay button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(25.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF4285F4), Color(0xFF34A853))))
                        .clickable {
                            val cleanId = userIdInput.trim()
                            if (cleanId.isEmpty()) {
                                showFeedback("Pehle ID Likho Ji!", Color(0xFFDC2626))
                                return@clickable
                            }
                            saveRecord(cleanId, selectedVipDraft)
                            onVipChanged(selectedVipDraft, cleanId)
                            val openedUpi = launchUpiIntent(
                                context = context,
                                upiId = DINESH_UPI_ID,
                                payeeName = DINESH_PAYEE_NAME,
                                note = "Punjab Club $selectedVipDraft - ID $cleanId"
                            )
                            if (openedUpi) {
                                showFeedback(
                                    "GPay khol diya gaya Ji! ID $cleanId par $selectedVipDraft preview badge lag gaya (asli payment GPay me complete karein).",
                                    Color(0xFF15803D)
                                )
                            } else {
                                showFeedback(
                                    "ID $cleanId pe $selectedVipDraft Preview lag gaya Ji! (GPay app nahi mila — yeh sirf Demo/Preview badge hai, asli paisa nahi kata).",
                                    Color(0xFF15803D)
                                )
                            }
                        }
                        .padding(vertical = 12.dp, horizontal = 14.dp)
                        .testTag("dinesh_gpay_pay_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "GPay SE PAY KARO JI",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = DINESH_UPI_ID,
                            color = PureWhite.copy(alpha = 0.92f),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Text(
                    text = "Demo / Preview mode: App bina payment server ke local VIP preview badge lagata hai; asli UPI payment GPay app me aap khud confirm karenge.",
                    color = Color(0xFF6B7280),
                    fontFamily = PoppinsFontFamily,
                    fontSize = 10.5.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!localFeedback.isNullOrBlank()) {
                    Text(
                        text = localFeedback.orEmpty(),
                        color = localFeedbackColor,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dinesh_feedback_msg")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF333333))
                            .clickable {
                                activeVipUserId = ""
                                prefs.edit().putString("vip_target_id", "").apply()
                                onRemoveVip()
                                showFeedback("VIP Hata Diya Ji!", Color(0xFFDC2626))
                            }
                            .padding(horizontal = 18.dp, vertical = 8.dp)
                            .testTag("dinesh_remove_vip_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "VIP Hatao",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                if (recentRecords.isNotEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Recent Preview VIP IDs:",
                        color = Color(0xFF374151),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        recentRecords.forEach { (id, tier) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFF3F4F6))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ID $id",
                                    color = Color(0xFF111827),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = tier,
                                    color = Color(0xFFD97706),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DineshVipOptionTile(
    title: String,
    days: String,
    bg: Color,
    textColor: Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .then(
                if (selected) Modifier.border(2.5.dp, Color(0xFF111827), RoundedCornerShape(12.dp))
                else Modifier
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                color = textColor,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                maxLines = 1
            )
            Text(
                text = days,
                color = textColor.copy(alpha = 0.85f),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            )
        }
    }
}

private fun parseVipRecords(raw: String): List<Pair<String, String>> {
    if (raw.isBlank()) return emptyList()
    return raw.split("|").mapNotNull { entry ->
        val idx = entry.lastIndexOf(':')
        if (idx <= 0 || idx >= entry.lastIndex) null
        else entry.substring(0, idx) to entry.substring(idx + 1)
    }
}

private fun launchUpiIntent(
    context: Context,
    upiId: String,
    payeeName: String,
    note: String
): Boolean {
    return try {
        val uri = Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", upiId)
            .appendQueryParameter("pn", payeeName)
            .appendQueryParameter("tn", note)
            .appendQueryParameter("cu", "INR")
            .build()
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}
