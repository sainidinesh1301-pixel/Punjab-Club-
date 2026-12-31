package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.PureWhite
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class GiftCategoryTab(val label: String) {
    ACTIVITY("Activity"),
    CLASSIC("Classic"),
    FAMILY("Family"),
    FLYING("flying"),
    SURPRISE("Surprise Gift"),
    HAND_DRAWN("Hand-drawn"),
    ULTRA_STAR("Ultra Star"),
    RELATIONSHIP("Relationship"),
    FAME("Fame"),
    PRIVILEGE("Privilege"),
    FILTERS("Filters"),
    PARCEL("Parcel")
}

data class CatalogGiftEntry(
    val item: ClubGiftItem,
    val badge: String? = null, // "NEW", "VIP41", etc.
    val artStyle: GiftArtKind
)

enum class GiftArtKind {
    PANI_PURI,
    RING,
    HEART,
    CAT,
    PET,
    BOMB,
    HUG,
    POUCH,
    BOAT,
    ROSE,
    WHISTLE,
    ARROW,
    SHIP,
    WINDMILL,
    KEY,
    CASTLE,
    SWAN,
    PUMPKIN,
    SAMOSA,
    SNOWFLAKE,
    MUSIC,
    WINGS,
    CROWN,
    ENVELOPE,
    BOOK,
    BUTTERFLY,
    UNICORN,
    LOLLIPOP,
    DRAGON,
    LION,
    TIARA,
    ANGEL,
    DEMON,
    COIN,
    HOURGLASS,
    TROPHY,
    SOCCER
}

