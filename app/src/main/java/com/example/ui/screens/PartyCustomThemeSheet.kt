package com.example.ui.screens

import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

enum class CustomThemeMediaType {
    PHOTO,
    GIF
}

data class CustomRoomThemeItem(
    val id: String,
    val name: String,
    val uriString: String,
    val type: CustomThemeMediaType,
    val isReadyMade: Boolean = false,
    val emoji: String = ""
)

val READY_GIF_THEMES = listOf(
    CustomRoomThemeItem(
        id = "ready_fire_gif",
        name = "Fire GIF",
        uriString = "https://media.giphy.com/media/26BRv0ThflsHCqDrG/giphy.gif",
        type = CustomThemeMediaType.GIF,
        isReadyMade = true,
        emoji = ""
    ),
    CustomRoomThemeItem(
        id = "ready_love_gif",
        name = "Love GIF",
        uriString = "https://media.giphy.com/media/3o7TKSjRrfIPjeiVyM/giphy.gif",
        type = CustomThemeMediaType.GIF,
        isReadyMade = true,
        emoji = ""
    ),
    CustomRoomThemeItem(
        id = "ready_star_gif",
        name = "Star GIF",
        uriString = "https://media.giphy.com/media/l0MYt5jPR6QX5pnqM/giphy.gif",
        type = CustomThemeMediaType.GIF,
        isReadyMade = true,
        emoji = ""
    )
)

@Composable
fun rememberGifEnabledImageLoader(context: Context): ImageLoader {
    return remember(context) {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .crossfade(false)
            .build()
    }
}

private fun fallbackThemeBrush(theme: CustomRoomThemeItem): Brush = when (theme.id) {
    "ready_fire_gif" -> Brush.verticalGradient(listOf(Color(0xFF7C2D12), Color(0xFFDC2626), Color(0xFF450A0A)))
    "ready_love_gif" -> Brush.verticalGradient(listOf(Color(0xFF831843), Color(0xFFDB2777), Color(0xFF3B0764)))
    "ready_star_gif" -> Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1D4ED8), Color(0xFF020617)))
    else -> Brush.verticalGradient(listOf(Color(0xFF1E293B), Color(0xFF334155), Color(0xFF0F172A)))
}

private fun resolveDisplayName(context: Context, uri: Uri, type: CustomThemeMediaType): String {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) cursor.getString(idx) else null
            } else {
                null
            }
        }
    }.getOrNull()?.takeIf { it.isNotBlank() } ?: if (type == CustomThemeMediaType.GIF) "Custom GIF" else "Custom Photo"
}

/**
 * Full-screen live Photo / Animated GIF background rendered behind the entire Party Room.
 */
@Composable
fun CustomRoomThemeBackdrop(
    theme: CustomRoomThemeItem,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val imageLoader = rememberGifEnabledImageLoader(context)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(fallbackThemeBrush(theme))
            .testTag("custom_room_theme_backdrop")
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(theme.uriString)
                .crossfade(false)
                .build(),
            imageLoader = imageLoader,
            contentDescription = theme.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Subtle dark scrim so white seats, header, and chat stay ultra-readable over bright Photos/GIFs
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.34f),
                            Color.Black.copy(alpha = 0.24f),
                            Color.Black.copy(alpha = 0.46f)
                        )
                    )
                )
        )
    }
}

/**
 * Photo + Animated GIF Theme Manager matching Punjab Club's Theme spec:
 * - #gifPhotoBox live preview card (PUNJAB CLUB + frosted chat bubble)
 * - Photo Theme Load Karo (zero-permission Android Photo Picker)
 * - GIF Theme Load Karo (zero-permission GIF Picker)
 * - Theme Hatao button
 * - 3 Ready-Made GIF themes (Fire, Love, Star)
 * - Meri Theme List with thumbnail, apply, and Hatao controls
 */
