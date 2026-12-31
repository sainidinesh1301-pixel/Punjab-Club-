package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class BgArtStyle {
    GALAXY_AMONG_US,
    SIMPLE_GRADIENT,
    HEARTS,
    OCEAN_GIFTS,
    LA_LA_LAND,
    CRESCENT_NIGHT,
    CAMPFIRE,
    COFFEE_STEAM,
    GAMING_NEON,
    DJ_GLOW,
    CONCERT_BEAMS,
    PUMPKIN_LANTERN,
    SANTORINI_SKY,
    FOREST_LOTUS,
    FIREWORKS_COUPLE,
    FOREST_SUNFLOWERS,
    FOREST_LILIES,
    FOREST_TULIPS,
    HOLI_DIYAS,
    JAKARTA_BALLOONS,
    ARCADE_GRID,
    CAT_TWILIGHT,
    RABBIT_MEADOW,
    LAKE_CAMPING,
    FERRIS_WHEEL,
    SUNSET_CITY
}

data class RoomBgCatalogItem(
    val id: String,
    val title: String,
    val colors: List<Color>,
    val accent: Color,
    val mappedThemeIndex: Int,
    val artStyle: BgArtStyle = BgArtStyle.SIMPLE_GRADIENT,
    val isPlayBadge: Boolean = false
)

/**
 * Full ready-made background catalog matching EVERY background shown in the user's video.
 */
val ROOM_BG_CATALOG: List<RoomBgCatalogItem> = listOf(
    RoomBgCatalogItem("among_us", "AmongUs Match", listOf(Color(0xFF1A1438), Color(0xFF312266), Color(0xFF121024)), Color(0xFF818CF8), 1, BgArtStyle.GALAXY_AMONG_US),
    RoomBgCatalogItem("default", "default", listOf(Color(0xFF10B981), Color(0xFF059669), Color(0xFF047857)), Color(0xFF6EE7B7), 3, BgArtStyle.SIMPLE_GRADIENT),
    RoomBgCatalogItem("red_heart", "Red Heart", listOf(Color(0xFFE0524D), Color(0xFFCF3D57), Color(0xFFB32F5C)), Color(0xFFFFB4B4), 2, BgArtStyle.HEARTS),
    RoomBgCatalogItem("ocean_gifts", "Ocean of gifts", listOf(Color(0xFF089D6D), Color(0xFF0E6BB7), Color(0xFF1C3F9E)), Color(0xFF7DD3FC), 1, BgArtStyle.OCEAN_GIFTS),
    RoomBgCatalogItem("la_la_land", "La La Land", listOf(Color(0xFFF6C433), Color(0xFFE8568C), Color(0xFF7B3FB8)), Color(0xFFFDE68A), 2, BgArtStyle.LA_LA_LAND),
    RoomBgCatalogItem("quiet_night", "Quiet Night", listOf(Color(0xFF561FA3), Color(0xFF38166D), Color(0xFF1B103B)), Color(0xFFD8B4FE), 2, BgArtStyle.CRESCENT_NIGHT),
    RoomBgCatalogItem("classic_green", "Classic Green", listOf(Color(0xFF067A48), Color(0xFF05603A), Color(0xFF064E3B)), Color(0xFF34D399), 3, BgArtStyle.SIMPLE_GRADIENT),
    RoomBgCatalogItem("classic_purple", "Classic Purple", listOf(Color(0xFF8B3CE0), Color(0xFF6B21A8), Color(0xFF4C1D95)), Color(0xFFD8B4FE), 2, BgArtStyle.SIMPLE_GRADIENT),
    RoomBgCatalogItem("classic_orange", "Classic Orange", listOf(Color(0xFFE06D3E), Color(0xFFC2414B), Color(0xFF8B2E4D)), Color(0xFFFDBA74), 0, BgArtStyle.SIMPLE_GRADIENT),
    RoomBgCatalogItem("blue_purple", "Blue Purple", listOf(Color(0xFF3166D6), Color(0xFF7E31A8), Color(0xFF5B1F80)), Color(0xFF93C5FD), 2, BgArtStyle.SIMPLE_GRADIENT),
    RoomBgCatalogItem("classic_blue", "Classic Blue", listOf(Color(0xFF1D5CD8), Color(0xFF1E40AF), Color(0xFF172554)), Color(0xFF60A5FA), 1, BgArtStyle.SIMPLE_GRADIENT),
    RoomBgCatalogItem("camp", "Camp", listOf(Color(0xFF2B6F77), Color(0xFF5AA89E), Color(0xFF1D2D3E)), Color(0xFFFFB74D), 3, BgArtStyle.CAMPFIRE),
    RoomBgCatalogItem("coffee", "Coffee", listOf(Color(0xFF3A241A), Color(0xFF6B4226), Color(0xFF1C120E)), Color(0xFFE6C29F), 0, BgArtStyle.COFFEE_STEAM),
    RoomBgCatalogItem("gaming", "Gaming", listOf(Color(0xFF25144D), Color(0xFF4C1D95), Color(0xFF0E1B3D)), Color(0xFF38BDF8), 1, BgArtStyle.GAMING_NEON),
    RoomBgCatalogItem("dj", "DJ", listOf(Color(0xFF6B2B06), Color(0xFFB45309), Color(0xFF1A120C)), Color(0xFFFBBF24), 0, BgArtStyle.DJ_GLOW),
    RoomBgCatalogItem("concert", "Concert", listOf(Color(0xFF0B2742), Color(0xFF145374), Color(0xFF080D1A)), Color(0xFF7DD3FC), 1, BgArtStyle.CONCERT_BEAMS),
    RoomBgCatalogItem("pumpkin", "Pumpkin", listOf(Color(0xFF241309), Color(0xFF4A250A), Color(0xFF120B08)), Color(0xFFFF9800), 0, BgArtStyle.PUMPKIN_LANTERN),
    RoomBgCatalogItem("gemini", "Gemini", listOf(Color(0xFF2563EB), Color(0xFF60A5FA), Color(0xFFE0F2FE)), Color(0xFFFFFFFF), 1, BgArtStyle.SANTORINI_SKY),
    RoomBgCatalogItem("forest_lotus", "forest background", listOf(Color(0xFF111A3B), Color(0xFF1E3A5F), Color(0xFF0A1424)), Color(0xFFF472B6), 1, BgArtStyle.FOREST_LOTUS),
    RoomBgCatalogItem("best_couple", "The Best Couple", listOf(Color(0xFF1B1933), Color(0xFF3B2145), Color(0xFF110D1D)), Color(0xFFFDE047), 0, BgArtStyle.FIREWORKS_COUPLE, isPlayBadge = true),
    RoomBgCatalogItem("forest_sunflower", "forest background", listOf(Color(0xFF294635), Color(0xFF537D4D), Color(0xFF182A1E)), Color(0xFFFACC15), 3, BgArtStyle.FOREST_SUNFLOWERS),
    RoomBgCatalogItem("forest_lilies", "forest background", listOf(Color(0xFF14213D), Color(0xFF2B4C7E), Color(0xFF0D1D1E)), Color(0xFFBFDBFE), 1, BgArtStyle.FOREST_LILIES),
    RoomBgCatalogItem("forest_tulips", "forest background", listOf(Color(0xFF1D4340), Color(0xFF3E7C6B), Color(0xFF142824)), Color(0xFFFDE047), 3, BgArtStyle.FOREST_TULIPS),
    RoomBgCatalogItem("holi_festival", "Holi Festival Backgroun...", listOf(Color(0xFF451A13), Color(0xFF9A3412), Color(0xFF230C08)), Color(0xFFFBBF24), 0, BgArtStyle.HOLI_DIYAS),
    RoomBgCatalogItem("jakarta_bg", "Jakarta Background", listOf(Color(0xFFD99A4E), Color(0xFFA8C1D6), Color(0xFF7B634C)), Color(0xFFEF4444), 0, BgArtStyle.JAKARTA_BALLOONS),
    RoomBgCatalogItem("game_bg", "Game Background", listOf(Color(0xFF1E1B4B), Color(0xFF4338CA), Color(0xFF0F172A)), Color(0xFF22D3EE), 1, BgArtStyle.ARCADE_GRID),
    RoomBgCatalogItem("cat_bg", "Cat Background", listOf(Color(0xFF4F46E5), Color(0xFF7E22CE), Color(0xFF1E3A5F)), Color(0xFFFDE047), 2, BgArtStyle.CAT_TWILIGHT),
    RoomBgCatalogItem("rabbit_bg", "Rabbit Background", listOf(Color(0xFF16A34A), Color(0xFF4ADE80), Color(0xFFA855F7)), Color(0xFFFEF08A), 3, BgArtStyle.RABBIT_MEADOW),
    RoomBgCatalogItem("camping_bg", "Camping Background", listOf(Color(0xFF0E3473), Color(0xFF2563EB), Color(0xFF0B1F47)), Color(0xFFFB923C), 1, BgArtStyle.LAKE_CAMPING),
    RoomBgCatalogItem("svip_kincir", "SVIP-KINCIR", listOf(Color(0xFF60B5FF), Color(0xFFC084FC), Color(0xFF6EE7B7)), Color(0xFFFEF08A), 2, BgArtStyle.FERRIS_WHEEL),
    RoomBgCatalogItem("sunset_city", "Sunset In City", listOf(Color(0xFFFBBF24), Color(0xFFFB7185), Color(0xFF93C5FD)), Color(0xFFFEF9C3), 0, BgArtStyle.SUNSET_CITY)
)