val OLA_STYLE_GIFT_CATEGORIES: Map<GiftCategoryTab, List<CatalogGiftEntry>> = mapOf(
    GiftCategoryTab.CLASSIC to listOf(
        CatalogGiftEntry(ClubGiftItem("love_bomb", "Love Bomb", "Love Bomb", 1, "", Color(0xFFFF4081), true), "NEW", GiftArtKind.HEART),
        CatalogGiftEntry(ClubGiftItem("love_heart_free", "Love Heart", "Love Heart", 0, "", Color(0xFFFF2E63), true), null, GiftArtKind.HEART),
        CatalogGiftEntry(ClubGiftItem("golden_soccer", "Golden Soccer", "Golden Socc...", 200, "", Color(0xFFFFD54F), true), "NEW", GiftArtKind.SOCCER),
        CatalogGiftEntry(ClubGiftItem("pani_puri", "Pani Puri", "Pani Puri", 400, "", Color(0xFF4CAF50), true), "NEW", GiftArtKind.PANI_PURI),
        CatalogGiftEntry(ClubGiftItem("crimson_ring", "Crimson Gold Ring", "Crimson Gold Ri...", 500, "", Color(0xFFFF1744), true), "NEW", GiftArtKind.RING),
        CatalogGiftEntry(ClubGiftItem("heart", "Heart", "Heart", 200, "", Color(0xFFFF4081), true), null, GiftArtKind.HEART),
        CatalogGiftEntry(ClubGiftItem("big_eye_cat", "Big Eye Cat", "Big Eye Cat", 100, "", Color(0xFFFFB74D), true), "NEW", GiftArtKind.CAT),
        CatalogGiftEntry(ClubGiftItem("cute_pet", "Cute Pet Gift", "Cute Pet Gift", 200, "", Color(0xFFFFCC80), true), null, GiftArtKind.PET),
        CatalogGiftEntry(ClubGiftItem("landmine", "Landmine", "Landmine", 1000, "", Color(0xFFFF7043), true), null, GiftArtKind.BOMB),
        CatalogGiftEntry(ClubGiftItem("favorite_hug", "Favorite Hug", "Favorite Hug", 69800, "", Color(0xFFCE93D8), true), null, GiftArtKind.HUG),
        CatalogGiftEntry(ClubGiftItem("lucky_pocket", "Lucky Pocket", "Lucky Pocket", 200, "", Color(0xFFFFCA28), true), null, GiftArtKind.POUCH),
        CatalogGiftEntry(ClubGiftItem("motor_boat", "Motor Boat", "Motor Boat", 1800, "", Color(0xFF29B6F6), true), null, GiftArtKind.BOAT),
        CatalogGiftEntry(ClubGiftItem("rose", "Rose", "Rose", 10, "", Color(0xFFE91E63), true), null, GiftArtKind.ROSE),
        CatalogGiftEntry(ClubGiftItem("cupid_arrow", "Cupid Arrow", "Cupid Arrow", 15, "", Color(0xFFFF4081), true), null, GiftArtKind.ARROW),
        CatalogGiftEntry(ClubGiftItem("classic_whistle", "Whistle", "Whistle", 200, "", Color(0xFFFFC107), true), null, GiftArtKind.WHISTLE)
    ),
    GiftCategoryTab.FAMILY to listOf(
        CatalogGiftEntry(ClubGiftItem("whistle", "Whistle", "Whistle", 200, "", Color(0xFFFFC107), true), "NEW", GiftArtKind.WHISTLE),
        CatalogGiftEntry(ClubGiftItem("arrow", "Arrow", "Arrow", 600, "", Color(0xFF8D6E63), true), "NEW", GiftArtKind.ARROW),
        CatalogGiftEntry(ClubGiftItem("ship_friend", "Ship of Friendship", "Ship of Friendsh...", 800, "", Color(0xFF4FC3F7), true), null, GiftArtKind.SHIP),
        CatalogGiftEntry(ClubGiftItem("windmill", "Colorful Windmill", "Colorful Windmill", 1200, "", Color(0xFFFF80AB), true), null, GiftArtKind.WINDMILL),
        CatalogGiftEntry(ClubGiftItem("diamond_key", "Diamond Key", "Diamond Key", 7800, "", Color(0xFF40C4FF), true), null, GiftArtKind.KEY),
        CatalogGiftEntry(ClubGiftItem("dream_ship", "Dream Ship", "Dream Ship", 13200, "", Color(0xFFB388FF), true), null, GiftArtKind.SHIP),
        CatalogGiftEntry(ClubGiftItem("starry_night", "Starry Night", "Starry Night", 159800, "", Color(0xFF7C4DFF), true), null, GiftArtKind.CASTLE),
        CatalogGiftEntry(ClubGiftItem("sugar_castle", "Sugar Castle", "Sugar Castle", 219800, "", Color(0xFFF48FB1), true), null, GiftArtKind.CASTLE)
    ),
    GiftCategoryTab.FLYING to listOf(
        CatalogGiftEntry(ClubGiftItem("swan_dream", "Swan Dream", "Swan Dream", 500, "", Color(0xFF80D8FF), true), "NEW", GiftArtKind.SWAN),
        CatalogGiftEntry(ClubGiftItem("pumpkin_coco", "Pumpkin & Coco", "Pumpkin & Coco...", 200, "", Color(0xFFFF9800), true), "NEW", GiftArtKind.PUMPKIN),
        CatalogGiftEntry(ClubGiftItem("samosa", "Samosa", "Samosa", 200, "", Color(0xFFFFB300), true), "NEW", GiftArtKind.SAMOSA),
        CatalogGiftEntry(ClubGiftItem("flying_pani_puri", "Pani Puri", "Pani Puri", 400, "", Color(0xFF66BB6A), true), "NEW", GiftArtKind.PANI_PURI),
        CatalogGiftEntry(ClubGiftItem("whirling_snow", "Whirling Snowflake", "Whirling Snowfla...", 200, "", Color(0xFF40C4FF), true), null, GiftArtKind.SNOWFLAKE),
        CatalogGiftEntry(ClubGiftItem("musical_beats", "Musical Beats", "Musical Beats", 220, "", Color(0xFF7C4DFF), true), null, GiftArtKind.MUSIC),
        CatalogGiftEntry(ClubGiftItem("flying_wing", "flying", "flying", 200, "", Color(0xFFFFD54F), true), null, GiftArtKind.WINGS),
        CatalogGiftEntry(ClubGiftItem("neon_groove", "Neon Groove", "Neon Groove", 400, "", Color(0xFF00E5FF), true), null, GiftArtKind.MUSIC)
    ),
    GiftCategoryTab.ACTIVITY to listOf(
        CatalogGiftEntry(ClubGiftItem("divine_coin", "Divine Coin", "Divine Coin", 200, "", Color(0xFFFFD54F), true), null, GiftArtKind.COIN),
        CatalogGiftEntry(ClubGiftItem("starry_ritual", "Starry Ritual", "Starry Ritual", 1000, "", Color(0xFFFFB300), true), null, GiftArtKind.TIARA),
        CatalogGiftEntry(ClubGiftItem("hourglass", "Hourglass of Ages", "Hourglass of Ag...", 3000, "", Color(0xFFFFCA28), true), null, GiftArtKind.HOURGLASS),
        CatalogGiftEntry(ClubGiftItem("regal_sigil", "Regal Sigil", "Regal Sigil", 10000, "", Color(0xFFFF9100), true), null, GiftArtKind.CROWN),
        CatalogGiftEntry(ClubGiftItem("supreme_crown", "Supreme Crown", "Supreme Crown", 19800, "", Color(0xFFFFD54F), true), null, GiftArtKind.CROWN),
        CatalogGiftEntry(ClubGiftItem("glorious_grail", "Glorious Grail", "Glorious Grail", 99800, "", Color(0xFFFFAB00), true), null, GiftArtKind.TROPHY),
        CatalogGiftEntry(ClubGiftItem("sacred_throne", "Sacred Throne", "Sacred Throne", 199800, "", Color(0xFFFF7043), true), null, GiftArtKind.CASTLE),
        CatalogGiftEntry(ClubGiftItem("blade_vow", "Blade Vow", "Blade Vow", 399800, "", Color(0xFF40C4FF), true), null, GiftArtKind.ARROW)
    ),
    GiftCategoryTab.SURPRISE to listOf(
        CatalogGiftEntry(ClubGiftItem("stellar_crown", "Stellar Crown", "Stellar Crown", 300, "", Color(0xFFEA80FC), true), null, GiftArtKind.CROWN),
        CatalogGiftEntry(ClubGiftItem("golden_crown", "Golden Crown", "Golden Crown", 500, "", Color(0xFFFFD54F), true), null, GiftArtKind.CROWN),
        CatalogGiftEntry(ClubGiftItem("classic_env", "Classic Envelope", "Classic Envelope", 19800, "", Color(0xFF40C4FF), true), null, GiftArtKind.ENVELOPE),
        CatalogGiftEntry(ClubGiftItem("fantasy_env", "Fantasy Envelope", "Fantasy Envelope", 99900, "", Color(0xFF7C4DFF), true), null, GiftArtKind.ENVELOPE),
        CatalogGiftEntry(ClubGiftItem("stellar_ring", "Stellar Ring Eye", "Stellar Ring Eye", 1000, "", Color(0xFFFF4081), true), null, GiftArtKind.RING),
        CatalogGiftEntry(ClubGiftItem("starfall_ring", "Starfall Ring", "Starfall Ring", 7800, "", Color(0xFFB388FF), true), null, GiftArtKind.RING),
        CatalogGiftEntry(ClubGiftItem("inter_magic", "Intermediate Magic", "Intermediate Ma...", 39800, "", Color(0xFF448AFF), true), null, GiftArtKind.BOOK),
        CatalogGiftEntry(ClubGiftItem("basic_magic", "Basic Magic Book", "Basic Magic Book", 9800, "", Color(0xFF00B0FF), true), null, GiftArtKind.BOOK)
    ),
    GiftCategoryTab.HAND_DRAWN to listOf(
        CatalogGiftEntry(ClubGiftItem("heart_wings", "Heart Wings", "Heart Wings", 400, "", Color(0xFFFF4081), true), "NEW", GiftArtKind.WINGS),
        CatalogGiftEntry(ClubGiftItem("moon_wings", "Moon Wings", "Moon Wings", 400, "", Color(0xFF80D8FF), true), "NEW", GiftArtKind.WINGS),
        CatalogGiftEntry(ClubGiftItem("butterfly", "Butterfly", "Butterfly", 400, "", Color(0xFFEA80FC), true), null, GiftArtKind.BUTTERFLY),
        CatalogGiftEntry(ClubGiftItem("flower_wings", "Flower Wings", "Flower Wings", 400, "", Color(0xFFFF80AB), true), "NEW", GiftArtKind.WINGS),
        CatalogGiftEntry(ClubGiftItem("hd_rose", "Rose", "Rose", 400, "", Color(0xFFE91E63), true), null, GiftArtKind.ROSE)
    ),
    GiftCategoryTab.ULTRA_STAR to listOf(
        CatalogGiftEntry(ClubGiftItem("custom_gift", "Customized Gift", "Customized Gifts", 5000, "", Color(0xFFFFD54F), true), null, GiftArtKind.CROWN),
        CatalogGiftEntry(ClubGiftItem("ultra_star_1", "Ultra Star Crown", "550055", 13200, "", Color(0xFFFFB300), true), "Ultra", GiftArtKind.CROWN),
        CatalogGiftEntry(ClubGiftItem("ultra_star_2", "Royal Star", "99999970", 13200, "", Color(0xFFFF7043), true), "Ultra", GiftArtKind.TROPHY),
        CatalogGiftEntry(ClubGiftItem("ultra_star_3", "Galaxy Fame", "999010", 13200, "", Color(0xFF40C4FF), true), "Ultra", GiftArtKind.TIARA)
    ),
    GiftCategoryTab.RELATIONSHIP to listOf(
        CatalogGiftEntry(ClubGiftItem("sweet_home", "Sweet Home", "Sweet Home", 19800, "", Color(0xFFFF80AB), true), null, GiftArtKind.CASTLE),
        CatalogGiftEntry(ClubGiftItem("rel_ship", "Ship of Friends", "Ship of Friends", 19800, "", Color(0xFF4FC3F7), true), null, GiftArtKind.SHIP),
        CatalogGiftEntry(ClubGiftItem("romantic_rose", "Romantic Rose", "Romantic Rose", 69800, "", Color(0xFFFF1744), true), null, GiftArtKind.ROSE),
        CatalogGiftEntry(ClubGiftItem("dreamy_unicorn", "Dreamy Unicorn", "Dreamy Unicorn", 99900, "", Color(0xFFEA80FC), true), null, GiftArtKind.UNICORN),
        CatalogGiftEntry(ClubGiftItem("couple_love", "Become a couple", "Become a couple", 200, "", Color(0xFFFF4081), true), null, GiftArtKind.HEART),
        CatalogGiftEntry(ClubGiftItem("sweet_lollipop", "Sweet Lollipop", "Sweet Lollipop", 50, "", Color(0xFFFF80AB), true), null, GiftArtKind.LOLLIPOP),
        CatalogGiftEntry(ClubGiftItem("passion_rose", "Passionate Rose", "Passionate Rose", 100, "", Color(0xFFE91E63), true), null, GiftArtKind.ROSE),
        CatalogGiftEntry(ClubGiftItem("love_cotton", "Love Cotton Candy", "Love Cotton Can...", 400, "", Color(0xFFF48FB1), true), null, GiftArtKind.HEART)
    ),
    GiftCategoryTab.FAME to listOf(
        CatalogGiftEntry(ClubGiftItem("fame_trophy", "Fame Trophy", "Fame Trophy", 2000, "", Color(0xFFFFD54F), true), null, GiftArtKind.TROPHY),
        CatalogGiftEntry(ClubGiftItem("fame_crown", "Fame Crown", "Fame Crown", 5000, "", Color(0xFFFFAB00), true), null, GiftArtKind.CROWN),
        CatalogGiftEntry(ClubGiftItem("fame_windmill", "Star Windmill", "Star Windmill", 1200, "", Color(0xFF40C4FF), true), null, GiftArtKind.WINDMILL),
        CatalogGiftEntry(ClubGiftItem("fame_key", "Golden Key", "Golden Key", 800, "", Color(0xFFFFCA28), true), null, GiftArtKind.KEY)
    ),
    GiftCategoryTab.PRIVILEGE to listOf(
        CatalogGiftEntry(ClubGiftItem("cloud_castle", "Cloudtop Castle", "Cloudtop Castle", 459800, "", Color(0xFF4FC3F7), true), "VIP41", GiftArtKind.CASTLE),
        CatalogGiftEntry(ClubGiftItem("lone_wolf", "Lone Wolf", "Lone Wolf", 139800, "", Color(0xFF7C4DFF), true), "VIP3", GiftArtKind.LION),
        CatalogGiftEntry(ClubGiftItem("desert_hawk", "Desert Hawk", "Desert Hawk", 199800, "", Color(0xFFFFB300), true), "VIP5", GiftArtKind.SWAN),
        CatalogGiftEntry(ClubGiftItem("cheetah", "Woodland Cheetah", "Woodland Cheet...", 88800, "", Color(0xFF66BB6A), true), "VIP2", GiftArtKind.LION),
        CatalogGiftEntry(ClubGiftItem("gilded_lion", "Gilded Lion", "Gilded Lion", 139800, "", Color(0xFFFFCA28), true), "VIP16", GiftArtKind.LION),
        CatalogGiftEntry(ClubGiftItem("skyfire_dragon", "Skyfire Dragon", "Skyfire Dragon", 999800, "", Color(0xFFFF5252), true), "VIP21", GiftArtKind.DRAGON)
    ),
    GiftCategoryTab.FILTERS to listOf(
        CatalogGiftEntry(ClubGiftItem("crystal_tiara", "Crystal Tiara", "Crystal Tiara", 800, "", Color(0xFF40C4FF), true), "NEW", GiftArtKind.TIARA),
        CatalogGiftEntry(ClubGiftItem("tears_filter", "Holding Back Tears", "Holding Back Te...", 800, "", Color(0xFFFFD54F), true), "NEW", GiftArtKind.CAT),
        CatalogGiftEntry(ClubGiftItem("ornate_veil", "Ornate Veil", "Ornate Veil", 800, "", Color(0xFFEA80FC), true), "NEW", GiftArtKind.TIARA),
        CatalogGiftEntry(ClubGiftItem("airy_kiss", "Airy Kiss", "Airy Kiss", 800, "", Color(0xFFFF4081), true), "NEW", GiftArtKind.HEART),
        CatalogGiftEntry(ClubGiftItem("happy_bday", "Happy Birthday", "Happy Birthday", 2000, "", Color(0xFFFFB74D), true), null, GiftArtKind.CROWN),
        CatalogGiftEntry(ClubGiftItem("flowers_you", "Flowers For You", "Flowers For You", 2000, "", Color(0xFF69F0AE), true), null, GiftArtKind.ROSE),
        CatalogGiftEntry(ClubGiftItem("demon_filter", "Demon", "Demon", 2000, "", Color(0xFFFF5252), true), null, GiftArtKind.DEMON),
        CatalogGiftEntry(ClubGiftItem("angel_filter", "Angel", "Angel", 2000, "", Color(0xFFFFEE58), true), null, GiftArtKind.ANGEL)
    ),
    GiftCategoryTab.PARCEL to listOf(
        CatalogGiftEntry(ClubGiftItem("love_bomb", "Love Bomb", "Love Bomb", 1, "", Color(0xFFFF4081), true), "NEW", GiftArtKind.HEART),
        CatalogGiftEntry(ClubGiftItem("love_heart_free", "Love Heart", "Love Heart", 0, "", Color(0xFFFF2E63), true), null, GiftArtKind.HEART),
        CatalogGiftEntry(ClubGiftItem("golden_soccer", "Golden Soccer", "Golden Socc...", 200, "", Color(0xFFFFD54F), true), "NEW", GiftArtKind.SOCCER)
    )
)

