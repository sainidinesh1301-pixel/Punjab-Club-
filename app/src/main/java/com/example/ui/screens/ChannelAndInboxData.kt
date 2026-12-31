package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.R

enum class ChannelRole(val title: String, val badgeColor: Color, val textColor: Color) {
    HOST("Host (1)", Color(0xFFFEF3C7), Color(0xFFB45309)),
    ADMIN("Admin", Color(0xFFE0E7FF), Color(0xFF3730A3)),
    MEMBER("Member", Color(0xFFF3F4F6), Color(0xFF4B5563))
}

data class ChannelMember(
    val id: String,
    val name: String,
    val role: ChannelRole,
    @DrawableRes val avatarRes: Int? = null,
    val initial: String? = null,
    val initialBg: Color = Color(0xFF6366F1),
    val isPermanent: Boolean = false,
    val isOnline: Boolean = true,
    val levelBadge: String = "Lv. 4"
)

data class ChannelThemeOption(
    val id: String,
    val name: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val cardBgColor: Color
)

data class ChannelZonePost(
    val id: String,
    val authorName: String,
    @DrawableRes val authorAvatarRes: Int,
    val timeAgo: String,
    val caption: String,
    @DrawableRes val mediaRes: Int? = null,
    val isVideo: Boolean = false,
    val videoDuration: String? = null,
    var likesCount: Int = 18,
    var commentsCount: Int = 6,
    var isLikedByMe: Boolean = false
)

data class ChannelEvent(
    val id: String,
    val title: String,
    val tag: String,
    val timeText: String,
    val iconEmoji: String
)

data class ChannelChatMsg(
    val id: Int,
    val senderName: String,
    @DrawableRes val senderAvatarRes: Int? = null,
    val senderRole: ChannelRole = ChannelRole.MEMBER,
    val text: String,
    val timestamp: String,
    val isMine: Boolean = false,
    val isNewMemberCard: Boolean = false,
    var welcomed: Boolean = false,
    val isVoiceNote: Boolean = false,
    val voiceDurationSec: Int = 0,
    val isRoomInvite: Boolean = false,
    val roomInviteTitle: String? = null
)

/**
 * Singleton repository holding reactive state for Channel and Inbox.
 * Ensures Dinesh, Anuj, Rishi remain permanent Owner/Admins.
 */
object ChannelRepository {
    const val CHANNEL_ID = "nql109643"
    const val MAX_ADMINS = 8

    var channelName by mutableStateOf("Riyaz's Channel")
    var channelId by mutableStateOf(CHANNEL_ID)
    var memberCount by mutableIntStateOf(10)
    var onlineCount by mutableIntStateOf(8)
    var billboardText by mutableStateOf("🎉 WELCOME TO RIYAZ'S OFFICIAL CHANNEL! Be respectful, make friends, and join daily live party rooms! 👑")
    var isPublicChannel by mutableStateOf(true) // Public vs Private
    var postPermissionAdminsOnly by mutableStateOf(false) // All members vs Admins only

    val themeOptions = listOf(
        ChannelThemeOption("royal_purple", "Royal Purple", Color(0xFF4F46E5), Color(0xFF7C3AED), Color(0xFFF5F3FF)),
        ChannelThemeOption("ocean_blue", "Ocean Blue", Color(0xFF0284C7), Color(0xFF38BDF8), Color(0xFFF0F9FF)),
        ChannelThemeOption("sunset_gold", "Sunset Gold", Color(0xFFD97706), Color(0xFFF59E0B), Color(0xFFFFFBEB)),
        ChannelThemeOption("rose_pink", "Rose Pink", Color(0xFFE11D48), Color(0xFFFB7185), Color(0xFFFFF1F2)),
        ChannelThemeOption("emerald_green", "Emerald Green", Color(0xFF059669), Color(0xFF34D399), Color(0xFFECFDF5)),
        ChannelThemeOption("cyber_dark", "Cyber Dark", Color(0xFF1E293B), Color(0xFF334155), Color(0xFFF8FAFC))
    )

    var currentThemeId by mutableStateOf("royal_purple")

    val activeTheme: ChannelThemeOption
        get() = themeOptions.find { it.id == currentThemeId } ?: themeOptions.first()

