package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

data class MsgConversation(
    val id: String,
    val title: String,
    val preview: String,
    val timeLabel: String,
    val unreadCount: Int = 0,
    val bgTint: Color = Color(0xFF9333EA),
    val letterIcon: String? = null,
    val isEmojiSmiley: Boolean = false,
    val isEyeIcon: Boolean = false,
    val isHeartDiamond: Boolean = false,
    val isChatRoomSquare: Boolean = false,
    val isStrangerIcon: Boolean = false,
    @DrawableRes val avatarRes: Int? = null
)

data class SocialUser(
    val id: String,
    val name: String,
    val meta: String,
    @DrawableRes val avatarRes: Int? = null,
    val initial: String = "",
    val initialBg: Color = Color(0xFF4F46E5),
    val relationship: String // "Friends", "Following", "Follow"
)

data class ClubGroupItem(
    val id: String,
    val name: String,
    val groupCode: String,
    val theme: String = "Friends",
    val isPublic: Boolean = true,
    val bgTint: Color = Color(0xFFEC4899)
)

data class FindGroupEntry(
    val id: String,
    val name: String,
    val membersText: String,
    val tag: String,
    val tagColor: Color,
    val category: String // "Recommend", "New", "Make friends", "Games", "Fans"
)

data class GroupChatMsg(
    val id: Int,
    val timestamp: String? = null,
    val sender: String,
    val text: String,
    val isRoomInvite: Boolean = false,
    val inviteRoomName: String = "",
    val isGameInviteExpired: Boolean = false,
    val isMine: Boolean = false,
    val isNewMemberCard: Boolean = false,
    val welcomed: Boolean = false,
    val isVoiceNote: Boolean = false,
    val voiceDurationSec: Int = 0
)

object MessagesSampleData {
    val defaultConversations = listOf(
        MsgConversation(
            id = "channel_riyaz",
            title = "Riyaz's Channel",
            preview = "🎉 WELCOME! 10 in channel • Tap to enter",
            timeLabel = "Now",
            unreadCount = 2,
            avatarRes = R.drawable.img_khwaish_avatar_1797768513415
        ),
        MsgConversation(
            id = "dinesh_owner",
            title = "Dinesh (Owner)",
            preview = "Photo/GIF themes update ready kar di hai!",
            timeLabel = "Now",
            unreadCount = 2,
            avatarRes = R.drawable.img_player_avatar_1797738287552
        ),
        MsgConversation(
            id = "anuj_admin",
            title = "Anuj (Admin)",
            preview = "Bhai channel settings test kar li maine.",
            timeLabel = "5m ago",
            unreadCount = 1,
            avatarRes = R.drawable.img_opponent_tiger_1797738288025
        ),
        MsgConversation(
            id = "rishi_admin",
            title = "Rishi (Admin)",
            preview = "All admins and welcome cards working fine!",
            timeLabel = "10m ago",
            unreadCount = 1,
            avatarRes = R.drawable.img_opponent_panda_1797738286384
        ),
        MsgConversation(
            id = "strangers",
            title = "Stranger Messages",
            preview = "Lisandro Matching Master अभी आपके साथ खेला",
            timeLabel = "Now",
            unreadCount = 1,
            bgTint = Color(0xFFD946EF),
            isStrangerIcon = true
        ),
        MsgConversation(
            id = "visitors",
            title = "People Who Visited Me",
            preview = "Look at who visited you and say hi to them!",
            timeLabel = "Now",
            unreadCount = 2,
            bgTint = Color(0xFFC026D3),
            isEyeIcon = true
        ),
        MsgConversation(
            id = "punjab_club",
            title = "Punjab Club",
            preview = "यहाँ एक Punjab Club प्लेयर है जिसे आप जानते होंगे।",
            timeLabel = "1 day ago",
            unreadCount = 4,
            bgTint = Color(0xFFFACC15),
            isEmojiSmiley = true
        ),
        MsgConversation(
            id = "insanity",
            title = "Insanity Trip Oficial",
            preview = "Party room invite • Live now!",
            timeLabel = "1 day ago",
            unreadCount = 1,
            avatarRes = R.drawable.img_opponent_tiger_1797738288025
        ),
        MsgConversation(
            id = "yerson",
            title = "YERSON FERNANDO MU...",
            preview = "Hello dost! Ludo khelna hai?",
            timeLabel = "2 days ago",
            unreadCount = 1,
            avatarRes = R.drawable.img_player_avatar_1797738287552
        ),
        MsgConversation(
            id = "liliana",
            title = "Liliana Avalos de la paz",
            preview = "Nice game!",
            timeLabel = "2 days ago",
            unreadCount = 2,
            bgTint = Color(0xFFEA580C),
            letterIcon = "L"
        ),
        MsgConversation(
            id = "clay",
            title = "Clay Lunceford",
            preview = "See you in the party room!",
            timeLabel = "2 days ago",
            unreadCount = 1,
            avatarRes = R.drawable.img_clay_luna_avatar_1797745380585
        ),
        MsgConversation(
            id = "recharge",
            title = "Punjab Club Events",
            preview = "नया फेस्टिवल ईवेंट शुरू हो गया है, शानदार उपहार पैक देखें!",
            timeLabel = "6 days ago",
            unreadCount = 14,
            bgTint = Color(0xFFFDE047),
            isHeartDiamond = true
        ),
        MsgConversation(
            id = "hii",
            title = "hii",
            preview = "[Chat room] hii",
            timeLabel = "14 days ago",
            unreadCount = 1,
            bgTint = Color(0xFFF472B6),
            isChatRoomSquare = true
        ),
        MsgConversation(
            id = "sicario",
            title = "sicario",
            preview = "गेम खेलने के लिए नमस्ते कहें या दोस्त को आमंत्रित करें...",
            timeLabel = "14 days ago",
            unreadCount = 1,
            avatarRes = R.drawable.img_opponent_fox_1797738286452
        )
    )