/**
 * Rich, glowing, continuously animated Canvas artwork for every gift in the panel & full-screen overlay.
 * Every gift pulses, sparkles, flaps, spins, or floats smoothly so no gift ever looks like a flat static icon!
 */
@Composable
fun AnimatedGiftArtwork(
    artKind: GiftArtKind,
    accent: Color,
    phase: Float, // 0f .. 2*PI continuously animated
    size: Dp = 54.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val bob = sin(phase) * h * 0.045f
        val cy = h * 0.52f + bob
        val r = minOf(w, h) * 0.38f
        val pulse = 1f + 0.07f * sin(phase * 2f)

        // Soft glowing aura behind every gift
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.42f), accent.copy(alpha = 0.10f), Color.Transparent),
                center = Offset(cx, cy),
                radius = r * 1.48f
            ),
            radius = r * 1.48f,
            center = Offset(cx, cy)
        )

        // Twinkling 4-point sparkles orbiting the gift
        val sp1 = Offset(cx - r * 0.95f, cy - r * 0.72f + sin(phase * 2f) * 3f)
        val sp2 = Offset(cx + r * 0.95f, cy - r * 0.62f - sin(phase * 2f) * 3f)
        drawSparkleStar(sp1, r * 0.18f * (0.7f + 0.3f * abs(sin(phase))), Color(0xFFFFF59D))
        drawSparkleStar(sp2, r * 0.16f * (0.7f + 0.3f * abs(cos(phase))), PureWhite)

        when (artKind) {
            GiftArtKind.PANI_PURI -> drawPaniPuri(cx, cy, r, phase)
            GiftArtKind.SAMOSA -> drawSamosaPlate(cx, cy, r, phase)
            GiftArtKind.HEART -> drawGlowingHeart(cx, cy, r * pulse, accent)
            GiftArtKind.RING -> drawDiamondRing(cx, cy, r, accent, phase)
            GiftArtKind.CAT -> drawBigEyeCat(cx, cy, r, phase)
            GiftArtKind.PET -> drawCutePet(cx, cy, r, phase)
            GiftArtKind.BOMB -> drawSparkBomb(cx, cy, r, phase)
            GiftArtKind.HUG -> drawCuteHug(cx, cy, r, phase)
            GiftArtKind.POUCH -> drawLuckyPouch(cx, cy, r, phase)
            GiftArtKind.BOAT, GiftArtKind.SHIP -> drawShipOrBoat(cx, cy, r, accent, phase)
            GiftArtKind.ROSE -> drawBloomingRose(cx, cy, r * pulse, accent)
            GiftArtKind.WHISTLE -> drawGoldenWhistle(cx, cy, r, phase)
            GiftArtKind.ARROW -> drawCupidArrow(cx, cy, r, accent, phase)
            GiftArtKind.WINDMILL -> drawSpinningWindmill(cx, cy, r, phase)
            GiftArtKind.KEY -> drawDiamondKey(cx, cy, r, accent, phase)
            GiftArtKind.CASTLE -> drawFantasyCastle(cx, cy, r, accent, phase)
            GiftArtKind.SWAN -> drawFlyingSwan(cx, cy, r, accent, phase)
            GiftArtKind.PUMPKIN -> drawPumpkinCoco(cx, cy, r, phase)
            GiftArtKind.SNOWFLAKE -> drawSpinningSnowflake(cx, cy, r, phase)
            GiftArtKind.MUSIC -> drawMusicalBeats(cx, cy, r, accent, phase)
            GiftArtKind.WINGS -> drawWingedHeart(cx, cy, r, accent, phase)
            GiftArtKind.CROWN, GiftArtKind.TIARA -> drawRoyalCrown(cx, cy, r, accent, phase)
            GiftArtKind.ENVELOPE -> drawMagicEnvelope(cx, cy, r, accent, phase)
            GiftArtKind.BOOK -> drawMagicBook(cx, cy, r, accent, phase)
            GiftArtKind.BUTTERFLY -> drawFlappingButterfly(cx, cy, r, accent, phase)
            GiftArtKind.UNICORN -> drawCuteUnicorn(cx, cy, r, accent, phase)
            GiftArtKind.LOLLIPOP -> drawSwirlLollipop(cx, cy, r, phase)
            GiftArtKind.DRAGON, GiftArtKind.LION -> drawMajesticBeast(cx, cy, r, accent, phase)
            GiftArtKind.DEMON -> drawHornedEmote(cx, cy, r, isAngel = false, phase = phase)
            GiftArtKind.ANGEL -> drawHornedEmote(cx, cy, r, isAngel = true, phase = phase)
            GiftArtKind.COIN -> drawDivineCoin(cx, cy, r, phase)
            GiftArtKind.HOURGLASS -> drawHourglass(cx, cy, r, phase)
            GiftArtKind.TROPHY -> drawGoldTrophy(cx, cy, r, phase)
            GiftArtKind.SOCCER -> drawGoldenSoccer(cx, cy, r, phase)
        }
    }
}

