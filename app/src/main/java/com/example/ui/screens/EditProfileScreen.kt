package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily
import java.util.Locale

private val EditYellow = Color(0xFFFFD600)
private val EditTextDark = Color(0xFF1F2430)
private val EditTextMuted = Color(0xFF8C919C)
private val EditDivider = Color(0xFFF3F4F6)
private val EditOrangeAccent = Color(0xFFF59E0B)
private val EditPickerBlue = Color(0xFF38BDF8)

private enum class EditSubPage {
    NONE,
    BIO,
    NICKNAME,
    HOMETOWN,
    LABELS
}

@Composable
fun EditProfileScreen(
    isHindi: Boolean,
    initialProfile: UserProfileData,
    onBack: () -> Unit,
    onSaved: (UserProfileData) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val fontFamily = brandFontFamily(isHindi)

    var draftBio by remember(initialProfile) { mutableStateOf(initialProfile.bio) }
    var draftNickname by remember(initialProfile) { mutableStateOf(initialProfile.nickname) }
    var draftBirthday by remember(initialProfile) { mutableStateOf(initialProfile.birthday) }
    var draftGender by remember(initialProfile) { mutableStateOf(initialProfile.gender) }
    var draftHometown by remember(initialProfile) { mutableStateOf(initialProfile.hometown) }
    var draftAvatarRes by remember(initialProfile) { mutableIntStateOf(initialProfile.avatarRes) }
    var draftAvatarPath by remember(initialProfile) { mutableStateOf(initialProfile.avatarPath) }
    var syncAvatarToPost by remember(initialProfile) { mutableStateOf(initialProfile.syncAvatarToPost) }
    val draftAlbum = remember(initialProfile) {
        mutableStateListOf<String>().apply { addAll(initialProfile.albumPaths) }
    }
    val draftLabels = remember(initialProfile) {
        mutableStateListOf<String>().apply { addAll(initialProfile.labels) }
    }

    var subPage by remember { mutableStateOf(EditSubPage.NONE) }
    var showAvatarSheet by remember { mutableStateOf(false) }
    var showPresetGalleryDialog by remember { mutableStateOf(false) }
    var showBirthdayDialog by remember { mutableStateOf(false) }
    var showGenderDialog by remember { mutableStateOf(false) }
    var selectedAlbumIndexForManage by remember { mutableStateOf<Int?>(null) }

    // Zero-permission Photo Picker for Avatar DP
    val avatarPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = UserProfileStore.copyUriToInternalStorage(context, uri, prefix = "avatar")
            if (savedPath != null) {
                draftAvatarPath = savedPath
            }
        }
    }

    // Zero-permission Photo Picker for Album (up to 9 photos)
    val albumPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && draftAlbum.size < 9) {
            val savedPath = UserProfileStore.copyUriToInternalStorage(context, uri, prefix = "album")
            if (savedPath != null) {
                draftAlbum.add(savedPath)
            }
        }
    }

    BackHandler(enabled = true) {
        when {
            showAvatarSheet -> showAvatarSheet = false
            showPresetGalleryDialog -> showPresetGalleryDialog = false
            showBirthdayDialog -> showBirthdayDialog = false
            showGenderDialog -> showGenderDialog = false
            selectedAlbumIndexForManage != null -> selectedAlbumIndexForManage = null
            subPage != EditSubPage.NONE -> subPage = EditSubPage.NONE
            else -> onBack()
        }
    }

    fun saveAll() {
        val avatarChanged = (draftAvatarPath != initialProfile.avatarPath) || (draftAvatarRes != initialProfile.avatarRes)
        val nextPosts = if (syncAvatarToPost && avatarChanged) {
            val newPost = UserPostItem(
                id = System.currentTimeMillis(),
                text = "",
                timestampLabel = "Just now",
                imagePath = draftAvatarPath ?: "res:$draftAvatarRes"
            )
            listOf(newPost) + initialProfile.posts
        } else {
            initialProfile.posts
        }
        val updated = initialProfile.copy(
            nickname = draftNickname.trim().ifBlank { "P R Saini" },
            bio = draftBio.trim(),
            birthday = draftBirthday.ifBlank { "2000-01-01" },
            gender = draftGender.ifBlank { "Male" },
            hometown = draftHometown.trim(),
            avatarRes = draftAvatarRes,
            avatarPath = draftAvatarPath,
            albumPaths = draftAlbum.toList().take(9),
            labels = draftLabels.toList(),
            syncAvatarToPost = syncAvatarToPost,
            posts = nextPosts
        )
        UserProfileStore.save(context, updated)
        onSaved(updated)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .zIndex(95f)
            .testTag("edit_profile_full_screen")
    ) {
        when (subPage) {
            EditSubPage.NICKNAME -> {
                SingleTextEditPage(
                    title = if (isHindi) "उपनाम (Nickname)" else "Nickname",
                    initialValue = draftNickname,
                    placeholder = if (isHindi) "अपना नाम लिखें" else "Enter your nickname",
                    maxChars = 35,
                    topInset = topInset,
                    testTag = "edit_nickname_input",
                    onBack = { subPage = EditSubPage.NONE },
                    onSave = { value ->
                        if (value.isNotBlank()) draftNickname = value.trim()
                        subPage = EditSubPage.NONE
                    }
                )
            }
            EditSubPage.HOMETOWN -> {
                SingleTextEditPage(
                    title = if (isHindi) "गृहनगर (Hometown)" else "Hometown",
                    initialValue = draftHometown,
                    placeholder = if (isHindi) "अपना शहर लिखें" else "Enter your hometown",
                    maxChars = 28,
                    topInset = topInset,
                    testTag = "edit_hometown_input",
                    onBack = { subPage = EditSubPage.NONE },
                    onSave = { value ->
                        draftHometown = value.trim()
                        subPage = EditSubPage.NONE
                    }
                )
            }
            EditSubPage.BIO -> {
                SingleTextEditPage(
                    title = if (isHindi) "बायो (Bio)" else "Bio",
                    initialValue = draftBio,
                    placeholder = if (isHindi) "अपने बारे में कुछ लिखें..." else "Write something about yourself...",
                    maxChars = 140,
                    singleLine = false,
                    topInset = topInset,
                    testTag = "edit_bio_input",
                    onBack = { subPage = EditSubPage.NONE },
                    onSave = { value ->
                        draftBio = value.trim()
                        subPage = EditSubPage.NONE
                    }
                )
            }
            EditSubPage.LABELS -> {
                LabelsPickerPage(
                    initialLabels = draftLabels.toList(),
                    topInset = topInset,
                    onBack = { subPage = EditSubPage.NONE },
                    onConfirm = { picked ->
                        draftLabels.clear()
                        draftLabels.addAll(picked)
                        subPage = EditSubPage.NONE
                    }
                )
            }
            EditSubPage.NONE -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                ) {
                    // Top Bar: <- Edit Profile [OK]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = topInset + 6.dp, bottom = 6.dp, start = 4.dp, end = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("edit_profile_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = EditTextDark
                            )
                        }
                        Text(
                            text = "Edit Profile",
                            color = EditTextDark,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50.dp))
                                .background(EditYellow)
                                .clickable { saveAll() }
                                .padding(horizontal = 20.dp, vertical = 7.dp)
                                .testTag("edit_profile_ok_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "OK",
                                color = EditTextDark,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }
                    }

                    HorizontalDivider(color = EditDivider, thickness = 1.dp)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = 24.dp)
                    ) {
                        // Photos Section (0/9)
                        Text(
                            text = "Hold and drag the picture you want to sort (${draftAlbum.size}/9)",
                            color = EditTextMuted,
                            fontFamily = fontFamily,
                            fontSize = 12.5.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )

                        // 3x3 Photo Grid (shows uploaded photos + '+' add tile)
                        val totalTiles = (draftAlbum.size + if (draftAlbum.size < 9) 1 else 0).coerceAtLeast(1)
                        val rows = (totalTiles + 2) / 3
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (r in 0 until rows) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    for (c in 0 until 3) {
                                        val idx = r * 3 + c
                                        if (idx < draftAlbum.size) {
                                            val photoPath = draftAlbum[idx]
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFFE5E7EB))
                                                    .clickable { selectedAlbumIndexForManage = idx }
                                                    .testTag("edit_album_photo_$idx")
                                            ) {
                                                ProfileImage(
                                                    path = photoPath,
                                                    fallbackRes = draftAvatarRes,
                                                    contentDescription = "Album photo ${idx + 1}",
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                                if (idx == 0) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.BottomStart)
                                                            .padding(4.dp)
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(Color.Black.copy(alpha = 0.55f))
                                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                                    ) {
                                                        Text("Cover", color = PureWhite, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .size(48.dp)
                                                        .clickable { draftAlbum.removeAt(idx) }
                                                        .padding(4.dp)
                                                        .testTag("edit_album_remove_$idx"),
                                                    contentAlignment = Alignment.TopEnd
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(22.dp)
                                                            .clip(CircleShape)
                                                            .background(Color.Black.copy(alpha = 0.62f)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Close,
                                                            contentDescription = "Remove photo",
                                                            tint = PureWhite,
                                                            modifier = Modifier.size(13.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        } else if (idx == draftAlbum.size && draftAlbum.size < 9) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFFF3F4F6))
                                                    .clickable {
                                                        albumPickerLauncher.launch(
                                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                        )
                                                    }
                                                    .testTag("edit_album_add_btn"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Add,
                                                    contentDescription = "Add photo",
                                                    tint = Color(0xFF9CA3AF),
                                                    modifier = Modifier.size(36.dp)
                                                )
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }

                        // Sync checkbox row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { syncAvatarToPost = !syncAvatarToPost }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(if (syncAvatarToPost) EditYellow else Color.Transparent)
                                    .border(
                                        width = 1.5.dp,
                                        color = if (syncAvatarToPost) EditYellow else Color(0xFFCBD5E1),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (syncAvatarToPost) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = PureWhite,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Automatically synchronize profile photo to post",
                                color = Color(0xFF6B7280),
                                fontFamily = fontFamily,
                                fontSize = 12.5.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .background(Color(0xFFF5F6F8))
                        )

                        // Bio Row
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { subPage = EditSubPage.BIO }
                                .padding(horizontal = 16.dp, vertical = 16.dp)
                                .testTag("edit_row_bio")
                        ) {
                            Text(
                                text = "Bio",
                                color = EditTextDark,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp
                            )
                            if (draftBio.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = draftBio,
                                    color = EditTextMuted,
                                    fontFamily = fontFamily,
                                    fontSize = 13.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        HorizontalDivider(color = EditDivider, thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

                        // Avatar Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAvatarSheet = true }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("edit_row_avatar"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Avatar",
                                color = EditTextDark,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                modifier = Modifier.weight(1f)
                            )
                            ProfileImage(
                                path = draftAvatarPath,
                                fallbackRes = draftAvatarRes,
                                contentDescription = "Current avatar",
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, Color(0xFFE5E7EB), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = EditTextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        HorizontalDivider(color = EditDivider, thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

                        // Nickname Row
                        EditProfileNavRow(
                            label = "Nickname",
                            value = draftNickname,
                            testTag = "edit_row_nickname",
                            onClick = { subPage = EditSubPage.NICKNAME }
                        )
                        HorizontalDivider(color = EditDivider, thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

                        // Birthday Row
                        EditProfileNavRow(
                            label = "Birthday",
                            value = draftBirthday,
                            testTag = "edit_row_birthday",
                            onClick = { showBirthdayDialog = true }
                        )
                        HorizontalDivider(color = EditDivider, thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

                        // Gender Row
                        EditProfileNavRow(
                            label = "Gender",
                            value = draftGender,
                            testTag = "edit_row_gender",
                            onClick = { showGenderDialog = true }
                        )
                        HorizontalDivider(color = EditDivider, thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

                        // Hometown Row
                        EditProfileNavRow(
                            label = "Hometown",
                            value = draftHometown,
                            testTag = "edit_row_hometown",
                            onClick = { subPage = EditSubPage.HOMETOWN }
                        )
                        HorizontalDivider(color = EditDivider, thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

                        // Labels Row
                        val labelsSummary = when {
                            draftLabels.isEmpty() -> ""
                            draftLabels.size <= 2 -> draftLabels.joinToString(", ")
                            else -> "${draftLabels.take(2).joinToString(", ")} +${draftLabels.size - 2}"
                        }
                        EditProfileNavRow(
                            label = "Labels",
                            value = labelsSummary,
                            testTag = "edit_row_labels",
                            onClick = { subPage = EditSubPage.LABELS }
                        )
                    }
                }
            }
        }

        // Bottom Sheet for Avatar Upload ("Please upload real pictures" / Choose From Library / Choose Preset Avatar)
        if (showAvatarSheet) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable { showAvatarSheet = false },
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
                    color = PureWhite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .clickable(enabled = false) {}
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Please upload real pictures",
                            color = EditOrangeAccent,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                        )
                        HorizontalDivider(color = EditDivider, thickness = 1.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clickable {
                                    showAvatarSheet = false
                                    avatarPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .padding(horizontal = 18.dp)
                                .testTag("avatar_pick_library_btn"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = EditTextDark, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Choose From Library",
                                color = EditTextDark,
                                fontFamily = PoppinsFontFamily,
                                fontSize = 15.sp
                            )
                        }
                        HorizontalDivider(color = EditDivider, thickness = 1.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clickable {
                                    showAvatarSheet = false
                                    showPresetGalleryDialog = true
                                }
                                .padding(horizontal = 18.dp)
                                .testTag("avatar_pick_preset_btn"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Choose From Club Gallery",
                                color = EditTextDark,
                                fontFamily = PoppinsFontFamily,
                                fontSize = 15.sp
                            )
                        }
                        HorizontalDivider(color = Color(0xFFF3F4F6), thickness = 6.dp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clickable { showAvatarSheet = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Cancel",
                                color = EditTextMuted,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }

    // Club Gallery Presets Dialog (lets user pick DP even without photos in emulator)
    if (showPresetGalleryDialog) {
        AlertDialog(
            onDismissRequest = { showPresetGalleryDialog = false },
            containerColor = PureWhite,
            shape = RoundedCornerShape(16.dp),
            title = {
                Text(
                    text = "Choose Avatar",
                    color = EditTextDark,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    PROFILE_PRESET_AVATARS.forEachIndexed { idx, resId ->
                        val isSelected = draftAvatarPath == null && draftAvatarRes == resId
                        ProfileImage(
                            path = null,
                            fallbackRes = resId,
                            contentDescription = "Avatar preset ${idx + 1}",
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) EditYellow else Color(0xFFD1D5DB),
                                    shape = CircleShape
                                )
                                .clickable {
                                    draftAvatarRes = resId
                                    draftAvatarPath = null
                                    showPresetGalleryDialog = false
                                }
                                .testTag("avatar_preset_$idx")
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPresetGalleryDialog = false }) {
                    Text("CANCEL", color = EditTextMuted, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Album Photo Manage Dialog (Reorder / Set as Cover / Remove)
    selectedAlbumIndexForManage?.let { idx ->
        if (idx in draftAlbum.indices) {
            AlertDialog(
                onDismissRequest = { selectedAlbumIndexForManage = null },
                containerColor = PureWhite,
                shape = RoundedCornerShape(16.dp),
                title = {
                    Text("Photo ${idx + 1}", color = EditTextDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (idx > 0) {
                            TextButton(onClick = {
                                val item = draftAlbum.removeAt(idx)
                                draftAlbum.add(0, item)
                                selectedAlbumIndexForManage = null
                            }) {
                                Text("Move to Cover (First)", color = EditTextDark, fontWeight = FontWeight.Bold)
                            }
                            TextButton(onClick = {
                                val item = draftAlbum.removeAt(idx)
                                draftAlbum.add(idx - 1, item)
                                selectedAlbumIndexForManage = null
                            }) {
                                Text("Move Left", color = EditTextDark, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (idx < draftAlbum.lastIndex) {
                            TextButton(onClick = {
                                val item = draftAlbum.removeAt(idx)
                                draftAlbum.add(idx + 1, item)
                                selectedAlbumIndexForManage = null
                            }) {
                                Text("Move Right", color = EditTextDark, fontWeight = FontWeight.Bold)
                            }
                        }
                        TextButton(onClick = {
                            draftAlbum.removeAt(idx)
                            selectedAlbumIndexForManage = null
                        }) {
                            Text("Remove Photo", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { selectedAlbumIndexForManage = null }) {
                        Text("CLOSE", color = EditTextMuted)
                    }
                }
            )
        }
    }

    // Birthday Picker Dialog (3-column Day / Month / Year matching video 00:34)
    if (showBirthdayDialog) {
        BirthdayPickerDialog(
            initialDate = draftBirthday,
            onDismiss = { showBirthdayDialog = false },
            onConfirm = { formatted ->
                draftBirthday = formatted
                showBirthdayDialog = false
            }
        )
    }

    // Gender Dialog (Female / Male radio matching video 00:36)
    if (showGenderDialog) {
        AlertDialog(
            onDismissRequest = { showGenderDialog = false },
            containerColor = PureWhite,
            shape = RoundedCornerShape(10.dp),
            title = {
                Text(
                    text = "Gender",
                    color = EditTextDark,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Female", "Male").forEach { option ->
                        val selected = draftGender.equals(option, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clickable {
                                    draftGender = option
                                    showGenderDialog = false
                                }
                                .testTag("gender_option_${option.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) EditYellow else Color.Transparent)
                                    .border(
                                        width = 1.5.dp,
                                        color = if (selected) EditYellow else Color(0xFFD1D5DB),
                                        shape = CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = option,
                                color = EditTextDark,
                                fontFamily = PoppinsFontFamily,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGenderDialog = false }) {
                    Text("CANCEL", color = EditTextDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun EditProfileNavRow(
    label: String,
    value: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = EditTextDark,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.5.sp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            color = EditTextMuted,
            fontFamily = PoppinsFontFamily,
            fontSize = 13.5.sp,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = EditTextMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SingleTextEditPage(
    title: String,
    initialValue: String,
    placeholder: String,
    maxChars: Int,
    topInset: androidx.compose.ui.unit.Dp,
    testTag: String,
    singleLine: Boolean = true,
    onBack: () -> Unit,
    onSave: (String) -> Unit
) {
    var text by remember(initialValue) { mutableStateOf(initialValue) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topInset + 6.dp, bottom = 6.dp, start = 4.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = EditTextDark)
            }
            Text(
                text = title,
                color = EditTextDark,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { onSave(text) },
                modifier = Modifier.testTag("${testTag}_confirm")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = "Save", tint = EditTextDark)
            }
        }
        HorizontalDivider(color = EditDivider, thickness = 1.dp)

        OutlinedTextField(
            value = text,
            onValueChange = { if (it.length <= maxChars) text = it },
            placeholder = { Text(placeholder, color = Color(0xFFB0B6C2)) },
            singleLine = singleLine,
            minLines = if (singleLine) 1 else 3,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EditYellow,
                unfocusedBorderColor = EditDivider,
                focusedTextColor = EditTextDark,
                unfocusedTextColor = EditTextDark,
                cursorColor = EditYellow
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag(testTag)
        )
        Text(
            text = "${text.length}/$maxChars",
            color = Color(0xFF38BDF8),
            fontFamily = PoppinsFontFamily,
            fontSize = 12.sp,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LabelsPickerPage(
    initialLabels: List<String>,
    topInset: androidx.compose.ui.unit.Dp,
    onBack: () -> Unit,
    onConfirm: (List<String>) -> Unit
) {
    val selected = remember(initialLabels) {
        mutableStateListOf<String>().apply { addAll(initialLabels) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topInset + 6.dp, bottom = 6.dp, start = 4.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = EditTextDark)
            }
            Text(
                text = "Labels",
                color = EditTextDark,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50.dp))
                    .background(EditYellow)
                    .clickable { onConfirm(selected.toList()) }
                    .padding(horizontal = 20.dp, vertical = 7.dp)
                    .testTag("labels_ok_btn"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "OK",
                    color = EditTextDark,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )
            }
        }
        HorizontalDivider(color = EditDivider, thickness = 1.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            LabelSectionBlock("About me", PROFILE_LABEL_ABOUT_ME, selected)
            LabelSectionBlock("My thing", PROFILE_LABEL_MY_THING, selected)
            LabelSectionBlock("Invite me", PROFILE_LABEL_INVITE_ME, selected)
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LabelSectionBlock(
    title: String,
    items: List<String>,
    selected: androidx.compose.runtime.snapshots.SnapshotStateList<String>
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            color = EditTextMuted,
            fontFamily = PoppinsFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEach { label ->
                val isSelected = label in selected
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(if (isSelected) EditYellow else Color(0xFFF3F4F6))
                        .border(
                            width = 1.dp,
                            color = if (isSelected) EditYellow else Color(0xFFE5E7EB),
                            shape = RoundedCornerShape(50.dp)
                        )
                        .clickable {
                            if (isSelected) selected.remove(label) else selected.add(label)
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) EditTextDark else Color(0xFF374151),
                        fontFamily = PoppinsFontFamily,
                        fontSize = 12.5.sp,
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun BirthdayPickerDialog(
    initialDate: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val parts = initialDate.split("-")
    val initYear = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(1950, 2015) ?: 2000
    val initMonth = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 12) ?: 1
    val initDay = parts.getOrNull(2)?.toIntOrNull()?.coerceIn(1, 31) ?: 1

    val days = remember { (1..31).toList() }
    val months = remember { listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec") }
    val years = remember { (1950..2015).toList() }

    var selectedDay by remember { mutableIntStateOf(initDay) }
    var selectedMonth by remember { mutableIntStateOf(initMonth) }
    var selectedYear by remember { mutableIntStateOf(initYear) }

    val dayState = rememberLazyListState()
    val monthState = rememberLazyListState()
    val yearState = rememberLazyListState()

    LaunchedEffect(Unit) {
        dayState.scrollToItem((initDay - 2).coerceAtLeast(0))
        monthState.scrollToItem((initMonth - 2).coerceAtLeast(0))
        yearState.scrollToItem((initYear - 1950 - 1).coerceAtLeast(0))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        shape = RoundedCornerShape(12.dp),
        text = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                WheelColumn(
                    items = days.map { String.format(Locale.US, "%02d", it) },
                    selectedIndex = selectedDay - 1,
                    listState = dayState,
                    onSelect = { selectedDay = it + 1 },
                    modifier = Modifier.weight(1f)
                )
                WheelColumn(
                    items = months,
                    selectedIndex = selectedMonth - 1,
                    listState = monthState,
                    onSelect = { selectedMonth = it + 1 },
                    modifier = Modifier.weight(1f)
                )
                WheelColumn(
                    items = years.map { it.toString() },
                    selectedIndex = (selectedYear - 1950).coerceIn(0, years.lastIndex),
                    listState = yearState,
                    onSelect = { selectedYear = years[it] },
                    modifier = Modifier.weight(1f)
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = EditTextDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val safeDay = selectedDay.coerceIn(1, 28.takeIf { selectedMonth == 2 } ?: 31)
                    onConfirm(String.format(Locale.US, "%04d-%02d-%02d", selectedYear, selectedMonth, safeDay))
                },
                modifier = Modifier.testTag("birthday_confirm_btn")
            ) {
                Text("CONFIRM", color = EditTextDark, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun WheelColumn(
    items: List<String>,
    selectedIndex: Int,
    listState: androidx.compose.foundation.lazy.LazyListState,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        state = listState,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.height(150.dp)
    ) {
        itemsIndexed(items) { idx, label ->
            val isSelected = idx == selectedIndex
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(idx) }
                    .padding(vertical = 8.dp)
            ) {
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(1.5.dp)
                            .background(EditPickerBlue)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Text(
                    text = label,
                    color = if (isSelected) EditTextDark else Color(0xFF9CA3AF),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                    fontSize = if (isSelected) 16.sp else 14.sp
                )
                if (isSelected) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(1.5.dp)
                            .background(EditPickerBlue)
                    )
                }
            }
        }
    }
}
