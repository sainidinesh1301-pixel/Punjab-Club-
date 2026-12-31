package com.example.audio

import android.content.ContentUris
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class RoomMusicTrack(
    val id: String,
    val title: String,
    val artist: String,
    val uriString: String? = null,
    val synthTrackId: Int? = null
)

@Stable
class RoomMusicController(private val appContext: Context) {
    private val prefs = appContext.getSharedPreferences("punjab_room_music", Context.MODE_PRIVATE)
    private val beatPlayer = PunjabiBeatPlayer()
    private var mediaPlayer: MediaPlayer? = null
    private var isMediaPlayerPaused = false

    val playlist = mutableStateListOf<RoomMusicTrack>()
    var currentIndex by mutableIntStateOf(-1)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var volumePercent by mutableIntStateOf(100)
        private set

    val currentTrack: RoomMusicTrack?
        get() = playlist.getOrNull(currentIndex)

    init {
        loadSavedPlaylist()
    }

    private fun loadSavedPlaylist() {
        val raw = prefs.getString("playlist_json", null) ?: return
        runCatching {
            val arr = JSONArray(raw)
            playlist.clear()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                playlist.add(
                    RoomMusicTrack(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        artist = obj.optString("artist", "<unknown>"),
                        uriString = obj.optString("uri").takeIf { it.isNotBlank() },
                        synthTrackId = if (obj.has("synthId") && !obj.isNull("synthId")) obj.getInt("synthId") else null
                    )
                )
            }
            if (playlist.isNotEmpty()) {
                currentIndex = prefs.getInt("last_index", 0).coerceIn(0, playlist.lastIndex)
            }
        }
        volumePercent = prefs.getInt("volume", 100).coerceIn(0, 100)
        beatPlayer.setVolume(volumePercent / 100f)
    }

    private fun savePlaylist() {
        runCatching {
            val arr = JSONArray()
            playlist.forEach { t ->
                arr.put(
                    JSONObject().apply {
                        put("id", t.id)
                        put("title", t.title)
                        put("artist", t.artist)
                        put("uri", t.uriString ?: "")
                        put("synthId", t.synthTrackId)
                    }
                )
            }
            prefs.edit()
                .putString("playlist_json", arr.toString())
                .putInt("last_index", currentIndex)
                .putInt("volume", volumePercent)
                .apply()
        }
    }

    fun setVolume(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        volumePercent = clamped
        val vol = clamped / 100f
        runCatching { mediaPlayer?.setVolume(vol, vol) }
        beatPlayer.setVolume(vol)
        prefs.edit().putInt("volume", clamped).apply()
    }

    fun addTracks(tracks: List<RoomMusicTrack>) {
        if (tracks.isEmpty()) return
        val existingIds = playlist.map { it.id }.toMutableSet()
        var addedAny = false
        tracks.forEach { t ->
            if (existingIds.add(t.id)) {
                playlist.add(t)
                addedAny = true
            }
        }
        if (currentIndex !in playlist.indices && playlist.isNotEmpty()) {
            currentIndex = 0
        }
        if (addedAny) savePlaylist()
    }

    fun removeTracks(ids: Set<String>) {
        if (ids.isEmpty()) return
        val playingId = currentTrack?.id
        playlist.removeAll { it.id in ids }
        if (playlist.isEmpty()) {
            stopPlayback()
            currentIndex = -1
        } else if (playingId != null && playingId in ids) {
            stopPlayback()
            currentIndex = currentIndex.coerceIn(0, playlist.lastIndex)
        } else if (playingId != null) {
            currentIndex = playlist.indexOfFirst { it.id == playingId }.coerceAtLeast(0)
        }
        savePlaylist()
    }

    fun playTrack(index: Int) {
        val track = playlist.getOrNull(index) ?: return
        currentIndex = index
        savePlaylist()
        startTrackAudio(track)
    }

    fun togglePlayPause() {
        if (playlist.isEmpty()) return
        if (currentIndex !in playlist.indices) {
            playTrack(0)
            return
        }
        if (isPlaying) {
            pausePlayback()
        } else {
            resumeOrStartCurrent()
        }
    }

    fun nextTrack() {
        if (playlist.isEmpty()) return
        val next = (currentIndex + 1) % playlist.size
        playTrack(next)
    }

    fun prevTrack() {
        if (playlist.isEmpty()) return
        val prev = if (currentIndex <= 0) playlist.lastIndex else currentIndex - 1
        playTrack(prev)
    }

    fun stopPlayback() {
        isPlaying = false
        isMediaPlayerPaused = false
        beatPlayer.stop()
        releaseMediaPlayer()
    }

    private fun pausePlayback() {
        isPlaying = false
        beatPlayer.stop()
        val mp = mediaPlayer
        if (mp != null) {
            runCatching {
                if (mp.isPlaying) {
                    mp.pause()
                    isMediaPlayerPaused = true
                }
            }
        }
    }

    private fun resumeOrStartCurrent() {
        val track = currentTrack ?: return
        val mp = mediaPlayer
        if (track.uriString != null && mp != null && isMediaPlayerPaused) {
            val vol = volumePercent / 100f
            runCatching {
                mp.setVolume(vol, vol)
                mp.start()
                isMediaPlayerPaused = false
                isPlaying = true
                return
            }
        }
        startTrackAudio(track)
    }

    private fun startTrackAudio(track: RoomMusicTrack) {
        beatPlayer.stop()
        releaseMediaPlayer()
        isMediaPlayerPaused = false

        val vol = volumePercent / 100f
        if (!track.uriString.isNullOrBlank()) {
            val uri = Uri.parse(track.uriString)
            val created = runCatching {
                MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    setDataSource(appContext, uri)
                    setVolume(vol, vol)
                    setOnCompletionListener {
                        nextTrack()
                    }
                    setOnErrorListener { _, _, _ ->
                        this@RoomMusicController.isPlaying = false
                        true
                    }
                    prepare()
                    start()
                }
            }.getOrNull()
            if (created != null) {
                mediaPlayer = created
                isPlaying = true
                return
            }
        }

        // Fallback or built-in Punjab Club synth track (real audible room beat!)
        val synth = PunjabiPlaylist.tracks.find { it.id == track.synthTrackId }
            ?: PunjabiPlaylist.tracks[absIndex(track.title.hashCode(), PunjabiPlaylist.tracks.size)]
        beatPlayer.setVolume(vol)
        beatPlayer.play(synth)
        isPlaying = true
    }

    private fun absIndex(hash: Int, size: Int): Int = ((hash % size) + size) % size

    private fun releaseMediaPlayer() {
        val old = mediaPlayer
        mediaPlayer = null
        if (old != null) {
            runCatching {
                if (old.isPlaying) old.stop()
                old.reset()
                old.release()
            }
        }
    }

    suspend fun scanPhoneAudioTracks(): List<RoomMusicTrack> = withContext(Dispatchers.IO) {
        val found = mutableListOf<RoomMusicTrack>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION
        )
        runCatching {
            appContext.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                "${MediaStore.Audio.Media.DURATION} >= ?",
                arrayOf("2000"),
                "${MediaStore.Audio.Media.DATE_ADDED} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                while (cursor.moveToNext() && found.size < 250) {
                    val audioId = cursor.getLong(idCol)
                    val title = cursor.getString(titleCol)?.takeIf { it.isNotBlank() } ?: "Audio Track $audioId"
                    val rawArtist = cursor.getString(artistCol)
                    val artist = if (rawArtist.isNullOrBlank() || rawArtist == "<unknown>") "<unknown>" else rawArtist
                    val contentUri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, audioId)
                    found.add(
                        RoomMusicTrack(
                            id = "device_$audioId",
                            title = title,
                            artist = artist,
                            uriString = contentUri.toString()
                        )
                    )
                }
            }
        }

        // Also include Punjab Club built-in live beats so playback always works even when device has 0 MP3s
        PunjabiPlaylist.tracks.forEach { pTrack ->
            found.add(
                RoomMusicTrack(
                    id = "club_synth_${pTrack.id}",
                    title = pTrack.title,
                    artist = pTrack.artist,
                    synthTrackId = pTrack.id
                )
            )
        }
        found
    }

    suspend fun tracksFromPickedUris(uris: List<Uri>): List<RoomMusicTrack> = withContext(Dispatchers.IO) {
        uris.mapNotNull { uri ->
            runCatching {
                runCatching {
                    appContext.contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                var displayName: String? = null
                appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                    if (c.moveToFirst()) {
                        val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) displayName = c.getString(idx)
                    }
                }
                val retriever = MediaMetadataRetriever()
                var metaTitle: String? = null
                var metaArtist: String? = null
                runCatching {
                    retriever.setDataSource(appContext, uri)
                    metaTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                    metaArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                }
                runCatching { retriever.release() }
                val cleanTitle = metaTitle?.takeIf { it.isNotBlank() }
                    ?: displayName?.substringBeforeLast('.')?.takeIf { it.isNotBlank() }
                    ?: "Phone Song"
                RoomMusicTrack(
                    id = "uri_${uri.toString().hashCode()}",
                    title = cleanTitle,
                    artist = metaArtist?.takeIf { it.isNotBlank() } ?: "<unknown>",
                    uriString = uri.toString()
                )
            }.getOrNull()
        }
    }
}
