package com.example.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class UploadedRoomBg(
    val id: String,
    val title: String,
    val filePath: String,
    val isGif: Boolean,
    val addedAtMillis: Long = System.currentTimeMillis()
)

/**
 * Persistent room background store for:
 * - Owner-uploaded gallery Photos & animated GIFs (copied safely to app-internal storage
 *   so they persist and keep animating across restarts without expiring URI permissions).
 * - Owner-deleted ready-made background IDs.
 * - Currently active room background ID per room (shared so everyone opening the room sees it).
 *
 * Owner access reuses [EmojiAdminStore.isOwner] (Dinesh, Anuj, Rishi only).
 */
object RoomBackgroundStore {
    private const val PREFS_NAME = "punjab_club_room_bg_prefs"
    private const val KEY_UPLOADED_BGS = "uploaded_room_bgs_json"
    private const val KEY_DELETED_BUILTIN_BGS = "deleted_builtin_bgs_set"
    private const val KEY_ACTIVE_BG_PREFIX = "active_room_bg_id_"
    private const val KEY_VERIFIED_OWNER_NAME = "verified_owner_name"
    private const val BG_DIR_NAME = "custom_room_backgrounds"
    private const val MAX_BG_BYTES = 20L * 1024L * 1024L // 20 MB safety limit

    private val _verifiedOwnerFlow = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    @Volatile
    private var ownerFlowInitialized = false

    private fun appContext(context: Context): Context = context.applicationContext ?: context

    fun ensureOwnerFlowLoaded(context: Context) {
        if (!ownerFlowInitialized) {
            synchronized(this) {
                if (!ownerFlowInitialized) {
                    val saved = prefs(appContext(context)).getString(KEY_VERIFIED_OWNER_NAME, null)
                        ?.takeIf { it.isNotBlank() }
                        ?: EmojiAdminStore.loadVerifiedOwnerName(appContext(context))
                    _verifiedOwnerFlow.value = saved
                    ownerFlowInitialized = true
                }
            }
        }
    }

    fun observeVerifiedOwner(context: Context): kotlinx.coroutines.flow.StateFlow<String?> {
        ensureOwnerFlowLoaded(context)
        return _verifiedOwnerFlow
    }

    fun isOwner(vararg userIdentifiers: String?): Boolean =
        EmojiAdminStore.isOwner(*userIdentifiers)

    fun isOwner(context: Context, vararg userIdentifiers: String?): Boolean {
        ensureOwnerFlowLoaded(context)
        return _verifiedOwnerFlow.value != null ||
            loadVerifiedOwnerName(context) != null ||
            EmojiAdminStore.isOwner(*userIdentifiers)
    }

    fun loadVerifiedOwnerName(context: Context): String? {
        val ctx = appContext(context)
        val saved = prefs(ctx).getString(KEY_VERIFIED_OWNER_NAME, null)?.takeIf { it.isNotBlank() }
            ?: EmojiAdminStore.loadVerifiedOwnerName(ctx)
        if (_verifiedOwnerFlow.value != saved) {
            _verifiedOwnerFlow.value = saved
        }
        ownerFlowInitialized = true
        return saved
    }

    /**
     * Verifies an owner name/ID/email strictly against Dinesh, Anuj, or Rishi.
     * Persists synchronously to BOTH RoomBackgroundStore and EmojiAdminStore so
     * Room Background and Emoji Panel unlock together immediately.
     */
    fun verifyAndSaveOwner(context: Context, rawInput: String): String? {
        val cleaned = rawInput.trim()
        if (cleaned.isEmpty() || !EmojiAdminStore.isOwner(cleaned)) return null
        val lower = cleaned.lowercase()
        val label = when {
            lower.contains("dinesh") || lower.contains("sainidinesh") -> "Dinesh"
            lower.contains("anuj") || lower == "2081878495" -> "Anuj"
            lower.contains("rishi") || lower == "2023702660" -> "Rishi"
            else -> "Owner"
        }
        val ctx = appContext(context)
        prefs(ctx).edit().putString(KEY_VERIFIED_OWNER_NAME, label).commit()
        EmojiAdminStore.saveVerifiedOwnerName(ctx, label)
        _verifiedOwnerFlow.value = label
        ownerFlowInitialized = true
        return label
    }

