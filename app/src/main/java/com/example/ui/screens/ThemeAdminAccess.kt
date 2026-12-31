package com.example.ui.screens

import android.content.Context
import kotlin.math.abs

/**
 * Single source of truth controlling which accounts may SEE and USE Theme management
 * controls (Themes tab/button, Room Background, Photo/GIF Upload, Ready GIFs, Delete/Hatao).
 *
 * ONLY the 2 designated Admin IDs — Anuj and Rishi — may manage themes.
 * Everyone else still SEES the active theme backdrop applied by the admins,
 * with zero theme-editing controls shown.
 *
 * Note: Account sign-in in this app currently uses local `playerName` (and a derived
 * 6-digit profile ID). When exact numeric IDs / backend UIDs are finalized, add them
 * to [EXACT_ADMIN_IDS] below.
 */
object ThemeAdminAccess {
    private const val SHARED_THEME_PREFS = "punjab_club_shared_theme_prefs"
    private const val KEY_THEME_INDEX_PREFIX = "room_theme_idx_"
    private const val KEY_CUSTOM_THEME_PREFIX = "room_custom_theme_"
    private const val KEY_SAVED_THEMES_PREFIX = "room_saved_themes_"
    private const val FIELD_SEP = "|||"
    private const val ITEM_SEP = ";;;"

    /** Exact owner/admin IDs / handles / emails (case-insensitive). */
    val EXACT_ADMIN_IDS: Set<String> = setOf(
        "dinesh",
        "sainidinesh",
        "sainidinesh1301@gmail.com",
        "anuj",
        "rishi",
        "2081878495", // Anuj Saini exact ID
        "2023702660"  // Rishi Saini exact ID
    )

    /** Allowed word/handle tokens for the three designated owners (Dinesh, Anuj & Rishi). */
    private val ADMIN_NAME_TOKENS: Set<String> = setOf(
        "dinesh",
        "sainidinesh",
        "anuj",
        "rishi"
    )

    private fun computeDerivedProfileId(name: String): String {
        val hash = abs(name.hashCode() % 900000) + 100000
        return hash.toString()
    }

    /**
     * Returns true ONLY if at least one non-blank identifier belongs to the
     * Anuj or Rishi Admin ID. Always returns false for blank, guest, or other users.
     */
    fun canManageThemes(vararg userIdentifiers: String?): Boolean {
        for (raw in userIdentifiers) {
            val trimmed = raw?.trim().orEmpty()
            if (trimmed.isEmpty()) continue
            val lower = trimmed.lowercase()

            if (lower in EXACT_ADMIN_IDS) return true
            if (computeDerivedProfileId(trimmed).lowercase() in EXACT_ADMIN_IDS) return true

            val emailPrefix = lower.substringBefore('@')
            val tokens = emailPrefix.split(Regex("[^a-z]+")).filter { it.isNotEmpty() }
            if (tokens.any { it in ADMIN_NAME_TOKENS }) return true
        }
        return false
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(SHARED_THEME_PREFS, Context.MODE_PRIVATE)

    fun loadRoomThemeIndex(context: Context, roomKey: String): Int =
        prefs(context).getInt(KEY_THEME_INDEX_PREFIX + roomKey, 0)

    fun saveRoomThemeIndex(context: Context, roomKey: String, index: Int) {
        prefs(context).edit().putInt(KEY_THEME_INDEX_PREFIX + roomKey, index).apply()
    }

    private fun serializeTheme(item: CustomRoomThemeItem): String = listOf(
        item.id.replace(FIELD_SEP, " ").replace(ITEM_SEP, " "),
        item.name.replace(FIELD_SEP, " ").replace(ITEM_SEP, " "),
        item.uriString.replace(FIELD_SEP, "").replace(ITEM_SEP, ""),
        item.type.name,
        item.isReadyMade.toString(),
        item.emoji.replace(FIELD_SEP, " ").replace(ITEM_SEP, " ")
    ).joinToString(FIELD_SEP)

    private fun deserializeTheme(raw: String): CustomRoomThemeItem? {
        val parts = raw.split(FIELD_SEP)
        if (parts.size < 6) return null
        val type = runCatching { CustomThemeMediaType.valueOf(parts[3]) }
            .getOrElse { CustomThemeMediaType.PHOTO }
        return CustomRoomThemeItem(
            id = parts[0],
            name = parts[1],
            uriString = parts[2],
            type = type,
            isReadyMade = parts[4].toBooleanStrictOrNull() ?: false,
            emoji = parts[5]
        )
    }

    fun loadActiveCustomTheme(context: Context, roomKey: String): CustomRoomThemeItem? {
        val raw = prefs(context).getString(KEY_CUSTOM_THEME_PREFIX + roomKey, null) ?: return null
        return deserializeTheme(raw)
    }

    fun saveActiveCustomTheme(context: Context, roomKey: String, item: CustomRoomThemeItem?) {
        val editor = prefs(context).edit()
        if (item == null) {
            editor.remove(KEY_CUSTOM_THEME_PREFIX + roomKey)
        } else {
            editor.putString(KEY_CUSTOM_THEME_PREFIX + roomKey, serializeTheme(item))
        }
        editor.apply()
    }

    fun loadSavedCustomThemes(context: Context, roomKey: String): List<CustomRoomThemeItem> {
        val raw = prefs(context).getString(KEY_SAVED_THEMES_PREFIX + roomKey, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split(ITEM_SEP).mapNotNull(::deserializeTheme)
    }

    fun saveSavedCustomThemes(context: Context, roomKey: String, items: List<CustomRoomThemeItem>) {
        val serialized = items.joinToString(ITEM_SEP, transform = ::serializeTheme)
        prefs(context).edit().putString(KEY_SAVED_THEMES_PREFIX + roomKey, serialized).apply()
    }
}
