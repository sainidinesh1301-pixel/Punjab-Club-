package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily

private val KhojBg = Color(0xFFFFFFFF)
private val KhojDivider = Color(0xFFF0F1F5)
private val KhojTextDark = Color(0xFF141824)
private val KhojTextMuted = Color(0xFF6B7280)
private val FollowingBlue = Color(0xFF1D4ED8)
private val VargGold = Color(0xFFD97706)
private val DostGreen = Color(0xFF059669)

/**
 * Tab 0: FOLLOWING — Strictly shows ONLY posts by users the active user Follows.
 */
@Composable
fun KhojFollowingPostsSection(
    isHindi: Boolean,
    followedCreatorIds: Set<String>,
    onToggleFollowId: (String) -> Unit,
    onOpenMemberProfile: (ClubMemberIdentity) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val fontFamily = brandFontFamily(isHindi)

    val allPosts by ClubPostsStore.observe(context).collectAsState()
    val profile by UserProfileStore.observe(context).collectAsState()
    val currentUserId = profile.userId.ifBlank { OWNER_USER_ID }

    var selectedAuthorFilter by remember { mutableStateOf<String?>(null) }
    var commentTargetPost by remember { mutableStateOf<ClubPostEntry?>(null) }

    val followingPosts = remember(allPosts, profile, followedCreatorIds, currentUserId) {
        allPosts.filter { post ->
            val isSelf = post.authorUserId.trim() == currentUserId.trim()
            !isSelf && (
                UserProfileStore.isFollowing(profile, post.authorName) ||
                    post.authorUserId in followedCreatorIds
                )
        }
    }

    val filteredPosts = remember(followingPosts, selectedAuthorFilter) {
        val target = selectedAuthorFilter
        if (target == null) followingPosts else followingPosts.filter { it.authorUserId == target }
    }

    val followedAuthors = remember(followingPosts) {
        followingPosts
            .distinctBy { it.authorUserId }
            .map {
                ClubMemberIdentity(
                    userId = it.authorUserId,
                    name = it.authorName,
                    avatarPath = it.authorAvatarPath,
                    avatarRes = it.authorAvatarRes
                )
            }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(KhojBg)
            .testTag("khoj_following_section")
    ) {
        // Distinct Blue Following Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFEFF6FF))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isHindi) "फ़ॉलोइंग पोस्ट (${followingPosts.size})" else "Following Feed (${followingPosts.size})",
                    color = FollowingBlue,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
                Text(
                    text = if (isHindi) {
                        "सिर्फ़ उन लोगों की पोस्ट जिन्हें आपने फ़ॉलो किया है"
                    } else {
                        "Sirf aapke Follow kiye hue logon ki post"
                    },
                    color = KhojTextMuted,
                    fontFamily = fontFamily,
                    fontSize = 11.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(FollowingBlue)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${followedAuthors.size} Follow",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }
        HorizontalDivider(color = KhojDivider, thickness = 1.dp)

        if (followedAuthors.isNotEmpty()) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF8FAFF)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "follow_all") {
                    val active = selectedAuthorFilter == null
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50.dp))
                            .background(if (active) FollowingBlue else PureWhite)
                            .border(1.dp, if (active) FollowingBlue else Color(0xFFD5D9E4), RoundedCornerShape(50.dp))
                            .clickable { selectedAuthorFilter = null }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = if (isHindi) "सभी" else "Sabhi",
                            color = if (active) PureWhite else KhojTextDark,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
                items(followedAuthors, key = { it.userId }) { author ->
                    val active = selectedAuthorFilter == author.userId
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50.dp))
                            .background(if (active) FollowingBlue else PureWhite)
                            .border(1.dp, if (active) FollowingBlue else Color(0xFFD5D9E4), RoundedCornerShape(50.dp))
                            .clickable {
                                selectedAuthorFilter = if (active) null else author.userId
                            }
                            .padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ProfileImage(
                            path = author.avatarPath,
                            fallbackRes = author.avatarRes,
                            contentDescription = author.name,
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                        )
                        Text(
                            text = author.name,
                            color = if (active) PureWhite else KhojTextDark,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }
            }
            HorizontalDivider(color = KhojDivider, thickness = 1.dp)
        }

        if (filteredPosts.isEmpty()) {
            val suggestions = remember(allPosts, currentUserId) {
                allPosts
                    .filter { it.authorUserId != currentUserId }
                    .distinctBy { it.authorUserId }
                    .take(4)
            }
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Text(
                        text = if (isHindi) "अभी किसी को फ़ॉलो नहीं किया" else "Abhi kisi ko Follow nahi kiya",
                        color = KhojTextDark,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("following_empty_text")
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isHindi) {
                            "नीचे किसी भी क्रिएटर को फ़ॉलो करें — सिर्फ़ उनकी पोस्ट यहाँ दिखेगी!"
                        } else {
                            "Niche kisi creator ko Follow karein — sirf unki post yahan dikhegi!"
                        },
                        color = KhojTextMuted,
                        fontFamily = fontFamily,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                }
                items(suggestions, key = { "suggest_${it.authorUserId}" }) { post ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFF7F8FC))
                            .border(1.dp, KhojDivider, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProfileImage(
                            path = post.authorAvatarPath,
                            fallbackRes = post.authorAvatarRes,
                            contentDescription = post.authorName,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, FollowingBlue, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = post.authorName,
                                color = KhojTextDark,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "ID: ${post.authorUserId}",
                                color = KhojTextMuted,
                                fontFamily = PoppinsFontFamily,
                                fontSize = 11.5.sp
                            )
                        }
                        Button(
                            onClick = {
                                UserProfileStore.toggleFollowUser(context, post.authorName)
                                onToggleFollowId(post.authorUserId)
                                onNotify("${post.authorName} ko Follow kar liya!")
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FollowingBlue,
                                contentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(50.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("suggestion_follow_${post.authorUserId}")
                        ) {
                            Text(
                                text = if (isHindi) "फ़ॉलो" else "Follow",
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("khoj_following_posts_list"),
                contentPadding = PaddingValues(top = 4.dp, bottom = 32.dp)
            ) {
                items(filteredPosts, key = { it.id }) { post ->
                    KhojPostItemCard(
                        post = post,
                        profile = profile,
                        isHindi = isHindi,
                        badgeLabel = "Following",
                        badgeColor = FollowingBlue,
                        onOpenMemberProfile = onOpenMemberProfile,
                        onOpenComments = { commentTargetPost = it },
                        onNotify = onNotify
                    )
                    HorizontalDivider(color = KhojDivider, thickness = 1.dp)
                }
            }
        }
    }

    val activeCommentPost = commentTargetPost?.let { target ->
        allPosts.firstOrNull { it.id == target.id }
    }
    if (activeCommentPost != null) {
        PostCommentsDialog(
            post = UserPostItem(
                id = activeCommentPost.id,
                text = activeCommentPost.caption,
                timestampLabel = activeCommentPost.timestampLabel,
                likes = activeCommentPost.likes,
                isLiked = activeCommentPost.isLiked,
                imagePath = activeCommentPost.imagePath,
                comments = activeCommentPost.comments
            ),
            isHindi = isHindi,
            onDismiss = { commentTargetPost = null },
            onSubmitComment = { txt ->
                ClubPostsStore.addComment(context, activeCommentPost.id, profile.nickname, txt)
                onNotify(if (isHindi) "कमेंट जुड़ गया!" else "Comment added!")
            }
        )
    }
}

