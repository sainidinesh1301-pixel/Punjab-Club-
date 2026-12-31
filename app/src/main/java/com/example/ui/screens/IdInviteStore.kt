package com.example.ui.screens

import android.content.Context
import androidx.annotation.DrawableRes
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class ClubIdDirectoryUser(
    val userId: String,
    val name: String,
    @DrawableRes val avatarRes: Int,
    val isOnline: Boolean
)

data class SavedFriendEntry(
    val userId: String,
    val name: String,
    @DrawableRes val avatarRes: Int,
    val avatarPath: String? = null,
    val isOnline: Boolean = true,
    val addedAtMs: Long = System.currentTimeMillis()
)

enum class RoomInviteRequestStatus {
    PENDING,
    ACCEPTED,
    REJECTED
}

data class RoomInviteRequest(
    val requestId: Long,
    val roomId: String,
    val roomTitle: String,
    val targetSeatNumber: Int? = null,
    val fromUserId: String,
    val fromUserName: String,
    val toUserId: String,
    val toUserName: String,
    @DrawableRes val toAvatarRes: Int,
    val toAvatarPath: String? = null,
    val toIsOnline: Boolean = true,
    val status: RoomInviteRequestStatus = RoomInviteRequestStatus.PENDING,
    val createdAtMs: Long = System.currentTimeMillis()
)

sealed interface IdInviteResult {
    data class Sent(val request: RoomInviteRequest) : IdInviteResult
    data class NotFound(val message: String) : IdInviteResult
}

/**
 * Persistent ID Invite & Permanent My Friends store for Punjab Club.
 * - Looks up users by exact numeric ID across Club directory, SellerStore, and ImportedIdRegistry.
 * - Invalid IDs return "ID nahi mili".
 * - Accepting an invite seats the user into the Room (Photo + Name + ID) AND saves them
 *   permanently in SharedPreferences ("My Friends") until explicitly deleted by the user.
 * - Supports one-tap Friend -> Room invite without re-entering ID, and shows Online/Offline status.
 */
object IdInviteStore {
    private const val PREFS_NAME = "punjab_club_id_friends_prefs"
    private const val KEY_SAVED_FRIENDS_JSON = "saved_friends_json_v1"

    val registeredUsers: List<ClubIdDirectoryUser> = listOf(
        ClubIdDirectoryUser("820590", "P R Saini", R.drawable.img_player_avatar_1797738287552, isOnline = true),
        ClubIdDirectoryUser("712041", "Khwaish", R.drawable.img_khwaish_avatar_1797768513415, isOnline = true),
        ClubIdDirectoryUser("648219", "Anjali Verma", R.drawable.family_radhe_krishna_avatar_1798135342608, isOnline = true),
        ClubIdDirectoryUser("509834", "Aman Gill", R.drawable.img_player_avatar_1797738287552, isOnline = true),
        ClubIdDirectoryUser("418902", "Rishi", R.drawable.img_punjab_club_sher_hero, isOnline = false),
        ClubIdDirectoryUser("394511", "Anuj", R.drawable.img_player_avatar_1797738287552, isOnline = true),
        ClubIdDirectoryUser("285740", "Dinesh", R.drawable.img_punjab_club_sher_hero, isOnline = false),
        ClubIdDirectoryUser("903612", "Simran", R.drawable.img_clay_luna_avatar_1797745380585, isOnline = true),
        ClubIdDirectoryUser("774411", "Neha", R.drawable.img_khwaish_avatar_1797768513415, isOnline = true),
        ClubIdDirectoryUser("663322", "Harpreet MONI", R.drawable.img_opponent_tiger_1797738288025, isOnline = true),
        ClubIdDirectoryUser("552211", "Rohan Verma", R.drawable.img_opponent_fox_1797738286452, isOnline = false),
        ClubIdDirectoryUser("441122", "Vikramjeet", R.drawable.img_opponent_panda_1797738286384, isOnline = false),
        ClubIdDirectoryUser("331100", "Rajveer Singh", R.drawable.img_player_avatar_1797738287552, isOnline = true),
        ClubIdDirectoryUser("221100", "Kiran", R.drawable.img_clay_luna_avatar_1797745380585, isOnline = false),
        ClubIdDirectoryUser("1009284", "Dinesh (Bolo)", R.drawable.img_punjab_club_sher_hero, isOnline = true),
        ClubIdDirectoryUser("8839201", "Anuj (Ola)", R.drawable.img_player_avatar_1797738287552, isOnline = true),
        ClubIdDirectoryUser("5544332", "Rishi (Club)", R.drawable.img_opponent_fox_1797738286452, isOnline = false)
    )

    private val _friendsFlow = MutableStateFlow<List<SavedFriendEntry>>(emptyList())
    private val _pendingRequestsFlow = MutableStateFlow<List<RoomInviteRequest>>(emptyList())
    private val _acceptedJoinsFlow = MutableStateFlow<List<RoomInviteRequest>>(emptyList())

