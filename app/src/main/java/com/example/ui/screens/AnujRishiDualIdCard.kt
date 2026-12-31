package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

private const val DUAL_ID_PREFS = "punjab_club_dual_id_prefs"

/**
 * Native Jetpack Compose version of the user's "PUNJAB CLUB - 2 ID CHALU JI" control panel:
 * - 1st ID: Anuj Saini (2081878495 | VIP 1 | Lv 30 | Party)
 * - 2nd ID: Rishi Saini (2023702660 | VIP 13 | Lv 52 | Mars)
 * - Separate activate buttons + "Dono ID Ek Saath Chalu Karo Ji" button
 * Persists activation state locally in SharedPreferences.
 */
@Composable
fun AnujRishiDualIdCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences(DUAL_ID_PREFS, Context.MODE_PRIVATE) }

    var anujActive by remember { mutableStateOf(prefs.getBoolean("anuj_active", false)) }
    var rishiActive by remember { mutableStateOf(prefs.getBoolean("rishi_active", false)) }
    var anujMsg by remember {
        mutableStateOf(
            if (anujActive) "Anuj ID 2081878495 Chalu Ho Gayi Ji!" else ""
        )
    }
    var rishiMsg by remember {
        mutableStateOf(
            if (rishiActive) "Rishi ID 2023702660 Chalu Ho Gayi Ji!" else ""
        )
    }
    var donoMsg by remember {
        mutableStateOf(
            when {
                anujActive && rishiActive -> "DONO ID CHALU HO GAYI JI! Anuj 2081878495 + Rishi 2023702660"
                anujActive -> "Anuj Wali ID Chalu Hai Ji!"
                rishiActive -> "Rishi Wali ID Chalu Hai Ji!"
                else -> ""
            }
        )
    }

    fun activateAnuj() {
        anujActive = true
        prefs.edit().putBoolean("anuj_active", true).apply()
        anujMsg = "Anuj ID 2081878495 Chalu Ho Gayi Ji!"
        donoMsg = if (rishiActive) {
            "DONO ID CHALU HO GAYI JI! Anuj 2081878495 + Rishi 2023702660"
        } else {
            "Anuj Wali ID Chalu Hai Ji!"
        }
    }

    fun activateRishi() {
        rishiActive = true
        prefs.edit().putBoolean("rishi_active", true).apply()
        rishiMsg = "Rishi ID 2023702660 Chalu Ho Gayi Ji!"
        donoMsg = if (anujActive) {
            "DONO ID CHALU HO GAYI JI! Anuj 2081878495 + Rishi 2023702660"
        } else {
            "Rishi Wali ID Chalu Hai Ji!"
        }
    }

    fun activateBoth() {
        anujActive = true
        rishiActive = true
        prefs.edit()
            .putBoolean("anuj_active", true)
            .putBoolean("rishi_active", true)
            .apply()
        anujMsg = "Anuj ID 2081878495 Chalu"
        rishiMsg = "Rishi ID 2023702660 Chalu"
        donoMsg = "DONO ID CHALU HO GAYI JI! Anuj 2081878495 + Rishi 2023702660"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("anuj_rishi_dual_id_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Gradient Header: #FFD700 -> #FF4081
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(15.dp))
                .background(
                    Brush.horizontalGradient(listOf(Color(0xFFFFD700), Color(0xFFFF4081)))
                )
                .padding(15.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "PUNJAB CLUB - 2 ID CHALU JI",
                    color = Color(0xFF1F1600),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.5.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Anuj + Rishi - Dono Chalu Hai Ji!",
                    color = Color(0xFF2D1608),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // 1st ID - Anuj Saini (2081878495)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = PureWhite,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (anujActive) 1.5.dp else 0.dp,
                    color = if (anujActive) Color(0xFFFF4081) else Color.Transparent,
                    shape = RoundedCornerShape(12.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "1st ID - अनुज सैनी",
                    color = Color(0xFF111827),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.5.sp
                )
                Text(
                    text = "ID: 2081878495 | VIP 1 | Lv 30 | Party",
                    color = Color(0xFF374151),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFFFF4081))
                        .clickable { activateAnuj() }
                        .testTag("dual_id_activate_anuj_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "ANUJ WALI ID CHALU KARO JI",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }
                if (anujMsg.isNotEmpty()) {
                    Text(
                        text = anujMsg,
                        color = Color(0xFF16A34A),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("dual_id_anuj_msg")
                    )
                }
            }
        }

        // 2nd ID - Rishi Saini (2023702660)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = PureWhite,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (rishiActive) 1.5.dp else 0.dp,
                    color = if (rishiActive) Color(0xFF2196F3) else Color.Transparent,
                    shape = RoundedCornerShape(12.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "2nd ID - ऋषि सैनी",
                    color = Color(0xFF111827),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.5.sp
                )
                Text(
                    text = "ID: 2023702660 | VIP 13 | Lv 52 | Mars",
                    color = Color(0xFF374151),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF2196F3))
                        .clickable { activateRishi() }
                        .testTag("dual_id_activate_rishi_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "RISHI WALI ID CHALU KARO JI",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }
                if (rishiMsg.isNotEmpty()) {
                    Text(
                        text = rishiMsg,
                        color = Color(0xFF2196F3),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("dual_id_rishi_msg")
                    )
                }
            }
        }

        // Combined Gradient Button: #00c853 -> #00BCD4
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(25.dp))
                .background(
                    Brush.horizontalGradient(listOf(Color(0xFF00C853), Color(0xFF00BCD4)))
                )
                .clickable { activateBoth() }
                .testTag("dual_id_activate_both_btn"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "DONO ID EK SAATH CHALU KARO JI",
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 14.5.sp,
                maxLines = 1
            )
        }

        if (donoMsg.isNotEmpty()) {
            Text(
                text = donoMsg,
                color = Color(0xFF16A34A),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 12.5.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .testTag("dual_id_dono_msg")
            )
        }
    }
}