private enum class KhojVargCategory(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val accent: Color,
    val icon: ImageVector
) {
    ALL("all", "Sabhi Varg", "सभी वर्ग", Color(0xFFD97706), Icons.Rounded.AutoAwesome),
    GAMES("games", "Games & Ludo", "गेम व लूडो", Color(0xFF2563EB), Icons.Rounded.Casino),
    PARTY("party", "Party & Voice", "पार्टी रूम", Color(0xFF7C3AED), Icons.Rounded.Mic),
    DANCE("dance", "Dance & Reels", "डांस व रील्स", Color(0xFFEC4899), Icons.Rounded.MusicNote),
    LIVE("live", "Punjab Live", "पंजाब लाइव", Color(0xFFEF4444), Icons.Rounded.Videocam),
    FAMILY("family", "Family Club", "फैमिली क्लब", Color(0xFF059669), Icons.Rounded.Groups),
    SHAYARI("shayari", "Shayari & Fun", "शायरी व मस्ती", Color(0xFFF59E0B), Icons.Rounded.Favorite)
}

private data class VargCategoryItem(
    val id: String,
    val category: KhojVargCategory,
    val title: String,
    val subtitle: String,
    val hostUserId: String,
    val hostName: String,
    val hostAvatarRes: Int,
    val bannerRes: Int,
    val activeMembers: Int,
    val tagText: String
)

