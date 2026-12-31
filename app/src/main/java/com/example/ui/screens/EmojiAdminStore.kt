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

data class UploadedGifEmoji(
    val id: String,
    val label: String,
    val filePath: String,
    val addedAtMillis: Long = System.currentTimeMillis()
)

/**
 * Persistent owner-only emoji admin store.
 *
 * Controls:
 * - Secret admin visibility (owner/admin IDs only; completely hidden from normal users).
 * - Gallery GIF emoji uploads copied safely into app-internal storage so animations
 *   keep looping across app restarts without retaining fragile URI permissions.
 * - Deletion of both uploaded GIF emojis and built-in Unicode emojis.
 */
object EmojiAdminStore {
    private const val PREFS_NAME = "punjab_club_emoji_admin_prefs"
    private const val KEY_UPLOADED_GIFS = "uploaded_gif_emojis_json"
    private const val KEY_DELETED_BUILTIN_EMOJIS = "deleted_builtin_emojis_set"
    private const val KEY_VERIFIED_OWNER_NAME = "verified_owner_name"
    private const val GIF_DIR_NAME = "custom_emoji_gifs"
    private const val MAX_GIF_BYTES = 15L * 1024L * 1024L // 15 MB safety limit

    private val OWNER_EXACT_IDS: Set<String> = setOf(
        "sainidinesh1301@gmail.com",
        "sainidinesh",
        "dinesh"
    )

    private val OWNER_NAME_TOKENS: Set<String> = setOf(
        "dinesh",
        "sainidinesh"
    )

    private fun appContext(context: Context): Context = context.applicationContext ?: context

    fun loadVerifiedOwnerName(context: Context): String? =
        prefs(appContext(context)).getString(KEY_VERIFIED_OWNER_NAME, null)?.takeIf { it.isNotBlank() }

    fun saveVerifiedOwnerName(context: Context, label: String) {
        prefs(appContext(context)).edit().putString(KEY_VERIFIED_OWNER_NAME, label).commit()
    }

    fun clearVerifiedOwnerName(context: Context) {
        prefs(appContext(context)).edit().remove(KEY_VERIFIED_OWNER_NAME).commit()
    }

    /**
     * Returns true ONLY for the app owner / designated admins (Dinesh, Anuj, Rishi).
     * Always returns false for normal users, blank names, and guests.
     */
    fun isOwner(vararg userIdentifiers: String?): Boolean {
        if (ThemeAdminAccess.canManageThemes(*userIdentifiers)) return true
        for (raw in userIdentifiers) {
            val trimmed = raw?.trim().orEmpty()
            if (trimmed.isEmpty()) continue
            val lower = trimmed.lowercase()
            if (lower in OWNER_EXACT_IDS) return true
            val emailPrefix = lower.substringBefore('@')
            val tokens = emailPrefix.split(Regex("[^a-z]+")).filter { it.isNotEmpty() }
            if (tokens.any { it in OWNER_NAME_TOKENS }) return true
        }
        return false
    }

    fun isOwner(context: Context, vararg userIdentifiers: String?): Boolean =
        loadVerifiedOwnerName(context) != null ||
            RoomBackgroundStore.loadVerifiedOwnerName(context) != null ||
            isOwner(*userIdentifiers)

    private fun prefs(context: Context) =
        appContext(context).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun gifDir(context: Context): File =
        File(context.filesDir, GIF_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }

    private fun resolveGifDisplayName(context: Context, uri: Uri): String {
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
            ?.take(24)
            ?: "GIF Emoji"
    }

    private const val KEY_SEEDED_EMOJI_GIFS = "has_seeded_sample_emoji_gifs_v1"

    fun loadUploadedGifs(context: Context): List<UploadedGifEmoji> {
        val ctx = appContext(context)
        val raw = prefs(ctx).getString(KEY_UPLOADED_GIFS, null).orEmpty()
        if (raw.isBlank()) {
            if (!prefs(ctx).getBoolean(KEY_SEEDED_EMOJI_GIFS, false)) {
                prefs(ctx).edit().putBoolean(KEY_SEEDED_EMOJI_GIFS, true).commit()
                seedInitialSampleGifs(ctx)
                val newRaw = prefs(ctx).getString(KEY_UPLOADED_GIFS, null).orEmpty()
                if (newRaw.isNotBlank()) {
                    return parseUploadedGifs(newRaw)
                }
            }
            return emptyList()
        }
        return parseUploadedGifs(raw)
    }

