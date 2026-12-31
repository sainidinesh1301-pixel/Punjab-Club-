package com.example.ui.screens

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.R

object FamilyConstants {
    const val FAMILY_NAME = "Jai Shri Radhe Krishna"
    const val FAMILY_ID = "kpz102976"
    const val FAMILY_TIER = "Silver Family"
    const val DEFAULT_BILLBOARD = "Kanhaiya ki Nagri"
    const val DEFAULT_DAILY_RANK = 144
    const val DEFAULT_QUARTERLY_RANK = 144
    const val RISHI_EXACT_ID = "2023702660"
    const val ANUJ_EXACT_ID = "2081878495"
    const val PREFS_NAME = "punjab_club_family_prefs"
}

enum class FamilyRole(val label: String, val sortOrder: Int) {
    HEAD("Head", 0),
    ADMIN("Administrator", 1),
    MEMBER("Member", 2)
}

enum class FamilySubRoute {
    HOME,
    MEMBERS,
    MALL,
    SETTINGS,
    RANKING
}

enum class FamilyMallCategory(val label: String, val emoji: String) {
    ROOM_BG("Room BG", ""),
    AVATAR_FRAMES("Avatar Frames", ""),
    BADGE("Badge", ""),
    ENTRANCE("Entrance effects", ""),
    CHAT_BUBBLE("Chat bubble", "")
}

enum class FamilyMallTier(val label: String, val badgeBg: Color, val badgeText: Color) {
    BRONZE("Bronze", Color(0xFFCD7F32), Color(0xFFFFFFFF)),
    SILVER("Silver", Color(0xFF94A3B8), Color(0xFFFFFFFF)),
    GOLD("Gold", Color(0xFFF59E0B), Color(0xFF1F1600)),
    PLATINUM("Platinum", Color(0xFF38BDF8), Color(0xFF082F49))
}

data class FamilyMemberItem(
    val id: String,
    val name: String,
    val role: FamilyRole,
    val level: Int,
    val quarterlyContribution: Long,
    val isInactive: Boolean,
    val lastActiveLabel: String,
    @DrawableRes val avatarRes: Int,
    val photoUri: String? = null,
    val sourceLabel: String = ""
)

data class FamilyStatusPost(
    val id: String,
    val authorName: String,
    val authorRole: FamilyRole,
    @DrawableRes val avatarRes: Int,
    val text: String,
    val timeLabel: String,
    val likes: Int,
    val isLiked: Boolean = false
)

data class FamilyMallItem(
    val id: String,
    val category: FamilyMallCategory,
    val tier: FamilyMallTier,
    val title: String,
    val subtitle: String,
    val durationLabel: String,
    val diamondRate: Int,
    val accentStart: Color,
    val accentEnd: Color,
    val emoji: String
)

data class FamilyRankEntry(
    val rank: Int,
    val name: String,
    val id: String,
    val tierLabel: String,
    val membersCount: Int,
    val points: Long,
    val isMyFamily: Boolean = false
)

val FAMILY_AVATAR_POOL = listOf(
    R.drawable.img_player_avatar_1797738287552,
    R.drawable.img_khwaish_avatar_1797768513415,
    R.drawable.img_khwaish_holi_dance_1797768514090,
    R.drawable.img_clay_luna_avatar_1797745380585,
    R.drawable.img_opponent_fox_1797738286452,
    R.drawable.img_opponent_panda_1797738286384,
    R.drawable.img_opponent_tiger_1797738288025
)

val FAMILY_ROOM_FRAMES = listOf(
    "Silver Lotus Frame",
    "Vrindavan Gold Frame",
    "Peacock Royal Frame",
    "Yamuna Night Frame",
    "Diamond Classic Frame"
)

fun formatFamilyNumber(value: Long): String {
    return when {
        value >= 1_000_000L -> String.format("%.1fM", value / 1_000_000.0)
        value >= 1_000L -> String.format("%,d", value)
        else -> value.toString()
    }
}

