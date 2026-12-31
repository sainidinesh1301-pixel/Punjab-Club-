package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily
import kotlinx.coroutines.delay

internal val MeTextDark = Color(0xFF1F2937)
internal val MeTextMuted = Color(0xFF8C919C)
internal val MeDivider = Color(0xFFF3F4F6)
internal val MeYellow = Color(0xFFFFD600)
internal val MeGoldBorder = Color(0xFFF5C400)
internal val MeOrange = Color(0xFFF97316)
private val ProfileGreenPill = Color(0xFF34C759)

private enum class MeSubScreen {
    NONE,
    EDIT_PROFILE,
    WALLET,
    SETTINGS,
    PUNJAB_HUB,
    FAMILY,
    OWNER_SELLERS,
    SELLER_PANEL
}

private data class DiamondPack(
    val amount: String,
    val price: String,
    val badge: String? = null
)

private val DIAMOND_PACKS = listOf(
    DiamondPack("370000", "$39.99", "MOST DEAL"),
    DiamondPack("184200", "$19.99", "HOT"),
    DiamondPack("92000", "$9.99", "HOT"),
    DiamondPack("45800", "$4.99", "HOT"),
    DiamondPack("18200", "$1.99", "HOT"),
    DiamondPack("9000", "$0.99", null)
)

private val COIN_PACKS = listOf(
    DiamondPack("1000000", "$19.99", "MOST DEAL"),
    DiamondPack("500000", "$9.99", "HOT"),
    DiamondPack("200000", "$4.99", "HOT"),
    DiamondPack("100000", "$1.99", null),
    DiamondPack("50000", "$0.99", null)
)