private val VARG_CATEGORY_ROOMS = listOf(
    VargCategoryItem(
        id = "varg_ludo_king",
        category = KhojVargCategory.GAMES,
        title = "Punjab Ludo Championship",
        subtitle = "1000 Coins Free table • Khel aur jeeto",
        hostUserId = "509834",
        hostName = "Aman Gill",
        hostAvatarRes = R.drawable.img_player_avatar_1797738287552,
        bannerRes = R.drawable.img_opponent_tiger_1797738288025,
        activeMembers = 148,
        tagText = "Games & Ludo"
    ),
    VargCategoryItem(
        id = "varg_bhed_yudh",
        category = KhojVargCategory.GAMES,
        title = "Bhed Yudh & Carrom Arena",
        subtitle = "Fast 1v1 & team battles • Live scoreboard",
        hostUserId = "418902",
        hostName = "Rishi",
        hostAvatarRes = R.drawable.img_opponent_fox_1797738286452,
        bannerRes = R.drawable.img_opponent_fox_1797738286452,
        activeMembers = 92,
        tagText = "Games & Ludo"
    ),
    VargCategoryItem(
        id = "varg_party_mic",
        category = KhojVargCategory.PARTY,
        title = "Punjab Club 20-Seat Party",
        subtitle = "Chilling mic room • Free Love Heart gifts",
        hostUserId = OWNER_USER_ID,
        hostName = "P R Saini",
        hostAvatarRes = R.drawable.img_player_avatar_1797738287552,
        bannerRes = R.drawable.img_punjab_club_sher_hero,
        activeMembers = 214,
        tagText = "Party & Voice"
    ),
    VargCategoryItem(
        id = "varg_holi_dance",
        category = KhojVargCategory.DANCE,
        title = "Desi Bhangra & Dance Stage",
        subtitle = "Non-stop Punjabi beats & dance challenge",
        hostUserId = "712041",
        hostName = "Khwaish",
        hostAvatarRes = R.drawable.img_khwaish_avatar_1797768513415,
        bannerRes = R.drawable.img_khwaish_holi_dance_1797768514090,
        activeMembers = 176,
        tagText = "Dance & Reels"
    ),
    VargCategoryItem(
        id = "varg_amritsar_live",
        category = KhojVargCategory.LIVE,
        title = "Amritsar Golden Morning Live",
        subtitle = "Live PK show & daily club events",
        hostUserId = "903612",
        hostName = "Simran",
        hostAvatarRes = R.drawable.img_clay_luna_avatar_1797745380585,
        bannerRes = R.drawable.img_golden_temple,
        activeMembers = 119,
        tagText = "Punjab Live"
    ),
    VargCategoryItem(
        id = "varg_family_club",
        category = KhojVargCategory.FAMILY,
        title = "Radhe Krishna Official Family",
        subtitle = "Family ranking, weekly tasks & friendly chat",
        hostUserId = "648219",
        hostName = "Anjali Verma",
        hostAvatarRes = R.drawable.family_radhe_krishna_avatar_1798135342608,
        bannerRes = R.drawable.family_radhe_krishna_avatar_1798135342608,
        activeMembers = 87,
        tagText = "Family Club"
    ),
    VargCategoryItem(
        id = "varg_shayari_night",
        category = KhojVargCategory.SHAYARI,
        title = "Punjabi Shayari & Mehfil",
        subtitle = "Dil se shayari aur masti wale topics",
        hostUserId = "394511",
        hostName = "Anuj",
        hostAvatarRes = R.drawable.img_opponent_panda_1797738286384,
        bannerRes = R.drawable.img_opponent_panda_1797738286384,
        activeMembers = 64,
        tagText = "Shayari & Fun"
    )
)