    // Host (1)
    var host by mutableStateOf(
        ChannelMember(
            id = "dinesh",
            name = "Dinesh",
            role = ChannelRole.HOST,
            avatarRes = R.drawable.img_player_avatar_1797738287552,
            isPermanent = true,
            isOnline = true,
            levelBadge = "👑 Owner"
        )
    )

    // Administrators (Up to 8)
    val administrators = mutableStateListOf(
        ChannelMember("dinesh", "Dinesh", ChannelRole.ADMIN, avatarRes = R.drawable.img_player_avatar_1797738287552, isPermanent = true, levelBadge = "👑 Owner"),
        ChannelMember("anuj", "Anuj", ChannelRole.ADMIN, avatarRes = R.drawable.img_opponent_tiger_1797738288025, isPermanent = true, levelBadge = "🛡️ Admin"),
        ChannelMember("rishi", "Rishi", ChannelRole.ADMIN, avatarRes = R.drawable.img_opponent_panda_1797738286384, isPermanent = true, levelBadge = "🛡️ Admin"),
        ChannelMember("afvv4819", "afvv4819", ChannelRole.ADMIN, avatarRes = R.drawable.img_khwaish_avatar_1797768513415, isPermanent = false, levelBadge = "🛡️ Admin"),
        ChannelMember("clay", "Clay Lunceford", ChannelRole.ADMIN, avatarRes = R.drawable.img_clay_luna_avatar_1797745380585, isPermanent = false, levelBadge = "🛡️ Admin"),
        ChannelMember("kelvin", "Kelvin Shapiro", ChannelRole.ADMIN, avatarRes = R.drawable.img_player_avatar_1797738287552, isPermanent = false, levelBadge = "🛡️ Admin"),
        ChannelMember("sophie", "GK Sophie", ChannelRole.ADMIN, avatarRes = R.drawable.img_opponent_fox_1797738286452, isPermanent = false, levelBadge = "🛡️ Admin"),
        ChannelMember("vip_prince", "VIP PRINCE", ChannelRole.ADMIN, avatarRes = R.drawable.img_khwaish_holi_dance_1797768514090, isPermanent = false, levelBadge = "🛡️ Admin")
    )

    // Members
    val members = mutableStateListOf(
        ChannelMember("lisandro", "Lisandro Master", ChannelRole.MEMBER, avatarRes = R.drawable.img_opponent_fox_1797738286452, levelBadge = "Lv. 3"),
        ChannelMember("liliana", "Liliana Avalos", ChannelRole.MEMBER, initial = "L", initialBg = Color(0xFFEA580C), levelBadge = "Lv. 2"),
        ChannelMember("kiran", "Kiran", ChannelRole.MEMBER, avatarRes = R.drawable.img_khwaish_avatar_1797768513415, levelBadge = "Lv. 5"),
        ChannelMember("yerson", "Yerson Fernando", ChannelRole.MEMBER, avatarRes = R.drawable.img_player_avatar_1797738287552, levelBadge = "Lv. 4"),
        ChannelMember("fercho", "fercho", ChannelRole.MEMBER, initial = "F", initialBg = Color(0xFF7C3AED), levelBadge = "Lv. 2"),
        ChannelMember("sicario", "sicario", ChannelRole.MEMBER, avatarRes = R.drawable.img_opponent_fox_1797738286452, levelBadge = "Lv. 1"),
        ChannelMember("klessy", "GK Klessy", ChannelRole.MEMBER, avatarRes = R.drawable.img_opponent_tiger_1797738288025, levelBadge = "Lv. 3"),
        ChannelMember("antiban", "anti ban ofc", ChannelRole.MEMBER, avatarRes = R.drawable.img_opponent_panda_1797738286384, levelBadge = "Lv. 4")
    )

    // Events
    val events = listOf(
        ChannelEvent("e1", "🏆 Mega Ludo Carnival • 50,000 Coins", "Live", "Ends in 2h", "🎉"),
        ChannelEvent("e2", "🎤 Voice Party Fest • Special Gifts", "Hot", "Today 8 PM", "🔥"),
        ChannelEvent("e3", "👑 Channel Member Level-Up Race", "New", "All Week", "⚡")
    )