private fun buildDefaultMembers(): List<FamilyMemberItem> {
    val result = mutableListOf<FamilyMemberItem>()

    // Head — always pinned first (Rishi Saini exact ID: 2023702660)
    result.add(
        FamilyMemberItem(
            id = FamilyConstants.RISHI_EXACT_ID,
            name = "Rishi Saini",
            role = FamilyRole.HEAD,
            level = 5,
            quarterlyContribution = 184500L,
            isInactive = false,
            lastActiveLabel = "Online now",
            avatarRes = R.drawable.img_player_avatar_1797738287552,
            sourceLabel = "Head"
        )
    )

    // Designated Administrators (6 core admins — Anuj Saini exact ID: 2081878495)
    val admins = listOf(
        Triple("kr100002", "Jyoti", 142800L) to R.drawable.img_khwaish_avatar_1797768513415,
        Triple("kr100003", "Vishal Dwivedi", 136400L) to R.drawable.img_opponent_tiger_1797738288025,
        Triple(FamilyConstants.ANUJ_EXACT_ID, "Anuj Saini", 129900L) to R.drawable.img_opponent_fox_1797738286452,
        Triple("kr100005", "Edish", 118500L) to R.drawable.img_clay_luna_avatar_1797745380585,
        Triple("kr100006", "Bhavna", 112200L) to R.drawable.img_khwaish_holi_dance_1797768514090,
        Triple("kr100007", "Ajay", 108650L) to R.drawable.img_opponent_panda_1797738286384
    )
    admins.forEachIndexed { idx, (info, avatar) ->
        result.add(
            FamilyMemberItem(
                id = info.first,
                name = info.second,
                role = FamilyRole.ADMIN,
                level = 5,
                quarterlyContribution = info.third,
                isInactive = false,
                lastActiveLabel = if (idx < 3) "Online now" else "${idx * 4 + 5}m ago",
                avatarRes = avatar
            )
        )
    }

    // Active regular members (93 -> total 100 active including 1 Head + 6 Admins)
    val firstNames = listOf(
        "Aarav", "Priya", "Karan", "Neha", "Rohit", "Pooja", "Vikram", "Anjali",
        "Mohit", "Kavita", "Deepak", "Ritu", "Suresh", "Simran", "Arjun", "Divya",
        "Gaurav", "Meena", "Nitin", "Komal", "Aman", "Sonia", "Rahul", "Swati",
        "Harsh", "Kiran", "Varun", "Tanya", "Pankaj", "Shweta"
    )
    val lastNames = listOf(
        "Sharma", "Verma", "Saini", "Gupta", "Yadav", "Singh", "Kaur", "Patel",
        "Mishra", "Dubey", "Chauhan", "Joshi"
    )

    for (i in 8..100) {
        val fn = firstNames[(i - 8) % firstNames.size]
        val ln = lastNames[((i - 8) / firstNames.size + i) % lastNames.size]
        result.add(
            FamilyMemberItem(
                id = "kr${100000 + i}",
                name = "$fn $ln",
                role = FamilyRole.MEMBER,
                level = 5,
                quarterlyContribution = (98_000L - (i - 7) * 820L).coerceAtLeast(1200L),
                isInactive = false,
                lastActiveLabel = if (i % 4 == 0) "Online now" else "${(i % 20) + 1}h ago",
                avatarRes = FAMILY_AVATAR_POOL[i % FAMILY_AVATAR_POOL.size]
            )
        )
    }

    // Inactive members (200 -> 100 active + 200 inactive = 300 total, NO cap!)
    for (i in 101..300) {
        val fn = firstNames[(i - 101) % firstNames.size]
        val ln = lastNames[((i - 101) / firstNames.size + i * 2) % lastNames.size]
        val daysAgo = 8 + (i % 35)
        result.add(
            FamilyMemberItem(
                id = "kr${100000 + i}",
                name = "$fn $ln",
                role = FamilyRole.MEMBER,
                level = 5,
                quarterlyContribution = ((305 - i) * 38L).coerceAtLeast(120L),
                isInactive = true,
                lastActiveLabel = "Inactive • ${daysAgo}d ago",
                avatarRes = FAMILY_AVATAR_POOL[i % FAMILY_AVATAR_POOL.size]
            )
        )
    }

    return result
}