private fun DrawScope.drawSparkleStar(center: Offset, radius: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius * 0.28f, center.y - radius * 0.28f)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + radius * 0.28f, center.y + radius * 0.28f)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius * 0.28f, center.y + radius * 0.28f)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - radius * 0.28f, center.y - radius * 0.28f)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawPaniPuri(cx: Float, cy: Float, r: Float, phase: Float) {
    // Festive plate
    drawOval(Color(0xFF81C784), Offset(cx - r * 1.05f, cy + r * 0.1f), Size(r * 2.1f, r * 0.85f))
    drawOval(Color(0xFF2E7D32), Offset(cx - r * 1.05f, cy + r * 0.1f), Size(r * 2.1f, r * 0.85f), style = Stroke(2.2f))
    // 4 Golden crispy puris filled with green mint pani!
    val offsets = listOf(Offset(-0.45f, -0.1f), Offset(0.45f, -0.1f), Offset(0f, -0.38f), Offset(0f, 0.22f))
    offsets.forEachIndexed { idx, off ->
        val px = cx + off.x * r
        val py = cy + off.y * r + sin(phase + idx) * 1.8f
        drawCircle(Color(0xFFFFB74D), radius = r * 0.36f, center = Offset(px, py))
        drawCircle(Color(0xFFE65100), radius = r * 0.36f, center = Offset(px, py), style = Stroke(1.6f))
        // Green spicy mint water puddle inside
        drawOval(Color(0xFF43A047), Offset(px - r * 0.22f, py - r * 0.14f), Size(r * 0.44f, r * 0.26f))
    }
    // Mint leaf on top
    drawOval(Color(0xFF00E676), Offset(cx - r * 0.14f, cy - r * 0.72f), Size(r * 0.28f, r * 0.18f))
}

private fun DrawScope.drawSamosaPlate(cx: Float, cy: Float, r: Float, phase: Float) {
    // Golden triangular crispy samosas + red & green chutney bowls
    drawOval(Color(0xFFFFF8E1), Offset(cx - r * 1.0f, cy + r * 0.18f), Size(r * 2.0f, r * 0.76f))
    for (s in listOf(-0.34f, 0.28f)) {
        val sx = cx + s * r
        val sy = cy - r * 0.05f + sin(phase + s * 4f) * 2f
        val tri = Path().apply {
            moveTo(sx, sy - r * 0.65f)
            lineTo(sx + r * 0.56f, sy + r * 0.32f)
            lineTo(sx - r * 0.56f, sy + r * 0.32f)
            close()
        }
        drawPath(tri, Brush.verticalGradient(listOf(Color(0xFFFFD54F), Color(0xFFE65100))))
        drawPath(tri, Color(0xFF8D3B00), style = Stroke(2f, join = StrokeJoin.Round))
    }
    // Green & red chutney cups
    drawCircle(Color(0xFF00C853), radius = r * 0.20f, center = Offset(cx - r * 0.42f, cy + r * 0.48f))
    drawCircle(Color(0xFFFF1744), radius = r * 0.20f, center = Offset(cx + r * 0.42f, cy + r * 0.48f))
}

private fun DrawScope.drawGlowingHeart(cx: Float, cy: Float, r: Float, accent: Color) {
    val path = Path().apply {
        moveTo(cx, cy + r * 0.82f)
        cubicTo(cx - r * 1.25f, cy + r * 0.1f, cx - r * 0.95f, cy - r * 0.88f, cx, cy - r * 0.30f)
        cubicTo(cx + r * 0.95f, cy - r * 0.88f, cx + r * 1.25f, cy + r * 0.1f, cx, cy + r * 0.82f)
        close()
    }
    drawPath(path, Brush.linearGradient(listOf(Color(0xFFFF80AB), accent, Color(0xFFC51162))))
    drawPath(path, PureWhite.copy(alpha = 0.6f), style = Stroke(2f))
    drawOval(PureWhite.copy(alpha = 0.55f), Offset(cx - r * 0.52f, cy - r * 0.36f), Size(r * 0.34f, r * 0.18f))
}

