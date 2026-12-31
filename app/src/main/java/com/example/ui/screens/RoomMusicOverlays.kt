package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.audio.RoomMusicController
import com.example.audio.RoomMusicTrack
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val PlaylistEmerald = Color(0xFF17A579)
private val PlaylistSearchBg = Color(0xFF128662)
private val PlayingBlueHighlight = Color(0xFF42DCFF)
private val PlayerDarkGlass = Color(0xEB151921)

/**
 * Exact Music Player Bottom Sheet matching frames 00:02 - 00:12 & 00:37 - 00:41:
 * - Empty state: "Empty Playlist" + white "ADD MUSIC" pill button
 * - Playing state: Marquee track title, Speaker + white volume slider + 100%, tip caption,
 *   centered Prev / Large Circle Play-Pause / Next, and right Playlist icon!
 */
@Composable
fun RoomMusicBottomBar(
    controller: RoomMusicController,
    onDismiss: () -> Unit,
    onOpenPlaylist: () -> Unit,
    onOpenAddMusic: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val track = controller.currentTrack

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .testTag("room_music_bottom_bar"),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            color = PlayerDarkGlass,
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {}
        ) {
            if (controller.playlist.isEmpty() || track == null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 20.dp)
                        .padding(bottom = bottomInset),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Empty Playlist",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onOpenAddMusic,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PureWhite,
                            contentColor = Color(0xFF1F242D)
                        ),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("music_empty_add_btn")
                    ) {
                        Text(
                            text = "ADD MUSIC",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            letterSpacing = 0.6.sp
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .padding(bottom = bottomInset),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Marquee scrolling track title
                    Text(
                        text = track.title,
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        maxLines = 1,
                        modifier = Modifier
                            .fillMaxWidth()
                            .basicMarquee(iterations = Int.MAX_VALUE)
                            .testTag("music_marquee_title")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Volume row: Speaker + Slider + 100%
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Volume",
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                        Slider(
                            value = controller.volumePercent.toFloat(),
                            onValueChange = { controller.setVolume(it.toInt()) },
                            valueRange = 0f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = PureWhite,
                                activeTrackColor = PureWhite,
                                inactiveTrackColor = Color.White.copy(alpha = 0.28f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 6.dp)
                                .testTag("music_volume_slider")
                        )
                        Text(
                            text = "${controller.volumePercent}%",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.width(38.dp)
                        )
                    }

                    Text(
                        text = "Tips: Please adjust the volume for the best vocal effect",
                        color = Color(0xFFA0A8B4),
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Playback Controls Row: Prev | Large Outlined Play/Pause | Next + Playlist icon on right
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.align(Alignment.Center),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(26.dp)
                        ) {
                            IconButton(
                                onClick = { controller.prevTrack() },
                                modifier = Modifier.testTag("music_prev_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipPrevious,
                                    contentDescription = "Previous song",
                                    tint = PureWhite,
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, PureWhite, CircleShape)
                                    .clickable { controller.togglePlayPause() }
                                    .testTag("music_play_pause_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (controller.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (controller.isPlaying) "Pause" else "Play",
                                    tint = PureWhite,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            IconButton(
                                onClick = { controller.nextTrack() },
                                modifier = Modifier.testTag("music_next_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipNext,
                                    contentDescription = "Next song",
                                    tint = PureWhite,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = onOpenPlaylist,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .testTag("music_open_playlist_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                                contentDescription = "Playlist",
                                tint = PureWhite,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Exact Green Playlist Screen matching frames 00:14 - 00:29 & 00:42 - 00:44:
 * - Header: Back + "Playlist (N)" + "Edit"/"Cancel"
 * - Search bar: "Search for songs"
 * - Songs list: Currently playing track highlighted in Cyan-Blue with equalizer bars
 * - Bottom: White "ADD MUSIC" button (or "Select all" + "DELETE (N)" in Edit mode)
 */
@Composable
fun RoomMusicPlaylistScreen(
    controller: RoomMusicController,
    onBack: () -> Unit,
    onOpenAddMusic: () -> Unit
) {
    BackHandler(onBack = onBack)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var searchQuery by remember { mutableStateOf("") }
    var isEditMode by remember { mutableStateOf(false) }
    val selectedIds = remember { mutableStateListOf<String>() }

    val filteredTracks = remember(controller.playlist.toList(), searchQuery) {
        if (searchQuery.isBlank()) controller.playlist.toList()
        else controller.playlist.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.artist.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PlaylistEmerald)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("room_music_playlist_screen")
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topInset + 4.dp, bottom = 6.dp, start = 4.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    if (isEditMode) {
                        isEditMode = false
                        selectedIds.clear()
                    } else {
                        onBack()
                    }
                },
                modifier = Modifier.testTag("playlist_back_btn")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
            }
            Text(
                text = "Playlist (${controller.playlist.size})",
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (isEditMode) "Cancel" else "Edit",
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        isEditMode = !isEditMode
                        if (!isEditMode) selectedIds.clear()
                    }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("playlist_edit_btn")
            )
        }

        // Search Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PlaylistSearchBg)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search",
                tint = PureWhite.copy(alpha = 0.6f),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Search for songs",
                        color = PureWhite.copy(alpha = 0.52f),
                        fontSize = 14.sp
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    textStyle = TextStyle(color = PureWhite, fontSize = 14.sp),
                    cursorBrush = SolidColor(PureWhite),
                    modifier = Modifier.fillMaxWidth().testTag("playlist_search_input")
                )
            }
        }

        // Playlist Items
        if (filteredTracks.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (controller.playlist.isEmpty()) "No songs yet. Tap ADD MUSIC below!" else "No matching songs",
                    color = PureWhite.copy(alpha = 0.78f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                itemsIndexed(filteredTracks, key = { _, item -> item.id }) { _, track ->
                    val realIndex = controller.playlist.indexOfFirst { it.id == track.id }
                    val isCurrent = realIndex == controller.currentIndex && realIndex >= 0
                    val isSelected = track.id in selectedIds
                    val titleColor = if (isCurrent) PlayingBlueHighlight else PureWhite
                    val subColor = if (isCurrent) PlayingBlueHighlight.copy(alpha = 0.9f) else PureWhite.copy(alpha = 0.68f)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (isEditMode) {
                                    if (isSelected) selectedIds.remove(track.id) else selectedIds.add(track.id)
                                } else if (realIndex >= 0) {
                                    controller.playTrack(realIndex)
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isEditMode) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = "Select",
                                    tint = if (isSelected) PureWhite else PureWhite.copy(alpha = 0.75f),
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    color = titleColor,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = if (isCurrent) FontWeight.Black else FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = track.artist,
                                    color = subColor,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isCurrent && !isEditMode) {
                                Spacer(modifier = Modifier.width(10.dp))
                                PlayingEqualizerBars(isPlaying = controller.isPlaying)
                            }
                        }
                    }
                    HorizontalDivider(color = PureWhite.copy(alpha = 0.14f), thickness = 0.6.dp)
                }
            }
        }

        // Bottom Footer
        if (isEditMode) {
            val allSelected = filteredTracks.isNotEmpty() && filteredTracks.all { it.id in selectedIds }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable {
                            if (allSelected) {
                                selectedIds.clear()
                            } else {
                                selectedIds.clear()
                                selectedIds.addAll(filteredTracks.map { it.id })
                            }
                        }
                ) {
                    Icon(
                        imageVector = if (allSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = "Select all",
                        tint = if (allSelected) PlaylistEmerald else Color(0xFF9CA3AF),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Select all", color = Color(0xFF374151), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                Button(
                    onClick = {
                        controller.removeTracks(selectedIds.toSet())
                        selectedIds.clear()
                        isEditMode = false
                    },
                    enabled = selectedIds.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PlaylistEmerald,
                        disabledContainerColor = Color(0xFFD1D5DB),
                        contentColor = PureWhite,
                        disabledContentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier.height(44.dp)
                ) {
                    Text(
                        text = if (selectedIds.isEmpty()) "DELETE" else "DELETE (${selectedIds.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PlaylistEmerald)
                    .padding(horizontal = 28.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = onOpenAddMusic,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PureWhite,
                        contentColor = PlaylistEmerald
                    ),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("playlist_add_music_btn")
                ) {
                    Text(
                        text = "ADD MUSIC",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        letterSpacing = 0.6.sp
                    )
                }
            }
        }
    }
}