    @Volatile
    private var loaded = false

    private fun appCtx(context: Context): Context = context.applicationContext ?: context
    private fun prefs(context: Context) = appCtx(context).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun observeFriends(context: Context): StateFlow<List<SavedFriendEntry>> {
        ensureLoaded(context)
        return _friendsFlow.asStateFlow()
    }

    fun observePendingRequests(): StateFlow<List<RoomInviteRequest>> = _pendingRequestsFlow.asStateFlow()

    fun observeAcceptedJoins(): StateFlow<List<RoomInviteRequest>> = _acceptedJoinsFlow.asStateFlow()

    fun lookupUserById(context: Context, rawId: String): ClubIdDirectoryUser? {
        val cleanId = rawId.trim().filter { it.isDigit() }
        if (cleanId.isEmpty() || cleanId != rawId.trim()) return null

        registeredUsers.firstOrNull { it.userId == cleanId }?.let { return it }

        // Check active user's custom saved ID
        val profile = UserProfileStore.load(appCtx(context))
        if (profile.userId.trim() == cleanId) {
            return ClubIdDirectoryUser(
                userId = cleanId,
                name = profile.nickname.ifBlank { "P R Saini" },
                avatarRes = profile.avatarRes,
                isOnline = true
            )
        }

        // Check SellerStore sellers if Owner created a Seller with a custom ID
        val seller = SellerStore.getSeller(appCtx(context), cleanId)
        if (seller != null) {
            return ClubIdDirectoryUser(
                userId = seller.userId,
                name = seller.name,
                avatarRes = R.drawable.img_player_avatar_1797738287552,
                isOnline = true
            )
        }

        // Check ImportedIdRegistry
        val importedPlayer = ImportedIdRegistry.searchPlayerByImportedId(cleanId)
        if (!importedPlayer.isNullOrBlank()) {
            return ClubIdDirectoryUser(
                userId = cleanId,
                name = importedPlayer,
                avatarRes = R.drawable.img_punjab_club_sher_hero,
                isOnline = true
            )
        }

        // Check if already saved as a friend
        ensureLoaded(context)
        _friendsFlow.value.firstOrNull { it.userId == cleanId }?.let { saved ->
            return ClubIdDirectoryUser(
                userId = saved.userId,
                name = saved.name,
                avatarRes = saved.avatarRes,
                isOnline = saved.isOnline
            )
        }

        return null
    }

    fun resolveUserIdByName(userName: String): String? {
        val clean = userName.trim()
        if (clean.isEmpty()) return null
        return registeredUsers.firstOrNull { it.name.equals(clean, ignoreCase = true) }?.userId
    }

    fun isOnlineStatus(context: Context, userId: String): Boolean {
        val cleanId = userId.trim()
        registeredUsers.firstOrNull { it.userId == cleanId }?.let { return it.isOnline }
        ensureLoaded(context)
        return _friendsFlow.value.firstOrNull { it.userId == cleanId }?.isOnline ?: true
    }

    @Synchronized
    fun sendInviteById(
        context: Context,
        roomId: String,
        roomTitle: String,
        targetSeatNumber: Int? = null,
        rawTargetId: String
    ): IdInviteResult {
        ensureLoaded(context)
        val trimmed = rawTargetId.trim()
        if (trimmed.isEmpty() || !trimmed.all { it.isDigit() }) {
            return IdInviteResult.NotFound("ID nahi mili")
        }

        val profile = UserProfileStore.load(appCtx(context))
        val myId = profile.userId.ifBlank { OWNER_USER_ID }
        val myName = profile.nickname.ifBlank { "P R Saini" }

        if (trimmed == myId) {
            return IdInviteResult.NotFound("Ye aapki apni ID hai — dusre ki ID Number dalo")
        }

        val target = lookupUserById(context, trimmed)
            ?: return IdInviteResult.NotFound("ID nahi mili")

        val now = System.currentTimeMillis()
        val request = RoomInviteRequest(
            requestId = now,
            roomId = roomId,
            roomTitle = roomTitle.ifBlank { "Punjab Club Room" },
            targetSeatNumber = targetSeatNumber,
            fromUserId = myId,
            fromUserName = myName,
            toUserId = target.userId,
            toUserName = target.name,
            toAvatarRes = target.avatarRes,
            toAvatarPath = null,
            toIsOnline = target.isOnline,
            status = RoomInviteRequestStatus.PENDING,
            createdAtMs = now
        )

        val remaining = _pendingRequestsFlow.value.filterNot {
            it.roomId == roomId && it.toUserId == target.userId
        }
        _pendingRequestsFlow.value = listOf(request) + remaining
        return IdInviteResult.Sent(request)
    }