private val BgYellow = Color(0xFFFACC15)
private val BgDark = Color(0xFF1F2937)
private val BgDivider = Color(0xFFF3F4F6)

/** Small preview thumbnail shown inside the Room Settings "Room Background" row */
@Composable
fun RoomBackgroundThumbnail(
    selectedBgId: String,
    uploadedBg: UploadedRoomBg?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val imageLoader = rememberGifEnabledImageLoader(context)

    Box(
        modifier = modifier
            .size(32.dp)
            .clip(RoundedCornerShape(7.dp))
    ) {
        if (uploadedBg != null) {
            AsyncImage(
                model = remember(uploadedBg.filePath) {
                    ImageRequest.Builder(context)
                        .data(File(uploadedBg.filePath))
                        .crossfade(false)
                        .build()
                },
                imageLoader = imageLoader,
                contentDescription = uploadedBg.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val item = ROOM_BG_CATALOG.firstOrNull { it.id == selectedBgId } ?: ROOM_BG_CATALOG.first()
            RoomBgArtwork(item = item, modifier = Modifier.fillMaxSize())
        }
    }
}

/** Full-screen live room backdrop for any ready-made background from the catalog */
@Composable
fun RoomBgFullBackdrop(
    item: RoomBgCatalogItem,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        RoomBgArtwork(item = item, modifier = Modifier.fillMaxSize())
        // Gentle readability scrim so white seats, names, and chat stay crisp over bright themes
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.24f),
                            Color.Black.copy(alpha = 0.14f),
                            Color.Black.copy(alpha = 0.36f)
                        )
                    )
                )
        )
    }
}

