package com.example.ui.screens

import android.content.Context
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

private const val PREF_WARN_LAST_ID = "warn_last_id"
private const val PREF_WARN_COUNT = "warn_current_count"
private const val PREF_WARN_HISTORY = "warn_history_entries"
private const val WARN_ENTRY_SEP = "\n;;\n"
private const val WARN_FIELD_SEP = "||"

private data class WarningLogEntry(
    val userId: String,
    val level: Int, // 1..4 = Warning, 0 = Unlocked via Appeal
    val message: String
)

/**
 * Punjab Club Warning System (1-2-3-4) + Guarantee Appeal Panel.
 * Persists active warning state and history locally via SharedPreferences.
 */
@Composable
fun PunjabWarningSystemCard(
    onStatus: (message: String, color: Color) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("punjab_club_hub_prefs", Context.MODE_PRIVATE) }

    var activeId by remember { mutableStateOf(prefs.getString(PREF_WARN_LAST_ID, "") ?: "") }
    var idInput by remember { mutableStateOf(activeId) }
    var warningCount by remember { mutableIntStateOf(prefs.getInt(PREF_WARN_COUNT, 0)) }
    var guaranteeInput by remember { mutableStateOf("") }
    var warningHistory by remember { mutableStateOf(parseWarningHistory(prefs.getString(PREF_WARN_HISTORY, "") ?: "")) }
    var feedbackMsg by remember { mutableStateOf<String?>(null) }
    var feedbackColor by remember { mutableStateOf(Color(0xFF15803D)) }

    fun emitFeedback(msg: String, color: Color) {
        feedbackMsg = msg
        feedbackColor = color
        onStatus(msg, color)
    }

    fun persistState(id: String, count: Int, history: List<WarningLogEntry>) {
        val trimmed = history.take(15)
        warningHistory = trimmed
        val serialized = trimmed.joinToString(WARN_ENTRY_SEP) { entry ->
            "${entry.userId.replace(WARN_FIELD_SEP, " ")}$WARN_FIELD_SEP${entry.level}$WARN_FIELD_SEP${entry.message.replace(WARN_FIELD_SEP, " ")}"
        }
        prefs.edit()
            .putString(PREF_WARN_LAST_ID, id)
            .putInt(PREF_WARN_COUNT, count)
            .putString(PREF_WARN_HISTORY, serialized)
            .apply()
    }

    fun giveWarning(level: Int) {
        val cleanId = idInput.trim()
        if (cleanId.isEmpty()) {
            emitFeedback("Pehle ID Likho Ji!", Color(0xFFDC2626))
            return
        }
        val msg = when (level) {
            1 -> "ID $cleanId Ko 1st Warning Di Ji! Sirf Warning Hai Ji, ID Chalegi Ji!"
            2 -> "ID $cleanId Ko 2nd Warning Di Ji! 12 Ghante Tak ID Nahi Uthegi Ji!"
            3 -> "ID $cleanId Ko 3rd Warning Di Ji! 24 Ghante Tak ID Nahi Uthegi Ji!"
            else -> "ID $cleanId Ko 4th Warning Di Ji! ID Band Ho Gayi Ji! Ab Appeal Karna Padega Ji!"
        }
        activeId = cleanId
        warningCount = level
        val updated = listOf(WarningLogEntry(cleanId, level, msg)) + warningHistory
        persistState(activeId, warningCount, updated)
        emitFeedback(msg, if (level == 4) Color(0xFFDC2626) else Color(0xFFEA580C))
    }

    fun openByAppeal() {
        val cleanId = idInput.trim()
        val guarantee = guaranteeInput.trim()
        if (cleanId.isEmpty()) {
            emitFeedback("Pehle ID Likho Ji!", Color(0xFFDC2626))
            return
        }
        if (guarantee.isEmpty()) {
            emitFeedback("Pehle 4-5 Guarantee Wale Logon Ke Naam Likho Ji!", Color(0xFFDC2626))
            return
        }
        val msg = "ID $cleanId Khol Di Ji! 4-5 Logon ($guarantee) Ki Guarantee Pe! Ab Dobara Galti Ki To Phir Band Hogi Ji!"
        activeId = cleanId
        warningCount = 0
        val updated = listOf(WarningLogEntry(cleanId, 0, msg)) + warningHistory
        persistState(activeId, warningCount, updated)
        guaranteeInput = ""
        emitFeedback(msg, Color(0xFF15803D))
    }

    fun resetWarning() {
        warningCount = 0
        persistState(activeId, 0, warningHistory)
        emitFeedback("Warning Hata Di Ji!", Color(0xFF15803D))
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Orange -> Red Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFFFF9800), Color(0xFFFF1744))))
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "WARNING SYSTEM JI",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp
                )
                Text(
                    text = "1 - 2 - 3 - 4 Warning Wala System",
                    color = PureWhite.copy(alpha = 0.94f),
                    fontFamily = PoppinsFontFamily,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(2.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PureWhite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color(0xFF374151), fontWeight = FontWeight.Bold)) {
                                append("ID: ")
                            }
                            withStyle(SpanStyle(color = Color(0xFF111827), fontWeight = FontWeight.Black)) {
                                append(if (activeId.isBlank()) "-" else activeId)
                            }
                            withStyle(SpanStyle(color = Color(0xFF6B7280))) {
                                append("  |  Warning: ")
                            }
                            withStyle(SpanStyle(color = Color(0xFFDC2626), fontWeight = FontWeight.Black)) {
                                append("$warningCount")
                            }
                        },
                        fontFamily = PoppinsFontFamily,
                        fontSize = 13.5.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(vertical = 8.dp, horizontal = 10.dp)
                            .testTag("warn_header_status")
                    )
                }
            }
        }

        // Control & Appeal Card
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
                    text = "ID Likho Ji:",
                    color = Color(0xFF111827),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )

                OutlinedTextField(
                    value = idInput,
                    onValueChange = { idInput = it.take(32) },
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
                        focusedBorderColor = Color(0xFFFF9800),
                        unfocusedBorderColor = Color(0xFFD1D5DB),
                        focusedTextColor = Color(0xFF111827),
                        unfocusedTextColor = Color(0xFF111827)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("warn_id_input")
                )

                Text(
                    text = "Warning Do Ji:",
                    color = Color(0xFF111827),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )

                // 2x2 Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WarningLevelTile(
                        title = "1st Warning",
                        subtitle = "Sirf Warning",
                        bg = Color(0xFFFFF8E1),
                        borderColor = Color(0xFFFFD700),
                        textColor = Color(0xFF1F1600),
                        selected = warningCount == 1,
                        modifier = Modifier.weight(1f),
                        testTag = "warn_btn_1"
                    ) { giveWarning(1) }
                    WarningLevelTile(
                        title = "2nd Warning",
                        subtitle = "12 Ghante Band",
                        bg = Color(0xFFFFE0B2),
                        borderColor = Color(0xFFFF9800),
                        textColor = Color(0xFF1F1600),
                        selected = warningCount == 2,
                        modifier = Modifier.weight(1f),
                        testTag = "warn_btn_2"
                    ) { giveWarning(2) }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WarningLevelTile(
                        title = "3rd Warning",
                        subtitle = "24 Ghante Band",
                        bg = Color(0xFFFFCCBC),
                        borderColor = Color(0xFFFF5722),
                        textColor = Color(0xFF1F1600),
                        selected = warningCount == 3,
                        modifier = Modifier.weight(1f),
                        testTag = "warn_btn_3"
                    ) { giveWarning(3) }
                    WarningLevelTile(
                        title = "4th Warning",
                        subtitle = "ID Band",
                        bg = Color(0xFFFF1744),
                        borderColor = Color(0xFFB71C1C),
                        textColor = PureWhite,
                        selected = warningCount == 4,
                        modifier = Modifier.weight(1f),
                        testTag = "warn_btn_4"
                    ) { giveWarning(4) }
                }

                // Appeal / Objection Section
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE8F5E9),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Appeal / Objection Aaya Ji? - ID Kholni Hai Ji?",
                            color = Color(0xFF111827),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "4-5 Log Guarantee Denge Ji, Tabhi Khulegi Ji!",
                            color = Color(0xFF4B5563),
                            fontFamily = PoppinsFontFamily,
                            fontSize = 11.5.sp,
                            textAlign = TextAlign.Center
                        )
                        OutlinedTextField(
                            value = guaranteeInput,
                            onValueChange = { guaranteeInput = it.take(120) },
                            placeholder = {
                                Text(
                                    text = "4-5 Guarantee Dene Wale Logon Ke Naam Likho Ji",
                                    fontSize = 11.5.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(22.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF00C853),
                                unfocusedBorderColor = Color(0xFF00C853),
                                focusedContainerColor = PureWhite,
                                unfocusedContainerColor = PureWhite,
                                focusedTextColor = Color(0xFF111827),
                                unfocusedTextColor = Color(0xFF111827)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("warn_guarantee_input")
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(25.dp))
                                .background(Color(0xFF00C853))
                                .clickable { openByAppeal() }
                                .padding(vertical = 12.dp, horizontal = 14.dp)
                                .testTag("warn_appeal_unlock_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "GUARANTEE PE ID KHOL DO JI",
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFF333333))
                                .clickable { resetWarning() }
                                .padding(horizontal = 18.dp, vertical = 9.dp)
                                .testTag("warn_reset_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Warning Hatao",
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                if (!feedbackMsg.isNullOrBlank()) {
                    Text(
                        text = feedbackMsg.orEmpty(),
                        color = feedbackColor,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("warn_feedback_msg")
                    )
                }
            }
        }

        // Warning List History Card
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = PureWhite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Warning List",
                        color = Color(0xFF111827),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.5.sp
                    )
                    if (warningHistory.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF3F4F6))
                                .clickable {
                                    persistState(activeId, warningCount, emptyList())
                                    emitFeedback("Warning List saaf kar di Ji!", Color(0xFF374151))
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("warn_clear_list_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Saaf Karo",
                                color = Color(0xFF374151),
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                if (warningHistory.isEmpty()) {
                    Text(
                        text = "Abhi koi Warning nahi hai Ji!",
                        color = Color(0xFF6B7280),
                        fontFamily = PoppinsFontFamily,
                        fontSize = 12.5.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                } else {
                    warningHistory.forEach { entry ->
                        val rowBg = when (entry.level) {
                            0 -> Color(0xFFE8F5E9)
                            4 -> Color(0xFFFFEBEE)
                            else -> Color(0xFFFFF3E0)
                        }
                        val badgeLabel = when (entry.level) {
                            0 -> "UNLOCKED"
                            4 -> "BAND"
                            else -> "${entry.level} Warning"
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(rowBg)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "$badgeLabel • ID ${entry.userId}",
                                color = if (entry.level == 0) Color(0xFF15803D) else if (entry.level == 4) Color(0xFFB71C1C) else Color(0xFFC2410C),
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.5.sp
                            )
                            Text(
                                text = entry.message,
                                color = Color(0xFF1F2937),
                                fontFamily = PoppinsFontFamily,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WarningLevelTile(
    title: String,
    subtitle: String,
    bg: Color,
    borderColor: Color,
    textColor: Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(
                width = if (selected) 3.dp else 2.dp,
                color = if (selected) Color(0xFF111827) else borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            color = textColor,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            color = textColor.copy(alpha = 0.85f),
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
            maxLines = 1
        )
    }
}

private fun parseWarningHistory(raw: String): List<WarningLogEntry> {
    if (raw.isBlank()) return emptyList()
    return raw.split(WARN_ENTRY_SEP).mapNotNull { chunk ->
        val parts = chunk.split(WARN_FIELD_SEP)
        if (parts.size != 3) null
        else WarningLogEntry(
            userId = parts[0],
            level = parts[1].toIntOrNull() ?: 1,
            message = parts[2]
        )
    }
}