    // Zone Photo & Video Posts
    val zonePosts = mutableStateListOf(
        ChannelZonePost(
            id = "zp1",
            authorName = "Dinesh (Owner)",
            authorAvatarRes = R.drawable.img_player_avatar_1797738287552,
            timeAgo = "10m ago",
            caption = "Welcome to Riyaz's Channel! Check out our new custom photo & GIF room themes! 🎉🔥",
            mediaRes = R.drawable.img_banner_animal_pop_1797877495717,
            isVideo = false,
            likesCount = 42,
            commentsCount = 8
        ),
        ChannelZonePost(
            id = "zp2",
            authorName = "Anuj (Admin)",
            authorAvatarRes = R.drawable.img_opponent_tiger_1797738288025,
            timeAgo = "1h ago",
            caption = "Live voice party room highlight! Great singing session with everyone 🎵🎶",
            mediaRes = R.drawable.img_khwaish_holi_dance_1797768514090,
            isVideo = true,
            videoDuration = "0:45",
            likesCount = 29,
            commentsCount = 12
        ),
        ChannelZonePost(
            id = "zp3",
            authorName = "Rishi (Admin)",
            authorAvatarRes = R.drawable.img_opponent_panda_1797738286384,
            timeAgo = "3h ago",
            caption = "Ludo tournament final round victory! Who wants next rematch? 🎲✨",
            mediaRes = R.drawable.img_banner_knife_hit_1797877496553,
            isVideo = false,
            likesCount = 35,
            commentsCount = 5
        )
    )

    // Channel Chat Stream
    val channelMessages = mutableStateListOf(
        ChannelChatMsg(
            id = 1,
            senderName = "Dinesh",
            senderAvatarRes = R.drawable.img_player_avatar_1797738287552,
            senderRole = ChannelRole.HOST,
            text = "Welcome to our Channel everyone! Enjoy parties & games together. 🚀",
            timestamp = "12:00"
        ),
        ChannelChatMsg(
            id = 2,
            senderName = "Anuj",
            senderAvatarRes = R.drawable.img_opponent_tiger_1797738288025,
            senderRole = ChannelRole.ADMIN,
            text = "Voice party room is live! Come join the mic 🎤",
            timestamp = "12:05",
            isVoiceNote = true,
            voiceDurationSec = 6
        ),
        ChannelChatMsg(
            id = 3,
            senderName = "Lisandro",
            senderAvatarRes = R.drawable.img_opponent_fox_1797738286452,
            senderRole = ChannelRole.MEMBER,
            text = "I am new here Hello everyone",
            timestamp = "12:12",
            isNewMemberCard = true,
            welcomed = false
        ),
        ChannelChatMsg(
            id = 4,
            senderName = "Rishi",
            senderAvatarRes = R.drawable.img_opponent_panda_1797738286384,
            senderRole = ChannelRole.ADMIN,
            text = "Welcome to the family Lisandro! Have fun! 🎉",
            timestamp = "12:13"
        )
    )

    fun isUserPermanentOwner(name: String): Boolean {
        val lower = name.trim().lowercase()
        return lower == "dinesh" || lower == "sainidinesh" || lower == "sainidinesh1301@gmail.com" ||
                lower == "anuj" || lower == "2081878495" ||
                lower == "rishi" || lower == "2023702660"
    }

    fun isOwnerOrAdmin(name: String): Boolean {
        if (isUserPermanentOwner(name)) return true
        if (host.name.equals(name, ignoreCase = true)) return true
        return administrators.any { it.name.equals(name, ignoreCase = true) }
    }

    fun canManageChannel(name: String): Boolean {
        return isOwnerOrAdmin(name)
    }

    fun promoteToAdmin(member: ChannelMember): Boolean {
        if (administrators.size >= MAX_ADMINS) return false
        if (administrators.any { it.id == member.id }) return true
        administrators.add(member.copy(role = ChannelRole.ADMIN, levelBadge = "🛡️ Admin"))
        members.removeAll { it.id == member.id }
        return true
    }

    fun demoteAdmin(admin: ChannelMember): Boolean {
        if (admin.isPermanent || isUserPermanentOwner(admin.name)) return false // cannot demote permanent owners
        administrators.removeAll { it.id == admin.id }
        members.add(admin.copy(role = ChannelRole.MEMBER, levelBadge = "Lv. 3"))
        return true
    }