private fun buildDefaultPosts(): List<FamilyStatusPost> = listOf(
    FamilyStatusPost(
        id = "p1",
        authorName = "Rishi Saini",
        authorRole = FamilyRole.HEAD,
        avatarRes = R.drawable.img_player_avatar_1797738287552,
        text = "Radhe Radhe sabhi parivar sadasyon ko! Aaj shaam 8 baje Kanhaiya ki Nagri voice room me bhajan & fun night hogi. Zaroor aayein",
        timeLabel = "12m ago",
        likes = 64
    ),
    FamilyStatusPost(
        id = "p2",
        authorName = "Jyoti",
        authorRole = FamilyRole.ADMIN,
        avatarRes = R.drawable.img_khwaish_avatar_1797768513415,
        text = "Humari family Jai Shri Radhe Krishna Silver Family me Rank #144 par hai! Sab milkar daily task complete karein",
        timeLabel = "1h ago",
        likes = 41
    ),
    FamilyStatusPost(
        id = "p3",
        authorName = "Anuj Saini",
        authorRole = FamilyRole.ADMIN,
        avatarRes = R.drawable.img_opponent_fox_1797738286452,
        text = "Naye doston ka swagat hai! ID kpz102976 share karein — family me koi member limit nahi hai, sab join kar sakte hain",
        timeLabel = "3h ago",
        likes = 38
    )
)

fun buildFamilyMallCatalog(): List<FamilyMallItem> {
    val items = mutableListOf<FamilyMallItem>()
    val tierMeta = listOf(
        Triple(FamilyMallTier.BRONZE, "7 Days", 500),
        Triple(FamilyMallTier.SILVER, "15 Days", 1500),
        Triple(FamilyMallTier.GOLD, "30 Days", 4500),
        Triple(FamilyMallTier.PLATINUM, "Permanent", 12000)
    )
    FamilyMallCategory.entries.forEach { cat ->
        tierMeta.forEachIndexed { idx, (tier, duration, baseRate) ->
            val multiplier = when (cat) {
                FamilyMallCategory.ROOM_BG -> 1
                FamilyMallCategory.AVATAR_FRAMES -> 1
                FamilyMallCategory.BADGE -> 2
                FamilyMallCategory.ENTRANCE -> 3
                FamilyMallCategory.CHAT_BUBBLE -> 1
            }
            val colors = when (tier) {
                FamilyMallTier.BRONZE -> Color(0xFF92400E) to Color(0xFFCD7F32)
                FamilyMallTier.SILVER -> Color(0xFF475569) to Color(0xFFCBD5E1)
                FamilyMallTier.GOLD -> Color(0xFFB45309) to Color(0xFFFACC15)
                FamilyMallTier.PLATINUM -> Color(0xFF0369A1) to Color(0xFF7DD3FC)
            }
            items.add(
                FamilyMallItem(
                    id = "${cat.name.lowercase()}_${tier.name.lowercase()}",
                    category = cat,
                    tier = tier,
                    title = "${tier.label} ${cat.label}",
                    subtitle = when (cat) {
                        FamilyMallCategory.ROOM_BG -> "Exclusive Vrindavan ${tier.label} family backdrop"
                        FamilyMallCategory.AVATAR_FRAMES -> "Glowing ${tier.label} lotus ring around avatar"
                        FamilyMallCategory.BADGE -> "Official kpz102976 ${tier.label} crest"
                        FamilyMallCategory.ENTRANCE -> "Royal ${tier.label} peacock welcome effect"
                        FamilyMallCategory.CHAT_BUBBLE -> "Styled ${tier.label} family message bubble"
                    },
                    durationLabel = duration,
                    diamondRate = baseRate * multiplier + idx * 100,
                    accentStart = colors.first,
                    accentEnd = colors.second,
                    emoji = cat.emoji
                )
            )
        }
    }
    return items
}

