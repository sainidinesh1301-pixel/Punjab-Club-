package com.example.ui.screens

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class ClubPostEntry(
    val id: Long,
    val authorUserId: String,
    val authorName: String,
    val authorAvatarPath: String? = null,
    val authorAvatarRes: Int,
    val caption: String,
    val imagePath: String? = null,
    val isVideo: Boolean = false,
    val timestampLabel: String = "Just now",
    val likes: Int = 0,
    val isLiked: Boolean = false,
    val comments: List<UserPostComment> = emptyList()
)

data class ClubMemberIdentity(
    val userId: String,
    val name: String,
    val avatarPath: String? = null,
    val avatarRes: Int
)

/**
 * Centralized persisted multi-ID Post store for Khoj -> Post feed and per-ID Profile isolation.
 * - `observe(context)`: returns all posts across all IDs for the Khoj "Post" feed.
 * - `postsForUser(posts, userId)`: strictly filters posts belonging ONLY to that userId.
 */
object ClubPostsStore {
    private const val PREF_NAME = "punjab_club_feed_posts_prefs"
    private const val KEY_POSTS_JSON = "club_feed_posts_json"
    private const val KEY_SEEDED = "club_feed_posts_seeded_v1"
    private const val KEY_FRIEND_IDS_JSON = "club_friend_ids_json_v1"

    val DEFAULT_FRIEND_IDS = setOf("509834", "648219", "418902", "394511")

    private val _postsFlow = MutableStateFlow<List<ClubPostEntry>>(emptyList())
    private val _friendIdsFlow = MutableStateFlow(DEFAULT_FRIEND_IDS)
    @Volatile
    private var initialized = false

    fun observe(context: Context): StateFlow<List<ClubPostEntry>> {
        ensureLoaded(context.applicationContext)
        return _postsFlow.asStateFlow()
    }

    fun observeFriendIds(context: Context): StateFlow<Set<String>> {
        ensureLoaded(context.applicationContext)
        return _friendIdsFlow.asStateFlow()
    }