private fun DrawScope.drawDiamondRing(cx: Float, cy: Float, r: Float, accent: Color, phase: Float) {
    // Gold/Crimson band
    drawCircle(Color(0xFFFFD54F), radius = r * 0.68f, center = Offset(cx, cy + r * 0.22f), style = Stroke(width = r * 0.22f))
    drawCircle(accent, radius = r * 0.68f, center = Offset(cx, cy + r * 0.22f), style = Stroke(width = r * 0.08f))
    // Sparkly gem on top
    val gemY = cy - r * 0.52f
    val gem = Path().apply {
        moveTo(cx - r * 0.32f, gemY)
        lineTo(cx, gemY - r * 0.36f)
        lineTo(cx + r * 0.32f, gemY)
        lineTo(cx, gemY + r * 0.34f)
        close()
    }
    rotate(degrees = sin(phase) * 12f, pivot = Offset(cx, gemY)) {
        drawPath(gem, Brush.linearGradient(listOf(PureWhite, accent)))
        drawPath(gem, PureWhite, style = Stroke(1.8f))
    }
}

private fun DrawScope.drawBigEyeCat(cx: Float, cy: Float, r: Float, phase: Float) {
    // Ears
    drawPath(Path().apply {
        moveTo(cx - r * 0.72f, cy - r * 0.25f)
        lineTo(cx - r * 0.65f, cy - r * 0.92f)
        lineTo(cx - r * 0.15f, cy - r * 0.56f)
        close()
    }, Color(0xFFFFB74D))
    drawPath(Path().apply {
        moveTo(cx + r * 0.72f, cy - r * 0.25f)
        lineTo(cx + r * 0.65f, cy - r * 0.92f)
        lineTo(cx + r * 0.15f, cy - r * 0.56f)
        close()
    }, Color(0xFFFFB74D))
    // Round face
    drawOval(Color(0xFFFFE0B2), Offset(cx - r * 0.82f, cy - r * 0.68f), Size(r * 1.64f, r * 1.44f))
    // Giant glistening anime eyes!
    val eyeScale = 0.85f + 0.15f * abs(sin(phase))
    drawCircle(Color(0xFF212121), radius = r * 0.24f * eyeScale, center = Offset(cx - r * 0.34f, cy))
    drawCircle(Color(0xFF212121), radius = r * 0.24f * eyeScale, center = Offset(cx + r * 0.34f, cy))
    drawCircle(PureWhite, radius = r * 0.09f, center = Offset(cx - r * 0.39f, cy - r * 0.08f))
    drawCircle(PureWhite, radius = r * 0.09f, center = Offset(cx + r * 0.29f, cy - r * 0.08f))
    // Pink nose & whiskers
    drawCircle(Color(0xFFFF80AB), radius = r * 0.10f, center = Offset(cx, cy + r * 0.25f))
}

private fun DrawScope.drawCutePet(cx: Float, cy: Float, r: Float, phase: Float) {
    // Floppy ears + happy puppy
    drawOval(Color(0xFFD84315), Offset(cx - r * 0.96f, cy - r * 0.36f + sin(phase) * 3f), Size(r * 0.44f, r * 0.82f))
    drawOval(Color(0xFFD84315), Offset(cx + r * 0.52f, cy - r * 0.36f - sin(phase) * 3f), Size(r * 0.44f, r * 0.82f))
    drawOval(Color(0xFFFFCC80), Offset(cx - r * 0.72f, cy - r * 0.64f), Size(r * 1.44f, r * 1.32f))
    drawCircle(Color(0xFF263238), radius = r * 0.13f, center = Offset(cx - r * 0.28f, cy - r * 0.1f))
    drawCircle(Color(0xFF263238), radius = r * 0.13f, center = Offset(cx + r * 0.28f, cy - r * 0.1f))
    drawOval(Color(0xFF3E2723), Offset(cx - r * 0.14f, cy + r * 0.14f), Size(r * 0.28f, r * 0.18f))
}

private fun DrawScope.drawSparkBomb(cx: Float, cy: Float, r: Float, phase: Float) {
    drawCircle(Color(0xFF37474F), radius = r * 0.72f, center = Offset(cx, cy + r * 0.16f))
    drawCircle(PureWhite.copy(alpha = 0.25f), radius = r * 0.22f, center = Offset(cx - r * 0.24f, cy - r * 0.04f))
    drawLine(Color(0xFFFFAB40), Offset(cx + r * 0.22f, cy - r * 0.46f), Offset(cx + r * 0.52f, cy - r * 0.78f), strokeWidth = 4f, cap = StrokeCap.Round)
    val sparkR = r * (0.24f + 0.10f * sin(phase * 4f))
    drawSparkleStar(Offset(cx + r * 0.55f, cy - r * 0.82f), sparkR, Color(0xFFFFEA00))
}

private fun DrawScope.drawCuteHug(cx: Float, cy: Float, r: Float, phase: Float) {
    drawCircle(Color(0xFFF48FB1), radius = r * 0.55f, center = Offset(cx - r * 0.36f, cy + sin(phase) * 2f))
    drawCircle(Color(0xFF81D4FA), radius = r * 0.55f, center = Offset(cx + r * 0.36f, cy - sin(phase) * 2f))
    drawGlowingHeart(cx, cy - r * 0.22f, r * 0.42f, Color(0xFFFF1744))
}

private fun DrawScope.drawLuckyPouch(cx: Float, cy: Float, r: Float, phase: Float) {
    drawOval(Brush.verticalGradient(listOf(Color(0xFFFF5252), Color(0xFFB71C1C))), Offset(cx - r * 0.74f, cy - r * 0.38f), Size(r * 1.48f, r * 1.25f))
    drawRoundRect(Color(0xFFFFD54F), Offset(cx - r * 0.46f, cy - r * 0.54f), Size(r * 0.92f, r * 0.24f), CornerRadius(6f, 6f))
    drawCircle(Color(0xFFFFEA00), radius = r * 0.28f * (1f + 0.08f * sin(phase * 2f)), center = Offset(cx, cy + r * 0.24f))
}

private fun DrawScope.drawShipOrBoat(cx: Float, cy: Float, r: Float, accent: Color, phase: Float) {
    val tilt = sin(phase) * 5f
    rotate(tilt, Offset(cx, cy)) {
        // Sails
        val sail = Path().apply {
            moveTo(cx, cy - r * 0.88f)
            lineTo(cx + r * 0.62f, cy + r * 0.14f)
            lineTo(cx - r * 0.48f, cy + r * 0.14f)
            close()
        }
        drawPath(sail, Brush.verticalGradient(listOf(PureWhite, accent.copy(alpha = 0.75f))))
        // Hull
        val hull = Path().apply {
            moveTo(cx - r * 0.85f, cy + r * 0.20f)
            lineTo(cx + r * 0.85f, cy + r * 0.20f)
            lineTo(cx + r * 0.58f, cy + r * 0.66f)
            lineTo(cx - r * 0.58f, cy + r * 0.66f)
            close()
        }
        drawPath(hull, Color(0xFF8D6E63))
    }
    // Water wave
    drawOval(Color(0xFF40C4FF).copy(alpha = 0.6f), Offset(cx - r * 0.95f, cy + r * 0.58f), Size(r * 1.9f, r * 0.28f))
}