    private fun parseUploadedGifs(raw: String): List<UploadedGifEmoji> {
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
                        UploadedGifEmoji(
                            id = id,
                            label = obj.optString("label").ifBlank { "GIF Emoji" },
                            filePath = path,
                            addedAtMillis = obj.optLong("addedAtMillis", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun seedInitialSampleGifs(context: Context) {
        runCatching {
            val initial = mutableListOf<UploadedGifEmoji>()
            val samples = listOf(
                "sample_disco_glow.gif" to "Disco Glow",
                "sample_golden_stars.gif" to "Golden Star"
            )
            samples.forEachIndexed { idx, (assetName, label) ->
                val dest = File(gifDir(context), "seed_$assetName")
                context.assets.open("sample_gifs/$assetName").use { inStream ->
                    FileOutputStream(dest).use { outStream -> inStream.copyTo(outStream) }
                }
                if (dest.exists() && dest.length() > 0L) {
                    initial.add(
                        UploadedGifEmoji(
                            id = "seed_gif_$idx",
                            label = label,
                            filePath = dest.absolutePath,
                            addedAtMillis = System.currentTimeMillis()
                        )
                    )
                }
            }
            if (initial.isNotEmpty()) {
                saveUploadedGifsList(context, initial)
            }
        }
    }

    private fun saveUploadedGifsList(context: Context, list: List<UploadedGifEmoji>) {
        val array = JSONArray()
        list.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("label", item.label)
                    put("filePath", item.filePath)
                    put("addedAtMillis", item.addedAtMillis)
                }
            )
        }
        prefs(context).edit().putString(KEY_UPLOADED_GIFS, array.toString()).apply()
    }

    /**
     * Copies the picked GIF from [uri] into internal storage and appends it to the panel.
     * Returns the saved [UploadedGifEmoji] or null if the file couldn't be copied or exceeds 15 MB.
     */
    suspend fun saveUploadedGifFromUri(context: Context, uri: Uri): UploadedGifEmoji? =
        withContext(Dispatchers.IO) {
            runCatching {
                val id = "gif_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
                val label = resolveGifDisplayName(context, uri)
                val destFile = File(gifDir(context), "$id.gif")

                val input = context.contentResolver.openInputStream(uri) ?: return@runCatching null
                var totalBytes = 0L
                input.use { inStream ->
                    FileOutputStream(destFile).use { outStream ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = inStream.read(buffer)
                            if (read == -1) break
                            totalBytes += read
                            if (totalBytes > MAX_GIF_BYTES) {
                                outStream.flush()
                                destFile.delete()
                                return@runCatching null
                            }
                            outStream.write(buffer, 0, read)
                        }
                        outStream.flush()
                    }
                }
                if (totalBytes <= 0L) {
                    destFile.delete()
                    return@runCatching null
                }

                val item = UploadedGifEmoji(
                    id = id,
                    label = label,
                    filePath = destFile.absolutePath,
                    addedAtMillis = System.currentTimeMillis()
                )
                val updated = listOf(item) + loadUploadedGifs(context)
                saveUploadedGifsList(context, updated)
                item
            }.getOrNull()
        }

    data class SampleEmojiGifItem(
        val label: String,
        val assetPath: String
    )

    val SAMPLE_EMOJI_GIFS: List<SampleEmojiGifItem> = listOf(
        SampleEmojiGifItem("Disco Glow", "sample_gifs/sample_disco_glow.gif"),
        SampleEmojiGifItem("Golden Sparkle", "sample_gifs/sample_golden_stars.gif"),
        SampleEmojiGifItem("Cyber Pulse", "sample_gifs/sample_cyber_pulse.gif"),
        SampleEmojiGifItem("Fire Heart", "sample_gifs/sample_fire_heart.gif")
    )

    /**
     * Copies a bundled sample animated GIF asset into internal storage for Emoji panel.
     */
    suspend fun saveUploadedGifFromAsset(
        context: Context,
        assetPath: String,
        label: String
    ): UploadedGifEmoji? = withContext(Dispatchers.IO) {
        runCatching {
            val id = "gif_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
            val destFile = File(gifDir(context), "$id.gif")
            context.assets.open(assetPath).use { inStream ->
                FileOutputStream(destFile).use { outStream ->
                    inStream.copyTo(outStream)
                }
            }
            val item = UploadedGifEmoji(
                id = id,
                label = label,
                filePath = destFile.absolutePath,
                addedAtMillis = System.currentTimeMillis()
            )
            val updated = listOf(item) + loadUploadedGifs(context)
            saveUploadedGifsList(context, updated)
            item
        }.getOrNull()
    }

    fun deleteUploadedGifs(context: Context, idsToDelete: Set<String>): List<UploadedGifEmoji> {
        if (idsToDelete.isEmpty()) return loadUploadedGifs(context)
        val current = loadUploadedGifs(context)
        val (toDelete, remaining) = current.partition { it.id in idsToDelete }
        toDelete.forEach { item ->
            runCatching { File(item.filePath).delete() }
        }
        saveUploadedGifsList(context, remaining)
        return remaining
    }

    fun loadDeletedBuiltinEmojis(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_DELETED_BUILTIN_EMOJIS, emptySet())?.toSet() ?: emptySet()

    fun addDeletedBuiltinEmojis(context: Context, emojisToDelete: Set<String>): Set<String> {
        if (emojisToDelete.isEmpty()) return loadDeletedBuiltinEmojis(context)
        val updated = loadDeletedBuiltinEmojis(context) + emojisToDelete
        prefs(context).edit().putStringSet(KEY_DELETED_BUILTIN_EMOJIS, updated).apply()
        return updated
    }
}