    fun toggleFriend(context: Context, userId: String): Boolean {
        val cleanId = userId.trim()
        if (cleanId.isEmpty()) return false
        ensureLoaded(context.applicationContext)
        val current = _friendIdsFlow.value
        val nowFriend = cleanId !in current
        val next = if (nowFriend) current + cleanId else current - cleanId
        val prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_FRIEND_IDS_JSON, JSONArray(next.toList()).toString()).apply()
        _friendIdsFlow.value = next
        return nowFriend
    }

    private fun seedInitialPosts(currentProfile: UserProfileData): List<ClubPostEntry> {
        val selfId = currentProfile.userId.ifBlank { OWNER_USER_ID }
        val selfName = currentProfile.nickname.ifBlank { "P R Saini" }
        return listOf(
            ClubPostEntry(
                id = 900006L,
                authorUserId = selfId,
                authorName = selfName,
                authorAvatarPath = currentProfile.avatarPath,
                authorAvatarRes = currentProfile.avatarRes,
                caption = "Punjab Club Owner Room live tonight! Sabhi dost judna",
                imagePath = "res:${R.drawable.img_punjab_club_sher_hero}",
                timestampLabel = "Just now",
                likes = 128,
                isLiked = false
            ),
            ClubPostEntry(
                id = 900005L,
                authorUserId = "712041",
                authorName = "Khwaish",
                authorAvatarRes = R.drawable.img_khwaish_avatar_1797768513415,
                caption = "Holi Mein Holi Mein... Dance reel!",
                imagePath = "res:${R.drawable.img_khwaish_holi_dance_1797768514090}",
                isVideo = true,
                timestampLabel = "2h ago",
                likes = 360,
                isLiked = false
            ),
            ClubPostEntry(
                id = 900004L,
                authorUserId = "903612",
                authorName = "Simran",
                authorAvatarRes = R.drawable.img_clay_luna_avatar_1797745380585,
                caption = "Amritsar Golden Temple morning darshan",
                imagePath = "res:${R.drawable.img_golden_temple}",
                timestampLabel = "5h ago",
                likes = 94,
                isLiked = false
            ),
            ClubPostEntry(
                id = 900003L,
                authorUserId = "648219",
                authorName = "Anjali Verma",
                authorAvatarRes = R.drawable.family_radhe_krishna_avatar_1798135342608,
                caption = "Radhe Krishna • Punjab Club Family room me swagat hai!",
                imagePath = "res:${R.drawable.family_radhe_krishna_avatar_1798135342608}",
                timestampLabel = "1d ago",
                likes = 72,
                isLiked = false
            ),
            ClubPostEntry(
                id = 900002L,
                authorUserId = "509834",
                authorName = "Aman Gill",
                authorAvatarRes = R.drawable.img_player_avatar_1797738287552,
                caption = "Ludo Championship table ready hai — aaj kaun jeetega?",
                imagePath = "res:${R.drawable.img_opponent_tiger_1797738288025}",
                timestampLabel = "1d ago",
                likes = 54,
                isLiked = false
            ),
            ClubPostEntry(
                id = 900001L,
                authorUserId = "418902",
                authorName = "Rishi",
                authorAvatarRes = R.drawable.img_opponent_fox_1797738286452,
                caption = "Party Room Seat #1 vibe!",
                imagePath = "res:${R.drawable.img_opponent_fox_1797738286452}",
                timestampLabel = "2d ago",
                likes = 41,
                isLiked = false
            )
        )
    }

    @Synchronized
    private fun ensureLoaded(context: Context) {
        if (initialized) return
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val profile = UserProfileStore.load(appCtx)

        val list = if (!prefs.getBoolean(KEY_SEEDED, false)) {
            val seeded = seedInitialPosts(profile)
            savePosts(appCtx, seeded)
            prefs.edit().putBoolean(KEY_SEEDED, true).apply()
            seeded
        } else {
            decodePosts(prefs.getString(KEY_POSTS_JSON, null))
        }
        val rawFriends = prefs.getString(KEY_FRIEND_IDS_JSON, null)
        if (!rawFriends.isNullOrBlank()) {
            runCatching {
                val arr = JSONArray(rawFriends)
                _friendIdsFlow.value = List(arr.length()) { idx -> arr.optString(idx) }
                    .filter { it.isNotBlank() }
                    .toSet()
            }
        } else {
            _friendIdsFlow.value = DEFAULT_FRIEND_IDS
        }
        _postsFlow.value = list
        initialized = true
    }

    fun postsForUser(posts: List<ClubPostEntry>, userId: String): List<ClubPostEntry> {
        val cleanId = userId.trim()
        if (cleanId.isEmpty()) return emptyList()
        return posts.filter { it.authorUserId.trim() == cleanId }
    }

    fun addPost(
        context: Context,
        authorUserId: String,
        authorName: String,
        authorAvatarPath: String?,
        authorAvatarRes: Int,
        caption: String,
        imagePath: String?
    ) {
        val cleanCaption = caption.trim()
        val cleanImage = imagePath?.trim()?.takeIf { it.isNotEmpty() }
        if (cleanCaption.isEmpty() && cleanImage == null) return
        ensureLoaded(context.applicationContext)
        val entry = ClubPostEntry(
            id = System.currentTimeMillis(),
            authorUserId = authorUserId.trim().ifBlank { OWNER_USER_ID },
            authorName = authorName.trim().ifBlank { "Punjab Player" },
            authorAvatarPath = authorAvatarPath,
            authorAvatarRes = authorAvatarRes.takeIf { it > 0 } ?: R.drawable.img_player_avatar_1797738287552,
            caption = cleanCaption,
            imagePath = cleanImage,
            timestampLabel = "Just now",
            likes = 0,
            isLiked = false
        )
        val updated = listOf(entry) + _postsFlow.value
        savePosts(context.applicationContext, updated)
    }

    fun toggleLike(context: Context, postId: Long) {
        ensureLoaded(context.applicationContext)
        val updated = _postsFlow.value.map { post ->
            if (post.id == postId) {
                val next = !post.isLiked
                post.copy(
                    isLiked = next,
                    likes = (post.likes + if (next) 1 else -1).coerceAtLeast(0)
                )
            } else {
                post
            }
        }
        savePosts(context.applicationContext, updated)
    }

    fun addComment(context: Context, postId: Long, authorName: String, commentText: String) {
        val clean = commentText.trim()
        if (clean.isEmpty()) return
        ensureLoaded(context.applicationContext)
        val comment = UserPostComment(
            id = System.currentTimeMillis(),
            author = authorName.trim().ifBlank { "Member" },
            text = clean,
            timestampLabel = "Just now"
        )
        val updated = _postsFlow.value.map { post ->
            if (post.id == postId) {
                post.copy(comments = post.comments + comment)
            } else {
                post
            }
        }
        savePosts(context.applicationContext, updated)
    }

    fun deletePost(context: Context, postId: Long) {
        ensureLoaded(context.applicationContext)
        val updated = _postsFlow.value.filterNot { it.id == postId }
        savePosts(context.applicationContext, updated)
    }

    fun resolveIdentity(
        context: Context,
        userIdOrName: String,
        fallbackName: String = "",
        fallbackAvatarRes: Int = R.drawable.img_player_avatar_1797738287552
    ): ClubMemberIdentity {
        val profile = UserProfileStore.observe(context).value
        val activeId = profile.userId.ifBlank { OWNER_USER_ID }
        val cleanKey = userIdOrName.trim()
        if (cleanKey == activeId || UserProfileStore.isSelfUser(fallbackName, profile.nickname, profile.nickname) ||
            UserProfileStore.isSelfUser(cleanKey, profile.nickname, profile.nickname)
        ) {
            return ClubMemberIdentity(
                userId = activeId,
                name = profile.nickname.ifBlank { "P R Saini" },
                avatarPath = profile.avatarPath,
                avatarRes = profile.avatarRes
            )
        }

        val dirMatch = DEFAULT_CLUB_DIRECTORY.firstOrNull {
            it.userId.equals(cleanKey, ignoreCase = true) ||
                it.name.equals(cleanKey, ignoreCase = true) ||
                (fallbackName.isNotBlank() && it.name.equals(fallbackName.trim(), ignoreCase = true))
        }
        if (dirMatch != null) {
            return ClubMemberIdentity(
                userId = dirMatch.userId,
                name = dirMatch.name,
                avatarRes = dirMatch.avatarRes
            )
        }

        val existingPost = _postsFlow.value.firstOrNull {
            it.authorUserId == cleanKey || it.authorName.equals(cleanKey, ignoreCase = true)
        }
        if (existingPost != null) {
            return ClubMemberIdentity(
                userId = existingPost.authorUserId,
                name = existingPost.authorName,
                avatarPath = existingPost.authorAvatarPath,
                avatarRes = existingPost.authorAvatarRes
            )
        }

        val derivedId = cleanKey.filter { it.isDigit() }.takeIf { it.length >= 4 }
            ?: (100000 + kotlin.math.abs((fallbackName.ifBlank { cleanKey }).hashCode()) % 899999).toString()

        return ClubMemberIdentity(
            userId = derivedId,
            name = fallbackName.ifBlank { cleanKey }.ifBlank { "User $derivedId" },
            avatarRes = fallbackAvatarRes
        )
    }

    private fun savePosts(context: Context, posts: List<ClubPostEntry>) {
        val prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_POSTS_JSON, encodePosts(posts)).apply()
        _postsFlow.value = posts
    }

    private fun encodePosts(posts: List<ClubPostEntry>): String {
        val arr = JSONArray()
        posts.forEach { p ->
            val obj = JSONObject().apply {
                put("id", p.id)
                put("authorUserId", p.authorUserId)
                put("authorName", p.authorName)
                if (!p.authorAvatarPath.isNullOrBlank()) put("authorAvatarPath", p.authorAvatarPath)
                put("authorAvatarRes", p.authorAvatarRes)
                put("caption", p.caption)
                if (!p.imagePath.isNullOrBlank()) put("imagePath", p.imagePath)
                put("isVideo", p.isVideo)
                put("ts", p.timestampLabel)
                put("likes", p.likes)
                put("isLiked", p.isLiked)
                val cArr = JSONArray()
                p.comments.forEach { c ->
                    cArr.put(JSONObject().apply {
                        put("id", c.id)
                        put("author", c.author)
                        put("text", c.text)
                        put("ts", c.timestampLabel)
                    })
                }
                put("comments", cArr)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun decodePosts(raw: String?): List<ClubPostEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { idx ->
                val obj = arr.getJSONObject(idx)
                val rawImg = obj.optString("imagePath", "").takeIf { it.isNotBlank() }
                val validImg = rawImg?.takeIf { it.startsWith("res:") || File(it).exists() }
                val rawAvatar = obj.optString("authorAvatarPath", "").takeIf { it.isNotBlank() }
                val validAvatar = rawAvatar?.takeIf { it.startsWith("res:") || File(it).exists() }
                val cArr = obj.optJSONArray("comments")
                val comments = if (cArr != null) {
                    List(cArr.length()) { cIdx ->
                        val c = cArr.getJSONObject(cIdx)
                        UserPostComment(
                            id = c.optLong("id", cIdx.toLong()),
                            author = c.optString("author", "Member"),
                            text = c.optString("text", ""),
                            timestampLabel = c.optString("ts", "Just now")
                        )
                    }.filter { it.text.isNotBlank() }
                } else emptyList()

                ClubPostEntry(
                    id = obj.optLong("id", idx.toLong()),
                    authorUserId = obj.optString("authorUserId", OWNER_USER_ID),
                    authorName = obj.optString("authorName", "Punjab Player"),
                    authorAvatarPath = validAvatar,
                    authorAvatarRes = obj.optInt("authorAvatarRes", R.drawable.img_player_avatar_1797738287552)
                        .takeIf { it > 0 } ?: R.drawable.img_player_avatar_1797738287552,
                    caption = obj.optString("caption", ""),
                    imagePath = validImg,
                    isVideo = obj.optBoolean("isVideo", false),
                    timestampLabel = obj.optString("ts", "Just now").ifBlank { "Just now" },
                    likes = obj.optInt("likes", 0).coerceAtLeast(0),
                    isLiked = obj.optBoolean("isLiked", false),
                    comments = comments
                )
            }
        }.getOrDefault(emptyList())
    }
}