fun buildFamilyRankings(isDaily: Boolean, myMembersCount: Int): List<FamilyRankEntry> {
    val baseTop = listOf(
        Triple("Royal Punjab Sher", "rpb100001", "Platinum Family"),
        Triple("Braj Dham Parivar", "brj100012", "Platinum Family"),
        Triple("Golden Hearts Club", "ghc100045", "Gold Family"),
        Triple("Sargam Musical Squad", "sms100088", "Gold Family"),
        Triple("Vrindavan Bhakt Sangh", "vbs100104", "Gold Family"),
        Triple("Starlight Warriors", "slw100150", "Silver Family"),
        Triple("Dostana Forever", "dst100192", "Silver Family"),
        Triple("Dil Se Punjabi", "dsp100215", "Silver Family")
    )
    val list = mutableListOf<FamilyRankEntry>()
    baseTop.forEachIndexed { idx, info ->
        val pts = if (isDaily) 148_000L - idx * 11_400L else 4_850_000L - idx * 320_000L
        list.add(
            FamilyRankEntry(
                rank = idx + 1,
                name = info.first,
                id = info.second,
                tierLabel = info.third,
                membersCount = 420 - idx * 24,
                points = pts
            )
        )
    }

    // Surrounding ranks around #144
    list.add(
        FamilyRankEntry(
            rank = 142,
            name = "Shyam Deewane",
            id = "sdw102810",
            tierLabel = "Silver Family",
            membersCount = 318,
            points = if (isDaily) 12_840L else 486_200L
        )
    )
    list.add(
        FamilyRankEntry(
            rank = 143,
            name = "Khatu Shyam Parivar",
            id = "ksp102901",
            tierLabel = "Silver Family",
            membersCount = 309,
            points = if (isDaily) 12_610L else 479_500L
        )
    )
    list.add(
        FamilyRankEntry(
            rank = if (isDaily) FamilyConstants.DEFAULT_DAILY_RANK else FamilyConstants.DEFAULT_QUARTERLY_RANK,
            name = FamilyConstants.FAMILY_NAME,
            id = FamilyConstants.FAMILY_ID,
            tierLabel = FamilyConstants.FAMILY_TIER,
            membersCount = myMembersCount,
            points = if (isDaily) 12_450L else 474_800L,
            isMyFamily = true
        )
    )
    list.add(
        FamilyRankEntry(
            rank = 145,
            name = "Masti Express Club",
            id = "mec103012",
            tierLabel = "Silver Family",
            membersCount = 285,
            points = if (isDaily) 12_120L else 468_300L
        )
    )
    list.add(
        FamilyRankEntry(
            rank = 146,
            name = "Chandigarh Beats",
            id = "chb103155",
            tierLabel = "Bronze Family",
            membersCount = 264,
            points = if (isDaily) 11_880L else 452_100L
        )
    )
    return list
}

@Stable
class FamilyStateHolder(context: Context, private val currentUserName: String) {
    private val prefs = context.getSharedPreferences(FamilyConstants.PREFS_NAME, Context.MODE_PRIVATE)

    var billboard by mutableStateOf(
        prefs.getString("billboard", FamilyConstants.DEFAULT_BILLBOARD) ?: FamilyConstants.DEFAULT_BILLBOARD
    )
        private set

    var joinRestrictionEnabled by mutableStateOf(prefs.getBoolean("join_restriction", false))
        private set

    var isPrivateChannel by mutableStateOf(prefs.getBoolean("channel_private", false))
        private set

    var robotEnabled by mutableStateOf(prefs.getBoolean("robot_enabled", true))
        private set

