package com.example.data

import androidx.compose.ui.graphics.Color

enum class SkinCategory(val label: String, val hindiLabel: String) {
    PAWNS("PAWNS", "गोटियां"),
    DICES("DICES", "पासा"),
    PET("PET", "पेट"),
    FRAMES("FRAMES", "फ्रेम")
}

enum class PawnStyle {
    ROYAL,
    NEON,
    CANDY,
    KNIGHT
}

data class LudoSkinItem(
    val id: String,
    val category: SkinCategory,
    val name: String,
    val hindiName: String,
    val priceCoins: Int = 1500,
    val style: PawnStyle,
    val colors: List<Color>,
    val accentBgStart: Color,
    val accentBgEnd: Color,
    val badgeEmoji: String
)

enum class LudoRoute {
    CHANNEL,
    BHED_YUDH_SHOP,
    BHED_YUDH_GAME
}

object LudoSkinsCatalog {

    val defaultOwnedIds: Set<String> = setOf(
        "pawn_royal", "pawn_neon",
        "dice_gold", "dice_cyber",
        "pet_lion", "pet_tiger",
        "frame_royal", "frame_thunder"
    )

    val allSkins: List<LudoSkinItem> = listOf(
        // PAWNS
        LudoSkinItem(
            id = "pawn_royal",
            category = SkinCategory.PAWNS,
            name = "Royal Crown",
            hindiName = "रॉयल क्राउन",
            priceCoins = 1500,
            style = PawnStyle.ROYAL,
            colors = listOf(Color(0xFFE53935), Color(0xFF1E88E5), Color(0xFF43A047), Color(0xFFFFB300)),
            accentBgStart = Color(0xFF283593),
            accentBgEnd = Color(0xFF1A237E),
            badgeEmoji = ""
        ),
        LudoSkinItem(
            id = "pawn_neon",
            category = SkinCategory.PAWNS,
            name = "Neon Pulse",
            hindiName = "नियॉन पल्स",
            priceCoins = 1500,
            style = PawnStyle.NEON,
            colors = listOf(Color(0xFFFF1744), Color(0xFF00E5FF), Color(0xFF00E676), Color(0xFFFFEA00)),
            accentBgStart = Color(0xFF1F2B7B),
            accentBgEnd = Color(0xFF0D134D),
            badgeEmoji = ""
        ),
        LudoSkinItem(
            id = "pawn_candy",
            category = SkinCategory.PAWNS,
            name = "Candy Pop",
            hindiName = "कैंडी पॉप",
            priceCoins = 1500,
            style = PawnStyle.CANDY,
            colors = listOf(Color(0xFFFF4081), Color(0xFF40C4FF), Color(0xFF69F0AE), Color(0xFFFFD740)),
            accentBgStart = Color(0xFF6A1B9A),
            accentBgEnd = Color(0xFF38006B),
            badgeEmoji = ""
        ),
        LudoSkinItem(
            id = "pawn_knight",
            category = SkinCategory.PAWNS,
            name = "Thunder Lord",
            hindiName = "थंडर लॉर्ड",
            priceCoins = 1500,
            style = PawnStyle.KNIGHT,
            colors = listOf(Color(0xFFD84315), Color(0xFF0277BD), Color(0xFF2E7D32), Color(0xFFF9A825)),
            accentBgStart = Color(0xFF37474F),
            accentBgEnd = Color(0xFF1C313A),
            badgeEmoji = ""
        ),

        // DICES
        LudoSkinItem(
            id = "dice_gold",
            category = SkinCategory.DICES,
            name = "Gold Six",
            hindiName = "गोल्डन सिक्स",
            priceCoins = 1500,
            style = PawnStyle.ROYAL,
            colors = listOf(Color(0xFFFFC107), Color(0xFFFF9800), Color(0xFFFF5722), Color(0xFFFFEB3B)),
            accentBgStart = Color(0xFF4E342E),
            accentBgEnd = Color(0xFF261714),
            badgeEmoji = ""
        ),
        LudoSkinItem(
            id = "dice_cyber",
            category = SkinCategory.DICES,
            name = "Cyber Blue",
            hindiName = "साइबर ब्लू",
            priceCoins = 1500,
            style = PawnStyle.NEON,
            colors = listOf(Color(0xFF2979FF), Color(0xFF00E5FF), Color(0xFF651FFF), Color(0xFF1DE9B6)),
            accentBgStart = Color(0xFF0D47A1),
            accentBgEnd = Color(0xFF082567),
            badgeEmoji = ""
        ),
        LudoSkinItem(
            id = "dice_ruby",
            category = SkinCategory.DICES,
            name = "Ruby Spark",
            hindiName = "रूबी स्पार्क",
            priceCoins = 1500,
            style = PawnStyle.CANDY,
            colors = listOf(Color(0xFFE91E63), Color(0xFFF44336), Color(0xFFFF9800), Color(0xFF9C27B0)),
            accentBgStart = Color(0xFF880E4F),
            accentBgEnd = Color(0xFF4A0027),
            badgeEmoji = ""
        ),
        LudoSkinItem(
            id = "dice_emerald",
            category = SkinCategory.DICES,
            name = "Emerald Dice",
            hindiName = "एमराल्ड पासा",
            priceCoins = 1500,
            style = PawnStyle.KNIGHT,
            colors = listOf(Color(0xFF00C853), Color(0xFF64DD17), Color(0xFF00BFA5), Color(0xFFFFD600)),
            accentBgStart = Color(0xFF1B5E20),
            accentBgEnd = Color(0xFF0A320D),
            badgeEmoji = ""
        ),

        // PET
        LudoSkinItem(
            id = "pet_lion",
            category = SkinCategory.PET,
            name = "Sheru King",
            hindiName = "शेरू किंग",
            priceCoins = 1500,
            style = PawnStyle.ROYAL,
            colors = listOf(Color(0xFFFFA000), Color(0xFFFF7043), Color(0xFFFFCA28), Color(0xFFE53935)),
            accentBgStart = Color(0xFF5D4037),
            accentBgEnd = Color(0xFF3E2723),
            badgeEmoji = ""
        ),
        LudoSkinItem(
            id = "pet_tiger",
            category = SkinCategory.PET,
            name = "Tiger Swag",
            hindiName = "टाइगर स्वैग",
            priceCoins = 1500,
            style = PawnStyle.NEON,
            colors = listOf(Color(0xFFFF6D00), Color(0xFF2962FF), Color(0xFF00BFA5), Color(0xFFFFD600)),
            accentBgStart = Color(0xFFE65100),
            accentBgEnd = Color(0xFF6E2400),
            badgeEmoji = ""
        ),
        LudoSkinItem(
            id = "pet_panda",
            category = SkinCategory.PET,
            name = "DJ Panda",
            hindiName = "डीजे पांडा",
            priceCoins = 1500,
            style = PawnStyle.CANDY,
            colors = listOf(Color(0xFF00E676), Color(0xFF40C4FF), Color(0xFFB388FF), Color(0xFFFFD740)),
            accentBgStart = Color(0xFF00695C),
            accentBgEnd = Color(0xFF003830),
            badgeEmoji = ""
        ),
        LudoSkinItem(
            id = "pet_fox",
            category = SkinCategory.PET,
            name = "Star Fox",
            hindiName = "स्टार फॉक्स",
            priceCoins = 1500,
            style = PawnStyle.KNIGHT,
            colors = listOf(Color(0xFFFF5252), Color(0xFF7C4DFF), Color(0xFFFFAB40), Color(0xFF448AFF)),
            accentBgStart = Color(0xFF4527A0),
            accentBgEnd = Color(0xFF220E5E),
            badgeEmoji = ""
        ),

        // FRAMES
        LudoSkinItem(
            id = "frame_royal",
            category = SkinCategory.FRAMES,
            name = "Golden Halo",
            hindiName = "गोल्डन हेलो",
            priceCoins = 1500,
            style = PawnStyle.ROYAL,
            colors = listOf(Color(0xFFFFD600), Color(0xFFFFA000), Color(0xFF2979FF), Color(0xFFE53935)),
            accentBgStart = Color(0xFF1A237E),
            accentBgEnd = Color(0xFF0A0F40),
            badgeEmoji = ""
        ),
        LudoSkinItem(
            id = "frame_thunder",
            category = SkinCategory.FRAMES,
            name = "Blue Lightning",
            hindiName = "ब्लू बिजली",
            priceCoins = 1500,
            style = PawnStyle.NEON,
            colors = listOf(Color(0xFF00E5FF), Color(0xFF2979FF), Color(0xFFD500F9), Color(0xFF00E676)),
            accentBgStart = Color(0xFF01579B),
            accentBgEnd = Color(0xFF002F6C),
            badgeEmoji = ""
        ),
        LudoSkinItem(
            id = "frame_rose",
            category = SkinCategory.FRAMES,
            name = "Festival Ring",
            hindiName = "फेस्टिव रिंग",
            priceCoins = 1500,
            style = PawnStyle.CANDY,
            colors = listOf(Color(0xFFFF4081), Color(0xFFFFAB00), Color(0xFF7C4DFF), Color(0xFF18FFFF)),
            accentBgStart = Color(0xFF6A1B9A),
            accentBgEnd = Color(0xFF31004C),
            badgeEmoji = ""
        ),
        LudoSkinItem(
            id = "frame_champion",
            category = SkinCategory.FRAMES,
            name = "Champion Ring",
            hindiName = "चैंपियन रिंग",
            priceCoins = 1500,
            style = PawnStyle.KNIGHT,
            colors = listOf(Color(0xFF43A047), Color(0xFFFFD600), Color(0xFFE53935), Color(0xFF1E88E5)),
            accentBgStart = Color(0xFF263238),
            accentBgEnd = Color(0xFF102027),
            badgeEmoji = ""
        )
    )

    fun byCategory(category: SkinCategory): List<LudoSkinItem> =
        allSkins.filter { it.category == category }

    fun findById(id: String): LudoSkinItem =
        allSkins.find { it.id == id } ?: allSkins.first()
}