/**
 * Dialog for creating a new photo + caption post under the active user's ID (or selected ID).
 */
@Composable
fun CreateClubPostDialog(
    isHindi: Boolean,
    onDismiss: () -> Unit,
    onPosted: (ClubMemberIdentity) -> Unit
) {
    val context = LocalContext.current
    val profile by UserProfileStore.observe(context).collectAsState()
    val activeIdentity = remember(profile) {
        ClubMemberIdentity(
            userId = profile.userId.ifBlank { OWNER_USER_ID },
            name = profile.nickname.ifBlank { "P R Saini" },
            avatarPath = profile.avatarPath,
            avatarRes = profile.avatarRes
        )
    }

    var caption by remember { mutableStateOf("") }
    var pickedImagePath by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedImagePath = UserProfileStore.copyUriToInternalStorage(context, uri, "club_post")
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        shape = RoundedCornerShape(18.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isHindi) "नई पोस्ट डालें" else "New Post",
                    color = MeTextDark,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileImage(
                        path = activeIdentity.avatarPath,
                        fallbackRes = activeIdentity.avatarRes,
                        contentDescription = activeIdentity.name,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = "${activeIdentity.name} • ID: ${activeIdentity.userId}",
                        color = Color(0xFF4B5563),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (pickedImagePath != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF3F4F6))
                    ) {
                        ProfileImage(
                            path = pickedImagePath,
                            fallbackRes = activeIdentity.avatarRes,
                            contentDescription = "Selected photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        IconButton(
                            onClick = { pickedImagePath = null },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.55f))
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove photo", tint = PureWhite)
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("create_post_pick_photo_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoCamera,
                            contentDescription = null,
                            tint = Color(0xFF1A8CFF),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHindi) "गैलरी से फ़ोटो चुनें" else "Pick Photo from Gallery",
                            color = Color(0xFF1A8CFF),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                OutlinedTextField(
                    value = caption,
                    onValueChange = { if (it.length <= 240) caption = it },
                    placeholder = {
                        Text(if (isHindi) "अपनी पोस्ट लिखें..." else "Write something...")
                    },
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_post_caption_input")
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp)
            ) {
                Text(if (isHindi) "रद्द करें" else "Cancel", color = MeTextMuted)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val img = pickedImagePath
                    val text = caption.trim()
                    if (text.isNotEmpty() || img != null) {
                        ClubPostsStore.addPost(
                            context = context,
                            authorUserId = activeIdentity.userId,
                            authorName = activeIdentity.name,
                            authorAvatarPath = activeIdentity.avatarPath,
                            authorAvatarRes = activeIdentity.avatarRes,
                            caption = text,
                            imagePath = img ?: "res:${activeIdentity.avatarRes}"
                        )
                        onPosted(activeIdentity)
                    }
                },
                enabled = caption.isNotBlank() || pickedImagePath != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1A8CFF),
                    contentColor = PureWhite
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("create_post_submit_btn")
            ) {
                Text(if (isHindi) "पोस्ट करें" else "Post", fontWeight = FontWeight.Bold)
            }
        }
    )
}