/**
 * Exact Green "Add Music" Phone Scanner Screen matching frames 00:45 - 00:50:
 * - Header: Back + "Add Music" + "Rescan"
 * - Search: "Search for songs"
 * - Scanning animation: Phone outline + moving scan laser + "Scanning..."
 * - Scanned tracks list with radio select + bottom white bar ("Select all" + "ADD (N)")
 */
@Composable
fun RoomAddMusicScreen(
    controller: RoomMusicController,
    onBack: () -> Unit,
    onTracksAdded: (List<RoomMusicTrack>) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    var searchQuery by remember { mutableStateOf("") }
    var isScanning by remember { mutableStateOf(true) }
    val scannedTracks = remember { mutableStateListOf<RoomMusicTrack>() }
    val selectedIds = remember { mutableStateListOf<String>() }

    val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    fun runPhoneScan() {
        scope.launch {
            isScanning = true
            delay(950L)
            val result = controller.scanPhoneAudioTracks()
            scannedTracks.clear()
            scannedTracks.addAll(result)
            isScanning = false
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        runPhoneScan()
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val picked = controller.tracksFromPickedUris(uris)
                if (picked.isNotEmpty()) {
                    picked.forEach { t ->
                        if (scannedTracks.none { it.id == t.id }) scannedTracks.add(0, t)
                        if (t.id !in selectedIds) selectedIds.add(t.id)
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(context, audioPermission) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            runPhoneScan()
        } else {
            permLauncher.launch(audioPermission)
        }
    }

    val filtered = remember(scannedTracks.toList(), searchQuery) {
        if (searchQuery.isBlank()) scannedTracks.toList()
        else scannedTracks.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.artist.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PlaylistEmerald)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("room_add_music_screen")
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topInset + 4.dp, bottom = 6.dp, start = 4.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("add_music_back_btn")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
            }
            Text(
                text = "Add Music",
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { filePickerLauncher.launch(arrayOf("audio/*")) },
                modifier = Modifier.testTag("add_music_browse_btn")
            ) {
                Icon(Icons.Rounded.AudioFile, contentDescription = "Pick Audio File", tint = PureWhite)
            }
            Text(
                text = "Rescan",
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        val granted = ContextCompat.checkSelfPermission(context, audioPermission) == PackageManager.PERMISSION_GRANTED
                        if (granted) runPhoneScan() else permLauncher.launch(audioPermission)
                    }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("add_music_rescan_btn")
            )
        }

        // Search Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PlaylistSearchBg)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search",
                tint = PureWhite.copy(alpha = 0.6f),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Search for songs",
                        color = PureWhite.copy(alpha = 0.52f),
                        fontSize = 14.sp
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    textStyle = TextStyle(color = PureWhite, fontSize = 14.sp),
                    cursorBrush = SolidColor(PureWhite),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Center Content: Scanning Animation OR Scanned Songs List
        if (isScanning) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                PhoneScanningAnimation()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                itemsIndexed(filtered, key = { _, item -> item.id }) { _, track ->
                    val isSelected = track.id in selectedIds
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (isSelected) selectedIds.remove(track.id) else selectedIds.add(track.id)
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = "Select track",
                                tint = if (isSelected) PureWhite else PureWhite.copy(alpha = 0.72f),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = track.artist,
                                    color = PureWhite.copy(alpha = 0.68f),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = PureWhite.copy(alpha = 0.14f), thickness = 0.6.dp)
                }
            }
        }

        // Bottom White Bar: Select all + ADD
        val allSelected = filtered.isNotEmpty() && filtered.all { it.id in selectedIds }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhite)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable {
                        if (allSelected) {
                            selectedIds.clear()
                        } else {
                            selectedIds.clear()
                            selectedIds.addAll(filtered.map { it.id })
                        }
                    }
            ) {
                Icon(
                    imageVector = if (allSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = "Select all",
                    tint = if (allSelected) PlaylistEmerald else Color(0xFF9CA3AF),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Select all", color = Color(0xFF374151), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            Button(
                onClick = {
                    val chosen = scannedTracks.filter { it.id in selectedIds }
                    controller.addTracks(chosen)
                    if (!controller.isPlaying && controller.playlist.isNotEmpty()) {
                        controller.playTrack(0)
                    }
                    onTracksAdded(chosen)
                },
                enabled = selectedIds.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PlaylistEmerald,
                    disabledContainerColor = Color(0xFF9FE0C9),
                    contentColor = PureWhite,
                    disabledContentColor = PureWhite
                ),
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier
                    .height(44.dp)
                    .testTag("add_music_confirm_btn")
            ) {
                Text(
                    text = if (selectedIds.isEmpty()) "ADD" else "ADD (${selectedIds.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )
            }
        }
    }
}