/**
 * Clean Profile & Setting hub opened from the "Me" / "मैं" bottom tab:
 * - Top cover with blurred/album photo, completion % pill, share & edit triggers, "Add photos" camera pill
 * - Overlapping circular DP, heart likes counter, display name (P R Saini), User ID (820590) copy
 * - Gender/age pill, location pill, gray Bio bar ("Please fill in the information")
 * - Profile / Setting tabs with yellow underline indicator (no Posts)
 * - Owner Panel hidden inside Profile strictly for Owner ID only; Seller Panel strictly for Seller IDs
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeProfileHubScreen(
    isHindi: Boolean,
    playerName: String,
    onSetLanguage: (Boolean) -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val fontFamily = brandFontFamily(isHindi)

    val profile by UserProfileStore.observe(context).collectAsState()
    var subScreen by remember { mutableStateOf(MeSubScreen.NONE) }
    var diamondBalance by remember { mutableIntStateOf(0) }
    var showShareCard by remember { mutableStateOf(false) }
    var followersDialogTab by remember { mutableStateOf<Int?>(null) }
    var infoDialog by remember { mutableStateOf<Pair<String, String>?>(null) }
    var toastMsg by remember { mutableStateOf<String?>(null) }

    val displayName = profile.nickname.ifBlank { "P R Saini" }
    val userId = profile.userId.ifBlank { "820590" }
    val age = remember(profile.birthday) { UserProfileStore.computeAge(profile.birthday) }
    val completionPercent = remember(profile) { UserProfileStore.computeCompletionPercent(profile) }
    val isFemale = profile.gender.equals("Female", ignoreCase = true)
    val locationLabel = profile.hometown.ifBlank { "Mars" }

    val verifiedOwner by RoomBackgroundStore.observeVerifiedOwner(context).collectAsState()
    val canManageThemes = verifiedOwner != null || ThemeAdminAccess.canManageThemes(displayName, userId)
    val sellerState by SellerStore.observe(context).collectAsState()
    val isOwnerAccount = SellerStore.isOwnerAccount(context, userId, displayName)
    val isSellerAccount = remember(sellerState.sellers, userId) {
        sellerState.sellers.any { it.userId == userId.trim() }
    }

    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            delay(2000L)
            toastMsg = null
        }
    }

    BackHandler(enabled = subScreen != MeSubScreen.NONE) {
        subScreen = MeSubScreen.NONE
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .testTag("me_profile_hub_screen")
    ) {
        when (subScreen) {
            MeSubScreen.EDIT_PROFILE -> {
                EditProfileScreen(
                    isHindi = isHindi,
                    initialProfile = profile,
                    onBack = { subScreen = MeSubScreen.NONE },
                    onSaved = {
                        subScreen = MeSubScreen.NONE
                        toastMsg = if (isHindi) "प्रोफाइल सेव हो गई!" else "Profile saved!"
                    }
                )
            }
            MeSubScreen.WALLET -> {
                MyWalletScreen(
                    diamondBalance = ClubRoomDemoWallet.diamonds,
                    coinBalance = ClubRoomDemoWallet.coins,
                    isHindi = isHindi,
                    onBack = { subScreen = MeSubScreen.NONE },
                    onNotify = { toastMsg = it },
                    onShowInfo = { title, body -> infoDialog = title to body }
                )
            }
            MeSubScreen.SETTINGS -> {
                MeSettingsFullScreen(
                    isHindi = isHindi,
                    onSetLanguage = onSetLanguage,
                    onLogout = onLogout,
                    onBack = { subScreen = MeSubScreen.NONE },
                    onNotify = { toastMsg = it }
                )
            }
            MeSubScreen.PUNJAB_HUB -> {
                PunjabClubAllInOneHubScreen(
                    displayName = displayName,
                    onBack = { subScreen = MeSubScreen.NONE },
                    canManageThemes = canManageThemes
                )
            }
            MeSubScreen.FAMILY -> {
                FamilyRootScreen(
                    currentUserName = displayName,
                    isHindi = isHindi,
                    onBack = { subScreen = MeSubScreen.NONE }
                )
            }
            MeSubScreen.OWNER_SELLERS -> {
                OwnerSellerListScreen(
                    isOwner = isOwnerAccount,
                    onBack = { subScreen = MeSubScreen.NONE }
                )
            }
            MeSubScreen.SELLER_PANEL -> {
                SellerDiamondTransferScreen(
                    currentUserId = userId,
                    onBack = { subScreen = MeSubScreen.NONE }
                )
            }
            MeSubScreen.NONE -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = 28.dp)
                    ) {
                        // Top Cover Area (big clear photo matching reference screenshot)
                        val coverPath = profile.albumPaths.firstOrNull()
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(262.dp)
                                .clickable { subScreen = MeSubScreen.EDIT_PROFILE }
                                .testTag("me_cover_add_photos")
                        ) {
                            ProfileImage(
                                path = coverPath,
                                fallbackRes = R.drawable.img_punjab_club_sher_hero,
                                contentDescription = "Profile cover",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(if (coverPath == null) Modifier.blur(12.dp) else Modifier)
                            )
                            // Subtle top & bottom gradient scrim so white icons & heart count stay readable
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.Black.copy(alpha = 0.45f),
                                                Color.Transparent,
                                                Color.Black.copy(alpha = if (coverPath == null) 0.50f else 0.56f)
                                            )
                                        )
                                    )
                            )

                            // Top Bar inside cover: left back arrow, right green % pill + white share button
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = topInset + 6.dp, start = 6.dp, end = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(
                                    onClick = onBack,
                                    modifier = Modifier.testTag("me_top_back_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back",
                                        tint = PureWhite,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Green completion pill (e.g., 57% >)
                                    Row(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(50.dp))
                                            .background(ProfileGreenPill)
                                            .clickable { subScreen = MeSubScreen.EDIT_PROFILE }
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                            .testTag("me_completion_pill"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = null,
                                            tint = PureWhite,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "$completionPercent%",
                                            color = PureWhite,
                                            fontFamily = PoppinsFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = PureWhite,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(PureWhite)
                                            .clickable { showShareCard = true }
                                            .testTag("me_share_profile_btn"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Reply,
                                            contentDescription = "Share profile",
                                            tint = Color(0xFF1F2937),
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }

                            // Show "Add photos" camera CTA only when no cover photo is set yet
                            if (coverPath == null) {
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(top = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(126.dp)
                                            .height(50.dp)
                                            .clip(RoundedCornerShape(25.dp))
                                            .background(Color.White.copy(alpha = 0.26f))
                                            .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(25.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CameraAlt,
                                            contentDescription = "Add photos",
                                            tint = PureWhite,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Add photos",
                                        color = PureWhite,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Add fancy photos to attract more people!",
                                        color = PureWhite.copy(alpha = 0.88f),
                                        fontFamily = fontFamily,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }

                            // Floating Heart Likes Badge over bottom-right of cover photo (matches red circle in screenshot)
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 18.dp, bottom = 14.dp)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50.dp))
                                    .clickable { UserProfileStore.toggleLike(context) }
                                    .padding(horizontal = 4.dp, vertical = 4.dp)
                                    .testTag("me_heart_likes_pill"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .shadow(4.dp, CircleShape)
                                        .clip(CircleShape)
                                        .background(PureWhite),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (profile.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "Like profile",
                                        tint = Color(0xFFFF5A3D),
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${profile.likesCount}",
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }

                        // Flat white profile body (straight cover bottom edge matching screenshot)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(PureWhite)
                                .padding(horizontal = 16.dp)
                        ) {
                            // DP overlapping straight bottom edge of cover photo; clean white area on right
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .offset(y = (-44).dp)
                                        .size(92.dp)
                                        .shadow(4.dp, CircleShape)
                                        .clip(CircleShape)
                                        .background(PureWhite)
                                        .border(3.dp, PureWhite, CircleShape)
                                        .clickable { subScreen = MeSubScreen.EDIT_PROFILE }
                                        .testTag("me_profile_avatar_btn")
                                ) {
                                    ProfileImage(
                                        path = profile.avatarPath,
                                        fallbackRes = profile.avatarRes,
                                        contentDescription = displayName,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                    )
                                }
                            }

                            // Name -> Gender/Age + Location pills -> Rounded Bio Pill -> Profile / Setting
                            Column(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = displayName,
                                    color = MeTextDark,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 23.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { subScreen = MeSubScreen.EDIT_PROFILE }
                                        .testTag("me_profile_name_text")
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // Badges row: pink/blue age+gender pill + warm peach location pill
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isFemale) Color(0xFFFCE7F3) else Color(0xFFE0F2FE))
                                            .padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (isFemale) Icons.Rounded.Female else Icons.Rounded.Male,
                                            contentDescription = profile.gender,
                                            tint = if (isFemale) Color(0xFFEC4899) else Color(0xFF0284C7),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "$age",
                                            color = if (isFemale) Color(0xFFDB2777) else Color(0xFF0369A1),
                                            fontFamily = PoppinsFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp
                                        )
                                    }

                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFFFF1E6))
                                            .padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocationOn,
                                            contentDescription = "Location",
                                            tint = Color(0xFFF97316),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = locationLabel,
                                            color = Color(0xFFEA580C),
                                            fontFamily = PoppinsFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Rounded Bio Pill ("Please fill in the information") matching screenshot
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(Color(0xFFF4F5F7))
                                        .clickable { subScreen = MeSubScreen.EDIT_PROFILE }
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                        .testTag("me_bio_bar"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = profile.bio.ifBlank { "Please fill in the information" },
                                        color = if (profile.bio.isBlank()) Color(0xFF4B5563) else MeTextDark,
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Tabs Row: Profile | Setting (Posts removed from Me page)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(28.dp)
                                ) {
                                    MeProfileTabItem(
                                        title = if (isHindi) "प्रोफाइल" else "Profile",
                                        selected = true,
                                        testTag = "me_tab_profile",
                                        onClick = { subScreen = MeSubScreen.NONE }
                                    )
                                    MeProfileTabItem(
                                        title = if (isHindi) "सेटिंग" else "Setting",
                                        selected = false,
                                        testTag = "me_tab_settings",
                                        onClick = { subScreen = MeSubScreen.SETTINGS }
                                    )
                                }
                                HorizontalDivider(color = MeDivider, thickness = 1.dp)

                                Spacer(modifier = Modifier.height(10.dp))

                                // Profile details & shortcuts (Owner Panel hidden inside strictly for Owner ID)
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xFFF9FAFB))
                                                .border(1.dp, MeDivider, RoundedCornerShape(12.dp))
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "ID: $userId",
                                                color = MeTextDark,
                                                fontFamily = PoppinsFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp,
                                                modifier = Modifier.testTag("me_profile_user_id_row")
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Text(
                                                    text = "${profile.followersCount} Followers",
                                                    color = MeTextDark,
                                                    fontFamily = PoppinsFontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 13.5.sp,
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .clickable { followersDialogTab = 0 }
                                                        .padding(vertical = 4.dp)
                                                        .testTag("me_followers_row")
                                                )
                                                Text(
                                                    text = "${profile.followedCount} Followed",
                                                    color = MeTextDark,
                                                    fontFamily = PoppinsFontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 13.5.sp,
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .clickable { followersDialogTab = 1 }
                                                        .padding(vertical = 4.dp)
                                                        .testTag("me_followed_row")
                                                )
                                            }
                                        }
                                        // Basic info card
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xFFF9FAFB))
                                                .border(1.dp, MeDivider, RoundedCornerShape(12.dp))
                                                .padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            ProfileInfoLine(Icons.Rounded.Cake, "Birthday", profile.birthday)
                                            ProfileInfoLine(
                                                if (isFemale) Icons.Rounded.Female else Icons.Rounded.Male,
                                                "Gender",
                                                profile.gender
                                            )
                                            ProfileInfoLine(
                                                Icons.Rounded.LocationOn,
                                                "Hometown",
                                                profile.hometown.ifBlank { "Not set" }
                                            )
                                        }

                                        if (profile.labels.isNotEmpty()) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    text = "Labels",
                                                    color = MeTextDark,
                                                    fontFamily = PoppinsFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp
                                                )
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    profile.labels.forEach { label ->
                                                        Box(
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(50.dp))
                                                                .background(Color(0xFFFFF8D6))
                                                                .border(1.dp, MeYellow, RoundedCornerShape(50.dp))
                                                                .padding(horizontal = 12.dp, vertical = 5.dp)
                                                        ) {
                                                            Text(
                                                                text = label,
                                                                color = MeTextDark,
                                                                fontFamily = PoppinsFontFamily,
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // Quick access rows for existing Club features (Wallet, Family, Hub, Settings)
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(PureWhite)
                                                .border(1.dp, MeDivider, RoundedCornerShape(12.dp))
                                        ) {
                                            MeQuickRow(
                                                icon = Icons.Rounded.AccountBalanceWallet,
                                                tint = Color(0xFFF59E0B),
                                                title = if (isHindi) "वॉलेट" else "Wallet",
                                                testTag = "me_row_wallet"
                                            ) { subScreen = MeSubScreen.WALLET }
                                            if (isOwnerAccount) {
                                                HorizontalDivider(color = MeDivider)
                                                MeQuickRow(
                                                    icon = Icons.Rounded.Groups,
                                                    tint = Color(0xFF7C3AED),
                                                    title = "Owner Panel (${sellerState.sellers.size}/$MAX_SELLERS)",
                                                    testTag = "me_row_owner_sellers"
                                                ) { subScreen = MeSubScreen.OWNER_SELLERS }
                                            }
                                            if (isSellerAccount) {
                                                HorizontalDivider(color = MeDivider)
                                                MeQuickRow(
                                                    icon = Icons.Rounded.Diamond,
                                                    tint = Color(0xFF0EA5E9),
                                                    title = "Seller: Diamond Bhejo & Hisab",
                                                    testTag = "me_row_seller_panel"
                                                ) { subScreen = MeSubScreen.SELLER_PANEL }
                                            }
                                            HorizontalDivider(color = MeDivider)
                                            MeQuickRow(
                                                icon = Icons.Rounded.Groups,
                                                tint = Color(0xFF4F46E5),
                                                title = if (isHindi) "मेरा परिवार • ${FamilyConstants.FAMILY_NAME}" else "My Family • ${FamilyConstants.FAMILY_NAME}",
                                                testTag = "me_row_my_family"
                                            ) { subScreen = MeSubScreen.FAMILY }
                                            HorizontalDivider(color = MeDivider)
                                            MeQuickRow(
                                                icon = Icons.Rounded.AutoAwesome,
                                                tint = Color(0xFFEAB308),
                                                title = "Punjab Club Hub",
                                                testTag = "me_row_punjab_hub"
                                            ) { subScreen = MeSubScreen.PUNJAB_HUB }
                                            HorizontalDivider(color = MeDivider)
                                            MeQuickRow(
                                                icon = Icons.Rounded.Settings,
                                                tint = Color(0xFF22C55E),
                                                title = if (isHindi) "सेटिंग्स" else "Settings",
                                                testTag = "me_row_settings"
                                            ) { subScreen = MeSubScreen.SETTINGS }
                                        }
                                    }
                            }
                        }
                    }
                }
            }
        }

        // Transient dark pill toast
        AnimatedVisibility(
            visible = toastMsg != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFF1F2937).copy(alpha = 0.90f))
                    .padding(horizontal = 18.dp, vertical = 9.dp)
            ) {
                Text(toastMsg.orEmpty(), color = PureWhite, fontFamily = fontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
        if (showShareCard) {
            PunjabClubShareCardDialog(
                displayName = displayName,
                userId = userId,
                avatarPath = profile.avatarPath,
                avatarRes = profile.avatarRes,
                onDismiss = { showShareCard = false },
                onNotify = { toastMsg = it }
            )
        }
        val currentFollowersTab = followersDialogTab
        if (currentFollowersTab != null) {
            FollowersListDialog(
                initialTab = currentFollowersTab,
                isHindi = isHindi,
                onDismiss = { followersDialogTab = null },
                onNotify = { toastMsg = it }
            )
        }
    }

    if (infoDialog != null) {
        val (title, body) = infoDialog!!
        AlertDialog(
            onDismissRequest = { infoDialog = null },
            containerColor = PureWhite,
            shape = RoundedCornerShape(16.dp),
            title = { Text(title, color = MeTextDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = { Text(body, color = Color(0xFF4B5563), fontFamily = fontFamily, fontSize = 13.5.sp, lineHeight = 20.sp) },
            confirmButton = {
                TextButton(onClick = { infoDialog = null }) {
                    Text("OK", color = Color(0xFFEAB308), fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun MeProfileTabItem(
    title: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag)
    ) {
        Text(
            text = title,
            color = if (selected) MeTextDark else MeTextMuted,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.5.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .width(34.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (selected) MeYellow else Color.Transparent)
        )
    }
}

@Composable
private fun ProfileInfoLine(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MeTextMuted, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$label:",
            color = MeTextMuted,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.5.sp
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = value,
            color = MeTextDark,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.5.sp
        )
    }
}

@Composable
private fun MeQuickRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            color = MeTextDark,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MeTextMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

/**
 * Exact "My Wallet" screen retained cleanly inside Profile tab -> Wallet
 */
