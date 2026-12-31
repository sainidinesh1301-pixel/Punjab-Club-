package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily
import java.io.File
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

const val EMOJI_DP_DURATION_MS = 3_000L     // 3 seconds on DP for regular emojis
const val GIF_EMOJI_DP_DURATION_MS = 5_000L // 5 seconds on DP for uploaded GIF emojis

data class ActiveBigSticker(
    val id: Long,
    val emoji: String,
    val label: String,
    val senderName: String,
    val drawableRes: Int? = null,
    val isVip: Boolean = false,
    val gifFilePath: String? = null
) {
    val durationMs: Long
        get() = if (!gifFilePath.isNullOrBlank()) GIF_EMOJI_DP_DURATION_MS else EMOJI_DP_DURATION_MS
}

// Full single scrollable emoji library (420+ emojis, 7 per line, NO separate tabs)
private val FULL_EMOJI_LIST: List<String> = listOf(
    // 1. Complete Yellow Faces (Smiling, Laughing, Love, Winking, Tongue, Glasses, Cool, Party)
    "\uD83D\uDE00", "\uD83D\uDE03", "\uD83D\uDE04", "\uD83D\uDE01", "\uD83D\uDE06", "\uD83D\uDE05", "\uD83D\uDE02",
    "\uD83E\uDD23", "\uD83E\uDD72", "\u263A\uFE0F", "\uD83D\uDE0A", "\uD83D\uDE07", "\uD83D\uDE42", "\uD83D\uDE43",
    "\uD83D\uDE09", "\uD83D\uDE0C", "\uD83D\uDE0D", "\uD83E\uDD70", "\uD83D\uDE18", "\uD83D\uDE17", "\uD83D\uDE19",
    "\uD83D\uDE1A", "\uD83D\uDE0B", "\uD83D\uDE1B", "\uD83D\uDE1D", "\uD83D\uDE1C", "\uD83E\uDD2A", "\uD83E\uDD28",
    "\uD83E\uDDD0", "\uD83E\uDD13", "\uD83D\uDE0E", "\uD83E\uDD78", "\uD83E\uDD29", "\uD83E\uDD73", "\uD83D\uDE0F",
    // 2. Neutral, Skeptical, Sleepy, Thinking, Confused, Worried, Sad, Crying
    "\uD83D\uDE12", "\uD83D\uDE1E", "\uD83D\uDE14", "\uD83D\uDE1F", "\uD83D\uDE15", "\uD83D\uDE41", "\u2639\uFE0F",
    "\uD83D\uDE23", "\uD83D\uDE16", "\uD83D\uDE2B", "\uD83D\uDE29", "\uD83E\uDD7A", "\uD83E\uDD79", "\uD83D\uDE22",
    "\uD83D\uDE2D", "\uD83D\uDE24", "\uD83D\uDE20", "\uD83D\uDE21", "\uD83E\uDD2C", "\uD83E\uDD2F", "\uD83D\uDE33",
    "\uD83E\uDD75", "\uD83E\uDD76", "\uD83D\uDE31", "\uD83D\uDE28", "\uD83D\uDE30", "\uD83D\uDE25", "\uD83D\uDE13",
    "\uD83E\uDD17", "\uD83E\uDD14", "\uD83E\uDEE3", "\uD83E\uDD2D", "\uD83E\uDD2B", "\uD83E\uDD25", "\uD83D\uDE36",
    "\uD83D\uDE10", "\uD83D\uDE11", "\uD83D\uDE2C", "\uD83D\uDE44", "\uD83D\uDE2F", "\uD83D\uDE26", "\uD83D\uDE27",
    "\uD83D\uDE2E", "\uD83D\uDE32", "\uD83E\uDD71", "\uD83D\uDE34", "\uD83E\uDD24", "\uD83D\uDE2A", "\uD83D\uDE35",
    "\uD83E\uDEE0", "\uD83E\uDD10", "\uD83E\uDD74", "\uD83E\uDD22", "\uD83E\uDD2E", "\uD83E\uDD27", "\uD83D\uDE37",
    "\uD83E\uDD12", "\uD83E\uDD15", "\uD83E\uDD11", "\uD83E\uDD20", "\uD83E\uDEE1", "\uD83E\uDEE2", "\uD83E\uDEE4",
    // 3. Fantasy, Cat Faces, Monkeys, Devils, Ghost, Skull, Alien, Robot
    "\uD83D\uDE08", "\uD83D\uDC7F", "\uD83D\uDC79", "\uD83D\uDC7A", "\uD83E\uDD21", "\uD83D\uDCA9", "\uD83D\uDC7B",
    "\uD83D\uDC80", "\u2620\uFE0F", "\uD83D\uDC7D", "\uD83D\uDC7E", "\uD83E\uDD16", "\uD83C\uDF83", "\uD83D\uDE3A",
    "\uD83D\uDE38", "\uD83D\uDE39", "\uD83D\uDE3B", "\uD83D\uDE3C", "\uD83D\uDE3D", "\uD83D\uDE40", "\uD83D\uDE3F",
    "\uD83D\uDE3E", "\uD83D\uDE48", "\uD83D\uDE49", "\uD83D\uDE4A", "\uD83E\uDD1E", "\uD83D\uDC4B", "\uD83E\uDD1A",
    // 4. All Hand Emojis & Gestures & Body Parts
    "\uD83D\uDD90\uFE0F", "\u270B", "\uD83D\uDD96", "\uD83D\uDC4C", "\uD83E\uDD0C", "\uD83E\uDD0F", "\u270C\uFE0F",
    "\uD83E\uDDF0", "\uD83E\uDD1F", "\uD83E\uDD18", "\uD83E\uDD19", "\uD83D\uDC48", "\uD83D\uDC49", "\uD83D\uDC46",
    "\uD83D\uDD95", "\uD83D\uDC47", "\u261D\uFE0F", "\uD83E\uDEF5", "\uD83D\uDC4D", "\uD83D\uDC4E", "\u270A",
    "\uD83D\uDC4A", "\uD83E\uDD1B", "\uD83E\uDD1C", "\uD83D\uDC4F", "\uD83D\uDE4C", "\uD83E\uDEF6", "\uD83D\uDC50",
    "\uD83E\uDD32", "\uD83E\uDD1D", "\uD83D\uDE4F", "\u270D\uFE0F", "\uD83D\uDC85", "\uD83E\uDD33", "\uD83D\uDCAA",
    "\uD83E\uDDBF", "\uD83E\uDDB5", "\uD83E\uDDB6", "\uD83D\uDC42", "\uD83D\uDC43", "\uD83E\uDDE0", "\uD83D\uDC40",
    "\uD83D\uDC41\uFE0F", "\uD83D\uDC45", "\uD83D\uDC44", "\uD83D\uDC8B", "\uD83E\uDDA6", "\uD83D\uDC76", "\uD83D\uDC66",
    // 5. People, Dance, Sports & Emotions (Matching video bottom rows)
    "\uD83D\uDC67", "\uD83D\uDC68", "\uD83D\uDC69", "\uD83D\uDC71", "\uD83D\uDC74", "\uD83D\uDC75", "\uD83D\uDC78",
    "\uD83E\uDD34", "\uD83D\uDC70", "\uD83E\uDD35", "\uD83D\uDC83", "\uD83D\uDD7A", "\uD83D\uDC6F", "\uD83C\uDFC3",
    "\uD83D\uDEB6", "\uD83D\uDE4B", "\uD83D\uDE45", "\uD83D\uDE46", "\uD83D\uDE4E", "\uD83D\uDE4D", "\uD83E\uDD37",
    "\uD83E\uDD26", "\uD83D\uDC91", "\uD83D\uDC8F", "\uD83D\uDC6B", "\uD83D\uDC6D", "\uD83D\uDC6C", "\uD83D\uDC59",
    // 6. All Heart & Love Emojis
    "\u2764\uFE0F", "\uD83E\uDDE1", "\uD83D\uDC9B", "\uD83D\uDC9A", "\uD83D\uDC99", "\uD83D\uDC9C", "\uD83E\uDD0E",
    "\uD83D\uDDA4", "\uD83E\uDD0D", "\uD83E\uDE77", "\uD83E\uDE75", "\uD83E\uDE76", "\uD83D\uDC94", "\u2763\uFE0F",
    "\uD83D\uDC95", "\uD83D\uDC9E", "\uD83D\uDC93", "\uD83D\uDC97", "\uD83D\uDC96", "\uD83D\uDC98", "\uD83D\uDC9D",
    "\uD83D\uDC9F", "\uD83D\uDC8C", "\uD83D\uDC8D", "\uD83D\uDC8E", "\uD83D\uDC51", "\uD83D\uDCB8", "\uD83D\uDCB0",
    // 7. All Food & Drink Emojis (Beer, Coffee, Cake, Watermelon, Pizza, Burger, Fruits, Sweets, Tea)
    "\uD83C\uDF4E", "\uD83C\uDF4F", "\uD83C\uDF50", "\uD83C\uDF4A", "\uD83C\uDF4B", "\uD83C\uDF4C", "\uD83C\uDF49",
    "\uD83C\uDF47", "\uD83C\uDF53", "\uD83E\uDED0", "\uD83C\uDF48", "\uD83C\uDF52", "\uD83C\uDF51", "\uD83E\uDD6D",
    "\uD83C\uDF4D", "\uD83E\uDD65", "\uD83E\uDD5D", "\uD83C\uDF45", "\uD83E\uDD51", "\uD83C\uDF46", "\uD83E\uDD55",
    "\uD83C\uDF3D", "\uD83C\uDF36\uFE0F", "\uD83E\uDD54", "\uD83C\uDF60", "\uD83C\uDF5E", "\uD83E\uDD50", "\uD83E\uDDC0",
    "\uD83E\uDD5A", "\uD83C\uDF73", "\uD83E\uDD53", "\uD83C\uDF57", "\uD83C\uDF56", "\uD83C\uDF2D", "\uD83C\uDF54",
    "\uD83C\uDF5F", "\uD83C\uDF55", "\uD83E\uDD6A", "\uD83C\uDF2E", "\uD83C\uDF2F", "\uD83E\uDD57", "\uD83C\uDF5C",
    "\uD83C\uDF5D", "\uD83C\uDF5B", "\uD83C\uDF5A", "\uD83C\uDF63", "\uD83C\uDF71", "\uD83E\uDD5F", "\uD83C\uDF66",
    "\uD83C\uDF67", "\uD83C\uDF68", "\uD83C\uDF69", "\uD83C\uDF6A", "\uD83C\uDF82", "\uD83C\uDF70", "\uD83E\uDDC1",
    "\uD83E\uDD67", "\uD83C\uDF6B", "\uD83C\uDF6C", "\uD83C\uDF6D", "\uD83C\uDF6E", "\uD83C\uDF6F", "\uD83C\uDF7C",
    "\uD83E\uDD5B", "\u2615", "\uD83C\uDF75", "\uD83E\uDDC3", "\uD83E\uDD64", "\uD83C\uDF76", "\uD83C\uDF7A",
    "\uD83C\uDF7B", "\uD83E\uDD42", "\uD83C\uDF77", "\uD83E\uDD43", "\uD83C\uDF78", "\uD83C\uDF79", "\uD83C\uDF7E",
    "\uD83E\uDDCA", "\uD83C\uDF74", "\uD83C\uDF7D\uFE0F", "\uD83E\uDD62", "\uD83E\uDD5C", "\uD83C\uDF7F", "\uD83E\uDDC2",
    // 8. Roses, Flowers, Nature, Sun, Moon, Stars, Fire
    "\uD83C\uDF39", "\uD83E\uDD40", "\uD83C\uDF3A", "\uD83C\uDF3B", "\uD83C\uDF3C", "\uD83C\uDF37", "\uD83C\uDF38",
    "\uD83D\uDC90", "\uD83C\uDF40", "\uD83C\uDF35", "\uD83C\uDF34", "\uD83C\uDF33", "\uD83C\uDF32", "\uD83C\uDF41",
    "\uD83C\uDF42", "\uD83C\uDF43", "\uD83C\uDF19", "\uD83C\uDF1E", "\u2600\uFE0F", "\u2B50", "\uD83C\uDF1F",
    "\uD83D\uDCAB", "\u2728", "\u26A1", "\uD83D\uDD25", "\uD83D\uDCA5", "\uD83C\uDF08", "\u2601\uFE0F",
    "\u2614", "\u2744\uFE0F", "\uD83C\uDF0A", "\uD83D\uDCA7", "\uD83D\uDCA6", "\uD83D\uDCA8", "\uD83D\uDCA3",
    // 9. Party, Gifts, Music, Games, Sports, Awards, Objects & Symbols
    "\uD83C\uDF89", "\uD83C\uDF8A", "\uD83C\uDF88", "\uD83C\uDF81", "\uD83C\uDF80", "\uD83C\uDF86", "\uD83C\uDF87",
    "\uD83E\uDDE8", "\uD83C\uDF83", "\uD83C\uDF84", "\uD83C\uDF89", "\uD83C\uDFB5", "\uD83C\uDFB6", "\uD83C\uDFA4",
    "\uD83C\uDFA7", "\uD83C\uDFBC", "\uD83C\uDFB8", "\uD83C\uDFB9", "\uD83C\uDFBA", "\uD83C\uDFBB", "\uD83E\uDD41",
    "\uD83C\uDFAE", "\uD83C\uDFB2", "\uD83C\uDFB0", "\uD83C\uDFAF", "\uD83C\uDFB3", "\u26BD", "\uD83C\uDFCF",
    "\uD83C\uDFC0", "\uD83C\uDFC6", "\uD83E\uDD47", "\uD83E\uDD48", "\uD83E\uDD49", "\uD83C\uDFC5", "\uD83C\uDF96\uFE0F",
    "\uD83D\uDE80", "\u2708\uFE0F", "\uD83D\uDE97", "\uD83C\uDFCE\uFE0F", "\uD83D\uDEF5", "\uD83C\uDFCD\uFE0F", "\uD83D\uDE95",
    "\uD83D\uDC36", "\uD83D\uDC31", "\uD83D\uDC2F", "\uD83E\uDD81", "\uD83D\uDC3C", "\uD83D\uDC30", "\uD83E\uDD8A",
    "\uD83D\uDC3B", "\uD83D\uDC28", "\uD83D\uDC35", "\uD83D\uDC37", "\uD83D\uDC38", "\uD83E\uDD8B", "\uD83D\uDC1D",
    "\uD83D\uDD14", "\uD83D\uDCE2", "\uD83D\uDCFA", "\uD83D\uDCF7", "\uD83D\uDCA1", "\uD83D\uDD26", "\uD83D\uDD11",
    "\uD83D\uDD12", "\uD83D\uDD13", "\u2757", "\u2753", "\u2049\uFE0F", "\u203C\uFE0F", "\u2B55",
    "\u274C", "\uD83D\uDEAB", "\u2705", "\uD83D\uDCAF", "\uD83C\uDD95", "\uD83C\uDD99", "\uD83C\uDD92",
    "\uD83C\uDD97", "\uD83C\uDD98", "\uD83C\uDD93", "\uD83D\uDD1D", "\uD83D\uDC98", "\uD83D\uDFE1", "\uD83D\uDFE2"
).distinct()