@Composable
private fun PlayingEqualizerBars(isPlaying: Boolean) {
    val inf = rememberInfiniteTransition(label = "eq_bars")
    val p1 by inf.animateFloat(0.25f, 1f, infiniteRepeatable(tween(340, easing = LinearEasing), RepeatMode.Reverse), label = "b1")
    val p2 by inf.animateFloat(0.95f, 0.3f, infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse), label = "b2")
    val p3 by inf.animateFloat(0.35f, 0.85f, infiniteRepeatable(tween(380, easing = LinearEasing), RepeatMode.Reverse), label = "b3")

    Canvas(modifier = Modifier.size(width = 18.dp, height = 16.dp)) {
        val barW = size.width / 5f
        val h1 = if (isPlaying) size.height * p1 else size.height * 0.4f
        val h2 = if (isPlaying) size.height * p2 else size.height * 0.7f
        val h3 = if (isPlaying) size.height * p3 else size.height * 0.5f
        drawRoundRect(PlayingBlueHighlight, Offset(0f, size.height - h1), Size(barW, h1), CornerRadius(2f, 2f))
        drawRoundRect(PlayingBlueHighlight, Offset(barW * 2f, size.height - h2), Size(barW, h2), CornerRadius(2f, 2f))
        drawRoundRect(PlayingBlueHighlight, Offset(barW * 4f, size.height - h3), Size(barW, h3), CornerRadius(2f, 2f))
    }
}