    var dndEnabled by mutableStateOf(prefs.getBoolean("dnd_enabled", false))
        private set

    var myNickname by mutableStateOf(
        prefs.getString("my_nickname", currentUserName.ifBlank { "Radhe Bhakt" })
            ?: currentUserName.ifBlank { "Radhe Bhakt" }
    )
        private set

    var selectedRoomFrame by mutableStateOf(
        prefs.getString("room_frame", FAMILY_ROOM_FRAMES.first()) ?: FAMILY_ROOM_FRAMES.first()
    )
        private set

    var channelThemeName by mutableStateOf(
        prefs.getString("channel_theme", "Vrindavan Dusk") ?: "Vrindavan Dusk"
    )
        private set

    var muteAllInChannel by mutableStateOf(prefs.getBoolean("channel_mute_all", false))
        private set

    var equippedMallIds = mutableStateListOf<String>()
        private set

    var mallOwnedIds = mutableStateListOf<String>()
        private set

    var demoDiamonds by mutableIntStateOf(prefs.getInt("family_demo_diamonds", 25000))
        private set

    val members = mutableStateListOf<FamilyMemberItem>().apply {
        addAll(buildDefaultMembers())
        // Load previously joined members (e.g., via "Ola Party Se Aao") — unlimited!
        val saved = loadJoinedMembers()
        saved.forEach { entry ->
            if (none { it.id.equals(entry.id, ignoreCase = true) }) {
                add(entry)
            }
        }
    }

    val posts = mutableStateListOf<FamilyStatusPost>().apply {
        addAll(buildDefaultPosts())
    }

    val totalMembersCount: Int
        get() = members.size

    val inactiveMembersCount: Int
        get() = members.count { it.isInactive }

    val sortedMembers: List<FamilyMemberItem>
        get() = members.sortedWith(
            compareBy<FamilyMemberItem> { it.role.sortOrder }
                .thenBy { it.isInactive }
                .thenByDescending { it.sourceLabel == "Ola Party" }
                .thenByDescending { it.quarterlyContribution }
        )

    private fun serializeJoinedMember(item: FamilyMemberItem): String = listOf(
        item.id.replace("|||", "").replace(";;;", ""),
        item.name.replace("|||", " ").replace(";;;", " "),
        item.photoUri.orEmpty().replace("|||", "").replace(";;;", ""),
        item.role.name,
        item.sourceLabel.replace("|||", " ").replace(";;;", " ")
    ).joinToString("|||")

