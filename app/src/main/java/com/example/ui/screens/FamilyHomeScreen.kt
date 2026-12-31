package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay

internal val FamilyBgSoft = Color(0xFFF4F6FA)
internal val FamilyTextDark = Color(0xFF1F2937)
internal val FamilyTextMuted = Color(0xFF6B7280)
internal val FamilySilverStart = Color(0xFF94A3B8)
internal val FamilySilverEnd = Color(0xFFE2E8F0)
internal val FamilyGold = Color(0xFFFACC15)
internal val FamilyRoyal = Color(0xFF312E81)

@Composable
fun FamilyRootScreen(
    currentUserName: String,
    isHindi: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val familyState = remember(currentUserName) { FamilyStateHolder(context, currentUserName) }
    var subRoute by remember { mutableStateOf(FamilySubRoute.HOME) }
    var toastMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            delay(2200L)
            toastMsg = null
        }
    }

    BackHandler {
        if (subRoute != FamilySubRoute.HOME) {
            subRoute = FamilySubRoute.HOME
        } else {
            onBack()
        }
    }

    fun shareFamilyInvite() {
        val text = "Join our Family '${FamilyConstants.FAMILY_NAME}' (${FamilyConstants.FAMILY_TIER}) on Punjab Club!\nID: ${FamilyConstants.FAMILY_ID}\nBillboard: ${familyState.billboard}\nUnlimited members welcome!"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Invite to ${FamilyConstants.FAMILY_NAME}"))
        }.onFailure {
            toastMsg = "Invite copied for ID: ${FamilyConstants.FAMILY_ID}!"
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(FamilyBgSoft)
            .navigationBarsPadding()
            .testTag("family_root_screen")
    ) {
        when (subRoute) {
            FamilySubRoute.HOME -> FamilyHomeContent(
                state = familyState,
                isHindi = isHindi,
                onBack = onBack,
                onOpenMembers = { subRoute = FamilySubRoute.MEMBERS },
                onOpenMall = { subRoute = FamilySubRoute.MALL },
                onOpenSettings = { subRoute = FamilySubRoute.SETTINGS },
                onOpenRanking = { subRoute = FamilySubRoute.RANKING },
                onShareInvite = ::shareFamilyInvite,
                onNotify = { toastMsg = it }
            )

            FamilySubRoute.MEMBERS -> FamilyMembersScreen(
                state = familyState,
                currentUserName = currentUserName,
                onBack = { subRoute = FamilySubRoute.HOME },
                onShareInvite = ::shareFamilyInvite,
                onNotify = { toastMsg = it }
            )

            FamilySubRoute.MALL -> FamilyMallScreen(
                state = familyState,
                onBack = { subRoute = FamilySubRoute.HOME },
                onNotify = { toastMsg = it }
            )

            FamilySubRoute.SETTINGS -> FamilySettingsScreen(
                state = familyState,
                currentUserName = currentUserName,
                onBack = { subRoute = FamilySubRoute.HOME },
                onNotify = { toastMsg = it }
            )

            FamilySubRoute.RANKING -> FamilyRankingScreen(
                myMembersCount = familyState.totalMembersCount,
                onBack = { subRoute = FamilySubRoute.HOME }
            )
        }

        AnimatedVisibility(
            visible = toastMsg != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 26.dp, start = 20.dp, end = 20.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFF1E1B4B).copy(alpha = 0.94f))
                    .border(1.dp, FamilyGold.copy(alpha = 0.8f), RoundedCornerShape(50.dp))
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = toastMsg.orEmpty(),
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
            }
        }
    }
}