    fun inviteFriendToRoom(
        context: Context,
        roomId: String,
        roomTitle: String,
        friend: SavedFriendEntry,
        targetSeatNumber: Int? = null
    ): IdInviteResult {
        return sendInviteById(
            context = context,
            roomId = roomId,
            roomTitle = roomTitle,
            targetSeatNumber = targetSeatNumber,
            rawTargetId = friend.userId
        )
    }

    @Synchronized
    fun acceptRequest(context: Context, requestId: Long): RoomInviteRequest? {
        ensureLoaded(context)
        val req = _pendingRequestsFlow.value.firstOrNull { it.requestId == requestId } ?: return null
        val accepted = req.copy(status = RoomInviteRequestStatus.ACCEPTED, toIsOnline = true)

        _pendingRequestsFlow.value = _pendingRequestsFlow.value.filterNot { it.requestId == requestId }
        _acceptedJoinsFlow.value = _acceptedJoinsFlow.value + accepted

        saveFriendPermanently(
            context = context,
            entry = SavedFriendEntry(
                userId = accepted.toUserId,
                name = accepted.toUserName,
                avatarRes = accepted.toAvatarRes,
                avatarPath = accepted.toAvatarPath,
                isOnline = true,
                addedAtMs = System.currentTimeMillis()
            )
        )
        return accepted
    }

    @Synchronized
    fun rejectRequest(requestId: Long): RoomInviteRequest? {
        val req = _pendingRequestsFlow.value.firstOrNull { it.requestId == requestId } ?: return null
        _pendingRequestsFlow.value = _pendingRequestsFlow.value.filterNot { it.requestId == requestId }
        return req.copy(status = RoomInviteRequestStatus.REJECTED)
    }

    @Synchronized
    fun consumeAcceptedJoin(requestId: Long) {
        _acceptedJoinsFlow.value = _acceptedJoinsFlow.value.filterNot { it.requestId == requestId }
    }

    @Synchronized
    fun saveFriendPermanently(context: Context, entry: SavedFriendEntry) {
        ensureLoaded(context)
        val current = _friendsFlow.value
        val existing = current.firstOrNull { it.userId == entry.userId }
        val updated = if (existing != null) {
            current.map {
                if (it.userId == entry.userId) {
                    it.copy(
                        name = entry.name,
                        avatarRes = entry.avatarRes,
                        avatarPath = entry.avatarPath ?: it.avatarPath,
                        isOnline = entry.isOnline
                    )
                } else {
                    it
                }
            }
        } else {
            listOf(entry) + current
        }
        persistFriends(context, updated)
        _friendsFlow.value = updated
    }

    /**
     * Only deletes a saved Friend when the user explicitly clicks Delete.
     */
    @Synchronized
    fun deleteFriend(context: Context, userId: String) {
        ensureLoaded(context)
        val cleanId = userId.trim()
        val updated = _friendsFlow.value.filterNot { it.userId == cleanId }
        persistFriends(context, updated)
        _friendsFlow.value = updated
    }

    @Synchronized
    private fun ensureLoaded(context: Context) {
        if (loaded) return
        val p = prefs(context)
        val raw = p.getString(KEY_SAVED_FRIENDS_JSON, null)
        val list = mutableListOf<SavedFriendEntry>()
        if (!raw.isNullOrBlank()) {
            runCatching {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val uid = o.optString("userId").trim()
                    if (uid.isNotEmpty()) {
                        val dirOnline = registeredUsers.firstOrNull { it.userId == uid }?.isOnline
                        list.add(
                            SavedFriendEntry(
                                userId = uid,
                                name = o.optString("name", "User $uid"),
                                avatarRes = o.optInt("avatarRes", R.drawable.img_player_avatar_1797738287552)
                                    .takeIf { it > 0 } ?: R.drawable.img_player_avatar_1797738287552,
                                avatarPath = o.optString("avatarPath", "").takeIf { it.isNotBlank() },
                                isOnline = dirOnline ?: o.optBoolean("isOnline", true),
                                addedAtMs = o.optLong("addedAtMs", System.currentTimeMillis())
                            )
                        )
                    }
                }
            }
        }
        _friendsFlow.value = list
        loaded = true
    }

    private fun persistFriends(context: Context, friends: List<SavedFriendEntry>) {
        val arr = JSONArray()
        friends.forEach { f ->
            arr.put(
                JSONObject()
                    .put("userId", f.userId)
                    .put("name", f.name)
                    .put("avatarRes", f.avatarRes)
                    .put("avatarPath", f.avatarPath ?: "")
                    .put("isOnline", f.isOnline)
                    .put("addedAtMs", f.addedAtMs)
            )
        }
        prefs(context).edit().putString(KEY_SAVED_FRIENDS_JSON, arr.toString()).apply()
    }
}