    val defaultFriends = listOf(
        SocialUser("u1", "Kiran", "F 26, Mars", avatarRes = R.drawable.img_khwaish_avatar_1797768513415, relationship = "Friends")
    )

    val defaultFollowing = listOf(
        SocialUser("f1", "Clay Lunceford", "M 24, Mars", avatarRes = R.drawable.img_clay_luna_avatar_1797745380585, relationship = "Following"),
        SocialUser("f2", "anti ban ofc", "M 28", avatarRes = R.drawable.img_opponent_panda_1797738286384, relationship = "Following"),
        SocialUser("f3", "Kelvin Shapiro", "M 50, Mars", avatarRes = R.drawable.img_player_avatar_1797738287552, relationship = "Following"),
        SocialUser("f4", "Kiran", "F 26, Mars", avatarRes = R.drawable.img_khwaish_avatar_1797768513415, relationship = "Friends"),
        SocialUser("f5", "VIP", "F 20, Mars", avatarRes = R.drawable.img_khwaish_holi_dance_1797768514090, relationship = "Following"),
        SocialUser("f6", "GK Klessy", "F 22, Mars", avatarRes = R.drawable.img_opponent_fox_1797738286452, relationship = "Following"),
        SocialUser("f7", "GK Sophie", "F 24, Mars", avatarRes = R.drawable.img_opponent_tiger_1797738288025, relationship = "Following")
    )

    val defaultFollowers = listOf(
        SocialUser("fl1", "fercho", "M 31, Mars", initial = "F", initialBg = Color(0xFF4C1D95), relationship = "Follow"),
        SocialUser("fl2", "Kiran", "F 26, Mars", avatarRes = R.drawable.img_khwaish_avatar_1797768513415, relationship = "Friends"),
        SocialUser("fl3", "sicario", "M 59, Mars", avatarRes = R.drawable.img_opponent_fox_1797738286452, relationship = "Follow")
    )

    val defaultAdminGroups = listOf(
        ClubGroupItem("hii", "hii", "nql109643", theme = "Friends", isPublic = true, bgTint = Color(0xFFF472B6))
    )

    val discoverGroups = listOf(
        FindGroupEntry("g1", "A TODO RITMO", "40/1000", "Music", Color(0xFFE0E7FF), "Recommend"),
        FindGroupEntry("g2", "CARAMELITO", "18/1000", "Friends", Color(0xFFF3E8FF), "Recommend"),
        FindGroupEntry("g3", "InterJuegos", "586/1000", "Ludo", Color(0xFFFEF3C7), "Recommend"),
        FindGroupEntry("g4", "Fiesta Sabrosa", "497/1000", "Other", Color(0xFFE5E7EB), "Recommend"),
        FindGroupEntry("g5", "VIP PRINCE", "22/1000", "Party", Color(0xFFFCE7F3), "Recommend"),
        FindGroupEntry("g6", "InterJuegos", "586/1000", "Ludo", Color(0xFFFEF3C7), "Games"),
        FindGroupEntry("g7", "ES Guason y Mary", "32/1000", "Asian Stars", Color(0xFFE0F2FE), "Fans")
    )

    val initialGroupMessages = listOf(
        GroupChatMsg(
            id = 1,
            timestamp = "12/08 17:15",
            sender = "afvv4819",
            text = "आपको चैट रूम में शामिल होने के लिए आमंत्रित किया गया है",
            isRoomInvite = true,
            inviteRoomName = "hii"
        ),
        GroupChatMsg(
            id = 2,
            timestamp = "12/08 20:22",
            sender = "afvv4819",
            text = "The game invitation has expired",
            isGameInviteExpired = true
        ),
        GroupChatMsg(
            id = 3,
            timestamp = null,
            sender = "afvv4819",
            text = "आपको चैट रूम में शामिल होने के लिए आमंत्रित किया गया है",
            isRoomInvite = true,
            inviteRoomName = "hii"
        ),
        GroupChatMsg(
            id = 4,
            timestamp = "12/22 20:25",
            sender = "Punjab Club",
            text = "नमस्ते! ग्रुप में सुरक्षित और सकारात्मक बातें करें।",
            isMine = false
        ),
        GroupChatMsg(
            id = 5,
            timestamp = "Today 12:10",
            sender = "Lisandro",
            text = "I am new here Hello everyone",
            isNewMemberCard = true,
            welcomed = false
        ),
        GroupChatMsg(
            id = 6,
            timestamp = "Today 12:12",
            sender = "Dinesh (Owner)",
            text = "Voice message (5s)",
            isVoiceNote = true,
            voiceDurationSec = 5,
            isMine = false
        )
    )
}
