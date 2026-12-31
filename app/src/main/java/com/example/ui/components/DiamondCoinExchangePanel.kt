package com.example.ui.components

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

/**
 * Exact exchange rate requested for all Punjab Club IDs:
 * 10 Diamonds <-> 1,000 Coins (i.e., 1 Diamond = 100 Coins)
 */
const val COINS_PER_DIAMOND = 100

/**
 * Reusable two-way Badli (Exchange) card available to ALL IDs:
 * 1) Diamond -> Coins (10 Diamond = 1000 Coins)
 * 2) Coins -> Diamond (1000 Coins = 10 Diamond)
 *
 * Shows live conversion preview, numeric inputs, separate action buttons,
 * and rejects insufficient balance with "Balance kam hai".
 */
@Composable
fun DiamondCoinExchangePanel(
    diamonds: Int,
    coins: Int,
    onDiamondToCoins: (diamondAmount: Int) -> Boolean,
    onCoinsToDiamond: (coinAmount: Int) -> Boolean,
    modifier: Modifier = Modifier
) {
    var diamondInput by remember { mutableStateOf("10") }
    var coinInput by remember { mutableStateOf("1000") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    val parsedDiamonds = diamondInput.filter { it.isDigit() }.toIntOrNull() ?: 0
    val previewCoinsGain = parsedDiamonds * COINS_PER_DIAMOND

    val parsedCoins = coinInput.filter { it.isDigit() }.toIntOrNull() ?: 0
    val previewDiamondGain = parsedCoins / COINS_PER_DIAMOND
    val exactCoinCost = previewDiamondGain * COINS_PER_DIAMOND

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("badli_exchange_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Rate & Diamond-only gifting notice
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0E1B3D))
                .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Badli (Sabhi ID): 10 💎 ⇄ 1000 Coins",
                color = Color(0xFF7DD3FC),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.5.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Board par Gifting sirf Diamond ki gini jayegi",
                color = PureWhite.copy(alpha = 0.80f),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                textAlign = TextAlign.Center
            )
        }

        if (statusMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isError) Color(0xFF450A0A) else Color(0xFF052E16))
                    .border(
                        1.2.dp,
                        if (isError) Color(0xFFF87171) else Color(0xFF4ADE80),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .testTag("badli_status_message"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = statusMessage.orEmpty(),
                    color = if (isError) Color(0xFFFECACA) else Color(0xFF86EFAC),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // ============ OPTION 1: DIAMOND -> COINS ============
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF172554))
                .border(1.2.dp, Color(0xFF38BDF8).copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "1. Diamond → Coins",
                    color = Color(0xFF7DD3FC),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp
                )
                Text(
                    text = "💎 $diamonds",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            OutlinedTextField(
                value = diamondInput,
                onValueChange = { raw ->
                    diamondInput = raw.filter { it.isDigit() }.take(7)
                },
                label = { Text("Diamond likhein", fontSize = 12.sp) },
                placeholder = { Text("10") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF38BDF8),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = PureWhite,
                    focusedLabelColor = Color(0xFF7DD3FC),
                    unfocusedLabelColor = PureWhite.copy(alpha = 0.7f),
                    cursorColor = Color(0xFF38BDF8)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("badli_diamond_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(10, 50, 100).forEach { preset ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1E3A8A))
                            .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .clickable { diamondInput = preset.toString() }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$preset 💎",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }

            Text(
                text = "Milega: +$previewCoinsGain Coins",
                color = ClubYellow,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )

            Button(
                onClick = {
                    when {
                        parsedDiamonds <= 0 -> {
                            isError = true
                            statusMessage = "Kam se kam 1 Diamond likhein"
                        }
                        diamonds < parsedDiamonds -> {
                            isError = true
                            statusMessage = "Balance kam hai"
                        }
                        else -> {
                            val ok = onDiamondToCoins(parsedDiamonds)
                            if (ok) {
                                isError = false
                                statusMessage = "Badli safal! -$parsedDiamonds 💎 → +$previewCoinsGain Coins"
                            } else {
                                isError = true
                                statusMessage = "Balance kam hai"
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0EA5E9),
                    contentColor = PureWhite
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("badli_btn_diamond_to_coins")
            ) {
                Text(
                    text = "Diamond → Coins Badlo",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp,
                    maxLines = 1
                )
            }
        }

        // ============ OPTION 2: COINS -> DIAMOND ============
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF2B2108))
                .border(1.2.dp, ClubYellow.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "2. Coins → Diamond",
                    color = ClubYellow,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp
                )
                Text(
                    text = "🪙 $coins",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            OutlinedTextField(
                value = coinInput,
                onValueChange = { raw ->
                    coinInput = raw.filter { it.isDigit() }.take(8)
                },
                label = { Text("Coins likhein (1000 = 10 💎)", fontSize = 12.sp) },
                placeholder = { Text("1000") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ClubYellow,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = PureWhite,
                    focusedLabelColor = ClubYellow,
                    unfocusedLabelColor = PureWhite.copy(alpha = 0.7f),
                    cursorColor = ClubYellow
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("badli_coins_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(1000, 5000, 10000).forEach { preset ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF422006))
                            .border(1.dp, ClubYellow.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .clickable { coinInput = preset.toString() }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$preset",
                            color = ClubYellow,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }

            Text(
                text = "Milega: +$previewDiamondGain 💎 (Katega: $exactCoinCost Coins)",
                color = Color(0xFF7DD3FC),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )

            Button(
                onClick = {
                    when {
                        parsedCoins < COINS_PER_DIAMOND -> {
                            isError = true
                            statusMessage = "Kam se kam 100 Coins (= 1 💎) likhein"
                        }
                        coins < exactCoinCost -> {
                            isError = true
                            statusMessage = "Balance kam hai"
                        }
                        else -> {
                            val ok = onCoinsToDiamond(exactCoinCost)
                            if (ok) {
                                isError = false
                                statusMessage = "Badli safal! -$exactCoinCost Coins → +$previewDiamondGain 💎"
                            } else {
                                isError = true
                                statusMessage = "Balance kam hai"
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ClubYellow,
                    contentColor = Color(0xFF1A1200)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("badli_btn_coins_to_diamond")
            ) {
                Text(
                    text = "Coins → Diamond Badlo",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp,
                    maxLines = 1
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
    }
}