@Composable
private fun MyWalletScreen(
    diamondBalance: Int,
    coinBalance: Int,
    isHindi: Boolean,
    onBack: () -> Unit,
    onNotify: (String) -> Unit,
    onShowInfo: (String, String) -> Unit
) {
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var selectedTab by remember { mutableStateOf("Coins") }
    var redeemExpanded by remember { mutableStateOf(true) }
    var rechargeExpanded by remember { mutableStateOf(true) }
    var pendingRedeem by remember { mutableStateOf<RedeemDiamondTier?>(null) }
    var pendingRecharge by remember { mutableStateOf<RechargeDiamondTier?>(null) }
    var pendingDiamondPack by remember { mutableStateOf<DiamondPack?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(top = topInset)
            .testTag("my_wallet_screen")
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("wallet_back_btn")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MeTextDark)
            }
            Text(
                text = "My Wallet",
                color = MeTextDark,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Keep Coins and Diamonds green tabs at top
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                WalletCurrencyGreenTabs(
                    selectedTab = selectedTab,
                    diamondBalance = diamondBalance,
                    coinBalance = coinBalance,
                    onSelectTab = { selectedTab = it }
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (selectedTab == "Coins") {
                    val approxUsd = String.format(java.util.Locale.US, "≈$%.2f", coinBalance / 50_000.0)
                    WalletBalanceBannerCard(
                        title = "Current Coins",
                        balance = coinBalance,
                        approxUsdLabel = approxUsd,
                        isDiamondCard = false,
                        onInfoClick = {
                            onShowInfo(
                                "Current Coins",
                                "Coins can be redeemed for Diamonds or used in chat room games and gifts."
                            )
                        },
                        onHistoryClick = {
                            onShowInfo("Coins History", "No transactions yet.")
                        },
                        onFreezeInfoClick = {
                            onShowInfo("To Freeze", "0 Coins are currently frozen.")
                        }
                    )
                } else {
                    WalletBalanceBannerCard(
                        title = "Current Diamonds",
                        balance = diamondBalance,
                        approxUsdLabel = null,
                        isDiamondCard = true,
                        onInfoClick = {
                            onShowInfo(
                                "Current Diamonds",
                                "Recharge 8000 diamonds to get the VIP 1 exclusive privileges."
                            )
                        },
                        onHistoryClick = {
                            onShowInfo("Diamond History", "No transactions yet.")
                        },
                        onFreezeInfoClick = {
                            onShowInfo("To Freeze", "0 Diamonds are currently frozen.")
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedTab == "Coins") {
                // Thick subtle separator matching photo
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(Color(0xFFF3F4F6))
                )

                // Redeem Diamonds collapsible list (yellow coin-cost button on right)
                WalletRedeemDiamondsSection(
                    expanded = redeemExpanded,
                    onToggleExpanded = { redeemExpanded = !redeemExpanded },
                    onSelectTier = { pendingRedeem = it }
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(Color(0xFFF3F4F6))
                )

                // Recharge Diamonds collapsible list (yellow $ button on right)
                WalletRechargeDiamondsSection(
                    expanded = rechargeExpanded,
                    onToggleExpanded = { rechargeExpanded = !rechargeExpanded },
                    onSelectTier = { pendingRecharge = it }
                )

                // Tips section matching photo
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Tips",
                        color = MeTextDark,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "1. Demo wallet values are stored locally for preview — no real-money charges.",
                        color = MeTextMuted,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    )
                    Text(
                        text = "2. Recharging Diamonds unlocks VIP Wealth preview benefits inside rooms.",
                        color = MeTextMuted,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    )
                }
            } else {
                // Diamonds tab pack list with green price buttons
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    DIAMOND_PACKS.forEach { pack ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { pendingDiamondPack = pack }
                                .padding(vertical = 12.dp)
                                .testTag("wallet_pack_${pack.amount}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (pack.badge != null) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (pack.badge == "MOST DEAL") Color(0xFFEAB308) else Color(0xFFEF4444))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(pack.badge, color = PureWhite, fontSize = 8.sp, fontWeight = FontWeight.Black)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = pack.amount,
                                color = MeTextDark,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .width(92.dp)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(Color(0xFF16A34A))
                                    .border(1.5.dp, Color(0xFF15803D), RoundedCornerShape(50.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = pack.price,
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                )
                            }
                        }
                        HorizontalDivider(color = MeDivider, thickness = 1.dp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50.dp))
                    .border(1.dp, Color(0xFFD1D5DB), RoundedCornerShape(50.dp))
                    .clickable {
                        onShowInfo("Wallet Support", "Play Store billing is not connected in this preview build. Contact Punjab Club Support for help.")
                    }
                    .padding(horizontal = 24.dp, vertical = 9.dp)
            ) {
                Text("Support", color = Color(0xFF4B5563), fontFamily = PoppinsFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = buildAnnotatedString {
                    append("Purchase means that you agree ")
                    withStyle(SpanStyle(color = Color(0xFF3B82F6))) { append("Terms of Service") }
                    append(" & ")
                    withStyle(SpanStyle(color = Color(0xFF3B82F6))) { append("Privacy Policy") }
                },
                color = MeTextMuted,
                fontSize = 11.5.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onShowInfo("Terms & Privacy", "Punjab Club Terms of Service & Privacy Policy apply to all virtual items.")
                    }
                    .padding(start = 16.dp, end = 16.dp, bottom = 28.dp)
            )
        }
    }

    // Redeem Diamonds Confirmation (Coins -> Diamonds)
    if (pendingRedeem != null) {
        val tier = pendingRedeem!!
        val canAfford = coinBalance >= tier.coinCost
        AlertDialog(
            onDismissRequest = { pendingRedeem = null },
            containerColor = PureWhite,
            title = {
                Text(
                    text = "Redeem ${tier.diamonds} Diamonds",
                    color = MeTextDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Text(
                    text = if (canAfford) {
                        if (isHindi) {
                            "क्या आप ${tier.coinCostLabel} Coins से ${tier.diamonds} Diamonds लेना चाहते हैं?"
                        } else {
                            "Redeem ${tier.diamonds} Diamonds for ${tier.coinCostLabel} Coins?"
                        }
                    } else {
                        if (isHindi) {
                            "Coins कम हैं! ${tier.coinCostLabel} Coins चाहिए (अभी: ${formatWalletNumber(coinBalance)})."
                        } else {
                            "Not enough Coins. Need ${tier.coinCostLabel} Coins (Current: ${formatWalletNumber(coinBalance)})."
                        }
                    },
                    color = Color(0xFF4B5563),
                    fontSize = 13.5.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (canAfford) {
                            val ok = ClubRoomDemoWallet.buyDiamondsWithCoins(tier.coinCost, tier.diamonds)
                            if (ok) {
                                onNotify("+${tier.diamonds} Diamonds redeemed!")
                            }
                        } else {
                            onNotify(if (isHindi) "Coins कम हैं!" else "Not enough Coins!")
                        }
                        pendingRedeem = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canAfford) Color(0xFFEAB308) else Color(0xFF9CA3AF),
                        contentColor = if (canAfford) Color(0xFF1F1600) else PureWhite
                    )
                ) { Text(if (canAfford) "Redeem" else "OK", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                if (canAfford) {
                    Button(
                        onClick = { pendingRedeem = null },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF3F4F6), contentColor = Color(0xFF374151))
                    ) { Text("Cancel", fontWeight = FontWeight.Bold) }
                }
            }
        )
    }

    // Recharge Diamonds Confirmation (Demo preview)
    if (pendingRecharge != null) {
        val tier = pendingRecharge!!
        AlertDialog(
            onDismissRequest = { pendingRecharge = null },
            containerColor = PureWhite,
            title = {
                Text(
                    text = "${tier.diamondsLabel} Diamonds",
                    color = MeTextDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Text(
                    text = if (isHindi) {
                        "डेमो वॉलेट में ${tier.diamondsLabel} Diamonds जोड़ें? (${tier.priceUsd}, कोई असली चार्ज नहीं)"
                    } else {
                        "Add ${tier.diamondsLabel} Diamonds to demo wallet? (${tier.priceUsd}, no real-money charge)"
                    },
                    color = Color(0xFF4B5563),
                    fontSize = 13.5.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        ClubRoomDemoWallet.diamonds += tier.diamonds
                        ClubRoomDemoWallet.persist()
                        pendingRecharge = null
                        onNotify("+${tier.diamondsLabel} Diamonds added!")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEAB308), contentColor = Color(0xFF1F1600))
                ) { Text("Add / जोड़ें", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                Button(
                    onClick = { pendingRecharge = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF3F4F6), contentColor = Color(0xFF374151))
                ) { Text("Cancel", fontWeight = FontWeight.Bold) }
            }
        )
    }

    // Diamonds tab Pack Confirmation
    if (pendingDiamondPack != null) {
        val pack = pendingDiamondPack!!
        AlertDialog(
            onDismissRequest = { pendingDiamondPack = null },
            containerColor = PureWhite,
            title = {
                Text(
                    text = "${pack.amount} Diamonds",
                    color = MeTextDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Text(
                    text = if (isHindi) {
                        "क्या आप ${pack.amount} डायमंड डेमो वॉलेट में जोड़ना चाहते हैं? (${pack.price})"
                    } else {
                        "Add ${pack.amount} Diamonds to demo wallet? (${pack.price})"
                    },
                    color = Color(0xFF4B5563),
                    fontSize = 13.5.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amountInt = pack.amount.toIntOrNull() ?: 0
                        ClubRoomDemoWallet.diamonds += amountInt
                        ClubRoomDemoWallet.persist()
                        pendingDiamondPack = null
                        onNotify("+${pack.amount} Diamonds जुड़ गए जी!")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A), contentColor = PureWhite)
                ) { Text("Add / जोड़ें", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                Button(
                    onClick = { pendingDiamondPack = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF3F4F6), contentColor = Color(0xFF374151))
                ) { Text("Cancel", fontWeight = FontWeight.Bold) }
            }
        )
    }
}