    fun clearVerifiedOwner(context: Context) {
        val ctx = appContext(context)
        prefs(ctx).edit().remove(KEY_VERIFIED_OWNER_NAME).commit()
        EmojiAdminStore.clearVerifiedOwnerName(ctx)
        _verifiedOwnerFlow.value = null
        ownerFlowInitialized = true
    }

    private fun prefs(context: Context) =
        appContext(context).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun bgDir(context: Context): File =
        File(context.filesDir, BG_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }

    private fun resolveDisplayName(context: Context, uri: Uri, isGif: Boolean): String {
        val raw = runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else {
                    null
                }
            }
        }.getOrNull()
        return raw?.substringBeforeLast('.')
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?.take(28)
            ?: if (isGif) "Custom GIF" else "Custom Photo"
    }

    private fun detectIsGif(context: Context, uri: Uri, file: File): Boolean {
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty().lowercase()
        if (mime.contains("gif")) return true
        return runCatching {
            val header = ByteArray(6)
            val count = file.inputStream().use { it.read(header) }
            if (count >= 6) {
                val sig = String(header, 0, 6, Charsets.US_ASCII)
                sig == "GIF87a" || sig == "GIF89a"
            } else {
                false
            }
        }.getOrDefault(false)
    }

    private const val KEY_SEEDED_SAMPLES = "has_seeded_sample_themes_v1"

    fun loadUploadedBackgrounds(context: Context): List<UploadedRoomBg> {
        val ctx = appContext(context)
        val raw = prefs(ctx).getString(KEY_UPLOADED_BGS, null).orEmpty()
        if (raw.isBlank()) {
            if (!prefs(ctx).getBoolean(KEY_SEEDED_SAMPLES, false)) {
                prefs(ctx).edit().putBoolean(KEY_SEEDED_SAMPLES, true).commit()
                seedInitialSampleBackgrounds(ctx)
                val newRaw = prefs(ctx).getString(KEY_UPLOADED_BGS, null).orEmpty()
                if (newRaw.isNotBlank()) {
                    return parseUploadedBackgrounds(newRaw)
                }
            }
            return emptyList()
        }
        return parseUploadedBackgrounds(raw)
    }

    private fun parseUploadedBackgrounds(raw: String): List<UploadedRoomBg> {
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
                    val path = obj.optString("filePath").takeIf { it.isNotBlank() } ?: continue
                    val file = File(path)
                    if (!file.exists() || file.length() <= 0L) continue
                    add(
                        UploadedRoomBg(
                            id = id,
                            title = obj.optString("title").ifBlank { "Background" },
                            filePath = path,
                            isGif = obj.optBoolean("isGif", false),
                            addedAtMillis = obj.optLong("addedAtMillis", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun seedInitialSampleBackgrounds(context: Context) {
        runCatching {
            val initial = mutableListOf<UploadedRoomBg>()
            val gifFile = File(bgDir(context), "sample_disco_glow.gif")
            context.assets.open("sample_gifs/sample_disco_glow.gif").use { inStream ->
                FileOutputStream(gifFile).use { outStream -> inStream.copyTo(outStream) }
            }
            if (gifFile.exists() && gifFile.length() > 0L) {
                initial.add(
                    UploadedRoomBg(
                        id = "sample_bg_gif_disco",
                        title = "Disco Glow (GIF)",
                        filePath = gifFile.absolutePath,
                        isGif = true,
                        addedAtMillis = System.currentTimeMillis()
                    )
                )
            }

            val photoFile = File(bgDir(context), "sample_golden_temple.jpg")
            context.resources.openRawResource(com.example.R.drawable.img_golden_temple).use { inStream ->
                FileOutputStream(photoFile).use { outStream -> inStream.copyTo(outStream) }
            }
            if (photoFile.exists() && photoFile.length() > 0L) {
                initial.add(
                    UploadedRoomBg(
                        id = "sample_bg_photo_temple",
                        title = "Golden Temple",
                        filePath = photoFile.absolutePath,
                        isGif = false,
                        addedAtMillis = System.currentTimeMillis()
                    )
                )
            }

            if (initial.isNotEmpty()) {
                saveUploadedList(context, initial)
            }
        }
    }

    private fun saveUploadedList(context: Context, items: List<UploadedRoomBg>) {
        val array = JSONArray()
        items.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("filePath", item.filePath)
                    put("isGif", item.isGif)
                    put("addedAtMillis", item.addedAtMillis)
                }
            )
        }
        prefs(context).edit().putString(KEY_UPLOADED_BGS, array.toString()).apply()
    }

    /**
     * Copies a picked Photo or GIF from Gallery into app-internal storage.
     * Automatically detects animated GIFs via MIME type and header signature.
     */
    suspend fun saveUploadedBackgroundFromUri(
        context: Context,
        uri: Uri,
        forceGif: Boolean = false
    ): UploadedRoomBg? =
        withContext(Dispatchers.IO) {
            runCatching {
                val id = "bg_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
                val tempFile = File(bgDir(context), "$id.tmp")

                val input = context.contentResolver.openInputStream(uri) ?: return@runCatching null
                var totalBytes = 0L
                input.use { inStream ->
                    FileOutputStream(tempFile).use { outStream ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = inStream.read(buffer)
                            if (read == -1) break
                            totalBytes += read
                            if (totalBytes > MAX_BG_BYTES) {
                                outStream.flush()
                                tempFile.delete()
                                return@runCatching null
                            }
                            outStream.write(buffer, 0, read)
                        }
                        outStream.flush()
                    }
                }
                if (totalBytes <= 0L) {
                    tempFile.delete()
                    return@runCatching null
                }

                val isGif = forceGif || detectIsGif(context, uri, tempFile)
                val ext = if (isGif) "gif" else "img"
                val destFile = File(bgDir(context), "$id.$ext")
                if (!tempFile.renameTo(destFile)) {
                    tempFile.copyTo(destFile, overwrite = true)
                    tempFile.delete()
                }

                val item = UploadedRoomBg(
                    id = id,
                    title = resolveDisplayName(context, uri, isGif),
                    filePath = destFile.absolutePath,
                    isGif = isGif,
                    addedAtMillis = System.currentTimeMillis()
                )
                val updated = listOf(item) + loadUploadedBackgrounds(context)
                saveUploadedList(context, updated)
                item
            }.getOrNull()
        }

    data class SamplePhotoItem(
        val title: String,
        val resId: Int
    )

    data class SampleGifItem(
        val title: String,
        val assetPath: String
    )

    val SAMPLE_PHOTOS: List<SamplePhotoItem> = listOf(
        SamplePhotoItem("Golden Temple", com.example.R.drawable.img_golden_temple),
        SamplePhotoItem("Punjab Sher", com.example.R.drawable.img_punjab_club_sher_hero),
        SamplePhotoItem("Sunset Hills", com.example.R.drawable.bg_chat_sunset_hills),
        SamplePhotoItem("Radhe Krishna", com.example.R.drawable.family_radhe_krishna_banner_1798135343518),
        SamplePhotoItem("Magic Lamp", com.example.R.drawable.magic_lamp_hero_1798114843138),
        SamplePhotoItem("Diamond Galaxy", com.example.R.drawable.tsd_home_banner_1798111945876)
    )

    val SAMPLE_GIFS: List<SampleGifItem> = listOf(
        SampleGifItem("Disco Glow (GIF)", "sample_gifs/sample_disco_glow.gif"),
        SampleGifItem("Golden Stars (GIF)", "sample_gifs/sample_golden_stars.gif"),
        SampleGifItem("Cyber Matrix (GIF)", "sample_gifs/sample_cyber_pulse.gif"),
        SampleGifItem("Fire Heart (GIF)", "sample_gifs/sample_fire_heart.gif")
    )

    /**
     * Copies a bundled sample drawable resource into app-internal storage as a Photo Theme.
     */
    suspend fun saveUploadedBackgroundFromDrawable(
        context: Context,
        resId: Int,
        title: String
    ): UploadedRoomBg? = withContext(Dispatchers.IO) {
        runCatching {
            val id = "bg_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
            val destFile = File(bgDir(context), "$id.jpg")

            val written = runCatching {
                context.resources.openRawResource(resId).use { inStream ->
                    FileOutputStream(destFile).use { outStream ->
                        inStream.copyTo(outStream)
                    }
                }
                destFile.length() > 0L
            }.getOrDefault(false)

            if (!written || destFile.length() <= 0L) {
                val drawable = androidx.core.content.ContextCompat.getDrawable(context, resId) ?: return@runCatching null
                val width = drawable.intrinsicWidth.takeIf { it > 0 } ?: 720
                val height = drawable.intrinsicHeight.takeIf { it > 0 } ?: 1280
                val bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
                val canvas = android.graphics.Canvas(bitmap)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                FileOutputStream(destFile).use { out ->
                    bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 92, out)
                }
            }

            val item = UploadedRoomBg(
                id = id,
                title = title,
                filePath = destFile.absolutePath,
                isGif = false,
                addedAtMillis = System.currentTimeMillis()
            )
            val updated = listOf(item) + loadUploadedBackgrounds(context)
            saveUploadedList(context, updated)
            item
        }.getOrNull()
    }

    /**
     * Copies a bundled sample animated GIF asset into app-internal storage as a GIF Theme.
     */
    suspend fun saveUploadedBackgroundFromAsset(
        context: Context,
        assetPath: String,
        title: String,
        isGif: Boolean = true
    ): UploadedRoomBg? = withContext(Dispatchers.IO) {
        runCatching {
            val id = "bg_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
            val ext = if (isGif) "gif" else "img"
            val destFile = File(bgDir(context), "$id.$ext")
            context.assets.open(assetPath).use { inStream ->
                FileOutputStream(destFile).use { outStream ->
                    inStream.copyTo(outStream)
                }
            }
            val item = UploadedRoomBg(
                id = id,
                title = title,
                filePath = destFile.absolutePath,
                isGif = isGif,
                addedAtMillis = System.currentTimeMillis()
            )
            val updated = listOf(item) + loadUploadedBackgrounds(context)
            saveUploadedList(context, updated)
            item
        }.getOrNull()
    }

    fun deleteUploadedBackgrounds(context: Context, idsToDelete: Set<String>): List<UploadedRoomBg> {
        if (idsToDelete.isEmpty()) return loadUploadedBackgrounds(context)
        val current = loadUploadedBackgrounds(context)
        val (toDelete, remaining) = current.partition { it.id in idsToDelete }
        toDelete.forEach { item ->
            runCatching { File(item.filePath).delete() }
        }
        saveUploadedList(context, remaining)
        return remaining
    }

    fun loadDeletedBuiltinBgIds(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_DELETED_BUILTIN_BGS, emptySet())?.toSet() ?: emptySet()

    fun addDeletedBuiltinBgIds(context: Context, idsToDelete: Set<String>): Set<String> {
        if (idsToDelete.isEmpty()) return loadDeletedBuiltinBgIds(context)
        val updated = loadDeletedBuiltinBgIds(context) + idsToDelete
        prefs(context).edit().putStringSet(KEY_DELETED_BUILTIN_BGS, updated).apply()
        return updated
    }

    fun loadActiveBgId(context: Context, roomKey: String): String =
        prefs(context).getString(KEY_ACTIVE_BG_PREFIX + roomKey, null)
            ?.takeIf { it.isNotBlank() }
            ?: "among_us"

    fun saveActiveBgId(context: Context, roomKey: String, bgId: String) {
        prefs(context).edit().putString(KEY_ACTIVE_BG_PREFIX + roomKey, bgId).apply()
    }

    fun toCustomThemeItem(bg: UploadedRoomBg): CustomRoomThemeItem = CustomRoomThemeItem(
        id = bg.id,
        name = bg.title,
        uriString = Uri.fromFile(File(bg.filePath)).toString(),
        type = if (bg.isGif) CustomThemeMediaType.GIF else CustomThemeMediaType.PHOTO
    )

    fun resolveUploadedById(context: Context, bgId: String): UploadedRoomBg? =
        loadUploadedBackgrounds(context).firstOrNull { it.id == bgId }
}