    private fun loadJoinedMembers(): List<FamilyMemberItem> {
        val raw = prefs.getString("joined_members_v1", null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split(";;;").mapNotNull { row ->
            val parts = row.split("|||")
            if (parts.size < 5) return@mapNotNull null
            val id = parts[0].trim()
            val name = parts[1].trim()
            if (id.isEmpty() || name.isEmpty()) return@mapNotNull null
            val uri = parts[2].trim().ifEmpty { null }
            val role = runCatching { FamilyRole.valueOf(parts[3]) }.getOrElse { FamilyRole.MEMBER }
            val source = parts[4].trim()
            FamilyMemberItem(
                id = id,
                name = name,
                role = role,
                level = 5,
                quarterlyContribution = 0L,
                isInactive = false,
                lastActiveLabel = if (source.isNotEmpty()) "Joined ($source)" else "Just joined",
                avatarRes = FAMILY_AVATAR_POOL[kotlin.math.abs(id.hashCode()) % FAMILY_AVATAR_POOL.size],
                photoUri = uri,
                sourceLabel = source
            )
        }
    }

    private fun persistJoinedMembers() {
        val defaultIds = buildDefaultMembers().map { it.id }.toSet()
        val custom = members.filter { it.id !in defaultIds || it.sourceLabel == "Ola Party" }
        val encoded = custom.joinToString(";;;", transform = ::serializeJoinedMember)
        prefs.edit().putString("joined_members_v1", encoded).apply()
    }

    /** Returns true if the current user is Head (Rishi Saini / 2023702660) or an Admin (incl. Anuj / 2081878495). */
    fun canManageMembers(): Boolean {
        val cleaned = currentUserName.trim().lowercase()
        if (cleaned.isEmpty()) return false
        if (cleaned == FamilyConstants.RISHI_EXACT_ID || cleaned == FamilyConstants.ANUJ_EXACT_ID) return true
        if (ThemeAdminAccess.canManageThemes(currentUserName)) return true
        return members.any { member ->
            (member.role == FamilyRole.HEAD || member.role == FamilyRole.ADMIN) &&
                (cleaned == member.name.lowercase() ||
                    cleaned == member.id.lowercase() ||
                    member.name.lowercase().startsWith(cleaned) ||
                    cleaned.startsWith(member.name.lowercase().substringBefore(' ')))
        }
    }

    fun updateBillboard(newText: String) {
        val clean = newText.trim().ifBlank { FamilyConstants.DEFAULT_BILLBOARD }
        billboard = clean
        prefs.edit().putString("billboard", clean).apply()
    }

    fun addStatusPost(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val authorRole = when {
            currentUserName.contains("rishi", ignoreCase = true) -> FamilyRole.HEAD
            canManageMembers() -> FamilyRole.ADMIN
            else -> FamilyRole.MEMBER
        }
        posts.add(
            0,
            FamilyStatusPost(
                id = "post_${System.currentTimeMillis()}",
                authorName = myNickname.ifBlank { currentUserName.ifBlank { "Member" } },
                authorRole = authorRole,
                avatarRes = R.drawable.img_player_avatar_1797738287552,
                text = clean,
                timeLabel = "Just now",
                likes = 0
            )
        )
    }

    fun toggleLikePost(postId: String) {
        val idx = posts.indexOfFirst { it.id == postId }
        if (idx >= 0) {
            val p = posts[idx]
            posts[idx] = p.copy(
                isLiked = !p.isLiked,
                likes = if (p.isLiked) (p.likes - 1).coerceAtLeast(0) else p.likes + 1
            )
        }
    }

    /** Unlimited joining — NO member cap! */
    fun addMember(name: String, isInactive: Boolean = false): FamilyMemberItem? {
        val clean = name.trim()
        if (clean.isEmpty()) return null
        val nextNum = members.size + 1
        val item = FamilyMemberItem(
            id = "kr${100000 + nextNum + (System.currentTimeMillis() % 900).toInt()}",
            name = clean,
            role = FamilyRole.MEMBER,
            level = 5,
            quarterlyContribution = 0L,
            isInactive = isInactive,
            lastActiveLabel = "Just joined",
            avatarRes = FAMILY_AVATAR_POOL[nextNum % FAMILY_AVATAR_POOL.size]
        )
        members.add(item)
        persistJoinedMembers()
        return item
    }

    /**
     * Join directly from the "Ola Party Se Aao" form with exact ID, Name, and optional picked Photo URI.
     * Unlimited members allowed — persists locally so joined members remain in the Family.
     */
    fun joinFromOlaParty(rawId: String, rawName: String, photoUri: String?): Pair<Boolean, String> {
        val cleanId = rawId.trim()
        val cleanName = rawName.trim()
        if (cleanId.isEmpty()) return false to "Apni ID zaroor daalein!"
        if (cleanName.isEmpty()) return false to "Apna Naam zaroor daalein!"

        val existingIdx = members.indexOfFirst { it.id.equals(cleanId, ignoreCase = true) }
        if (existingIdx >= 0) {
            val existing = members[existingIdx]
            if (!photoUri.isNullOrBlank()) {
                members[existingIdx] = existing.copy(photoUri = photoUri)
                persistJoinedMembers()
                return true to "${existing.name} (ID: ${existing.id}) ki photo update ho gayi!"
            }
            return false to "${existing.name} (ID: ${existing.id}) pehle se Family me jude hain!"
        }

        val item = FamilyMemberItem(
            id = cleanId,
            name = cleanName,
            role = FamilyRole.MEMBER,
            level = 5,
            quarterlyContribution = 0L,
            isInactive = false,
            lastActiveLabel = "Joined (Ola Party)",
            avatarRes = FAMILY_AVATAR_POOL[kotlin.math.abs(cleanId.hashCode()) % FAMILY_AVATAR_POOL.size],
            photoUri = photoUri?.takeIf { it.isNotBlank() },
            sourceLabel = "Ola Party"
        )
        members.add(0, item)
        persistJoinedMembers()
        return true to "Swagat hai $cleanName! Jai Shri Radhe Krishna Family me jud gaye (Total: ${members.size})"
    }

    fun toggleAdminRole(memberId: String): Boolean {
        val idx = members.indexOfFirst { it.id == memberId }
        if (idx < 0) return false
        val target = members[idx]
        if (target.role == FamilyRole.HEAD) return false
        val newRole = if (target.role == FamilyRole.ADMIN) FamilyRole.MEMBER else FamilyRole.ADMIN
        members[idx] = target.copy(role = newRole)
        persistJoinedMembers()
        return true
    }

    fun removeMember(memberId: String): Boolean {
        val target = members.firstOrNull { it.id == memberId } ?: return false
        if (target.role == FamilyRole.HEAD) return false
        val removed = members.removeAll { it.id == memberId }
        if (removed) persistJoinedMembers()
        return removed
    }

    fun setJoinRestriction(enabled: Boolean) {
        joinRestrictionEnabled = enabled
        prefs.edit().putBoolean("join_restriction", enabled).apply()
    }

    fun updatePrivateChannel(isPrivate: Boolean) {
        isPrivateChannel = isPrivate
        prefs.edit().putBoolean("channel_private", isPrivate).apply()
    }

    fun setRobot(enabled: Boolean) {
        robotEnabled = enabled
        prefs.edit().putBoolean("robot_enabled", enabled).apply()
    }

    fun setDnd(enabled: Boolean) {
        dndEnabled = enabled
        prefs.edit().putBoolean("dnd_enabled", enabled).apply()
    }

    fun updateNickname(name: String) {
        val clean = name.trim().ifBlank { currentUserName.ifBlank { "Radhe Bhakt" } }
        myNickname = clean
        prefs.edit().putString("my_nickname", clean).apply()
    }

    fun updateRoomFrame(frame: String) {
        selectedRoomFrame = frame
        prefs.edit().putString("room_frame", frame).apply()
    }

    fun updateChannelTheme(themeName: String) {
        if (!ThemeAdminAccess.canManageThemes(currentUserName)) return
        channelThemeName = themeName
        prefs.edit().putString("channel_theme", themeName).apply()
    }

    fun setChannelMuteAll(muted: Boolean) {
        muteAllInChannel = muted
        prefs.edit().putBoolean("channel_mute_all", muted).apply()
    }

    fun buyOrEquipMallItem(item: FamilyMallItem): String {
        if (mallOwnedIds.contains(item.id)) {
            val sameCat = buildFamilyMallCatalog().filter { it.category == item.category }.map { it.id }.toSet()
            equippedMallIds.removeAll(sameCat)
            equippedMallIds.add(item.id)
            return "${item.title} equipped!"
        }
        if (demoDiamonds < item.diamondRate) {
            return "Need ${item.diamondRate} Demo Diamonds!"
        }
        demoDiamonds -= item.diamondRate
        prefs.edit().putInt("family_demo_diamonds", demoDiamonds).apply()
        mallOwnedIds.add(item.id)
        val sameCat = buildFamilyMallCatalog().filter { it.category == item.category }.map { it.id }.toSet()
        equippedMallIds.removeAll(sameCat)
        equippedMallIds.add(item.id)
        return "${item.title} unlocked & equipped (Demo)!"
    }
}