/**
 * ID-scoped Profile dialog opened when tapping any author or member in Khoj / Room.
 * Strictly displays ONLY the posts created by `member.userId`.
 */
@Composable
fun ClubMemberProfileDialog(
    member: ClubMemberIdentity,
    isHindi: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val fontFamily = brandFontFamily(isHindi)
    val allPosts by ClubPostsStore.observe(context).collectAsState()
    val profile by UserProfileStore.observe(context).collectAsState()

    val friendIds by ClubPostsStore.observeFriendIds(context).collectAsState()

    val isSelf = member.userId.trim() == profile.userId.trim()
    val resolvedName = if (isSelf) profile.nickname.ifBlank { member.name } else member.name
    val resolvedAvatarPath = if (isSelf) profile.avatarPath else member.avatarPath
    val resolvedAvatarRes = if (isSelf) profile.avatarRes else member.avatarRes

    // STRICT ID ISOLATION: Only posts whose authorUserId matches this member's ID
    val idOnlyPosts = remember(allPosts, member.userId) {
        ClubPostsStore.postsForUser(allPosts, member.userId)
    }
    val isFollowing = !isSelf && UserProfileStore.isFollowing(profile, resolvedName)
    val isFriend = !isSelf && member.userId.trim() in friendIds
    var commentTargetPost by remember { mutableStateOf<ClubPostEntry?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = PureWhite,
            tonalElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 24.dp)
                .heightIn(min = 340.dp, max = 660.dp)
                .testTag("member_profile_dialog_${member.userId}")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header banner with avatar, Name, ID, Follow, Close
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF1A237E), Color(0xFF4F46E5))
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProfileImage(
                            path = resolvedAvatarPath,
                            fallbackRes = resolvedAvatarRes,
                            contentDescription = resolvedName,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .border(2.dp, MeYellow, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = resolvedName,
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 17.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "ID: ${member.userId}",
                                color = MeYellow,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }
                        if (!isSelf) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(if (isFriend) Color(0xFF10B981) else PureWhite.copy(alpha = 0.16f))
                                        .clickable { ClubPostsStore.toggleFriend(context, member.userId) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                        .testTag("member_profile_dost_btn"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = if (isFriend) "Dost ✓" else "+ Dost",
                                        color = PureWhite,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(if (isFollowing) PureWhite.copy(alpha = 0.2f) else MeYellow)
                                        .clickable { UserProfileStore.toggleFollowUser(context, resolvedName) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                        .testTag("member_profile_follow_btn"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isFollowing) Icons.Rounded.Check else Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = if (isFollowing) PureWhite else MeTextDark,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (isFollowing) "Following" else "Follow",
                                        color = if (isFollowing) PureWhite else MeTextDark,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("member_profile_close_btn")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PureWhite)
                        }
                    }
                }

                // Section Title: ONLY this ID's posts
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF9FAFB))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "$resolvedName Posts (${idOnlyPosts.size})",
                        color = MeTextDark,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "ID: ${member.userId}",
                        color = MeTextMuted,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    )
                }
                HorizontalDivider(color = MeDivider)

                if (idOnlyPosts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isHindi) {
                                "इस ID (${member.userId}) ने अभी कोई पोस्ट नहीं डाली है"
                            } else {
                                "Is ID (${member.userId}) ne abhi koi post nahi dali hai"
                            },
                            color = MeTextMuted,
                            fontFamily = fontFamily,
                            fontSize = 13.5.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(idOnlyPosts, key = { it.id }) { post ->
                            val asUserPost = UserPostItem(
                                id = post.id,
                                text = post.caption,
                                timestampLabel = post.timestampLabel,
                                likes = post.likes,
                                isLiked = post.isLiked,
                                imagePath = post.imagePath,
                                comments = post.comments
                            )
                            ProfilePostCard(
                                post = asUserPost,
                                displayName = "$resolvedName • ID:${post.authorUserId}",
                                avatarPath = resolvedAvatarPath,
                                avatarRes = resolvedAvatarRes,
                                isHindi = isHindi,
                                onToggleLike = { ClubPostsStore.toggleLike(context, post.id) },
                                onOpenComments = { commentTargetPost = post },
                                onDelete = {
                                    if (isSelf) {
                                        ClubPostsStore.deletePost(context, post.id)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    val activeCommentTarget = commentTargetPost?.let { target ->
        allPosts.firstOrNull { it.id == target.id }
    }
    if (activeCommentTarget != null) {
        PostCommentsDialog(
            post = UserPostItem(
                id = activeCommentTarget.id,
                text = activeCommentTarget.caption,
                timestampLabel = activeCommentTarget.timestampLabel,
                likes = activeCommentTarget.likes,
                isLiked = activeCommentTarget.isLiked,
                imagePath = activeCommentTarget.imagePath,
                comments = activeCommentTarget.comments
            ),
            isHindi = isHindi,
            onDismiss = { commentTargetPost = null },
            onSubmitComment = { txt ->
                ClubPostsStore.addComment(context, activeCommentTarget.id, profile.nickname, txt)
            }
        )
    }
}