/** Rich layered Canvas artwork matching each theme card from the user's video */
@Composable
fun RoomBgArtwork(
    item: RoomBgCatalogItem,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(Brush.verticalGradient(item.colors))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (item.artStyle) {
                BgArtStyle.GALAXY_AMONG_US -> {
                    drawCircle(Color(0xFF4338CA).copy(alpha = 0.45f), w * 0.42f, Offset(w * 0.22f, h * 0.28f))
                    drawCircle(Color(0xFFEC4899).copy(alpha = 0.28f), w * 0.30f, Offset(w * 0.78f, h * 0.62f))
                    drawCircle(Color(0xFF60A5FA).copy(alpha = 0.35f), w * 0.14f, Offset(w * 0.78f, h * 0.30f))
                    listOf(0.18f to 0.16f, 0.55f to 0.14f, 0.84f to 0.46f, 0.35f to 0.58f, 0.68f to 0.76f, 0.15f to 0.78f).forEach { (px, py) ->
                        drawCircle(PureWhite.copy(alpha = 0.75f), 2.5f, Offset(w * px, h * py))
                    }
                    // Stylized floating space visor capsule accents
                    drawRoundRect(Color(0xFFFACC15).copy(alpha = 0.82f), Offset(w * 0.18f, h * 0.46f), Size(w * 0.18f, w * 0.22f), CornerRadius(18f, 18f))
                    drawRoundRect(Color(0xFF93C5FD).copy(alpha = 0.9f), Offset(w * 0.25f, h * 0.50f), Size(w * 0.11f, w * 0.08f), CornerRadius(10f, 10f))
                    drawRoundRect(Color(0xFFF43F5E).copy(alpha = 0.78f), Offset(w * 0.62f, h * 0.18f), Size(w * 0.14f, w * 0.18f), CornerRadius(14f, 14f))
                }
                BgArtStyle.HEARTS -> {
                    drawCircle(Color(0xFFFFA3B1).copy(alpha = 0.26f), w * 0.36f, Offset(w * 0.72f, h * 0.62f))
                    drawCircle(Color(0xFFFFE4E6).copy(alpha = 0.18f), w * 0.24f, Offset(w * 0.25f, h * 0.34f))
                    drawCircle(Color(0xFFFFCCD5).copy(alpha = 0.65f), w * 0.14f, Offset(w * 0.72f, h * 0.66f), style = Stroke(6f))
                    drawCircle(Color(0xFFFF4D6D).copy(alpha = 0.75f), w * 0.08f, Offset(w * 0.72f, h * 0.66f))
                    drawCircle(PureWhite.copy(alpha = 0.45f), 5f, Offset(w * 0.32f, h * 0.56f))
                    drawCircle(PureWhite.copy(alpha = 0.55f), 4f, Offset(w * 0.56f, h * 0.38f))
                }
                BgArtStyle.OCEAN_GIFTS -> {
                    drawCircle(Color(0xFF34D399).copy(alpha = 0.30f), w * 0.42f, Offset(w * 0.20f, h * 0.22f))
                    drawCircle(Color(0xFF38BDF8).copy(alpha = 0.25f), w * 0.32f, Offset(w * 0.76f, h * 0.62f))
                    drawRoundRect(Color(0xFF6366F1).copy(alpha = 0.55f), Offset(w * 0.56f, h * 0.54f), Size(w * 0.28f, w * 0.24f), CornerRadius(14f, 14f))
                    drawRoundRect(Color(0xFFFDE047).copy(alpha = 0.45f), Offset(w * 0.18f, h * 0.68f), Size(w * 0.20f, w * 0.14f), CornerRadius(10f, 10f))
                }
                BgArtStyle.LA_LA_LAND -> {
                    drawCircle(Color(0xFFFEF08A).copy(alpha = 0.50f), w * 0.42f, Offset(w * 0.48f, h * 0.18f))
                    drawCircle(Color(0xFFF472B6).copy(alpha = 0.35f), w * 0.34f, Offset(w * 0.24f, h * 0.64f))
                    drawCircle(Color(0xFFC084FC).copy(alpha = 0.32f), w * 0.28f, Offset(w * 0.78f, h * 0.56f))
                }
                BgArtStyle.CRESCENT_NIGHT -> {
                    listOf(0.18f to 0.14f, 0.35f to 0.28f, 0.78f to 0.18f, 0.85f to 0.40f, 0.24f to 0.52f, 0.62f to 0.66f).forEach { (px, py) ->
                        drawCircle(PureWhite.copy(alpha = 0.7f), 2.5f, Offset(w * px, h * py))
                    }
                    val moonCenter = Offset(w * 0.54f, h * 0.56f)
                    drawCircle(Color(0xFFE9D5FF).copy(alpha = 0.85f), w * 0.14f, moonCenter)
                    drawCircle(item.colors[1], w * 0.115f, Offset(moonCenter.x - w * 0.045f, moonCenter.y - w * 0.03f))
                }
                BgArtStyle.CAMPFIRE -> {
                    val mPath = Path().apply {
                        moveTo(0f, h * 0.68f)
                        lineTo(w * 0.34f, h * 0.42f)
                        lineTo(w * 0.68f, h * 0.68f)
                        close()
                    }
                    drawPath(mPath, Color(0xFF0F3D3E).copy(alpha = 0.85f))
                    val tentPath = Path().apply {
                        moveTo(w * 0.12f, h * 0.72f)
                        lineTo(w * 0.34f, h * 0.52f)
                        lineTo(w * 0.52f, h * 0.72f)
                        close()
                    }
                    drawPath(tentPath, Color(0xFF34D399).copy(alpha = 0.82f))
                    drawCircle(Color(0xFFFFB74D).copy(alpha = 0.45f), w * 0.18f, Offset(w * 0.70f, h * 0.72f))
                    drawCircle(Color(0xFFEF4444).copy(alpha = 0.85f), w * 0.06f, Offset(w * 0.70f, h * 0.72f))
                    drawCircle(Color(0xFFFDE047).copy(alpha = 0.90f), w * 0.035f, Offset(w * 0.70f, h * 0.71f))
                }
                BgArtStyle.COFFEE_STEAM -> {
                    drawCircle(Color(0xFFF5D0A9).copy(alpha = 0.22f), w * 0.38f, Offset(w * 0.56f, h * 0.36f))
                    drawCircle(Color(0xFF1F130D), w * 0.26f, Offset(w * 0.50f, h * 0.66f))
                    drawCircle(Color(0xFFD4A373).copy(alpha = 0.82f), w * 0.18f, Offset(w * 0.50f, h * 0.64f))
                    drawCircle(Color(0xFF5C3A21), w * 0.14f, Offset(w * 0.50f, h * 0.64f))
                    drawCircle(PureWhite.copy(alpha = 0.18f), w * 0.12f, Offset(w * 0.50f, h * 0.36f))
                }
                BgArtStyle.GAMING_NEON -> {
                    drawCircle(Color(0xFFA855F7).copy(alpha = 0.38f), w * 0.42f, Offset(w * 0.24f, h * 0.24f))
                    drawCircle(Color(0xFF06B6D4).copy(alpha = 0.34f), w * 0.38f, Offset(w * 0.76f, h * 0.62f))
                    for (i in 1..4) {
                        val y = h * (0.48f + i * 0.1f)
                        drawLine(Color(0xFF38BDF8).copy(alpha = 0.35f), Offset(0f, y), Offset(w, y), 2f)
                    }
                }
                BgArtStyle.DJ_GLOW -> {
                    val c = Offset(w * 0.58f, h * 0.58f)
                    drawCircle(Color(0xFFFFB74D).copy(alpha = 0.30f), w * 0.40f, c)
                    drawCircle(Color.Black.copy(alpha = 0.62f), w * 0.30f, c)
                    drawCircle(Color(0xFFF59E0B).copy(alpha = 0.85f), w * 0.22f, c, style = Stroke(5f))
                    drawCircle(Color(0xFFEF4444).copy(alpha = 0.72f), w * 0.08f, c)
                }
                BgArtStyle.CONCERT_BEAMS -> {
                    val beamPath1 = Path().apply {
                        moveTo(w * 0.20f, 0f)
                        lineTo(w * 0.02f, h)
                        lineTo(w * 0.48f, h)
                        close()
                    }
                    val beamPath2 = Path().apply {
                        moveTo(w * 0.78f, 0f)
                        lineTo(w * 0.48f, h)
                        lineTo(w * 0.96f, h)
                        close()
                    }
                    drawPath(beamPath1, Color(0xFF7DD3FC).copy(alpha = 0.18f))
                    drawPath(beamPath2, Color(0xFFE0F2FE).copy(alpha = 0.16f))
                    drawCircle(PureWhite.copy(alpha = 0.45f), w * 0.08f, Offset(w * 0.20f, h * 0.18f))
                    drawCircle(PureWhite.copy(alpha = 0.45f), w * 0.08f, Offset(w * 0.78f, h * 0.18f))
                }
                BgArtStyle.PUMPKIN_LANTERN -> {
                    drawCircle(Color(0xFFFF8F00).copy(alpha = 0.28f), w * 0.40f, Offset(w * 0.50f, h * 0.66f))
                    listOf(0.28f to 0.30f, 0.70f to 0.26f, 0.44f to 0.50f, 0.60f to 0.54f).forEach { (px, py) ->
                        drawCircle(Color(0xFFFFB74D).copy(alpha = 0.55f), 5f, Offset(w * px, h * py))
                    }
                    drawCircle(Color(0xFFEA580C).copy(alpha = 0.85f), w * 0.16f, Offset(w * 0.50f, h * 0.72f))
                }
                BgArtStyle.SANTORINI_SKY -> {
                    drawCircle(PureWhite.copy(alpha = 0.85f), w * 0.36f, Offset(w * 0.20f, h * 0.76f))
                    drawCircle(PureWhite.copy(alpha = 0.88f), w * 0.30f, Offset(w * 0.78f, h * 0.72f))
                    drawCircle(Color(0xFF1D4ED8).copy(alpha = 0.90f), w * 0.18f, Offset(w * 0.52f, h * 0.56f))
                    drawCircle(PureWhite.copy(alpha = 0.35f), w * 0.24f, Offset(w * 0.30f, h * 0.20f))
                }
                BgArtStyle.FOREST_LOTUS -> {
                    drawCircle(Color(0xFFF472B6).copy(alpha = 0.32f), w * 0.36f, Offset(w * 0.62f, h * 0.68f))
                    drawCircle(Color(0xFFF9A8D4).copy(alpha = 0.82f), w * 0.15f, Offset(w * 0.62f, h * 0.70f))
                    drawCircle(Color(0xFF38BDF8).copy(alpha = 0.25f), w * 0.26f, Offset(w * 0.28f, h * 0.28f))
                }
                BgArtStyle.FIREWORKS_COUPLE -> {
                    val fc = Offset(w * 0.52f, h * 0.32f)
                    for (i in 0 until 12) {
                        val ang = (i * 30.0) * PI / 180.0
                        val end = Offset(fc.x + (cos(ang) * w * 0.34f).toFloat(), fc.y + (sin(ang) * w * 0.34f).toFloat())
                        drawLine(Color(0xFFFDE047).copy(alpha = 0.65f), fc, end, 2.5f)
                    }
                    drawCircle(Color(0xFFFB7185).copy(alpha = 0.35f), w * 0.28f, Offset(w * 0.24f, h * 0.24f))
                    drawCircle(Color.Black.copy(alpha = 0.72f), w * 0.12f, Offset(w * 0.38f, h * 0.68f))
                    drawCircle(Color.Black.copy(alpha = 0.72f), w * 0.12f, Offset(w * 0.62f, h * 0.68f))
                }
                BgArtStyle.FOREST_SUNFLOWERS, BgArtStyle.FOREST_LILIES, BgArtStyle.FOREST_TULIPS -> {
                    drawCircle(item.accent.copy(alpha = 0.28f), w * 0.44f, Offset(w * 0.50f, h * 0.30f))
                    drawCircle(item.accent.copy(alpha = 0.72f), w * 0.10f, Offset(w * 0.36f, h * 0.68f))
                    drawCircle(item.accent.copy(alpha = 0.78f), w * 0.12f, Offset(w * 0.64f, h * 0.62f))
                    drawCircle(PureWhite.copy(alpha = 0.35f), 4f, Offset(w * 0.22f, h * 0.44f))
                    drawCircle(PureWhite.copy(alpha = 0.45f), 3.5f, Offset(w * 0.76f, h * 0.38f))
                }
                BgArtStyle.HOLI_DIYAS -> {
                    drawCircle(Color(0xFFF59E0B).copy(alpha = 0.36f), w * 0.40f, Offset(w * 0.50f, h * 0.60f))
                    listOf(0.24f to 0.72f, 0.50f to 0.78f, 0.76f to 0.72f).forEach { (px, py) ->
                        drawCircle(Color(0xFFFDE047).copy(alpha = 0.85f), w * 0.045f, Offset(w * px, h * py))
                    }
                    listOf(0.20f to 0.22f, 0.66f to 0.20f, 0.82f to 0.42f, 0.34f to 0.44f).forEach { (px, py) ->
                        drawCircle(Color(0xFFFB923C).copy(alpha = 0.65f), 4f, Offset(w * px, h * py))
                    }
                }
                BgArtStyle.JAKARTA_BALLOONS -> {
                    drawCircle(Color(0xFFEF4444).copy(alpha = 0.82f), w * 0.10f, Offset(w * 0.78f, h * 0.26f))
                    drawCircle(Color(0xFF38BDF8).copy(alpha = 0.80f), w * 0.08f, Offset(w * 0.22f, h * 0.36f))
                    drawRect(Color(0xFFD6C3A5).copy(alpha = 0.75f), Offset(w * 0.34f, h * 0.42f), Size(w * 0.32f, h * 0.58f))
                }
                BgArtStyle.ARCADE_GRID -> {
                    for (i in 1..5) {
                        drawLine(Color(0xFF22D3EE).copy(alpha = 0.28f), Offset(0f, h * i / 6f), Offset(w, h * i / 6f), 1.5f)
                    }
                    drawCircle(Color(0xFFF43F5E).copy(alpha = 0.35f), w * 0.30f, Offset(w * 0.72f, h * 0.32f))
                }
                BgArtStyle.CAT_TWILIGHT, BgArtStyle.RABBIT_MEADOW -> {
                    drawCircle(item.accent.copy(alpha = 0.36f), w * 0.42f, Offset(w * 0.50f, h * 0.36f))
                    drawCircle(PureWhite.copy(alpha = 0.35f), w * 0.24f, Offset(w * 0.24f, h * 0.66f))
                    drawCircle(Color(0xFF22C55E).copy(alpha = 0.30f), w * 0.40f, Offset(w * 0.74f, h * 0.78f))
                }
                BgArtStyle.LAKE_CAMPING -> {
                    drawCircle(Color(0xFFFEF08A).copy(alpha = 0.85f), w * 0.08f, Offset(w * 0.22f, h * 0.20f))
                    val tent = Path().apply {
                        moveTo(w * 0.42f, h * 0.68f)
                        lineTo(w * 0.66f, h * 0.48f)
                        lineTo(w * 0.88f, h * 0.68f)
                        close()
                    }
                    drawPath(tent, Color(0xFFFB923C).copy(alpha = 0.88f))
                    drawCircle(Color(0xFFFDE047).copy(alpha = 0.35f), w * 0.26f, Offset(w * 0.66f, h * 0.64f))
                }
                BgArtStyle.FERRIS_WHEEL -> {
                    val wc = Offset(w * 0.50f, h * 0.52f)
                    drawCircle(Color(0xFFFDE047).copy(alpha = 0.55f), w * 0.36f, wc, style = Stroke(5f))
                    drawCircle(PureWhite.copy(alpha = 0.45f), w * 0.24f, wc, style = Stroke(3f))
                    for (i in 0 until 8) {
                        val a = (i * 45.0) * PI / 180.0
                        val end = Offset(wc.x + (cos(a) * w * 0.36f).toFloat(), wc.y + (sin(a) * w * 0.36f).toFloat())
                        drawLine(PureWhite.copy(alpha = 0.45f), wc, end, 2f)
                    }
                }
                BgArtStyle.SUNSET_CITY -> {
                    drawCircle(Color(0xFFFEF08A).copy(alpha = 0.90f), w * 0.18f, Offset(w * 0.50f, h * 0.38f))
                    drawRect(Color(0xFF60A5FA).copy(alpha = 0.55f), Offset(0f, h * 0.56f), Size(w, h * 0.44f))
                    drawRect(Color(0xFFFB923C).copy(alpha = 0.45f), Offset(0f, h * 0.54f), Size(w, h * 0.06f))
                }
                BgArtStyle.SIMPLE_GRADIENT -> {
                    drawCircle(item.accent.copy(alpha = 0.22f), w * 0.44f, Offset(w * 0.78f, h * 0.26f))
                    drawCircle(PureWhite.copy(alpha = 0.12f), w * 0.26f, Offset(w * 0.24f, h * 0.60f))
                }
            }
        }
    }
}