private fun DrawScope.drawBloomingRose(cx: Float, cy: Float, r: Float, accent: Color) {
    drawLine(Color(0xFF2E7D32), Offset(cx, cy + r * 0.15f), Offset(cx, cy + r * 0.95f), strokeWidth = 5f, cap = StrokeCap.Round)
    drawCircle(accent, radius = r * 0.58f, center = Offset(cx, cy - r * 0.16f))
    drawCircle(Color(0xFFC51162), radius = r * 0.36f, center = Offset(cx - r * 0.12f, cy - r * 0.22f))
    drawCircle(Color(0xFFFF80AB), radius = r * 0.20f, center = Offset(cx + r * 0.08f, cy - r * 0.24f))
}

private fun DrawScope.drawGoldenWhistle(cx: Float, cy: Float, r: Float, phase: Float) {
    rotate(sin(phase * 2f) * 8f, Offset(cx, cy)) {
        drawRoundRect(Color(0xFFFFCA28), Offset(cx - r * 0.15f, cy - r * 0.34f), Size(r * 0.96f, r * 0.42f), CornerRadius(6f, 6f))
        drawCircle(Color(0xFFFFB300), radius = r * 0.52f, center = Offset(cx - r * 0.20f, cy + r * 0.12f))
        drawCircle(Color(0xFFFFF59D), radius = r * 0.24f, center = Offset(cx - r * 0.20f, cy + r * 0.12f))
    }
}

private fun DrawScope.drawCupidArrow(cx: Float, cy: Float, r: Float, accent: Color, phase: Float) {
    rotate(-35f + sin(phase) * 6f, Offset(cx, cy)) {
        drawLine(Color(0xFFFFCA28), Offset(cx - r * 0.9f, cy), Offset(cx + r * 0.85f, cy), strokeWidth = 5f, cap = StrokeCap.Round)
        drawGlowingHeart(cx + r * 0.72f, cy, r * 0.36f, accent)
    }
}

private fun DrawScope.drawSpinningWindmill(cx: Float, cy: Float, r: Float, phase: Float) {
    drawLine(Color(0xFFBCAAA4), Offset(cx, cy), Offset(cx, cy + r * 0.95f), strokeWidth = 4.5f, cap = StrokeCap.Round)
    val deg = (phase * 180f / PI.toFloat())
    val colors = listOf(Color(0xFFFF4081), Color(0xFFFFEA00), Color(0xFF00E5FF), Color(0xFF69F0AE))
    rotate(deg, Offset(cx, cy - r * 0.1f)) {
        for (i in 0 until 4) {
            rotate(i * 90f, Offset(cx, cy - r * 0.1f)) {
                drawOval(colors[i], Offset(cx - r * 0.16f, cy - r * 0.92f), Size(r * 0.32f, r * 0.75f))
            }
        }
    }
    drawCircle(PureWhite, radius = r * 0.16f, center = Offset(cx, cy - r * 0.1f))
}

private fun DrawScope.drawDiamondKey(cx: Float, cy: Float, r: Float, accent: Color, phase: Float) {
    rotate(-20f + sin(phase) * 6f, Offset(cx, cy)) {
        drawCircle(accent, radius = r * 0.42f, center = Offset(cx - r * 0.38f, cy), style = Stroke(width = 6f))
        drawLine(Color(0xFF80D8FF), Offset(cx, cy), Offset(cx + r * 0.86f, cy), strokeWidth = 6f, cap = StrokeCap.Round)
        drawLine(Color(0xFF80D8FF), Offset(cx + r * 0.56f, cy), Offset(cx + r * 0.56f, cy + r * 0.28f), strokeWidth = 5f)
        drawLine(Color(0xFF80D8FF), Offset(cx + r * 0.80f, cy), Offset(cx + r * 0.80f, cy + r * 0.28f), strokeWidth = 5f)
    }
}

private fun DrawScope.drawFantasyCastle(cx: Float, cy: Float, r: Float, accent: Color, phase: Float) {
    drawRoundRect(accent.copy(alpha = 0.9f), Offset(cx - r * 0.75f, cy - r * 0.1f), Size(r * 1.5f, r * 0.85f), CornerRadius(6f, 6f))
    // 3 Spires
    for ((dx, hMult) in listOf(-0.55f to 0.78f, 0f to 1.05f, 0.55f to 0.78f)) {
        val tx = cx + dx * r
        val roof = Path().apply {
            moveTo(tx, cy - r * hMult + sin(phase) * 2f)
            lineTo(tx + r * 0.28f, cy - r * 0.1f)
            lineTo(tx - r * 0.28f, cy - r * 0.1f)
            close()
        }
        drawPath(roof, Color(0xFFFFD54F))
    }
    drawRoundRect(Color(0xFF4A148C), Offset(cx - r * 0.20f, cy + r * 0.25f), Size(r * 0.40f, r * 0.50f), CornerRadius(12f, 12f))
}

private fun DrawScope.drawFlyingSwan(cx: Float, cy: Float, r: Float, accent: Color, phase: Float) {
    val flap = sin(phase * 2.5f) * r * 0.25f
    drawOval(PureWhite, Offset(cx - r * 0.68f, cy), Size(r * 1.36f, r * 0.66f))
    // Wing flapping
    val wing = Path().apply {
        moveTo(cx - r * 0.1f, cy + r * 0.1f)
        quadraticTo(cx - r * 0.65f, cy - r * 0.85f + flap, cx - r * 0.88f, cy - r * 0.2f + flap)
        close()
    }
    drawPath(wing, Brush.linearGradient(listOf(PureWhite, accent)))
    // Neck & head
    drawLine(PureWhite, Offset(cx + r * 0.46f, cy + r * 0.14f), Offset(cx + r * 0.62f, cy - r * 0.56f), strokeWidth = 8f, cap = StrokeCap.Round)
    drawCircle(PureWhite, radius = r * 0.20f, center = Offset(cx + r * 0.64f, cy - r * 0.62f))
}

private fun DrawScope.drawPumpkinCoco(cx: Float, cy: Float, r: Float, phase: Float) {
    drawOval(Color(0xFFFF9800), Offset(cx - r * 0.82f, cy - r * 0.45f), Size(r * 1.64f, r * 1.22f))
    drawOval(Color(0xFFFFB74D), Offset(cx - r * 0.48f, cy - r * 0.48f), Size(r * 0.96f, r * 1.26f))
    drawLine(Color(0xFF4CAF50), Offset(cx, cy - r * 0.48f), Offset(cx + r * 0.12f, cy - r * 0.82f), strokeWidth = 5f, cap = StrokeCap.Round)
    drawCircle(Color(0xFF3E2723), radius = r * 0.12f, center = Offset(cx - r * 0.26f, cy + sin(phase) * 1.5f))
    drawCircle(Color(0xFF3E2723), radius = r * 0.12f, center = Offset(cx + r * 0.26f, cy + sin(phase) * 1.5f))
}