@Composable
fun PartyGifPhotoThemeSection(
    senderName: String,
    activeTheme: CustomRoomThemeItem?,
    savedThemes: List<CustomRoomThemeItem>,
    onApplyTheme: (CustomRoomThemeItem) -> Unit,
    onRemoveTheme: (CustomRoomThemeItem) -> Unit,
    onClearActiveTheme: () -> Unit,
    canManageThemes: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (!canManageThemes) return

    val context = LocalContext.current
    val imageLoader = rememberGifEnabledImageLoader(context)
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var statusColor by remember { mutableStateOf(Color(0xFF4ADE80)) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val item = CustomRoomThemeItem(
                id = "photo_${System.currentTimeMillis()}",
                name = resolveDisplayName(context, uri, CustomThemeMediaType.PHOTO),
                uriString = uri.toString(),
                type = CustomThemeMediaType.PHOTO,
                emoji = ""
            )
            onApplyTheme(item)
            statusMsg = "Photo Theme Load Ho Gayi Ji!"
            statusColor = Color(0xFF4ADE80)
        }
    }

    val gifPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val item = CustomRoomThemeItem(
                id = "gif_${System.currentTimeMillis()}",
                name = resolveDisplayName(context, uri, CustomThemeMediaType.GIF),
                uriString = uri.toString(),
                type = CustomThemeMediaType.GIF,
                emoji = ""
            )
            onApplyTheme(item)
            statusMsg = "GIF Theme Load Ho Gayi Ji!"
            statusColor = Color(0xFF4ADE80)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("party_gif_photo_theme_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Live Preview Box (#gifPhotoBox)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(if (activeTheme != null) Color.Transparent else PureWhite)
                .border(
                    width = 2.dp,
                    color = if (activeTheme != null) Color(0xFFFACC15) else Color(0xFFDDDDDD),
                    shape = RoundedCornerShape(15.dp)
                )
                .testTag("gif_photo_preview_box"),
            contentAlignment = Alignment.Center
        ) {
            if (activeTheme != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(fallbackThemeBrush(activeTheme))
                )
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(activeTheme.uriString)
                        .crossfade(true)
                        .build(),
                    imageLoader = imageLoader,
                    contentDescription = activeTheme.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.28f))
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "PUNJAB CLUB",
                    color = if (activeTheme != null) PureWhite else Color(0xFF1F2937),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
                Text(
                    text = if (activeTheme != null) {
                        "${activeTheme.name} (${activeTheme.type.name.lowercase()})"
                    } else {
                        "Yahan GIF / Photo Theme lagegi Ji"
                    },
                    color = if (activeTheme != null) PureWhite.copy(alpha = 0.92f) else Color(0xFF4B5563),
                    fontFamily = PoppinsFontFamily,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.88f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "${senderName.ifBlank { "P R Saini" }}: Hello Ji!",
                        color = Color(0xFF111827),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    )
                }
            }
        }

        // 2. Three Action Buttons: Photo Load | GIF Load | Theme Hatao
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF2196F3))
                    .clickable {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                    .padding(horizontal = 8.dp, vertical = 10.dp)
                    .testTag("load_photo_theme_btn"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Photo Theme",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFFF4081))
                    .clickable {
                        gifPickerLauncher.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.SingleMimeType("image/gif")
                            )
                        )
                    }
                    .padding(horizontal = 8.dp, vertical = 10.dp)
                    .testTag("load_gif_theme_btn"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "GIF Theme",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF333333))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
                    .clickable {
                        onClearActiveTheme()
                        statusMsg = "Theme Hata Di Ji!"
                        statusColor = Color(0xFFF87171)
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("clear_theme_btn"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Hatao",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }

        // 3. Ready-Made GIF Themes (Fire, Love, Star)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(PureWhite)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Ready GIF Theme - Dabao Ji, Lag Jayegi!",
                color = Color(0xFF1F2937),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val pastelBgs = listOf(Color(0xFFFFF0B3), Color(0xFFFFE0EC), Color(0xFFE3F2FD))
                READY_GIF_THEMES.forEachIndexed { idx, ready ->
                    val selected = activeTheme?.id == ready.id
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(pastelBgs[idx])
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) Color(0xFFDB2777) else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                onApplyTheme(ready)
                                statusMsg = "GIF Theme Lag Gayi Ji!"
                                statusColor = Color(0xFFFF4081)
                            }
                            .padding(vertical = 12.dp, horizontal = 4.dp)
                            .testTag("ready_gif_${ready.id}")
                    ) {
                        Text(
                            text = ready.name,
                            color = Color(0xFF1F2937),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 4. Saved / Loaded Theme List (Meri Theme List)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(PureWhite)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Meri Theme List",
                color = Color(0xFF1F2937),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 12.5.sp
            )
            if (savedThemes.isEmpty()) {
                Text(
                    text = "Abhi koi theme nahi hai Ji!",
                    color = Color(0xFF6B7280),
                    fontFamily = PoppinsFontFamily,
                    fontSize = 12.sp
                )
            } else {
                savedThemes.forEach { saved ->
                    val isSelected = activeTheme?.id == saved.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) Color(0xFFFFFBEB) else Color(0xFFF3F4F6))
                            .border(
                                width = if (isSelected) 1.5.dp else 0.dp,
                                color = if (isSelected) Color(0xFFF59E0B) else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                onApplyTheme(saved)
                                statusMsg = "${saved.name} Theme Lag Gayi Ji!"
                                statusColor = Color(0xFF16A34A)
                            }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 55.dp, height = 35.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(fallbackThemeBrush(saved))
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(saved.uriString)
                                    .crossfade(true)
                                    .build(),
                                imageLoader = imageLoader,
                                contentDescription = saved.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Text(
                            text = "${saved.name} (${saved.type.name.lowercase()})",
                            color = Color(0xFF1F2937),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFF1744))
                                .clickable {
                                    onRemoveTheme(saved)
                                    if (activeTheme?.id == saved.id) {
                                        statusMsg = "Theme Hata Di Ji!"
                                        statusColor = Color(0xFFF87171)
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("remove_saved_theme_${saved.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Hatao",
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            )
                        }
                    }
                }
            }
        }

        if (!statusMsg.isNullOrBlank()) {
            Text(
                text = statusMsg.orEmpty(),
                color = statusColor,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 12.5.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