@Composable
private fun PhoneScanningAnimation() {
    val inf = rememberInfiniteTransition(label = "phone_scan")
    val scanFrac by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Reverse),
        label = "scan_line"
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(modifier = Modifier.size(width = 92.dp, height = 88.dp)) {
            val w = size.width
            val h = size.height
            val phoneW = w * 0.48f
            val phoneH = h * 0.84f
            val left = (w - phoneW) * 0.5f
            val top = (h - phoneH) * 0.5f

            // Phone outline
            drawRoundRect(
                color = PureWhite.copy(alpha = 0.85f),
                topLeft = Offset(left, top),
                size = Size(phoneW, phoneH),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(width = 3.5f)
            )
            // Home dot
            drawCircle(PureWhite.copy(alpha = 0.8f), radius = 2.6f, center = Offset(w * 0.5f, top + phoneH - 7f))

            // Horizontal laser scan bar sweeping up and down
            val ly = top + phoneH * 0.14f + scanFrac * (phoneH * 0.72f)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, PureWhite.copy(alpha = 0.65f), PureWhite),
                    startY = ly - 16f,
                    endY = ly
                ),
                topLeft = Offset(left * 0.4f, ly - 16f),
                size = Size(w - left * 0.8f, 16f)
            )
            drawLine(
                color = PureWhite,
                start = Offset(w * 0.08f, ly),
                end = Offset(w * 0.92f, ly),
                strokeWidth = 3.5f
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Scanning...",
            color = PureWhite,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}