private fun DrawScope.drawSpinningSnowflake(cx: Float, cy: Float, r: Float, phase: Float) {
    rotate(phase * 35f, Offset(cx, cy)) {
        for (i in 0 until 6) {
            rotate(i * 60f, Offset(cx, cy)) {
                drawLine(Color(0xFF80D8FF), Offset(cx, cy), Offset(cx, cy - r * 0.88f), strokeWidth = 4f, cap = StrokeCap.Round)
                drawLine(PureWhite, Offset(cx, cy - r * 0.55f), Offset(cx - r * 0.22f, cy - r * 0.72f), strokeWidth = 3f)
                drawLine(PureWhite, Offset(cx, cy - r * 0.55f), Offset(cx + r * 0.22f, cy - r * 0.72f), strokeWidth = 3f)
            }
        }
    }
}

private fun DrawScope.drawMusicalBeats(cx: Float, cy: Float, r: Float, accent: Color, phase: Float) {
    drawLine(accent, Offset(cx - r * 0.34f, cy + r * 0.45f), Offset(cx - r * 0.34f, cy - r * 0.55f), strokeWidth = 5f)
    drawLine(accent, Offset(cx + r * 0.42f, cy + r * 0.32f), Offset(cx + r * 0.42f, cy - r * 0.68f), strokeWidth = 5f)
    drawLine(Color(0xFFFFD54F), Offset(cx - r * 0.34f, cy - r * 0.55f), Offset(cx + r * 0.42f, cy - r * 0.68f), strokeWidth = 7f)
    drawCircle(accent, radius = r * 0.26f * (1f + 0.1f * sin(phase * 3f)), center = Offset(cx - r * 0.48f, cy + r * 0.48f))
    drawCircle(Color(0xFFFF4081), radius = r * 0.26f * (1f + 0.1f * cos(phase * 3f)), center = Offset(cx + r * 0.28f, cy + r * 0.35f))
}

private fun DrawScope.drawWingedHeart(cx: Float, cy: Float, r: Float, accent: Color, phase: Float) {
    val flap = sin(phase * 3f) * r * 0.22f
    val lw = Path().apply {
        moveTo(cx - r * 0.2f, cy)
        quadraticTo(cx - r * 1.15f, cy - r * 0.78f + flap, cx - r * 0.95f, cy + r * 0.28f)
        close()
    }
    val rw = Path().apply {
        moveTo(cx + r * 0.2f, cy)
        quadraticTo(cx + r * 1.15f, cy - r * 0.78f + flap, cx + r * 0.95f, cy + r * 0.28f)
        close()
    }
    drawPath(lw, PureWhite.copy(alpha = 0.9f))
    drawPath(rw, PureWhite.copy(alpha = 0.9f))
    drawGlowingHeart(cx, cy, r * 0.60f, accent)
}

private fun DrawScope.drawRoyalCrown(cx: Float, cy: Float, r: Float, accent: Color, phase: Float) {
    val crown = Path().apply {
        moveTo(cx - r * 0.82f, cy + r * 0.52f)
        lineTo(cx - r * 0.92f, cy - r * 0.42f)
        lineTo(cx - r * 0.36f, cy + r * 0.05f)
        lineTo(cx, cy - r * 0.68f)
        lineTo(cx + r * 0.36f, cy + r * 0.05f)
        lineTo(cx + r * 0.92f, cy - r * 0.42f)
        lineTo(cx + r * 0.82f, cy + r * 0.52f)
        close()
    }
    drawPath(crown, Brush.verticalGradient(listOf(Color(0xFFFFF176), Color(0xFFFFB300))))
    drawPath(crown, Color(0xFF8C5300), style = Stroke(2.2f, join = StrokeJoin.Round))
    drawCircle(accent, radius = r * 0.16f * (1f + 0.12f * sin(phase * 2f)), center = Offset(cx, cy + r * 0.18f))
}

private fun DrawScope.drawMagicEnvelope(cx: Float, cy: Float, r: Float, accent: Color, phase: Float) {
    drawRoundRect(accent, Offset(cx - r * 0.85f, cy - r * 0.55f), Size(r * 1.7f, r * 1.1f), CornerRadius(10f, 10f))
    drawRoundRect(Color(0xFFFFD54F), Offset(cx - r * 0.85f, cy - r * 0.55f), Size(r * 1.7f, r * 1.1f), CornerRadius(10f, 10f), style = Stroke(2.5f))
    drawGlowingHeart(cx, cy - r * 0.06f + sin(phase) * 2f, r * 0.36f, Color(0xFFFFD54F))
}

private fun DrawScope.drawMagicBook(cx: Float, cy: Float, r: Float, accent: Color, phase: Float) {
    drawRoundRect(accent, Offset(cx - r * 0.72f, cy - r * 0.68f), Size(r * 1.44f, r * 1.36f), CornerRadius(10f, 10f))
    drawRoundRect(Color(0xFFFFD54F), Offset(cx - r * 0.72f, cy - r * 0.68f), Size(r * 1.44f, r * 1.36f), CornerRadius(10f, 10f), style = Stroke(2.5f))
    drawSparkleStar(Offset(cx, cy), r * 0.42f * (0.85f + 0.15f * sin(phase * 2f)), Color(0xFFFFEA00))
}

private fun DrawScope.drawFlappingButterfly(cx: Float, cy: Float, r: Float, accent: Color, phase: Float) {
    val span = 0.72f + 0.28f * abs(sin(phase * 3f))
    drawOval(accent, Offset(cx - r * 0.96f * span, cy - r * 0.66f), Size(r * 0.92f * span, r * 0.75f))
    drawOval(accent, Offset(cx + r * 0.04f, cy - r * 0.66f), Size(r * 0.92f * span, r * 0.75f))
    drawOval(Color(0xFFFF80AB), Offset(cx - r * 0.78f * span, cy + r * 0.02f), Size(r * 0.74f * span, r * 0.62f))
    drawOval(Color(0xFFFF80AB), Offset(cx + r * 0.04f, cy + r * 0.02f), Size(r * 0.74f * span, r * 0.62f))
    drawRoundRect(Color(0xFF311B92), Offset(cx - r * 0.08f, cy - r * 0.56f), Size(r * 0.16f, r * 1.15f), CornerRadius(6f, 6f))
}

private fun DrawScope.drawCuteUnicorn(cx: Float, cy: Float, r: Float, accent: Color, phase: Float) {
    drawCircle(PureWhite, radius = r * 0.65f, center = Offset(cx, cy + r * 0.14f))
    val horn = Path().apply {
        moveTo(cx - r * 0.14f, cy - r * 0.44f)
        lineTo(cx, cy - r * 1.02f + sin(phase) * 2f)
        lineTo(cx + r * 0.14f, cy - r * 0.44f)
        close()
    }
    drawPath(horn, Color(0xFFFFD54F))
    drawCircle(accent, radius = r * 0.28f, center = Offset(cx - r * 0.46f, cy - r * 0.24f))
    drawCircle(Color(0xFF212121), radius = r * 0.10f, center = Offset(cx + r * 0.22f, cy + r * 0.06f))
}

private fun DrawScope.drawSwirlLollipop(cx: Float, cy: Float, r: Float, phase: Float) {
    drawLine(PureWhite, Offset(cx, cy + r * 0.2f), Offset(cx, cy + r * 0.96f), strokeWidth = 5f, cap = StrokeCap.Round)
    rotate(phase * 40f, Offset(cx, cy - r * 0.14f)) {
        drawCircle(Color(0xFFFF4081), radius = r * 0.62f, center = Offset(cx, cy - r * 0.14f))
        drawCircle(PureWhite, radius = r * 0.40f, center = Offset(cx, cy - r * 0.14f), style = Stroke(4f))
        drawCircle(Color(0xFFFFEB3B), radius = r * 0.18f, center = Offset(cx, cy - r * 0.14f))
    }
}

