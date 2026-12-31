package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

data class UserPostComment(
    val id: Long,
    val author: String,
    val text: String,
    val timestampLabel: String = "Just now"
)

data class UserPostItem(
    val id: Long,
    val text: String,
    val timestampLabel: String,
    val likes: Int = 0,
    val isLiked: Boolean = false,
    val imagePath: String? = null,
    val comments: List<UserPostComment> = emptyList()
)

data class SocialMember(
    val name: String,
    val userId: String,
    val avatarRes: Int
)

val DEFAULT_CLUB_FOLLOWERS = listOf(
    SocialMember("Khwaish", "712041", R.drawable.img_khwaish_avatar_1797768513415),
    SocialMember("Anjali Verma", "648219", R.drawable.family_radhe_krishna_avatar_1798135342608),
    SocialMember("Aman Gill", "509834", R.drawable.img_player_avatar_1797738287552),
    SocialMember("Rishi", "418902", R.drawable.img_punjab_club_sher_hero)
)

val DEFAULT_CLUB_DIRECTORY = listOf(
    SocialMember("Khwaish", "712041", R.drawable.img_khwaish_avatar_1797768513415),
    SocialMember("Anjali Verma", "648219", R.drawable.family_radhe_krishna_avatar_1798135342608),
    SocialMember("Aman Gill", "509834", R.drawable.img_player_avatar_1797738287552),
    SocialMember("Rishi", "418902", R.drawable.img_punjab_club_sher_hero),
    SocialMember("Anuj", "394511", R.drawable.img_player_avatar_1797738287552),
    SocialMember("Dinesh", "285740", R.drawable.img_punjab_club_sher_hero),
    SocialMember("Simran", "903612", R.drawable.img_khwaish_avatar_1797768513415)
)

val DEFAULT_INITIAL_FOLLOWED_USERS: Set<String> = setOf("Khwaish", "Simran")

data class UserProfileData(
    val nickname: String = "P R Saini",
    val userId: String = "820590",
    val bio: String = "",
    val birthday: String = "2000-01-01",
    val gender: String = "Male",
    val hometown: String = "",
    val avatarRes: Int = R.drawable.img_player_avatar_1797738287552,
    val avatarPath: String? = null,
    val albumPaths: List<String> = emptyList(),
    val labels: List<String> = emptyList(),
    val syncAvatarToPost: Boolean = true,
    val likesCount: Int = 0,
    val isLiked: Boolean = false,
    val followersCount: Int = 4,
    val followedCount: Int = DEFAULT_INITIAL_FOLLOWED_USERS.size,
    val followedUsers: Set<String> = DEFAULT_INITIAL_FOLLOWED_USERS,
    val posts: List<UserPostItem> = emptyList()
)

val PROFILE_LABEL_ABOUT_ME = listOf(
    "Passionate", "Optimistic", "Unpredictable", "Single", "Emotion mentor",
    "Understanding", "Charming", "Lighthearted", "Clumsy", "Energetic",
    "Vegetarian", "Fun", "Ambitious", "Rational", "Romantic",
    "Sensitive", "Mature", "Sexy", "Shapely", "Slow to warm up",
    "Pretty", "Plump", "Elegant", "Cute", "Handsome",
    "Strong", "Freshly young"
)

val PROFILE_LABEL_MY_THING = listOf(
    "Food", "Game", "Movie", "Music", "Idol",
    "ACG", "Party", "Singing", "Art", "Cat",
    "Dog", "K-pop", "Fashion", "Makeup", "Travel",
    "Outdoor", "Sport", "Variety", "Photography", "Dance",
    "Binge-watching"
)

val PROFILE_LABEL_INVITE_ME = listOf(
    "MLBB", "Werewolf", "Playmate", "Emotion talk", "Chat",
    "KTV", "Dating", "Group video", "Ludo"
)

val PROFILE_PRESET_AVATARS = listOf(
    R.drawable.img_player_avatar_1797738287552,
    R.drawable.img_khwaish_avatar_1797768513415,
    R.drawable.family_radhe_krishna_avatar_1798135342608,
    R.drawable.img_punjab_club_sher_hero
)