/**
 * Full-screen "My background" 2-column scrollable gallery matching the attached video:
 * - Secret owner-only toolbar (ONLY Dinesh, Anuj, Rishi):
 *   1. "+ Add Background" (uploads Photo or animated GIF from gallery)
 *   2. "Delete" (trash button -> multi-select delete any uploaded or ready background)
 * - Normal users see ZERO admin buttons/hints.
 * - Selected background displays a crisp yellow circular checkmark tick.
 * - Tapping any background immediately applies it live across the room.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MyBackgroundGalleryScreen(
    roomKey: String,
    selectedBgId: String,
    isOwner: Boolean,
    onSelectReadyBg: (RoomBgCatalogItem) -> Unit,
    onSelectUploadedBg: (UploadedRoomBg) -> Unit,
    onNotify: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val imageLoader = rememberGifEnabledImageLoader(context)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val verifiedOwnerLabel by RoomBackgroundStore.observeVerifiedOwner(context).collectAsState()
    val ownerUnlocked = isOwner || verifiedOwnerLabel != null
    var showOwnerUnlockDialog by remember { mutableStateOf(false) }
    var ownerInput by remember { mutableStateOf("") }
    var ownerError by remember { mutableStateOf<String?>(null) }
    var secretTapCount by remember { mutableIntStateOf(0) }
    var lastSecretTapMs by remember { mutableLongStateOf(0L) }

    var uploadedBgs by remember { mutableStateOf(RoomBackgroundStore.loadUploadedBackgrounds(context)) }
    var deletedBuiltinIds by remember { mutableStateOf(RoomBackgroundStore.loadDeletedBuiltinBgIds(context)) }
    var deleteMode by remember { mutableStateOf(false) }
    var selectedDeleteUploadedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedDeleteBuiltinIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var confirmSingleDelete by remember { mutableStateOf<Triple<Boolean, String, String>?>(null) } // (isUploaded, id, title)
    var showAddPhotoModal by remember { mutableStateOf(false) }
    var showAddGifModal by remember { mutableStateOf(false) }
    var previewItem by remember { mutableStateOf<Pair<RoomBgCatalogItem?, UploadedRoomBg?>?>(null) }
    var adminStatusMsg by remember { mutableStateOf<String?>(null) }

    val totalSelectedForDelete = selectedDeleteUploadedIds.size + selectedDeleteBuiltinIds.size
    val visibleBuiltins = remember(deletedBuiltinIds) {
        ROOM_BG_CATALOG.filter { it.id !in deletedBuiltinIds }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (!ownerUnlocked || uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val saved = RoomBackgroundStore.saveUploadedBackgroundFromUri(context, uri, forceGif = false)
            if (saved != null) {
                uploadedBgs = RoomBackgroundStore.loadUploadedBackgrounds(context)
                onSelectUploadedBg(saved)
                adminStatusMsg = if (saved.isGif) "GIF Theme add ho gayi!" else "Photo Theme add ho gayi!"
                onNotify(adminStatusMsg ?: "Theme added!")
            } else {
                adminStatusMsg = "Upload failed (max 20 MB)"
                onNotify("Theme upload failed (max 20 MB)")
            }
        }
    }

    val gifPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (!ownerUnlocked || uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val saved = RoomBackgroundStore.saveUploadedBackgroundFromUri(context, uri, forceGif = true)
            if (saved != null) {
                uploadedBgs = RoomBackgroundStore.loadUploadedBackgrounds(context)
                onSelectUploadedBg(saved)
                adminStatusMsg = "GIF Theme add ho gayi!"
                onNotify("GIF Theme add ho gayi!")
            } else {
                adminStatusMsg = "GIF upload failed (max 20 MB)"
                onNotify("GIF upload failed (max 20 MB)")
            }
        }
    }

    LaunchedEffect(adminStatusMsg) {
        if (adminStatusMsg != null) {
            delay(2500L)
            adminStatusMsg = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(top = topInset, bottom = bottomInset)
            .testTag("my_background_screen")
    ) {
        // White top bar: Back arrow + "My background" (5 quick taps / long-press opens secret owner unlock)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("my_background_back_btn")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = BgDark)
            }
            Text(
                text = "My background",
                color = BgDark,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .combinedClickable(
                        onClick = {
                            if (!ownerUnlocked) {
                                val now = System.currentTimeMillis()
                                secretTapCount = if (now - lastSecretTapMs < 1200L) secretTapCount + 1 else 1
                                lastSecretTapMs = now
                                if (secretTapCount >= 5) {
                                    secretTapCount = 0
                                    ownerInput = ""
                                    ownerError = null
                                    showOwnerUnlockDialog = true
                                }
                            }
                        },
                        onLongClick = {
                            if (!ownerUnlocked) {
                                ownerInput = ""
                                ownerError = null
                                showOwnerUnlockDialog = true
                            }
                        }
                    )
                    .padding(vertical = 8.dp)
                    .testTag("my_background_title")
            )
            if (ownerUnlocked && !deleteMode) {
                // Header Trash icon for multi-select delete (owner ONLY)
                IconButton(
                    onClick = {
                        deleteMode = true
                        selectedDeleteUploadedIds = emptySet()
                        selectedDeleteBuiltinIds = emptySet()
                    },
                    modifier = Modifier.testTag("admin_delete_bg_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete Background",
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(24.dp)
                    )
                }
            } else if (!ownerUnlocked) {
                // Subtle discreet lock icon for owners (Dinesh, Anuj, Rishi) to unlock with 1 tap;
                // entering any non-owner name/ID is rejected and shows zero admin controls.
                IconButton(
                    onClick = {
                        ownerInput = ""
                        ownerError = null
                        showOwnerUnlockDialog = true
                    },
                    modifier = Modifier.testTag("owner_lock_unlock_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Owner verification",
                        tint = Color(0xFF9CA3AF).copy(alpha = 0.35f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        HorizontalDivider(color = BgDivider, thickness = 1.dp)

        // Secret owner-only bar PINNED AT THE VERY TOP — completely hidden from normal users!
        if (ownerUnlocked) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (deleteMode) Color(0xFFFEF2F2) else Color(0xFFFFFBEB))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("admin_bg_toolbar"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (deleteMode) {
                    Text(
                        text = if (totalSelectedForDelete > 0) "$totalSelectedForDelete selected" else "Select background to delete",
                        color = Color(0xFFB91C1C),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (totalSelectedForDelete > 0) Color(0xFFEF4444) else Color(0xFFD1D5DB))
                            .clickable(enabled = totalSelectedForDelete > 0) {
                                val deletedIds = selectedDeleteUploadedIds + selectedDeleteBuiltinIds
                                if (selectedDeleteUploadedIds.isNotEmpty()) {
                                    uploadedBgs = RoomBackgroundStore.deleteUploadedBackgrounds(context, selectedDeleteUploadedIds)
                                }
                                if (selectedDeleteBuiltinIds.isNotEmpty()) {
                                    deletedBuiltinIds = RoomBackgroundStore.addDeletedBuiltinBgIds(context, selectedDeleteBuiltinIds)
                                }
                                if (selectedBgId in deletedIds) {
                                    val fallback = ROOM_BG_CATALOG.firstOrNull { it.id !in deletedBuiltinIds }
                                    if (fallback != null) {
                                        onSelectReadyBg(fallback)
                                    }
                                }
                                val count = totalSelectedForDelete
                                selectedDeleteUploadedIds = emptySet()
                                selectedDeleteBuiltinIds = emptySet()
                                deleteMode = false
                                adminStatusMsg = "$count background deleted!"
                                onNotify("$count background deleted!")
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("admin_confirm_delete_bg_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Delete ($totalSelectedForDelete)",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    IconButton(
                        onClick = {
                            deleteMode = false
                            selectedDeleteUploadedIds = emptySet()
                            selectedDeleteBuiltinIds = emptySet()
                        },
                        modifier = Modifier.testTag("admin_cancel_delete_bg_btn")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cancel", tint = Color(0xFF7F1D1D))
                    }
                } else {
                    // BIG Secret owner-only upload controls pinned right at top: + Photo Theme & + GIF Theme
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = "Owner",
                                    tint = if (adminStatusMsg != null) Color(0xFF15803D) else Color(0xFFD97706),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = adminStatusMsg ?: "Owner: ${verifiedOwnerLabel ?: "Admin"}",
                                    color = if (adminStatusMsg != null) Color(0xFF15803D) else Color(0xFF92400E),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (verifiedOwnerLabel != null) {
                                Row(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFFEF3C7))
                                        .clickable {
                                            RoomBackgroundStore.clearVerifiedOwner(context)
                                            deleteMode = false
                                            onNotify("Owner mode locked")
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("admin_lock_btn"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Lock Owner Mode",
                                        tint = Color(0xFF92400E),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Lock",
                                        color = Color(0xFF92400E),
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 1. BIG "+ Photo Theme" button
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF2563EB))
                                    .clickable {
                                        if (ownerUnlocked) {
                                            showAddPhotoModal = true
                                        }
                                    }
                                    .padding(horizontal = 10.dp)
                                    .testTag("admin_add_photo_theme_btn"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Add Photo Theme",
                                    tint = PureWhite,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Photo Theme",
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.5.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            // 2. BIG "+ GIF Theme" button
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFEC4899))
                                    .clickable {
                                        if (ownerUnlocked) {
                                            showAddGifModal = true
                                        }
                                    }
                                    .padding(horizontal = 10.dp)
                                    .testTag("admin_add_gif_theme_btn"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Add GIF Theme",
                                    tint = PureWhite,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "GIF Theme",
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.5.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = if (deleteMode) Color(0xFFFECACA) else Color(0xFFFDE68A), thickness = 1.dp)
        }

        // 2-column scrollable grid showing uploaded Photo/GIF backgrounds + all 31 video backgrounds
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("my_background_grid_2col")
        ) {
            // Uploaded Photo / GIF backgrounds first
            items(uploadedBgs, key = { "up_${it.id}" }) { bg ->
                val isSelected = !deleteMode && bg.id == selectedBgId
                val isDeleteChecked = deleteMode && bg.id in selectedDeleteUploadedIds
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.76f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF111827))
                        .then(
                            if (isDeleteChecked) {
                                Modifier.border(3.dp, Color(0xFFEF4444), RoundedCornerShape(12.dp))
                            } else if (isSelected) {
                                Modifier.border(2.5.dp, BgYellow, RoundedCornerShape(12.dp))
                            } else {
                                Modifier
                            }
                        )
                        .clickable {
                            if (deleteMode) {
                                selectedDeleteUploadedIds = if (bg.id in selectedDeleteUploadedIds) {
                                    selectedDeleteUploadedIds - bg.id
                                } else {
                                    selectedDeleteUploadedIds + bg.id
                                }
                            } else {
                                onSelectUploadedBg(bg)
                                onNotify("Background: ${bg.title}")
                            }
                        }
                        .testTag("bg_card_uploaded_${bg.id}")
                ) {
                    AsyncImage(
                        model = remember(bg.filePath) {
                            ImageRequest.Builder(context)
                                .data(File(bg.filePath))
                                .crossfade(false)
                                .build()
                        },
                        imageLoader = imageLoader,
                        contentDescription = bg.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    if (bg.isGif) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = if (ownerUnlocked && !deleteMode) 48.dp else 8.dp, top = 12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(alpha = 0.65f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("GIF", color = PureWhite, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                        }
                    }

                    // Bottom readability scrim + title + yellow tick + owner-only per-card Trash delete
                    BgCardFooterAndOverlay(
                        title = bg.title,
                        isSelected = isSelected,
                        isDeleteChecked = isDeleteChecked,
                        deleteMode = deleteMode,
                        showSingleDelete = ownerUnlocked,
                        onSingleDelete = { confirmSingleDelete = Triple(true, bg.id, bg.title) },
                        onExpand = { previewItem = null to bg }
                    )
                }
            }

            // Ready-made video backgrounds
            items(visibleBuiltins, key = { it.id }) { item ->
                val isSelected = !deleteMode && item.id == selectedBgId
                val isDeleteChecked = deleteMode && item.id in selectedDeleteBuiltinIds
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.76f)
                        .clip(RoundedCornerShape(12.dp))
                        .then(
                            if (isDeleteChecked) {
                                Modifier.border(3.dp, Color(0xFFEF4444), RoundedCornerShape(12.dp))
                            } else if (isSelected) {
                                Modifier.border(2.5.dp, BgYellow, RoundedCornerShape(12.dp))
                            } else {
                                Modifier
                            }
                        )
                        .clickable {
                            if (deleteMode) {
                                selectedDeleteBuiltinIds = if (item.id in selectedDeleteBuiltinIds) {
                                    selectedDeleteBuiltinIds - item.id
                                } else {
                                    selectedDeleteBuiltinIds + item.id
                                }
                            } else {
                                onSelectReadyBg(item)
                                onNotify("Background: ${item.title}")
                            }
                        }
                        .testTag("bg_card_${item.id}")
                ) {
                    RoomBgArtwork(item = item, modifier = Modifier.fillMaxSize())

                    if (item.isPlayBadge) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = if (ownerUnlocked && !deleteMode) 48.dp else 8.dp, top = 12.dp)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Dynamic", tint = PureWhite, modifier = Modifier.size(14.dp))
                        }
                    }

                    BgCardFooterAndOverlay(
                        title = item.title,
                        isSelected = isSelected,
                        isDeleteChecked = isDeleteChecked,
                        deleteMode = deleteMode,
                        showSingleDelete = ownerUnlocked,
                        onSingleDelete = { confirmSingleDelete = Triple(false, item.id, item.title) },
                        onExpand = { previewItem = item to null }
                    )
                }
            }
        }
    }

    // Full-screen Preview Dialog triggered by top-right expand icon
    previewItem?.let { (catalogItem, uploadedBg) ->
        Dialog(
            onDismissRequest = { previewItem = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .clickable { previewItem = null }
            ) {
                if (uploadedBg != null) {
                    AsyncImage(
                        model = remember(uploadedBg.filePath) {
                            ImageRequest.Builder(context)
                                .data(File(uploadedBg.filePath))
                                .crossfade(false)
                                .build()
                        },
                        imageLoader = imageLoader,
                        contentDescription = uploadedBg.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (catalogItem != null) {
                    RoomBgFullBackdrop(item = catalogItem, modifier = Modifier.fillMaxSize())
                }

                IconButton(
                    onClick = { previewItem = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 42.dp, end = 12.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.50f))
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close preview", tint = PureWhite)
                }

                Button(
                    onClick = {
                        if (uploadedBg != null) {
                            onSelectUploadedBg(uploadedBg)
                            onNotify("Background: ${uploadedBg.title}")
                        } else if (catalogItem != null) {
                            onSelectReadyBg(catalogItem)
                            onNotify("Background: ${catalogItem.title}")
                        }
                        previewItem = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BgYellow, contentColor = BgDark),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 38.dp)
                        .height(48.dp)
                ) {
                    Text(
                        text = "Apply Background",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.5.sp
                    )
                }
            }
        }
    }
    // Secret Owner Verification Dialog (opened ONLY by 5 quick taps or long-press on "My background")
    if (showOwnerUnlockDialog) {
        AlertDialog(
            onDismissRequest = { showOwnerUnlockDialog = false },
            title = {
                Text(
                    text = "Owner Access",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ownerInput,
                        onValueChange = {
                            ownerInput = it
                            ownerError = null
                        },
                        singleLine = true,
                        label = { Text("Enter Owner Name / ID") },
                        isError = ownerError != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("owner_unlock_input")
                    )
                    if (ownerError != null) {
                        Text(
                            text = ownerError ?: "",
                            color = Color(0xFFDC2626),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val verified = RoomBackgroundStore.verifyAndSaveOwner(context, ownerInput)
                        if (verified != null) {
                            showOwnerUnlockDialog = false
                            adminStatusMsg = "Owner Mode ON: $verified"
                            onNotify("Owner Mode ON: $verified")
                        } else {
                            ownerError = "Only Dinesh, Anuj, or Rishi allowed"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                    modifier = Modifier.testTag("owner_unlock_confirm_btn")
                ) {
                    Text("Unlock", fontWeight = FontWeight.Bold, color = PureWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showOwnerUnlockDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Per-card Trash delete confirmation dialog (owner ONLY)
    confirmSingleDelete?.let { (isUploaded, id, title) ->
        AlertDialog(
            onDismissRequest = { confirmSingleDelete = null },
            title = {
                Text(
                    text = "Delete Theme?",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                )
            },
            text = {
                Text(
                    text = "\"$title\" ko delete karein?",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (ownerUnlocked) {
                            if (isUploaded) {
                                uploadedBgs = RoomBackgroundStore.deleteUploadedBackgrounds(context, setOf(id))
                            } else {
                                deletedBuiltinIds = RoomBackgroundStore.addDeletedBuiltinBgIds(context, setOf(id))
                            }
                            if (selectedBgId == id) {
                                val fallback = ROOM_BG_CATALOG.firstOrNull { it.id !in deletedBuiltinIds }
                                if (fallback != null) {
                                    onSelectReadyBg(fallback)
                                }
                            }
                            adminStatusMsg = "Deleted: $title"
                            onNotify("Deleted: $title")
                        }
                        confirmSingleDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    modifier = Modifier.testTag("confirm_single_delete_bg_btn")
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold, color = PureWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmSingleDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Modal for choosing Photo Theme (Gallery OR Sample Test Photos)
    if (showAddPhotoModal) {
        AlertDialog(
            onDismissRequest = { showAddPhotoModal = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFF2563EB))
                    Text(
                        text = "Add Photo Theme",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF2563EB))
                            .clickable {
                                showAddPhotoModal = false
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .padding(horizontal = 14.dp)
                            .testTag("modal_pick_photo_gallery_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = PureWhite, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Choose from Device Gallery",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                    }

                    HorizontalDivider(color = Color(0xFFE5E7EB), thickness = 1.dp)

                    Text(
                        text = "Sample Test Photos (Preview ready):",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = Color(0xFF374151)
                    )

                    RoomBackgroundStore.SAMPLE_PHOTOS.chunked(2).forEach { rowPhotos ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowPhotos.forEach { sample ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFF3F4F6))
                                        .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(10.dp))
                                        .clickable {
                                            showAddPhotoModal = false
                                            scope.launch {
                                                val saved = RoomBackgroundStore.saveUploadedBackgroundFromDrawable(
                                                    context,
                                                    sample.resId,
                                                    sample.title
                                                )
                                                if (saved != null) {
                                                    uploadedBgs = RoomBackgroundStore.loadUploadedBackgrounds(context)
                                                    onSelectUploadedBg(saved)
                                                    adminStatusMsg = "Photo Theme add ho gayi!"
                                                    onNotify("Photo Theme add ho gayi!")
                                                }
                                            }
                                        }
                                        .padding(6.dp)
                                        .testTag("sample_photo_${sample.title}"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = sample.resId),
                                        contentDescription = sample.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(64.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                    Text(
                                        text = sample.title,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp,
                                        color = Color(0xFF1F2937),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAddPhotoModal = false }) {
                    Text("Close", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Modal for choosing GIF Theme (Gallery OR Sample Test GIFs)
    if (showAddGifModal) {
        AlertDialog(
            onDismissRequest = { showAddGifModal = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFFEC4899))
                    Text(
                        text = "Add GIF Theme",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFEC4899))
                            .clickable {
                                showAddGifModal = false
                                gifPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.SingleMimeType("image/gif"))
                                )
                            }
                            .padding(horizontal = 14.dp)
                            .testTag("modal_pick_gif_gallery_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = PureWhite, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Choose from Gallery (GIF)",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                    }

                    HorizontalDivider(color = Color(0xFFE5E7EB), thickness = 1.dp)

                    Text(
                        text = "Sample Test Animated GIFs (Preview ready):",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = Color(0xFF374151)
                    )

                    RoomBackgroundStore.SAMPLE_GIFS.chunked(2).forEach { rowGifs ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowGifs.forEach { sample ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF1E1E2E))
                                        .border(1.dp, Color(0xFF3F3F5A), RoundedCornerShape(10.dp))
                                        .clickable {
                                            showAddGifModal = false
                                            scope.launch {
                                                val saved = RoomBackgroundStore.saveUploadedBackgroundFromAsset(
                                                    context,
                                                    sample.assetPath,
                                                    sample.title,
                                                    isGif = true
                                                )
                                                if (saved != null) {
                                                    uploadedBgs = RoomBackgroundStore.loadUploadedBackgrounds(context)
                                                    onSelectUploadedBg(saved)
                                                    adminStatusMsg = "GIF Theme add ho gayi!"
                                                    onNotify("GIF Theme add ho gayi!")
                                                }
                                            }
                                        }
                                        .padding(6.dp)
                                        .testTag("sample_gif_${sample.title}"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    AsyncImage(
                                        model = remember(sample.assetPath) {
                                            ImageRequest.Builder(context)
                                                .data("file:///android_asset/${sample.assetPath}")
                                                .crossfade(false)
                                                .build()
                                        },
                                        imageLoader = imageLoader,
                                        contentDescription = sample.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(68.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                    Text(
                                        text = sample.title,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp,
                                        color = PureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAddGifModal = false }) {
                    Text("Close", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun BgCardFooterAndOverlay(
    title: String,
    isSelected: Boolean,
    isDeleteChecked: Boolean,
    deleteMode: Boolean,
    showSingleDelete: Boolean = false,
    onSingleDelete: () -> Unit = {},
    onExpand: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Bottom readability scrim
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(54.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f))))
        )

        // Top-left red circular Trash delete icon on every card — strictly owner ONLY!
        if (showSingleDelete && !deleteMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onSingleDelete)
                    .testTag("card_trash_delete_btn"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEF4444).copy(alpha = 0.94f))
                        .border(1.5.dp, PureWhite.copy(alpha = 0.9f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete $title",
                        tint = PureWhite,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        // Top-right expand icon (hidden in delete mode when checked)
        if (!deleteMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .minimumInteractiveComponentSize()
                    .padding(6.dp)
                    .size(24.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.34f))
                    .clickable(onClick = onExpand),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.OpenInFull,
                    contentDescription = "Preview",
                    tint = PureWhite,
                    modifier = Modifier.size(13.dp)
                )
            }
        } else if (isDeleteChecked) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEF4444)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Check, contentDescription = "Selected for delete", tint = PureWhite, modifier = Modifier.size(14.dp))
            }
        }

        // Bottom row: Title + yellow checkmark if active
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (isSelected) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(BgYellow),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = BgDark,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}