@Composable
fun FullEmojiStickerPanelSheet(
    isHindi: Boolean,
    senderName: String,
    draftMessage: String,
    onDraftChange: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onSendGift: (ClubGiftItem, Int) -> Unit,
    onDismiss: () -> Unit,
    onOpenGiftPack: () -> Unit = {},
    onJoinRoom: () -> Unit = {},
    onSendBigSticker: (emoji: String, label: String, drawableRes: Int?) -> Unit = { _, _, _ -> },
    onSendEmoji: (emoji: String, label: String, isVip: Boolean) -> Unit = { emoji, label, _ ->
        onSendBigSticker(emoji, label, null)
    },
    onSendGifEmoji: (gifPath: String, label: String) -> Unit = { _, _ -> },
    isOwner: Boolean? = null
) {
    BackHandler(onBack = onDismiss)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fontFamily = brandFontFamily(isHindi)
    val gridListState = rememberLazyListState()
    val verifiedOwner by RoomBackgroundStore.observeVerifiedOwner(context).collectAsState()
    var localOwnerOverride by remember { mutableStateOf(RoomBackgroundStore.loadVerifiedOwnerName(context)) }
    val effectiveOwnerLabel = verifiedOwner ?: localOwnerOverride
    val canManageEmojis = (isOwner == true) ||
        effectiveOwnerLabel != null ||
        EmojiAdminStore.isOwner(context, senderName) ||
        RoomBackgroundStore.isOwner(context, senderName)

    LaunchedEffect(Unit) {
        localOwnerOverride = RoomBackgroundStore.loadVerifiedOwnerName(context)
    }

    var showOwnerUnlockDialog by remember { mutableStateOf(false) }
    var showAddGifEmojiModal by remember { mutableStateOf(false) }
    var ownerInput by remember { mutableStateOf("") }
    var ownerError by remember { mutableStateOf<String?>(null) }

    var uploadedGifs by remember { mutableStateOf(EmojiAdminStore.loadUploadedGifs(context)) }
    var deletedBuiltinEmojis by remember { mutableStateOf(EmojiAdminStore.loadDeletedBuiltinEmojis(context)) }
    var deleteMode by remember { mutableStateOf(false) }
    var selectedGifIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedBuiltinEmojis by remember { mutableStateOf<Set<String>>(emptySet()) }
    var adminStatusMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(canManageEmojis) {
        if (canManageEmojis) {
            uploadedGifs = EmojiAdminStore.loadUploadedGifs(context)
            deletedBuiltinEmojis = EmojiAdminStore.loadDeletedBuiltinEmojis(context)
        }
    }

    val totalSelected = selectedGifIds.size + selectedBuiltinEmojis.size

    val uploadedGifRows = remember(uploadedGifs) {
        uploadedGifs.chunked(4)
    }
    val allRows = remember(deletedBuiltinEmojis) {
        FULL_EMOJI_LIST.filter { it !in deletedBuiltinEmojis }.chunked(7)
    }

    val gifPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = EmojiAdminStore.saveUploadedGifFromUri(context, uri)
                if (saved != null) {
                    uploadedGifs = EmojiAdminStore.loadUploadedGifs(context)
                    adminStatusMsg = "GIF add ho gayi Ji!"
                    runCatching { gridListState.animateScrollToItem(0) }
                } else {
                    adminStatusMsg = "GIF load nahi hui (max 15 MB)"
                }
            }
        }
    }

    LaunchedEffect(adminStatusMsg) {
        if (adminStatusMsg != null) {
            delay(2500L)
            adminStatusMsg = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(80f)
            .background(Color.Black.copy(alpha = 0.08f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            color = PureWhite,
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {}
                .navigationBarsPadding()
                .imePadding()
                .testTag("full_emoji_sticker_panel")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Top composer row: "Send a message..." pill + Send button + Collapse button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PureWhite)
                        .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(50.dp))
                            .background(Color(0xFFF3F4F6))
                            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(50.dp))
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (draftMessage.isEmpty()) {
                                Text(
                                    text = "Send a message...",
                                    color = Color(0xFF6B7280),
                                    fontSize = 14.5.sp,
                                    fontFamily = fontFamily,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = draftMessage,
                                onValueChange = onDraftChange,
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = Color(0xFF111827),
                                    fontSize = 14.5.sp,
                                    fontFamily = fontFamily
                                ),
                                cursorBrush = SolidColor(Color(0xFF00C9FF)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("emoji_panel_chat_input")
                            )
                        }
                    }

                    val hasText = draftMessage.isNotBlank()
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (hasText) Color(0xFF00C9FF) else Color(0xFFDCDDE1))
                            .clickable {
                                if (hasText) {
                                    onSendMessage(draftMessage.trim())
                                    onDraftChange("")
                                }
                            }
                            .testTag("emoji_panel_send_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send",
                            tint = if (hasText) PureWhite else Color(0xFF4B5563),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    if (!canManageEmojis) {
                        IconButton(
                            onClick = {
                                ownerInput = ""
                                ownerError = null
                                showOwnerUnlockDialog = true
                            },
                            modifier = Modifier.testTag("emoji_owner_lock_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Owner verification",
                                tint = Color(0xFF9CA3AF).copy(alpha = 0.35f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("emoji_panel_collapse_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Close emojis",
                            tint = Color(0xFF6B7280),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                // Secret owner-only admin bar — visible ONLY to Dinesh, Anuj, Rishi; 100% hidden from normal users!
                if (canManageEmojis) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (deleteMode) Color(0xFFFEE2E2) else Color(0xFFFEF3C7))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("admin_emoji_toolbar"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (deleteMode) {
                            Text(
                                text = if (totalSelected > 0) {
                                    "$totalSelected selected"
                                } else {
                                    "Tap emoji/GIF to delete"
                                },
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
                                    .background(if (totalSelected > 0) Color(0xFFEF4444) else Color(0xFFD1D5DB))
                                    .clickable(enabled = totalSelected > 0) {
                                        if (selectedGifIds.isNotEmpty()) {
                                            uploadedGifs = EmojiAdminStore.deleteUploadedGifs(context, selectedGifIds)
                                        }
                                        if (selectedBuiltinEmojis.isNotEmpty()) {
                                            deletedBuiltinEmojis = EmojiAdminStore.addDeletedBuiltinEmojis(context, selectedBuiltinEmojis)
                                        }
                                        val removedCount = totalSelected
                                        selectedGifIds = emptySet()
                                        selectedBuiltinEmojis = emptySet()
                                        deleteMode = false
                                        adminStatusMsg = "$removedCount deleted!"
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .testTag("admin_confirm_delete_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Delete ($totalSelected)",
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
                                    selectedGifIds = emptySet()
                                    selectedBuiltinEmojis = emptySet()
                                },
                                modifier = Modifier.testTag("admin_cancel_delete_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Cancel delete",
                                    tint = Color(0xFF7F1D1D),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = "Owner",
                                    tint = if (adminStatusMsg != null) Color(0xFF15803D) else Color(0xFFD97706),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = adminStatusMsg ?: "Owner: ${effectiveOwnerLabel ?: "Admin"}",
                                    color = if (adminStatusMsg != null) Color(0xFF15803D) else Color(0xFF92400E),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            // Big prominent "+ GIF" button
                            Row(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF10B981))
                                    .clickable {
                                        showAddGifEmojiModal = true
                                    }
                                    .padding(horizontal = 14.dp)
                                    .testTag("admin_add_gif_emoji_btn"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Add GIF Emoji",
                                    tint = PureWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "GIF",
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            // Prominent red Trash Delete button
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        deleteMode = true
                                        selectedGifIds = emptySet()
                                        selectedBuiltinEmojis = emptySet()
                                    }
                                    .testTag("admin_delete_emoji_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFEF4444)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete Emoji",
                                        tint = PureWhite,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(
                        color = if (deleteMode) Color(0xFFFCA5A5) else Color(0xFFF59E0B),
                        thickness = 1.dp
                    )
                }

                // Single scrollable panel: uploaded looping GIF emojis (4 per line) + 431 small emojis (7 per line)
                LazyColumn(
                    state = gridListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(330.dp)
                        .background(PureWhite)
                        .testTag("emoji_grid_7col"),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (uploadedGifRows.isNotEmpty()) {
                        itemsIndexed(
                            items = uploadedGifRows,
                            key = { idx, _ -> "gif_row_$idx" }
                        ) { _, gifRow ->
                            AnimatedGifEmojiRow4Col(
                                gifs = gifRow,
                                deleteMode = deleteMode,
                                selectedIds = selectedGifIds,
                                onGifTap = { gif ->
                                    if (deleteMode) {
                                        selectedGifIds = if (gif.id in selectedGifIds) {
                                            selectedGifIds - gif.id
                                        } else {
                                            selectedGifIds + gif.id
                                        }
                                    } else {
                                        onSendGifEmoji(gif.filePath, gif.label)
                                    }
                                }
                            )
                        }
                        item(key = "gif_section_divider") {
                            HorizontalDivider(
                                color = Color(0xFFF1F5F9),
                                thickness = 1.dp,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }

                    itemsIndexed(
                        items = allRows,
                        key = { idx, _ -> "emoji_row_$idx" }
                    ) { _, rowEmojis ->
                        EmojiRow7Col(
                            emojis = rowEmojis,
                            deleteMode = deleteMode,
                            selectedEmojis = selectedBuiltinEmojis,
                            onEmojiTap = { emoji ->
                                if (deleteMode) {
                                    selectedBuiltinEmojis = if (emoji in selectedBuiltinEmojis) {
                                        selectedBuiltinEmojis - emoji
                                    } else {
                                        selectedBuiltinEmojis + emoji
                                    }
                                } else {
                                    onSendEmoji(emoji, "Emoji", false)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Shared Owner Access dialog inside Emoji Panel (same Dinesh / Anuj / Rishi lock as Room Background)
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
                            .testTag("emoji_owner_unlock_input")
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
                            localOwnerOverride = verified
                            showOwnerUnlockDialog = false
                            adminStatusMsg = "Owner Mode ON: $verified"
                        } else {
                            ownerError = "Only Dinesh, Anuj, or Rishi allowed"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                    modifier = Modifier.testTag("emoji_owner_unlock_confirm_btn")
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

    // Modal for choosing GIF Emoji (Gallery OR Sample Test GIFs)
    if (showAddGifEmojiModal) {
        val modalImageLoader = rememberGifEnabledImageLoader(context)
        AlertDialog(
            onDismissRequest = { showAddGifEmojiModal = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFF10B981))
                    Text(
                        text = "Add GIF Emoji",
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
                            .height(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF10B981))
                            .clickable {
                                showAddGifEmojiModal = false
                                gifPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.SingleMimeType("image/gif"))
                                )
                            }
                            .padding(horizontal = 14.dp)
                            .testTag("modal_pick_gif_emoji_gallery_btn"),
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
                        text = "Sample Animated GIFs (Preview ready):",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = Color(0xFF374151)
                    )

                    EmojiAdminStore.SAMPLE_EMOJI_GIFS.chunked(2).forEach { rowGifs ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowGifs.forEach { sample ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF181824))
                                        .border(1.dp, Color(0xFF373752), RoundedCornerShape(10.dp))
                                        .clickable {
                                            showAddGifEmojiModal = false
                                            scope.launch {
                                                val saved = EmojiAdminStore.saveUploadedGifFromAsset(
                                                    context,
                                                    sample.assetPath,
                                                    sample.label
                                                )
                                                if (saved != null) {
                                                    uploadedGifs = EmojiAdminStore.loadUploadedGifs(context)
                                                    adminStatusMsg = "GIF Emoji add ho gayi Ji!"
                                                    runCatching { gridListState.animateScrollToItem(0) }
                                                }
                                            }
                                        }
                                        .padding(6.dp)
                                        .testTag("sample_emoji_gif_${sample.label}"),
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
                                        imageLoader = modalImageLoader,
                                        contentDescription = sample.label,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                    )
                                    Text(
                                        text = sample.label,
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
                TextButton(onClick = { showAddGifEmojiModal = false }) {
                    Text("Close", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun AnimatedGifStickerImage(
    filePath: String,
    contentDescription: String,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val imageLoader = rememberGifEnabledImageLoader(context)
    val gifFile = remember(filePath) { File(filePath) }
    AsyncImage(
        model = remember(gifFile) {
            ImageRequest.Builder(context)
                .data(gifFile)
                .crossfade(false)
                .build()
        },
        imageLoader = imageLoader,
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
    )
}

@Composable
private fun AnimatedGifEmojiRow4Col(
    gifs: List<UploadedGifEmoji>,
    deleteMode: Boolean,
    selectedIds: Set<String>,
    onGifTap: (UploadedGifEmoji) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        gifs.forEach { gif ->
            val isSelected = deleteMode && gif.id in selectedIds
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(74.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) Color(0xFFFEE2E2) else Color(0xFFF8FAFC))
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) Color(0xFFEF4444) else Color(0xFFE5E7EB),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onGifTap(gif) }
                    .testTag("uploaded_gif_emoji_cell"),
                contentAlignment = Alignment.Center
            ) {
                AnimatedGifStickerImage(
                    filePath = gif.filePath,
                    contentDescription = gif.label,
                    size = 62.dp
                )
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(3.dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = PureWhite,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
        repeat((4 - gifs.size).coerceAtLeast(0)) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun EmojiRow7Col(
    emojis: List<String>,
    deleteMode: Boolean = false,
    selectedEmojis: Set<String> = emptySet(),
    onEmojiTap: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        emojis.forEach { emoji ->
            val isSelected = deleteMode && emoji in selectedEmojis
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) Color(0xFFFEE2E2) else Color.Transparent)
                    .then(
                        if (isSelected) {
                            Modifier.border(1.5.dp, Color(0xFFEF4444), RoundedCornerShape(10.dp))
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onEmojiTap(emoji) }
                    .testTag("small_emoji_cell"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emoji,
                    fontFamily = FontFamily.Default,
                    fontSize = 27.sp,
                    maxLines = 1,
                    softWrap = false,
                    textAlign = TextAlign.Center
                )
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = PureWhite,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            }
        }
        repeat((7 - emojis.size).coerceAtLeast(0)) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

/**
 * Animated emoji / GIF overlay rendered directly over the sender's seat DP:
 * - Built-in small emoji: 3 seconds
 * - Uploaded animated GIF emoji: 5 seconds (GIF keeps looping natively)
 */
@Composable
fun SeatDpBigStickerOverlay(
    sticker: ActiveBigSticker,
    modifier: Modifier = Modifier
) {
    val isGif = !sticker.gifFilePath.isNullOrBlank()
    val popScale = remember(sticker.id) { Animatable(0.35f) }
    val tiltDeg = remember(sticker.id) { Animatable(0f) }
    val alphaAnim = remember(sticker.id) { Animatable(1f) }

    LaunchedEffect(sticker.id) {
        if (isGif) {
            // Total duration = 220 + 4480 + 300 = 5000ms (exact 5 seconds)
            popScale.animateTo(1.18f, animationSpec = tween(220, easing = FastOutSlowInEasing))
            delay(4480L)
            coroutineScope {
                launch { popScale.animateTo(0.8f, animationSpec = tween(300)) }
                launch { alphaAnim.animateTo(0f, animationSpec = tween(300)) }
            }
        } else {
            // Total duration = 200 + (4 * 600) + 100 + 300 = 3000ms (exact 3 seconds)
            popScale.animateTo(1.42f, animationSpec = tween(200, easing = FastOutSlowInEasing))
            coroutineScope {
                launch {
                    repeat(4) {
                        popScale.animateTo(1.16f, animationSpec = tween(300, easing = FastOutSlowInEasing))
                        popScale.animateTo(1.38f, animationSpec = tween(300, easing = FastOutSlowInEasing))
                    }
                    delay(100L)
                }
                launch {
                    repeat(4) {
                        tiltDeg.animateTo(-10f, animationSpec = tween(300, easing = LinearEasing))
                        tiltDeg.animateTo(10f, animationSpec = tween(300, easing = LinearEasing))
                    }
                    tiltDeg.animateTo(0f, animationSpec = tween(100))
                }
            }
            coroutineScope {
                launch { popScale.animateTo(0.8f, animationSpec = tween(300)) }
                launch { alphaAnim.animateTo(0f, animationSpec = tween(300)) }
            }
        }
    }

    Box(
        modifier = modifier
            .zIndex(40f)
            .graphicsLayer {
                scaleX = popScale.value
                scaleY = popScale.value
                rotationZ = tiltDeg.value
                alpha = alphaAnim.value
            }
            .testTag("seat_dp_big_sticker_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Box(
                modifier = if (sticker.isVip) {
                    Modifier
                        .clip(CircleShape)
                        .background(Color(0xFFFFF8E1).copy(alpha = 0.85f))
                        .border(2.dp, ClubYellow, CircleShape)
                        .padding(4.dp)
                } else {
                    Modifier
                },
                contentAlignment = Alignment.Center
            ) {
                if (!sticker.gifFilePath.isNullOrBlank()) {
                    AnimatedGifStickerImage(
                        filePath = sticker.gifFilePath,
                        contentDescription = sticker.label,
                        size = 66.dp
                    )
                } else if (sticker.emoji.isNotBlank()) {
                    Text(
                        text = sticker.emoji,
                        fontFamily = FontFamily.Default,
                        fontSize = 48.sp,
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.Center
                    )
                } else if (sticker.drawableRes != null) {
                    Image(
                        painter = painterResource(id = sticker.drawableRes),
                        contentDescription = sticker.label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(60.dp)
                    )
                }
            }
            if (sticker.isVip) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFF59E0B), Color(0xFFFFD54F))
                            )
                        )
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "VIP",
                        color = Color(0xFF422006),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 8.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

/**
 * Big cream-yellow (#FFF8E1) emoji display shown right inside the room chat area.
 */
@Composable
fun RoomBigEmojiStickerCard(
    sticker: ActiveBigSticker,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFFFF8E1))
            .border(1.5.dp, Color(0xFFFFD54F), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("room_big_emoji_sticker_card")
    ) {
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .testTag("room_big_sticker_close_btn")
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Close big emoji",
                tint = Color(0xFF78716C),
                modifier = Modifier.size(18.dp)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 36.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (sticker.emoji.isNotBlank()) {
                Text(
                    text = sticker.emoji,
                    fontFamily = FontFamily.Default,
                    fontSize = 38.sp,
                    maxLines = 1,
                    softWrap = false
                )
            } else if (sticker.drawableRes != null) {
                Image(
                    painter = painterResource(id = sticker.drawableRes),
                    contentDescription = sticker.label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(46.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${sticker.senderName.ifBlank { "P R Saini" }} ne bheja Ji!",
                    color = Color(0xFF92400E),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = sticker.label,
                    color = Color(0xFF4B5563),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}