object UserProfileStore {
    private const val PREF_NAME = "punjab_club_user_profile_prefs"
    private const val KEY_NAME = "custom_profile_name"
    private const val KEY_USER_ID = "custom_profile_user_id"
    private const val KEY_BIO = "custom_profile_bio"
    private const val KEY_BIRTHDAY = "custom_profile_birthday"
    private const val KEY_GENDER = "custom_profile_gender"
    private const val KEY_HOMETOWN = "custom_profile_hometown"
    private const val KEY_AVATAR_RES = "custom_profile_avatar"
    private const val KEY_AVATAR_PATH = "custom_profile_avatar_path"
    private const val KEY_ALBUM_JSON = "custom_profile_album_json"
    private const val KEY_LABELS_JSON = "custom_profile_labels_json"
    private const val KEY_SYNC_POST = "custom_profile_sync_post"
    private const val KEY_LIKES = "custom_profile_likes"
    private const val KEY_IS_LIKED = "custom_profile_is_liked"
    private const val KEY_POSTS_JSON = "custom_profile_posts_json"
    private const val KEY_FOLLOWED_USERS = "custom_profile_followed_users_json"
    private const val KEY_VISUALS_SEEDED_V2 = "profile_visuals_seeded_v2"

    val DEFAULT_COVER_PATH = "res:${R.drawable.img_punjab_club_sher_hero}"
    val DEFAULT_POST_PHOTO_1 = "res:${R.drawable.img_punjab_club_sher_hero}"
    val DEFAULT_POST_PHOTO_2 = "res:${R.drawable.img_golden_temple}"

    private fun defaultInitialPosts(): List<UserPostItem> = listOf(
        UserPostItem(
            id = 10002L,
            text = "New recent profile cover uploaded",
            timestampLabel = "Just now",
            likes = 1,
            isLiked = false,
            imagePath = DEFAULT_POST_PHOTO_1
        ),
        UserPostItem(
            id = 10001L,
            text = "",
            timestampLabel = "Just now",
            likes = 2,
            isLiked = false,
            imagePath = DEFAULT_POST_PHOTO_2
        )
    )

    private val _profileFlow = MutableStateFlow(UserProfileData())
    @Volatile
    private var isInitialized = false

    fun observe(context: Context): StateFlow<UserProfileData> = initializedFlow(context.applicationContext)

    private fun initializedFlow(context: Context): StateFlow<UserProfileData> {
        if (!isInitialized) {
            synchronized(this) {
                if (!isInitialized) {
                    _profileFlow.value = load(context.applicationContext)
                    isInitialized = true
                }
            }
        }
        return _profileFlow.asStateFlow()
    }

    fun load(context: Context): UserProfileData {
        val prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val rawName = prefs.getString(KEY_NAME, null)?.trim()
        val nickname = when {
            rawName.isNullOrBlank() -> "P R Saini"
            rawName.equals("Facebook Dost", ignoreCase = true) -> "P R Saini"
            rawName.equals("फेसबुक दोस्त", ignoreCase = true) -> "P R Saini"
            rawName.equals("Facebook Player", ignoreCase = true) -> "P R Saini"
            else -> rawName
        }
        val userId = prefs.getString(KEY_USER_ID, null)?.takeIf { it.isNotBlank() } ?: "820590"
        val bio = prefs.getString(KEY_BIO, "") ?: ""
        val birthday = prefs.getString(KEY_BIRTHDAY, "2000-01-01")?.takeIf { it.isNotBlank() } ?: "2000-01-01"
        val gender = prefs.getString(KEY_GENDER, "Male")?.takeIf { it.isNotBlank() } ?: "Male"
        val hometown = prefs.getString(KEY_HOMETOWN, "") ?: ""
        val avatarRes = prefs.getInt(KEY_AVATAR_RES, R.drawable.img_player_avatar_1797738287552)
            .takeIf { it > 0 } ?: R.drawable.img_player_avatar_1797738287552
        val rawAvatarPath = prefs.getString(KEY_AVATAR_PATH, null)?.takeIf { it.isNotBlank() }
        val avatarPath = rawAvatarPath?.takeIf { path ->
            path.startsWith("res:") || File(path).exists()
        }
        var albumPaths = decodeStringList(prefs.getString(KEY_ALBUM_JSON, null))
            .filter { path -> path.startsWith("res:") || File(path).exists() }
            .take(9)
        val labels = decodeStringList(prefs.getString(KEY_LABELS_JSON, null))
        val syncPost = prefs.getBoolean(KEY_SYNC_POST, true)
        var likes = prefs.getInt(KEY_LIKES, 0)
        var isLiked = prefs.getBoolean(KEY_IS_LIKED, false)
        var posts = decodePosts(prefs.getString(KEY_POSTS_JSON, null))
        val rawFollowed = prefs.getString(KEY_FOLLOWED_USERS, null)
        val followedUsers = if (rawFollowed == null) {
            DEFAULT_INITIAL_FOLLOWED_USERS
        } else {
            decodeStringList(rawFollowed).toSet()
        }

        // One-time visual seed so Main Profile opens with a big cover photo, heart 1, and Posts(2)
        if (!prefs.getBoolean(KEY_VISUALS_SEEDED_V2, false)) {
            if (albumPaths.isEmpty()) {
                albumPaths = listOf(DEFAULT_COVER_PATH)
            }
            if (posts.isEmpty()) {
                posts = defaultInitialPosts()
            }
            if (likes == 0 && !isLiked) {
                likes = 1
                isLiked = true
            }
            prefs.edit().apply {
                putString(KEY_ALBUM_JSON, encodeStringList(albumPaths))
                putString(KEY_POSTS_JSON, encodePosts(posts))
                putInt(KEY_LIKES, likes)
                putBoolean(KEY_IS_LIKED, isLiked)
                putBoolean(KEY_VISUALS_SEEDED_V2, true)
                apply()
            }
        }

        return UserProfileData(
            nickname = nickname,
            userId = userId,
            bio = bio,
            birthday = birthday,
            gender = gender,
            hometown = hometown,
            avatarRes = avatarRes,
            avatarPath = avatarPath,
            albumPaths = albumPaths,
            labels = labels,
            syncAvatarToPost = syncPost,
            likesCount = likes,
            isLiked = isLiked,
            followersCount = DEFAULT_CLUB_FOLLOWERS.size,
            followedCount = followedUsers.size,
            followedUsers = followedUsers,
            posts = posts
        )
    }