@Composable
private fun FamilyHomeContent(
    state: FamilyStateHolder,
    isHindi: Boolean,
    onBack: () -> Unit,
    onOpenMembers: () -> Unit,
    onOpenMall: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenRanking: () -> Unit,
    onShareInvite: () -> Unit,
    onNotify: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var showPostDialog by remember { mutableStateOf(false) }
    var draftPost by remember { mutableStateOf("") }
    var showEditBillboard by remember { mutableStateOf(false) }
    var draftBillboard by remember(state.billboard) { mutableStateOf(state.billboard) }
    var showOlaJoinDialog by remember { mutableStateOf(false) }
    val isManager = state.canManageMembers()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp)
            .testTag("family_home_screen")
    ) {
        // ===== Hero Vrindavan Banner Header with Photo, Name, ID & Silver Family Patti =====
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(238.dp + topInset)
        ) {
            Image(
                painter = painterResource(id = R.drawable.family_radhe_krishna_banner_1798135343518),
                contentDescription = FamilyConstants.FAMILY_NAME,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF0F172A).copy(alpha = 0.45f),
                                Color(0xFF1E1B4B).copy(alpha = 0.50f),
                                Color(0xFF0F172A).copy(alpha = 0.85f)
                            )
                        )
                    )
            )

            // Top bar icons: Back | Share | Settings
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = topInset + 4.dp, start = 4.dp, end = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("family_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = PureWhite
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onShareInvite,
                        modifier = Modifier.testTag("family_header_share_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share Family",
                            tint = PureWhite
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("family_header_settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Family Settings",
                            tint = PureWhite
                        )
                    }
                }
            }

            // Family Photo + Name + ID + Silver Family Patti
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.family_radhe_krishna_avatar_1798135342608),
                    contentDescription = FamilyConstants.FAMILY_NAME,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(82.dp)
                        .clip(CircleShape)
                        .border(
                            width = 3.dp,
                            brush = Brush.linearGradient(listOf(Color(0xFFE2E8F0), FamilyGold, Color(0xFF94A3B8))),
                            shape = CircleShape
                        )
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = FamilyConstants.FAMILY_NAME,
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.5.sp,
                        lineHeight = 22.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    // Copyable ID chip
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(Color.White.copy(alpha = 0.18f))
                            .clickable {
                                clipboard.setText(AnnotatedString(FamilyConstants.FAMILY_ID))
                                onNotify("ID ${FamilyConstants.FAMILY_ID} copied!")
                            }
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                            .testTag("family_copy_id_btn")
                    ) {
                        Text(
                            text = "ID: ${FamilyConstants.FAMILY_ID}",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        )
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy ID",
                            tint = PureWhite,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    // Shimmering Silver Family Patti
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(
                                    Brush.horizontalGradient(listOf(FamilySilverStart, FamilySilverEnd, FamilySilverStart))
                                )
                                .border(1.dp, PureWhite.copy(alpha = 0.7f), RoundedCornerShape(50.dp))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                                .testTag("family_silver_badge")
                        ) {
                            Text(
                                text = FamilyConstants.FAMILY_TIER,
                                color = Color(0xFF0F172A),
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color(0xFFFEF3C7).copy(alpha = 0.92f))
                                .clickable(onClick = onOpenRanking)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Rank #${FamilyConstants.DEFAULT_DAILY_RANK}",
                                color = Color(0xFF92400E),
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 10.5.sp
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ===== 1. Family Billboard Card =====
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (isManager) {
                            draftBillboard = state.billboard
                            showEditBillboard = true
                        } else {
                            onNotify("Only Head & Admin can edit Billboard")
                        }
                    }
                    .testTag("family_billboard_card")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFEF3C7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Campaign,
                            contentDescription = "Family Billboard",
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(25.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Family Billboard",
                            color = FamilyTextMuted,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        )
                        Text(
                            text = state.billboard,
                            color = FamilyTextDark,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    if (isManager) {
                        Text(
                            text = "Edit",
                            color = FamilyRoyal,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // ===== 2. Family member Card (TOTAL ONLY — NO 300/300 LIMIT!) =====
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenMembers)
                    .testTag("family_members_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Groups,
                                contentDescription = null,
                                tint = FamilyRoyal,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Family member",
                                color = FamilyTextDark,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(Color(0xFFDCFCE7))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Unlimited",
                                    color = Color(0xFF166534),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${state.totalMembersCount}",
                                color = FamilyRoyal,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.5.sp,
                                modifier = Modifier.testTag("family_total_member_count")
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Open Members",
                                tint = FamilyTextMuted
                            )
                        }
                    }

                    // Overlapping avatars preview (Head Rishi Saini + Admins)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(modifier = Modifier.height(42.dp)) {
                            state.sortedMembers.take(6).forEachIndexed { idx, member ->
                                Image(
                                    painter = painterResource(id = member.avatarRes),
                                    contentDescription = member.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .offset(x = (idx * 28).dp)
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = 2.dp,
                                            color = if (member.role == FamilyRole.HEAD) FamilyGold else PureWhite,
                                            shape = CircleShape
                                        )
                                )
                            }
                        }
                        Button(
                            onClick = onShareInvite,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FamilyGold,
                                contentColor = Color(0xFF1F1600)
                            ),
                            shape = RoundedCornerShape(50.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("family_home_invite_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GroupAdd,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Invite", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 12.5.sp)
                        }
                    }
                }
            }

            // ===== 2b. "Ola Party Se Aao" Unlimited Join Card =====
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFFFFBEB),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, FamilyGold.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
                    .clickable { showOlaJoinDialog = true }
                    .testTag("family_ola_join_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(FamilyGold, Color(0xFFF59E0B)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "OLA",
                            color = Color(0xFF1F1600),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ola Party Se Aao",
                            color = Color(0xFF1F1600),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "ID, Naam, Photo daalo • Rishi (${FamilyConstants.RISHI_EXACT_ID}) & Anuj (${FamilyConstants.ANUJ_EXACT_ID}) pehle se jude",
                            color = Color(0xFF78350F),
                            fontFamily = PoppinsFontFamily,
                            fontSize = 10.5.sp,
                            maxLines = 2,
                            lineHeight = 14.sp
                        )
                    }
                    Button(
                        onClick = { showOlaJoinDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FamilyRoyal,
                            contentColor = PureWhite
                        ),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("family_home_ola_join_btn")
                    ) {
                        Text("Join", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 12.5.sp)
                    }
                }
            }

            // ===== 3. Quick Actions: Family Mall | Rankings | Settings =====
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FamilyQuickTile(
                    icon = Icons.Rounded.Storefront,
                    iconBg = Color(0xFFFEF3C7),
                    iconTint = Color(0xFFD97706),
                    title = "Family Mall",
                    subtitle = "BG • Frames • Badge",
                    modifier = Modifier.weight(1f),
                    testTag = "family_open_mall_btn",
                    onClick = onOpenMall
                )
                FamilyQuickTile(
                    icon = Icons.Rounded.EmojiEvents,
                    iconBg = Color(0xFFEDE9FE),
                    iconTint = Color(0xFF6D28D9),
                    title = "Ranking",
                    subtitle = "Daily #144 • Qtr #144",
                    modifier = Modifier.weight(1f),
                    testTag = "family_open_ranking_btn",
                    onClick = onOpenRanking
                )
                FamilyQuickTile(
                    icon = Icons.Rounded.Settings,
                    iconBg = Color(0xFFDCFCE7),
                    iconTint = Color(0xFF15803D),
                    title = "Settings",
                    subtitle = "Robot • Frame • DND",
                    modifier = Modifier.weight(1f),
                    testTag = "family_open_settings_btn",
                    onClick = onOpenSettings
                )
            }

            // ===== 4. Status Feed + Post Button =====
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isHindi) "Status • परिवार अपडेट" else "Status",
                            color = FamilyTextDark,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                        Button(
                            onClick = {
                                draftPost = ""
                                showPostDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FamilyRoyal,
                                contentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(50.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("family_status_post_btn")
                        ) {
                            Text("Post", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        }
                    }

                    state.posts.forEachIndexed { idx, post ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = post.avatarRes),
                                    contentDescription = post.authorName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = post.authorName,
                                            color = FamilyTextDark,
                                            fontFamily = PoppinsFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp
                                        )
                                        FamilyRolePill(post.authorRole)
                                    }
                                    Text(
                                        text = post.timeLabel,
                                        color = FamilyTextMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Text(
                                text = post.text,
                                color = Color(0xFF374151),
                                fontFamily = PoppinsFontFamily,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50.dp))
                                    .clickable { state.toggleLikePost(post.id) }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = if (post.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Like",
                                    tint = if (post.isLiked) Color(0xFFEF4444) else FamilyTextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${post.likes}",
                                    color = if (post.isLiked) Color(0xFFEF4444) else FamilyTextMuted,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            if (idx < state.posts.lastIndex) {
                                HorizontalDivider(color = Color(0xFFF3F4F6), thickness = 1.dp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPostDialog) {
        AlertDialog(
            onDismissRequest = { showPostDialog = false },
            title = { Text("New Family Status", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black) },
            text = {
                OutlinedTextField(
                    value = draftPost,
                    onValueChange = { draftPost = it },
                    placeholder = { Text("Radhe Radhe likhein ya update share karein...") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth().testTag("family_status_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (draftPost.isNotBlank()) {
                            state.addStatusPost(draftPost)
                            onNotify("Status posted!")
                            showPostDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FamilyRoyal)
                ) { Text("Post", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showPostDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showEditBillboard) {
        AlertDialog(
            onDismissRequest = { showEditBillboard = false },
            title = { Text("Edit Family Billboard", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black) },
            text = {
                OutlinedTextField(
                    value = draftBillboard,
                    onValueChange = { draftBillboard = it },
                    singleLine = true,
                    placeholder = { Text(FamilyConstants.DEFAULT_BILLBOARD) },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        state.updateBillboard(draftBillboard)
                        onNotify("Billboard updated!")
                        showEditBillboard = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FamilyRoyal)
                ) { Text("Save", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showEditBillboard = false }) { Text("Cancel") }
            }
        )
    }

    if (showOlaJoinDialog) {
        OlaPartyJoinDialog(
            state = state,
            onDismiss = { showOlaJoinDialog = false },
            onNotify = onNotify
        )
    }
}

@Composable
private fun FamilyQuickTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PureWhite,
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(21.dp))
            }
            Text(
                text = title,
                color = FamilyTextDark,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                maxLines = 1
            )
            Text(
                text = subtitle,
                color = FamilyTextMuted,
                fontSize = 9.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun FamilyRolePill(role: FamilyRole) {
    val (bg, fg, label) = when (role) {
        FamilyRole.HEAD -> Triple(Color(0xFFFEF3C7), Color(0xFF92400E), "Head")
        FamilyRole.ADMIN -> Triple(Color(0xFFDBEAFE), Color(0xFF1E40AF), "Administrator")
        FamilyRole.MEMBER -> Triple(Color(0xFFF3F4F6), Color(0xFF4B5563), "Member")
    }
    if (role == FamilyRole.MEMBER) return
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            color = fg,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 9.5.sp,
            maxLines = 1
        )
    }
}