private fun DrawScope.drawMajesticBeast(cx: Float, cy: Float, r: Float, accent: Color, phase: Float) {
    drawCircle(accent, radius = r * 0.78f, center = Offset(cx, cy + sin(phase) * 2f))
    drawCircle(Color(0xFFFFD54F), radius = r * 0.56f, center = Offset(cx, cy + r * 0.08f))
    drawCircle(Color(0xFF212121), radius = r * 0.11f, center = Offset(cx - r * 0.22f, cy))
    drawCircle(Color(0xFF212121), radius = r * 0.11f, center = Offset(cx + r * 0.22f, cy))
    drawRoyalCrown(cx, cy - r * 0.58f, r * 0.45f, accent, phase)
}

private fun DrawScope.drawHornedEmote(cx: Float, cy: Float, r: Float, isAngel: Boolean, phase: Float) {
    drawCircle(if (isAngel) Color(0xFFFFEE58) else Color(0xFFFF5252), radius = r * 0.68f, center = Offset(cx, cy + r * 0.08f))
    if (isAngel) {
        drawOval(Color(0xFF80D8FF), Offset(cx - r * 0.56f, cy - r * 0.86f + sin(phase) * 2f), Size(r * 1.12f, r * 0.28f), style = Stroke(5f))
    } else {
        drawCircle(Color(0xFFB71C1C), radius = r * 0.22f, center = Offset(cx - r * 0.48f, cy - r * 0.58f))
        drawCircle(Color(0xFFB71C1C), radius = r * 0.22f, center = Offset(cx + r * 0.48f, cy - r * 0.58f))
    }
    drawCircle(Color(0xFF212121), radius = r * 0.11f, center = Offset(cx - r * 0.25f, cy))
    drawCircle(Color(0xFF212121), radius = r * 0.11f, center = Offset(cx + r * 0.25f, cy))
}

private fun DrawScope.drawDivineCoin(cx: Float, cy: Float, r: Float, phase: Float) {
    val squish = (0.65f + 0.35f * abs(cos(phase)))
    drawOval(Color(0xFFFFB300), Offset(cx - r * 0.72f * squish, cy - r * 0.72f), Size(r * 1.44f * squish, r * 1.44f))
    drawOval(Color(0xFFFFEE58), Offset(cx - r * 0.54f * squish, cy - r * 0.54f), Size(r * 1.08f * squish, r * 1.08f), style = Stroke(3f))
}

private fun DrawScope.drawHourglass(cx: Float, cy: Float, r: Float, phase: Float) {
    rotate(sin(phase) * 8f, Offset(cx, cy)) {
        val topTri = Path().apply {
            moveTo(cx - r * 0.62f, cy - r * 0.72f)
            lineTo(cx + r * 0.62f, cy - r * 0.72f)
            lineTo(cx, cy)
            close()
        }
        val botTri = Path().apply {
            moveTo(cx, cy)
            lineTo(cx + r * 0.62f, cy + r * 0.72f)
            lineTo(cx - r * 0.62f, cy + r * 0.72f)
            close()
        }
        drawPath(topTri, Color(0xFF80D8FF).copy(alpha = 0.75f))
        drawPath(botTri, Color(0xFFFFD54F))
        drawPath(topTri, Color(0xFFFFCA28), style = Stroke(3f))
        drawPath(botTri, Color(0xFFFFCA28), style = Stroke(3f))
    }
}

private fun DrawScope.drawGoldTrophy(cx: Float, cy: Float, r: Float, phase: Float) {
    val cup = Path().apply {
        moveTo(cx - r * 0.66f, cy - r * 0.64f)
        lineTo(cx + r * 0.66f, cy - r * 0.64f)
        lineTo(cx + r * 0.34f, cy + r * 0.25f)
        lineTo(cx - r * 0.34f, cy + r * 0.25f)
        close()
    }
    drawPath(cup, Brush.verticalGradient(listOf(Color(0xFFFFF176), Color(0xFFFFA000))))
    drawRect(Color(0xFFFFB300), Offset(cx - r * 0.14f, cy + r * 0.24f), Size(r * 0.28f, r * 0.38f))
    drawRoundRect(Color(0xFFE65100), Offset(cx - r * 0.48f, cy + r * 0.60f), Size(r * 0.96f, r * 0.24f), CornerRadius(6f, 6f))
    drawSparkleStar(Offset(cx, cy - r * 0.25f), r * 0.26f * (0.85f + 0.15f * sin(phase * 2f)), PureWhite)
}

private fun DrawScope.drawGoldenSoccer(cx: Float, cy: Float, r: Float, phase: Float) {
    // Speed glow streak behind ball
    drawOval(
        brush = Brush.horizontalGradient(
            listOf(Color.Transparent, Color(0xFFFFF176).copy(alpha = 0.55f), Color(0xFFFFB300).copy(alpha = 0.25f))
        ),
        topLeft = Offset(cx - r * 1.15f, cy - r * 0.52f),
        size = Size(r * 2.0f, r * 1.04f)
    )
    // Glossy golden soccer sphere
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF9C4), Color(0xFFFFD54F), Color(0xFFFFA000), Color(0xFFE65100)),
            center = Offset(cx - r * 0.22f, cy - r * 0.24f),
            radius = r * 1.25f
        ),
        radius = r * 0.78f,
        center = Offset(cx, cy)
    )
    // Subtle rotating geometric panel seams
    rotate(phase * 24f, Offset(cx, cy)) {
        val hex = Path().apply {
            val sr = r * 0.30f
            for (i in 0 until 5) {
                val angle = (i * 72.0 - 90.0) * PI / 180.0
                val px = cx + (cos(angle) * sr).toFloat()
                val py = cy + (sin(angle) * sr).toFloat()
                if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }
        drawPath(hex, color = Color(0xFF795548).copy(alpha = 0.65f))
        drawPath(hex, color = Color(0xFFFFF8E1).copy(alpha = 0.75f), style = Stroke(2f))
        for (i in 0 until 5) {
            val angle = (i * 72.0 - 90.0) * PI / 180.0
            val sx = cx + (cos(angle) * r * 0.30f).toFloat()
            val sy = cy + (sin(angle) * r * 0.30f).toFloat()
            val ex = cx + (cos(angle) * r * 0.74f).toFloat()
            val ey = cy + (sin(angle) * r * 0.74f).toFloat()
            drawLine(Color(0xFFFFF8E1).copy(alpha = 0.7f), Offset(sx, sy), Offset(ex, ey), strokeWidth = 2f)
        }
    }
    // Crisp specular shine highlight
    drawCircle(Color.White.copy(alpha = 0.72f), radius = r * 0.16f, center = Offset(cx - r * 0.26f, cy - r * 0.28f))
    drawSparkleStar(Offset(cx + r * 0.56f, cy - r * 0.50f), r * 0.24f * (0.8f + 0.2f * sin(phase * 2f)), PureWhite)
}
