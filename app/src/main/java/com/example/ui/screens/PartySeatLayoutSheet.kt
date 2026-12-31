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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InkBlack
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

private data class SeatLayoutOption(
    val count: Int,
    val rows: Int,
    val cols: Int
)

private val SEAT_LAYOUT_OPTIONS = listOf(
    SeatLayoutOption(8, rows = 2, cols = 4),
    SeatLayoutOption(10, rows = 2, cols = 5),
    SeatLayoutOption(15, rows = 3, cols = 5),
    SeatLayoutOption(20, rows = 4, cols = 5)
)

private val PickerSheetBg = Color(0xFF1F2127)
private val PreviewBoxBg = Color(0xFF131519)
private val SelectedYellow = Color(0xFFFACC15)
private val ConfirmLime = Color(0xFF84F22E)

/**
 * Seat Layout Picker accessible from "+" -> Room Seat:
 * Tabs: No host | Has a host
 * Cards: 8 (2x4), 10 (2x5), 15 (3x5), 20 (4x5) people with visual mini "+" grid previews
 * Bottom: Bright lime Confirm button
 */
@Composable
fun PartySeatLayoutSheet(
    currentCount: Int,
    currentHasHost: Boolean,
    isHindi: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (count: Int, hasHost: Boolean) -> Unit
) {
    BackHandler(onBack = onDismiss)

    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var selectedHasHost by remember { mutableStateOf(currentHasHost) }
    var selectedCount by remember {
        mutableIntStateOf(if (SEAT_LAYOUT_OPTIONS.any { it.count == currentCount }) currentCount else 8)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.52f))
            .clickable(onClick = onDismiss)
            .testTag("party_seat_layout_sheet"),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            color = PickerSheetBg,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = bottomInset + 16.dp, start = 16.dp, end = 16.dp)
            ) {
                // Top Tabs: No host | Has a host
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf(
                        false to (if (isHindi) "बिना होस्ट" else "No host"),
                        true to (if (isHindi) "होस्ट के साथ" else "Has a host")
                    ).forEach { (isHostTab, label) ->
                        val active = selectedHasHost == isHostTab
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedHasHost = isHostTab }
                                .padding(vertical = 4.dp)
                                .testTag(if (isHostTab) "seat_tab_has_host" else "seat_tab_no_host")
                        ) {
                            Text(
                                text = label,
                                color = if (active) PureWhite else Color(0xFFB5BAC5),
                                fontFamily = PoppinsFontFamily,
                                fontWeight = if (active) FontWeight.Black else FontWeight.Bold,
                                fontSize = 17.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .width(42.dp)
                                    .height(3.5.dp)
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(if (active) SelectedYellow else Color.Transparent)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Balanced 2x2 grid: Row 1 (8, 10) | Row 2 (15, 20)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SEAT_LAYOUT_OPTIONS.take(2).forEach { opt ->
                        SeatLayoutPreviewCard(
                            option = opt,
                            selected = selectedCount == opt.count,
                            showHostOnTop = selectedHasHost,
                            isHindi = isHindi,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedCount = opt.count }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SEAT_LAYOUT_OPTIONS.drop(2).forEach { opt ->
                        SeatLayoutPreviewCard(
                            option = opt,
                            selected = selectedCount == opt.count,
                            showHostOnTop = selectedHasHost,
                            isHindi = isHindi,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedCount = opt.count }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Bright Lime Confirm Button
                Button(
                    onClick = { onConfirm(selectedCount, selectedHasHost) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ConfirmLime,
                        contentColor = InkBlack
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("seat_layout_confirm_btn")
                ) {
                    Text(
                        text = if (isHindi) "Confirm ($selectedCount सीट)" else "Confirm ($selectedCount seats)",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SeatLayoutPreviewCard(
    option: SeatLayoutOption,
    selected: Boolean,
    showHostOnTop: Boolean,
    isHindi: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("seat_layout_card_${option.count}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(PreviewBoxBg)
                .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) SelectedYellow else Color.White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(horizontal = 8.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            val dotSize = when {
                option.cols >= 5 && option.rows >= 4 -> 11.dp
                option.rows >= 4 -> 12.dp
                option.cols >= 5 -> 13.dp
                else -> 15.dp
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(if (option.rows >= 4) 3.dp else 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (showHostOnTop) {
                    Box(
                        modifier = Modifier
                            .size(dotSize + 3.dp)
                            .clip(CircleShape)
                            .background(SelectedYellow.copy(alpha = 0.85f))
                    )
                }
                for (r in 0 until option.rows) {
                    Row(horizontalArrangement = Arrangement.spacedBy(if (option.cols >= 5) 3.dp else 4.dp)) {
                        for (c in 0 until option.cols) {
                            Box(
                                modifier = Modifier
                                    .size(dotSize)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4B5563).copy(alpha = 0.90f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = Color(0xFF9CA3AF),
                                    modifier = Modifier.size(dotSize * 0.65f)
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = if (isHindi) "${option.count} सीट" else "${option.count} seats",
            color = PureWhite,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp,
            textAlign = TextAlign.Center
        )
    }
}