    fun removeMember(member: ChannelMember): Boolean {
        if (member.isPermanent || isUserPermanentOwner(member.name)) return false
        members.removeAll { it.id == member.id }
        administrators.removeAll { it.id == member.id }
        memberCount = (memberCount - 1).coerceAtLeast(1)
        return true
    }

    fun inviteFriend(name: String) {
        val newMember = ChannelMember(
            id = "mem_${System.currentTimeMillis()}",
            name = name,
            role = ChannelRole.MEMBER,
            avatarRes = R.drawable.img_player_avatar_1797738287552,
            levelBadge = "New"
        )
        members.add(0, newMember)
        memberCount += 1
        // Also add new join card to chat!
        channelMessages.add(
            ChannelChatMsg(
                id = (channelMessages.maxOfOrNull { it.id } ?: 0) + 1,
                senderName = name,
                senderAvatarRes = R.drawable.img_player_avatar_1797738287552,
                senderRole = ChannelRole.MEMBER,
                text = "I am new here Hello everyone",
                timestamp = "Just now",
                isNewMemberCard = true,
                welcomed = false
            )
        )
    }

    fun welcomeMember(msgId: Int, welcomerName: String) {
        val idx = channelMessages.indexOfFirst { it.id == msgId }
        if (idx != -1) {
            val target = channelMessages[idx]
            channelMessages[idx] = target.copy(welcomed = true)
            // Add welcome message from welcomer
            channelMessages.add(
                ChannelChatMsg(
                    id = (channelMessages.maxOfOrNull { it.id } ?: 0) + 1,
                    senderName = welcomerName.ifBlank { "You" },
                    senderAvatarRes = R.drawable.img_player_avatar_1797738287552,
                    senderRole = if (isOwnerOrAdmin(welcomerName)) ChannelRole.ADMIN else ChannelRole.MEMBER,
                    text = "👋 Welcome to the channel, ${target.senderName}! Glad to have you here! 🎉❤️",
                    timestamp = "Now",
                    isMine = true
                )
            )
        }
    }

    fun sendText(sender: String, text: String, isMine: Boolean = true) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        channelMessages.add(
            ChannelChatMsg(
                id = (channelMessages.maxOfOrNull { it.id } ?: 0) + 1,
                senderName = sender.ifBlank { "You" },
                senderAvatarRes = R.drawable.img_player_avatar_1797738287552,
                senderRole = if (isOwnerOrAdmin(sender)) ChannelRole.ADMIN else ChannelRole.MEMBER,
                text = clean,
                timestamp = "Now",
                isMine = isMine
            )
        )
    }

    fun sendVoice(sender: String, durationSec: Int = 5) {
        channelMessages.add(
            ChannelChatMsg(
                id = (channelMessages.maxOfOrNull { it.id } ?: 0) + 1,
                senderName = sender.ifBlank { "You" },
                senderAvatarRes = R.drawable.img_player_avatar_1797738287552,
                senderRole = if (isOwnerOrAdmin(sender)) ChannelRole.ADMIN else ChannelRole.MEMBER,
                text = "Voice message ($durationSec s)",
                timestamp = "Now",
                isMine = true,
                isVoiceNote = true,
                voiceDurationSec = durationSec
            )
        )
    }

    fun toggleLike(postId: String) {
        val idx = zonePosts.indexOfFirst { it.id == postId }
        if (idx != -1) {
            val post = zonePosts[idx]
            val newLiked = !post.isLikedByMe
            val newCount = if (newLiked) post.likesCount + 1 else post.likesCount - 1
            zonePosts[idx] = post.copy(isLikedByMe = newLiked, likesCount = newCount)
        }
    }

    fun addPost(author: String, caption: String, isVideo: Boolean) {
        zonePosts.add(
            0,
            ChannelZonePost(
                id = "zp_${System.currentTimeMillis()}",
                authorName = author.ifBlank { "Dinesh (Owner)" },
                authorAvatarRes = R.drawable.img_player_avatar_1797738287552,
                timeAgo = "Just now",
                caption = caption,
                mediaRes = if (isVideo) R.drawable.img_khwaish_holi_dance_1797768514090 else R.drawable.img_banner_fruit_match_1797877496613,
                isVideo = isVideo,
                videoDuration = if (isVideo) "0:30" else null,
                likesCount = 1,
                commentsCount = 0,
                isLikedByMe = true
            )
        )
    }
}