    fun save(context: Context, data: UserProfileData) {
        val cleanName = data.nickname.trim().ifBlank { "P R Saini" }
        val cleanData = data.copy(
            nickname = cleanName,
            userId = data.userId.ifBlank { "820590" },
            albumPaths = data.albumPaths.take(9)
        )
        val prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString(KEY_NAME, cleanData.nickname)
            putString(KEY_USER_ID, cleanData.userId)
            putString(KEY_BIO, cleanData.bio)
            putString(KEY_BIRTHDAY, cleanData.birthday)
            putString(KEY_GENDER, cleanData.gender)
            putString(KEY_HOMETOWN, cleanData.hometown)
            putInt(KEY_AVATAR_RES, cleanData.avatarRes)
            if (cleanData.avatarPath != null) {
                putString(KEY_AVATAR_PATH, cleanData.avatarPath)
            } else {
                remove(KEY_AVATAR_PATH)
            }
            putString(KEY_ALBUM_JSON, encodeStringList(cleanData.albumPaths))
            putString(KEY_LABELS_JSON, encodeStringList(cleanData.labels))
            putBoolean(KEY_SYNC_POST, cleanData.syncAvatarToPost)
            putInt(KEY_LIKES, cleanData.likesCount)
            putBoolean(KEY_IS_LIKED, cleanData.isLiked)
            putString(KEY_POSTS_JSON, encodePosts(cleanData.posts))
            putString(KEY_FOLLOWED_USERS, encodeStringList(cleanData.followedUsers.toList()))
            apply()
        }
        _profileFlow.value = cleanData.copy(
            followersCount = DEFAULT_CLUB_FOLLOWERS.size,
            followedCount = cleanData.followedUsers.size
        )
        isInitialized = true
    }

    fun toggleLike(context: Context) {
        val current = initializedFlow(context).value
        val nextLiked = !current.isLiked
        val nextCount = (current.likesCount + if (nextLiked) 1 else -1).coerceAtLeast(0)
        save(context, current.copy(isLiked = nextLiked, likesCount = nextCount))
    }

    fun addPost(context: Context, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val current = initializedFlow(context).value
        val newPost = UserPostItem(
            id = System.currentTimeMillis(),
            text = clean,
            timestampLabel = "Just now"
        )
        save(context, current.copy(posts = listOf(newPost) + current.posts))
    }

    fun addPhotoPost(context: Context, imagePath: String, caption: String = "") {
        if (imagePath.isBlank()) return
        val current = initializedFlow(context).value
        val newPost = UserPostItem(
            id = System.currentTimeMillis(),
            text = caption.trim(),
            timestampLabel = "Just now",
            imagePath = imagePath
        )
        save(context, current.copy(posts = listOf(newPost) + current.posts))
    }

    fun togglePostLike(context: Context, postId: Long) {
        val current = initializedFlow(context).value
        val updated = current.posts.map { post ->
            if (post.id == postId) {
                val nextLiked = !post.isLiked
                post.copy(
                    isLiked = nextLiked,
                    likes = (post.likes + if (nextLiked) 1 else -1).coerceAtLeast(0)
                )
            } else {
                post
            }
        }
        save(context, current.copy(posts = updated))
    }

    fun addPostComment(context: Context, postId: Long, commentText: String) {
        val clean = commentText.trim()
        if (clean.isEmpty()) return
        val current = initializedFlow(context).value
        val author = current.nickname.ifBlank { "P R Saini" }
        val newComment = UserPostComment(
            id = System.currentTimeMillis(),
            author = author,
            text = clean,
            timestampLabel = "Just now"
        )
        val updated = current.posts.map { post ->
            if (post.id == postId) {
                post.copy(comments = post.comments + newComment)
            } else {
                post
            }
        }
        save(context, current.copy(posts = updated))
    }

    fun deletePost(context: Context, postId: Long) {
        val current = initializedFlow(context).value
        save(context, current.copy(posts = current.posts.filterNot { it.id == postId }))
    }

    fun isFollowing(data: UserProfileData, userName: String): Boolean {
        val target = userName.trim()
        return data.followedUsers.any { it.equals(target, ignoreCase = true) }
    }

    fun toggleFollowUser(context: Context, userName: String): Boolean {
        val clean = userName.trim()
        if (clean.isEmpty()) return false
        val current = initializedFlow(context).value
        val existing = current.followedUsers.firstOrNull { it.equals(clean, ignoreCase = true) }
        val nextSet = if (existing != null) {
            current.followedUsers - existing
        } else {
            current.followedUsers + clean
        }
        val nowFollowing = existing == null
        save(
            context,
            current.copy(
                followedUsers = nextSet,
                followedCount = nextSet.size
            )
        )
        return nowFollowing
    }

    fun copyUriToInternalStorage(context: Context, uri: Uri, prefix: String = "dp"): String? {
        return runCatching {
            val dir = File(context.applicationContext.filesDir, "profile_media")
            if (!dir.exists()) dir.mkdirs()
            val mime = context.contentResolver.getType(uri).orEmpty()
            val ext = when {
                mime.contains("gif", ignoreCase = true) -> "gif"
                mime.contains("png", ignoreCase = true) -> "png"
                mime.contains("webp", ignoreCase = true) -> "webp"
                else -> "jpg"
            }
            val outFile = File(dir, "${prefix}_${System.currentTimeMillis()}.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            if (outFile.length() > 0L) outFile.absolutePath else null
        }.getOrNull()
    }

    fun getDisplayName(context: Context, defaultName: String): String {
        val profile = initializedFlow(context).value
        return profile.nickname.ifBlank { defaultName }
    }

    fun getDisplayAvatar(context: Context, defaultRes: Int): Int {
        val profile = initializedFlow(context).value
        return profile.avatarRes.takeIf { it > 0 } ?: defaultRes
    }

    fun saveProfile(context: Context, name: String, avatarRes: Int) {
        val current = initializedFlow(context).value
        save(context, current.copy(nickname = name.trim().ifBlank { current.nickname }, avatarRes = avatarRes, avatarPath = null))
    }

    fun isSelfUser(targetName: String, currentUserName: String, savedNickname: String): Boolean {
        val t = targetName.trim()
        return t.equals(currentUserName.trim(), ignoreCase = true) ||
            t.equals(savedNickname.trim(), ignoreCase = true) ||
            t.equals("Aman Gill", ignoreCase = true) ||
            t.equals("P R Saini", ignoreCase = true) ||
            t.equals("Punjab Player", ignoreCase = true) ||
            t.equals("Facebook Dost", ignoreCase = true) ||
            t.equals("फेसबुक दोस्त", ignoreCase = true)
    }

    fun computeAge(birthday: String): Int {
        return runCatching {
            val parts = birthday.split("-")
            val birthYear = parts.getOrNull(0)?.toIntOrNull() ?: return 26
            val birthMonth = parts.getOrNull(1)?.toIntOrNull() ?: 1
            val birthDay = parts.getOrNull(2)?.toIntOrNull() ?: 1
            val now = Calendar.getInstance()
            var age = now.get(Calendar.YEAR) - birthYear
            val curMonth = now.get(Calendar.MONTH) + 1
            val curDay = now.get(Calendar.DAY_OF_MONTH)
            if (curMonth < birthMonth || (curMonth == birthMonth && curDay < birthDay)) {
                age -= 1
            }
            age.coerceIn(13, 99)
        }.getOrDefault(26)
    }

    fun computeCompletionPercent(data: UserProfileData): Int {
        var score = 19 // ID + defaults (totals 57% with default cover)
        if (data.nickname.isNotBlank()) score += 13
        if (data.avatarPath != null || data.avatarRes != R.drawable.img_player_avatar_1797738287552) score += 10
        if (data.albumPaths.isNotEmpty()) score += 15
        if (data.bio.isNotBlank()) score += 12
        if (data.birthday.isNotBlank()) score += 5
        if (data.gender.isNotBlank()) score += 5
        if (data.hometown.isNotBlank()) score += 10
        if (data.labels.isNotEmpty()) score += 10
        return score.coerceIn(0, 100)
    }

    private fun encodeStringList(items: List<String>): String {
        val arr = JSONArray()
        items.forEach { arr.put(it) }
        return arr.toString()
    }

    private fun decodeStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { idx -> arr.optString(idx) }.filter { it.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    private fun encodePosts(posts: List<UserPostItem>): String {
        val arr = JSONArray()
        posts.forEach { p ->
            val obj = org.json.JSONObject()
            obj.put("id", p.id)
            obj.put("text", p.text)
            obj.put("ts", p.timestampLabel)
            obj.put("likes", p.likes)
            obj.put("isLiked", p.isLiked)
            if (!p.imagePath.isNullOrBlank()) {
                obj.put("imagePath", p.imagePath)
            }
            val commentsArr = JSONArray()
            p.comments.forEach { c ->
                val cObj = org.json.JSONObject()
                cObj.put("id", c.id)
                cObj.put("author", c.author)
                cObj.put("text", c.text)
                cObj.put("ts", c.timestampLabel)
                commentsArr.put(cObj)
            }
            obj.put("comments", commentsArr)
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun decodePosts(raw: String?): List<UserPostItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { idx ->
                val obj = arr.getJSONObject(idx)
                val rawImagePath = obj.optString("imagePath", "").takeIf { it.isNotBlank() }
                val validImagePath = rawImagePath?.takeIf { it.startsWith("res:") || File(it).exists() }
                val commentsArr = obj.optJSONArray("comments")
                val comments = if (commentsArr != null) {
                    List(commentsArr.length()) { cIdx ->
                        val cObj = commentsArr.getJSONObject(cIdx)
                        UserPostComment(
                            id = cObj.optLong("id", cIdx.toLong()),
                            author = cObj.optString("author", "Member"),
                            text = cObj.optString("text", ""),
                            timestampLabel = cObj.optString("ts", "Just now")
                        )
                    }.filter { it.text.isNotBlank() }
                } else {
                    emptyList()
                }
                UserPostItem(
                    id = obj.optLong("id", idx.toLong()),
                    text = obj.optString("text", ""),
                    timestampLabel = obj.optString("ts", "Just now").ifBlank { "Just now" },
                    likes = obj.optInt("likes", 0),
                    isLiked = obj.optBoolean("isLiked", false),
                    imagePath = validImagePath,
                    comments = comments
                )
            }.filter { it.text.isNotBlank() || it.imagePath != null }
        }.getOrDefault(emptyList())
    }
}

@Composable
fun ProfileImage(
    path: String?,
    fallbackRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    when {
        path != null && path.startsWith("res:") -> {
            val resId = path.removePrefix("res:").toIntOrNull() ?: fallbackRes
            Image(
                painter = painterResource(id = resId),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
        !path.isNullOrBlank() && File(path).exists() -> {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(File(path))
                    .crossfade(false)
                    .build(),
                placeholder = painterResource(id = fallbackRes),
                error = painterResource(id = fallbackRes),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
        else -> {
            Image(
                painter = painterResource(id = fallbackRes),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier.background(Color(0xFFF3F4F6))
            )
        }
    }
}
