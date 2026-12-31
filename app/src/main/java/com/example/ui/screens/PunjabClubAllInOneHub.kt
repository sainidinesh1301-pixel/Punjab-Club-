package com.example.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

private const val HUB_PREFS = "punjab_club_hub_prefs"

/**
 * All-in-One Punjab Club Hub (Demo / Preview Wallet, VIP Manager, Theme Picker & Item Studio):
 * - #finalBox golden header (supports live Photo / Animated GIF background)
 * - 3 stat cards: Diamond | Coin | VIP
 * - Theme controls: Photo Theme | GIF Theme | Hatao (zero-permission PickVisualMedia)
 * - Diamond builder: custom input + BANAO + (+100 / +1000 / Unlimited)
 * - VIP 1 / VIP 2 / SVIP preview selector + UPI input (explicitly labeled Demo / No real charge)
 * - 6 Craft items: Coin, Gift, Frame, Car, Crown, Star
 * Persists demo balances locally via SharedPreferences.
 */
@Composable
fun PunjabClubAllInOneHubScreen(
    displayName: String = "P R Saini",
    onBack: () -> Unit,
    onCustomThemeChanged: ((CustomRoomThemeItem?) -> Unit)? = null,
    canManageThemes: Boolean = ThemeAdminAccess.canManageThemes(displayName),
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE) }
    val imageLoader = rememberGifEnabledImageLoader(context)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    var diamonds by remember { mutableLongStateOf(prefs.getLong("diamonds", 0L)) }
    var coins by remember { mutableLongStateOf(prefs.getLong("coins", 0L)) }
    var vipTier by remember { mutableStateOf(prefs.getString("vip_tier", "NO") ?: "NO") }
    var selectedVipDraft by remember { mutableStateOf(if (vipTier == "NO") "VIP 2" else vipTier) }
    var diamondInput by remember { mutableStateOf("") }
    var themeUri by remember { mutableStateOf(prefs.getString("theme_uri", null)) }
    var themeIsGif by remember { mutableStateOf(prefs.getBoolean("theme_is_gif", false)) }

    var giftCount by remember { mutableIntStateOf(prefs.getInt("craft_gift", 0)) }
    var frameCount by remember { mutableIntStateOf(prefs.getInt("craft_frame", 0)) }
    var carCount by remember { mutableIntStateOf(prefs.getInt("craft_car", 0)) }
    var crownCount by remember { mutableIntStateOf(prefs.getInt("craft_crown", 0)) }
    var starCount by remember { mutableIntStateOf(prefs.getInt("craft_star", 0)) }

    var statusMsg by remember { mutableStateOf<String?>(null) }
    var statusColor by remember { mutableStateOf(Color(0xFF16A34A)) }
    var selectedHubStat by remember { mutableStateOf<String?>(null) }

    fun saveLong(key: String, value: Long) = prefs.edit().putLong(key, value).apply()
    fun saveInt(key: String, value: Int) = prefs.edit().putInt(key, value).apply()
    fun saveStr(key: String, value: String?) {
        if (value == null) prefs.edit().remove(key).apply()
        else prefs.edit().putString(key, value).apply()
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && canManageThemes) {
            themeUri = uri.toString()
            themeIsGif = false
            prefs.edit().putString("theme_uri", themeUri).putBoolean("theme_is_gif", false).apply()
            onCustomThemeChanged?.invoke(
                CustomRoomThemeItem(
                    id = "hub_photo_${System.currentTimeMillis()}",
                    name = "Photo Theme",
                    uriString = uri.toString(),
                    type = CustomThemeMediaType.PHOTO,
                    emoji = ""
                )
            )
            statusMsg = "Theme Lag Gayi Ji!"
            statusColor = Color(0xFF16A34A)
        }
    }

    val gifPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && canManageThemes) {
            themeUri = uri.toString()
            themeIsGif = true
            prefs.edit().putString("theme_uri", themeUri).putBoolean("theme_is_gif", true).apply()
            onCustomThemeChanged?.invoke(
                CustomRoomThemeItem(
                    id = "hub_gif_${System.currentTimeMillis()}",
                    name = "GIF Theme",
                    uriString = uri.toString(),
                    type = CustomThemeMediaType.GIF,
                    emoji = ""
                )
            )
            statusMsg = "GIF Theme Lag Gayi Ji!"
            statusColor = Color(0xFFFF4081)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6))
            .navigationBarsPadding()
            .testTag("punjab_club_all_in_one_hub")
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhite)
                .padding(top = topInset + 4.dp, bottom = 6.dp, start = 4.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("punjab_hub_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFF111827)
                )
            }
            Text(
                text = "Punjab Club Hub",
                color = Color(0xFF111827),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 17.sp,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFFFEF3C7))
                    .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(50.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "DEMO MODE",
                    color = Color(0xFF92400E),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 9.5.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // ================= TOP - PUNJAB CLUB GOLDEN HEADER (#finalBox) =================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFFFD700), Color(0xFFFFA000))
                        )
                    )
                    .testTag("hub_final_box")
            ) {
                if (!themeUri.isNullOrBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(themeUri)
                            .crossfade(true)
                            .build(),
                        imageLoader = imageLoader,
                        contentDescription = "Hub Theme",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color.Black.copy(alpha = 0.28f))
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "👑 PUNJAB CLUB Hub",
                        color = if (themeUri != null) PureWhite else Color(0xFF1F1600),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp
                    )
                    Text(
                        text = "Demo • ${if (displayName.isNotBlank() && displayName != "P R Saini") displayName else "Dinesh Saini Ji"}",
                        color = if (themeUri != null) PureWhite.copy(alpha = 0.92f) else Color(0xFF3E2C00),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HubStatPill(
                            label = "💎 Diamond",
                            value = formatHubNumber(diamonds),
                            isSelected = selectedHubStat == "Diamond",
                            onClick = { selectedHubStat = if (selectedHubStat == "Diamond") null else "Diamond" },
                            modifier = Modifier.weight(1f),
                            testTag = "hub_diamond_count"
                        )
                        HubStatPill(
                            label = "🪙 Coin",
                            value = formatHubNumber(coins),
                            isSelected = selectedHubStat == "Coin",
                            onClick = { selectedHubStat = if (selectedHubStat == "Coin") null else "Coin" },
                            modifier = Modifier.weight(1f),
                            testTag = "hub_coin_count"
                        )
                        HubStatPill(
                            label = "👑 VIP",
                            value = vipTier,
                            isSelected = selectedHubStat == "VIP",
                            onClick = { selectedHubStat = if (selectedHubStat == "VIP") null else "VIP" },
                            modifier = Modifier.weight(1f),
                            testTag = "hub_vip_value"
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HubGreenActionButton(
                            text = "+ Coin",
                            modifier = Modifier.weight(1f),
                            testTag = "hub_quick_add_coin_btn"
                        ) {
                            coins = (coins + 1000L).coerceAtMost(999_999_999L)
                            saveLong("coins", coins)
                            statusMsg = "+1000 Coin Mil Gaye Ji! 🪙"
                            statusColor = Color(0xFF16A34A)
                        }
                        HubGreenActionButton(
                            text = "+ Diamond",
                            modifier = Modifier.weight(1f),
                            testTag = "hub_quick_add_diamond_btn"
                        ) {
                            diamonds = (diamonds + 1000L).coerceAtMost(999_999_999L)
                            saveLong("diamonds", diamonds)
                            statusMsg = "+1000 Diamond Mil Gaye Ji! 💎"
                            statusColor = Color(0xFF16A34A)
                        }
                        HubGoldActionButton(
                            text = "VIP Level",
                            modifier = Modifier.weight(1f),
                            testTag = "hub_quick_vip_level_btn"
                        ) {
                            vipTier = if (vipTier == "YES 👑") "NO" else "YES 👑"
                            saveStr("vip_tier", vipTier)
                            statusMsg = if (vipTier == "YES 👑") "VIP Level Active: YES 👑" else "VIP Level: NO"
                            statusColor = Color(0xFF7C3AED)
                        }
                    }
                }
            }

            // ================= 1. THEME - GIF + PHOTO (ADMIN ONLY: Anuj & Rishi) =================
            if (canManageThemes) {
                Surface(shape = RoundedCornerShape(14.dp), color = PureWhite, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "THEME - GIF + PHOTO",
                            color = Color(0xFF111827),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.5.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            HubColorPill(
                                text = "Photo",
                                bg = Color(0xFF2196F3),
                                modifier = Modifier.weight(1f),
                                testTag = "hub_photo_theme_btn"
                            ) {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                            HubColorPill(
                                text = "GIF",
                                bg = Color(0xFFFF4081),
                                modifier = Modifier.weight(1f),
                                testTag = "hub_gif_theme_btn"
                            ) {
                                gifPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.SingleMimeType("image/gif")))
                            }
                            HubColorPill(
                                text = "Hatao",
                                bg = Color(0xFF333333),
                                modifier = Modifier.weight(0.9f),
                                testTag = "hub_clear_theme_btn"
                            ) {
                                themeUri = null
                                saveStr("theme_uri", null)
                                onCustomThemeChanged?.invoke(null)
                                statusMsg = "Theme Hata Di Ji!"
                                statusColor = Color(0xFFDC2626)
                            }
                        }
                    }
                }
            }

            // ================= 2. DIAMOND BANAO - JITNE CHAHO UTNE (PREVIEW) =================
            Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFFE3F2FD), modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "DIAMOND BANAO (DEMO WALLET)",
                        color = Color(0xFF0D47A1),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = diamondInput,
                            onValueChange = { if (it.length <= 9) diamondInput = it.filter(Char::isDigit) },
                            placeholder = { Text("Kitne? Ex: 1000", fontSize = 13.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(20.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = PureWhite,
                                unfocusedContainerColor = PureWhite,
                                focusedBorderColor = Color(0xFF2196F3),
                                unfocusedBorderColor = Color(0xFF64B5F6),
                                focusedTextColor = Color(0xFF111827),
                                unfocusedTextColor = Color(0xFF111827)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hub_diamond_input")
                        )
                        HubColorPill(
                            text = "BANAO",
                            bg = Color(0xFF2196F3),
                            testTag = "hub_diamond_build_btn"
                        ) {
                            val n = diamondInput.toLongOrNull()
                            if (n == null || n <= 0L) {
                                statusMsg = "Pehle Number Likho Ji!"
                                statusColor = Color(0xFFDC2626)
                            } else {
                                diamonds = (diamonds + n).coerceAtMost(999_999_999L)
                                saveLong("diamonds", diamonds)
                                diamondInput = ""
                                statusMsg = "$n Demo Diamond Ban Gaye Ji!"
                                statusColor = Color(0xFF1565C0)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HubColorPill(
                            text = "+100",
                            bg = PureWhite,
                            textColor = Color(0xFF111827),
                            modifier = Modifier.weight(1f),
                            testTag = "hub_diamond_add_100"
                        ) {
                            diamonds = (diamonds + 100L).coerceAtMost(999_999_999L)
                            saveLong("diamonds", diamonds)
                            statusMsg = "100 Demo Diamond Mil Gaye Ji!"
                            statusColor = Color(0xFF1565C0)
                        }
                        HubColorPill(
                            text = "+1000",
                            bg = PureWhite,
                            textColor = Color(0xFF111827),
                            modifier = Modifier.weight(1f),
                            testTag = "hub_diamond_add_1000"
                        ) {
                            diamonds = (diamonds + 1000L).coerceAtMost(999_999_999L)
                            saveLong("diamonds", diamonds)
                            statusMsg = "1000 Demo Diamond Mil Gaye Ji!"
                            statusColor = Color(0xFF1565C0)
                        }
                        HubColorPill(
                            text = "UNLIMITED",
                            bg = Color(0xFF00C853),
                            modifier = Modifier.weight(1.25f),
                            testTag = "hub_diamond_add_unlimited"
                        ) {
                            diamonds = (diamonds + 999_999L).coerceAtMost(999_999_999L)
                            saveLong("diamonds", diamonds)
                            statusMsg = "999999 Demo Diamond Mil Gaye Ji!"
                            statusColor = Color(0xFF15803D)
                        }
                    }
                }
            }

            // ================= 3. GPAY - DINESH SAINI JI ID RECHARGE =================
            DineshSainiUpiCard(
                vipTier = vipTier,
                selectedVipDraft = selectedVipDraft,
                onSelectVipDraft = { selectedVipDraft = it },
                onVipChanged = { newTier, _ ->
                    vipTier = newTier
                    saveStr("vip_tier", newTier)
                },
                onRemoveVip = {
                    vipTier = "NO"
                    saveStr("vip_tier", "NO")
                },
                onStatus = { msg, color ->
                    statusMsg = msg
                    statusColor = color
                }
            )

            // ================= 3B. WARNING SYSTEM 1-2-3-4 + APPEAL =================
            PunjabWarningSystemCard(
                onStatus = { msg, color ->
                    statusMsg = msg
                    statusColor = color
                }
            )

            // ================= 4. KAUNSE KAUNSE BANAO (3x2 CRAFT STUDIO) =================
            Surface(shape = RoundedCornerShape(14.dp), color = PureWhite, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "KAUNSE KAUNSE BANAO",
                        color = Color(0xFF111827),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.5.sp
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HubCraftTile("Coin", "$coins", Color(0xFFFFF8E1), Color(0xFFFFD700), Modifier.weight(1f), "hub_craft_coin") {
                            coins += 1L
                            saveLong("coins", coins)
                            statusMsg = "Coin Ban Gaya Ji!"
                            statusColor = Color(0xFF16A34A)
                        }
                        HubCraftTile("Gift", "$giftCount", Color(0xFFFCE4EC), Color(0xFFFF4081), Modifier.weight(1f), "hub_craft_gift") {
                            giftCount += 1; coins += 1L
                            saveInt("craft_gift", giftCount); saveLong("coins", coins)
                            statusMsg = "Gift Ban Gaya Ji!"
                            statusColor = Color(0xFF16A34A)
                        }
                        HubCraftTile("Frame", "$frameCount", Color(0xFFE8F5E9), Color(0xFF00C853), Modifier.weight(1f), "hub_craft_frame") {
                            frameCount += 1; coins += 1L
                            saveInt("craft_frame", frameCount); saveLong("coins", coins)
                            statusMsg = "Frame Ban Gaya Ji!"
                            statusColor = Color(0xFF16A34A)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HubCraftTile("Car", "$carCount", Color(0xFFE3F2FD), Color(0xFF2196F3), Modifier.weight(1f), "hub_craft_car") {
                            carCount += 1; coins += 1L
                            saveInt("craft_car", carCount); saveLong("coins", coins)
                            statusMsg = "Car Ban Gayi Ji!"
                            statusColor = Color(0xFF16A34A)
                        }
                        HubCraftTile("Crown", "$crownCount", Color(0xFFF3E5F5), Color(0xFF9C27B0), Modifier.weight(1f), "hub_craft_crown") {
                            crownCount += 1; coins += 1L
                            saveInt("craft_crown", crownCount); saveLong("coins", coins)
                            statusMsg = "Crown Ban Gaya Ji!"
                            statusColor = Color(0xFF16A34A)
                        }
                        HubCraftTile("Star", "$starCount", Color(0xFFFFF3E0), Color(0xFFFF9800), Modifier.weight(1f), "hub_craft_star") {
                            starCount += 1; coins += 1L
                            saveInt("craft_star", starCount); saveLong("coins", coins)
                            statusMsg = "Star Ban Gaya Ji!"
                            statusColor = Color(0xFF16A34A)
                        }
                    }
                }
            }

            // ================= 5. ANUJ + RISHI — 2 ID CHALU JI =================
            AnujRishiDualIdCard()

            if (!statusMsg.isNullOrBlank()) {
                Text(
                    text = statusMsg.orEmpty(),
                    color = statusColor,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .testTag("hub_status_msg")
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

private fun formatHubNumber(n: Long): String = when {
    n >= 1_000_000L -> "${n / 1_000_000L}.${(n % 1_000_000L) / 100_000L}M"
    n >= 10_000L -> "${n / 1_000L}k"
    else -> n.toString()
}

@Composable
private fun HubStatPill(
    label: String,
    value: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
    testTag: String
) {
    val bg = when {
        isSelected && label.contains("Diamond") -> Color(0xFF2563EB) // Blue
        isSelected && label.contains("Coin") -> Color(0xFFEAB308) // Yellow
        isSelected && label.contains("VIP") -> Color(0xFF7C3AED) // Purple / Baingani
        else -> PureWhite
    }
    val contentColor = if (isSelected) PureWhite else Color(0xFF111827)
    val labelColor = if (isSelected) PureWhite.copy(alpha = 0.9f) else Color(0xFF6B7280)

    Column(
        modifier = modifier
            .scale(if (isSelected) 1.08f else 1f)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = if (isSelected) 9.dp else 7.dp, horizontal = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = labelColor,
            fontFamily = PoppinsFontFamily,
            fontSize = if (isSelected) 11.sp else 10.sp,
            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
            maxLines = 1
        )
        Text(
            text = value,
            color = contentColor,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = if (isSelected) 15.sp else 13.5.sp,
            maxLines = 1,
            modifier = Modifier.testTag("${testTag}_val")
        )
    }
}

@Composable
private fun HubGreenActionButton(
    text: String,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF22C55E), Color(0xFF16A34A))
                )
            )
            .border(1.2.dp, Color(0xFF4ADE80), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 9.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = PureWhite,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 13.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun HubGoldActionButton(
    text: String,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFFD54F), Color(0xFFFFB300))
                )
            )
            .border(1.2.dp, Color(0xFFFFA000), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 9.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color(0xFF3E2723),
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 13.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun HubColorPill(
    text: String,
    bg: Color,
    textColor: Color = PureWhite,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun HubCraftTile(
    title: String,
    countText: String,
    bg: Color,
    border: Color,
    modifier: Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            color = Color(0xFF111827),
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            maxLines = 1
        )
        Text(
            text = countText,
            color = Color(0xFF4B5563),
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 10.sp
        )
    }
}