/**
 * Tab 1: VARG — Strictly Category Explore Page (ZERO social posts!).
 * Displays interactive categories (Games, Party, Dance, Live, Family, Shayari) & their rooms.
 */
@Composable
fun KhojVargCategoriesSection(
    isHindi: Boolean,
    onOpenMemberProfile: (ClubMemberIdentity) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val fontFamily = brandFontFamily(isHindi)
    var selectedCategory by remember { mutableStateOf(KhojVargCategory.ALL) }
    var joinedCategoryRoom by remember { mutableStateOf<VargCategoryItem?>(null) }

    val visibleItems = remember(selectedCategory) {
        if (selectedCategory == KhojVargCategory.ALL) VARG_CATEGORY_ROOMS
        else VARG_CATEGORY_ROOMS.filter { it.category == selectedCategory }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(KhojBg)
            .testTag("khoj_varg_categories_section")
    ) {
        // Distinct Warm-Gold Varg Categories Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFFFFBEB))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isHindi) "वर्ग • कैटेगरी" else "Varg • Categories",
                    color = VargGold,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
                Text(
                    text = if (isHindi) {
                        "अपनी पसंद की कैटेगरी चुनें — गेम, पार्टी, लाइव और फ़ैमिली"
                    } else {
                        "Sirf category wali — Games, Party, Dance, Live & Family"
                    },
                    color = KhojTextMuted,
                    fontFamily = fontFamily,
                    fontSize = 11.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(VargGold)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${KhojVargCategory.entries.size - 1} Varg",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }
        HorizontalDivider(color = KhojDivider, thickness = 1.dp)

        // Category Selector Cards
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFFFFDF7))
                .testTag("varg_category_chips_row"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(KhojVargCategory.entries, key = { it.id }) { cat ->
                val active = selectedCategory == cat
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (active) cat.accent else PureWhite)
                        .border(1.2.dp, if (active) cat.accent else cat.accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .clickable { selectedCategory = cat }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("varg_cat_${cat.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = cat.icon,
                        contentDescription = null,
                        tint = if (active) PureWhite else cat.accent,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = if (isHindi) cat.titleHi else cat.titleEn,
                        color = if (active) PureWhite else KhojTextDark,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }
        }
        HorizontalDivider(color = KhojDivider, thickness = 1.dp)

        // Category Directory List (NO social feed posts!)
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("khoj_varg_rooms_list"),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(visibleItems, key = { it.id }) { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(PureWhite)
                        .border(1.dp, item.category.accent.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
                        .clickable { joinedCategoryRoom = item }
                        .testTag("varg_card_${item.id}")
                ) {
                    // Banner image with Category Badge + Active Members count
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    ) {
                        Image(
                            painter = painterResource(id = item.bannerRes),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.65f))
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .background(item.category.accent)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = item.category.icon,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = item.tagText,
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${item.activeMembers}",
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = item.title,
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.subtitle,
                                color = PureWhite.copy(alpha = 0.9f),
                                fontFamily = fontFamily,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Host row + Join Category Room button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    onOpenMemberProfile(
                                        ClubMemberIdentity(
                                            userId = item.hostUserId,
                                            name = item.hostName,
                                            avatarRes = item.hostAvatarRes
                                        )
                                    )
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = item.hostAvatarRes),
                                contentDescription = item.hostName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .border(1.2.dp, item.category.accent, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = item.hostName,
                                    color = KhojTextDark,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Host • ID: ${item.hostUserId}",
                                    color = KhojTextMuted,
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 10.5.sp
                                )
                            }
                        }

                        Button(
                            onClick = { joinedCategoryRoom = item },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = item.category.accent,
                                contentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(50.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("varg_join_${item.id}")
                        ) {
                            Text(
                                text = if (isHindi) "जुड़ें" else "Join",
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
            }
        }
    }

    val previewRoom = joinedCategoryRoom
    if (previewRoom != null) {
        Dialog(onDismissRequest = { joinedCategoryRoom = null }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PureWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(previewRoom.category.accent)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = previewRoom.tagText,
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                        IconButton(onClick = { joinedCategoryRoom = null }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = KhojTextDark)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Image(
                        painter = painterResource(id = previewRoom.hostAvatarRes),
                        contentDescription = previewRoom.hostName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .border(2.dp, previewRoom.category.accent, CircleShape)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = previewRoom.title,
                        color = KhojTextDark,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${previewRoom.hostName} • ID: ${previewRoom.hostUserId}",
                        color = KhojTextMuted,
                        fontFamily = PoppinsFontFamily,
                        fontSize = 12.5.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            onNotify("${previewRoom.title} (${previewRoom.tagText}) join ho gaye!")
                            joinedCategoryRoom = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = previewRoom.category.accent,
                            contentColor = PureWhite
                        ),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = if (isHindi) "कैटेगरी रूम में प्रवेश करें" else "Enter ${previewRoom.tagText}",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Tab 2: DOST — Strictly shows ONLY Friends' posts (Doston ki post),
 * distinct from Following and All-IDs Post feed.
 */
@Composable
fun KhojDostPostsSection(
    isHindi: Boolean,
    onOpenMemberProfile: (ClubMemberIdentity) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val fontFamily = brandFontFamily(isHindi)

    val allPosts by ClubPostsStore.observe(context).collectAsState()
    val friendIds by ClubPostsStore.observeFriendIds(context).collectAsState()
    val profile by UserProfileStore.observe(context).collectAsState()
    val currentUserId = profile.userId.ifBlank { OWNER_USER_ID }

    var selectedFriendFilter by remember { mutableStateOf<String?>(null) }
    var commentTargetPost by remember { mutableStateOf<ClubPostEntry?>(null) }

    val friendMembers = remember(friendIds, allPosts) {
        friendIds.mapNotNull { fid ->
            val postMatch = allPosts.firstOrNull { it.authorUserId == fid }
            val dirMatch = DEFAULT_CLUB_DIRECTORY.firstOrNull { it.userId == fid }
            when {
                postMatch != null -> ClubMemberIdentity(
                    userId = fid,
                    name = postMatch.authorName,
                    avatarPath = postMatch.authorAvatarPath,
                    avatarRes = postMatch.authorAvatarRes
                )
                dirMatch != null -> ClubMemberIdentity(
                    userId = dirMatch.userId,
                    name = dirMatch.name,
                    avatarRes = dirMatch.avatarRes
                )
                else -> null
            }
        }
    }

    val dostPosts = remember(allPosts, friendIds, currentUserId) {
        allPosts.filter { post ->
            val isSelf = post.authorUserId.trim() == currentUserId.trim()
            !isSelf && post.authorUserId.trim() in friendIds
        }
    }

    val visibleDostPosts = remember(dostPosts, selectedFriendFilter) {
        val target = selectedFriendFilter
        if (target == null) dostPosts else dostPosts.filter { it.authorUserId == target }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(KhojBg)
            .testTag("khoj_dost_posts_section")
    ) {
        // Distinct Emerald-Green Dost Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFECFDF5))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isHindi) "दोस्तों की पोस्ट (${dostPosts.size})" else "Dost Posts (${dostPosts.size})",
                    color = DostGreen,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
                Text(
                    text = if (isHindi) {
                        "सिर्फ़ आपके पंजाब क्लब दोस्तों की पोस्ट"
                    } else {
                        "Sirf aapke Punjab Club Doston ki post"
                    },
                    color = KhojTextMuted,
                    fontFamily = fontFamily,
                    fontSize = 11.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(DostGreen)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${friendMembers.size} Dost",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }
        HorizontalDivider(color = KhojDivider, thickness = 1.dp)

        // Horizontal Friends strip with green online dots
        if (friendMembers.isNotEmpty()) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF6FEF9)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "dost_all") {
                    val active = selectedFriendFilter == null
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50.dp))
                            .background(if (active) DostGreen else PureWhite)
                            .border(1.dp, if (active) DostGreen else Color(0xFFD1FAE5), RoundedCornerShape(50.dp))
                            .clickable { selectedFriendFilter = null }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = if (isHindi) "सब दोस्त" else "Sab Dost",
                            color = if (active) PureWhite else KhojTextDark,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
                items(friendMembers, key = { it.userId }) { friend ->
                    val active = selectedFriendFilter == friend.userId
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50.dp))
                            .background(if (active) DostGreen else PureWhite)
                            .border(1.dp, if (active) DostGreen else Color(0xFFD1FAE5), RoundedCornerShape(50.dp))
                            .clickable {
                                selectedFriendFilter = if (active) null else friend.userId
                            }
                            .padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(modifier = Modifier.size(26.dp)) {
                            ProfileImage(
                                path = friend.avatarPath,
                                fallbackRes = friend.avatarRes,
                                contentDescription = friend.name,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .background(Color(0xFF22C55E))
                                    .border(1.dp, PureWhite, CircleShape)
                            )
                        }
                        Text(
                            text = friend.name,
                            color = if (active) PureWhite else KhojTextDark,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }
            }
            HorizontalDivider(color = KhojDivider, thickness = 1.dp)
        }

        if (visibleDostPosts.isEmpty()) {
            val candidates = remember(DEFAULT_CLUB_DIRECTORY, friendIds, currentUserId) {
                DEFAULT_CLUB_DIRECTORY.filter { it.userId != currentUserId && it.userId !in friendIds }
            }
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Text(
                        text = if (isHindi) "इस दोस्त की अभी कोई पोस्ट नहीं है" else "Abhi kisi Dost ki post nahi hai",
                        color = KhojTextDark,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isHindi) "नीचे से नए दोस्त जोड़ें" else "Niche se naye Dost jodein — unki post yahan dikhegi",
                        color = KhojTextMuted,
                        fontFamily = fontFamily,
                        fontSize = 12.5.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
                items(candidates, key = { "add_dost_${it.userId}" }) { member ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFF6FEF9))
                            .border(1.dp, Color(0xFFD1FAE5), RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = member.avatarRes),
                            contentDescription = member.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, DostGreen, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = member.name,
                                color = KhojTextDark,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "ID: ${member.userId}",
                                color = KhojTextMuted,
                                fontFamily = PoppinsFontFamily,
                                fontSize = 11.5.sp
                            )
                        }
                        Button(
                            onClick = {
                                ClubPostsStore.toggleFriend(context, member.userId)
                                onNotify("${member.name} ko Dost bana liya!")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DostGreen,
                                contentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(50.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PersonAdd,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Dost", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("khoj_dost_posts_list"),
                contentPadding = PaddingValues(top = 4.dp, bottom = 32.dp)
            ) {
                items(visibleDostPosts, key = { it.id }) { post ->
                    KhojPostItemCard(
                        post = post,
                        profile = profile,
                        isHindi = isHindi,
                        badgeLabel = "Dost",
                        badgeColor = DostGreen,
                        onOpenMemberProfile = onOpenMemberProfile,
                        onOpenComments = { commentTargetPost = it },
                        onNotify = onNotify
                    )
                    HorizontalDivider(color = KhojDivider, thickness = 1.dp)
                }
            }
        }
    }

    val activeCommentPost = commentTargetPost?.let { target ->
        allPosts.firstOrNull { it.id == target.id }
    }
    if (activeCommentPost != null) {
        PostCommentsDialog(
            post = UserPostItem(
                id = activeCommentPost.id,
                text = activeCommentPost.caption,
                timestampLabel = activeCommentPost.timestampLabel,
                likes = activeCommentPost.likes,
                isLiked = activeCommentPost.isLiked,
                imagePath = activeCommentPost.imagePath,
                comments = activeCommentPost.comments
            ),
            isHindi = isHindi,
            onDismiss = { commentTargetPost = null },
            onSubmitComment = { txt ->
                ClubPostsStore.addComment(context, activeCommentPost.id, profile.nickname, txt)
                onNotify(if (isHindi) "कमेंट जुड़ गया!" else "Comment added!")
            }
        )
    }
}
