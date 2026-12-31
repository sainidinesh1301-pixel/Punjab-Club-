package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

data class PunjabiTrack(
    val id: Int,
    val title: String,
    val artist: String,
    val bpm: Int,
    val melodyHz: DoubleArray,
    val chordHz: DoubleArray,
    val bassHz: Double
)

object PunjabiPlaylist {
    val tracks: List<PunjabiTrack> = listOf(
        PunjabiTrack(
            id = 0,
            title = "High Rated Gabru",
            artist = "Punjabi Beat Preview",
            bpm = 114,
            melodyHz = doubleArrayOf(392.0, 440.0, 493.88, 523.25, 493.88, 440.0, 392.0, 329.63),
            chordHz = doubleArrayOf(196.0, 246.94, 293.66),
            bassHz = 98.0
        ),
        PunjabiTrack(
            id = 1,
            title = "Lemonade - Diljit",
            artist = "Punjabi Beat Preview",
            bpm = 106,
            melodyHz = doubleArrayOf(329.63, 392.0, 440.0, 523.25, 440.0, 392.0, 349.23, 329.63),
            chordHz = doubleArrayOf(164.81, 196.0, 246.94),
            bassHz = 82.41
        ),
        PunjabiTrack(
            id = 2,
            title = "Softly - Karan Aujla",
            artist = "Punjabi Beat Preview",
            bpm = 96,
            melodyHz = doubleArrayOf(293.66, 349.23, 440.0, 392.0, 349.23, 329.63, 293.66, 349.23),
            chordHz = doubleArrayOf(146.83, 174.61, 220.0),
            bassHz = 73.42
        ),
        PunjabiTrack(
            id = 3,
            title = "295 - Sidhu Moose Wala",
            artist = "Punjabi Beat Preview",
            bpm = 90,
            melodyHz = doubleArrayOf(261.63, 311.13, 349.23, 392.0, 349.23, 311.13, 293.66, 261.63),
            chordHz = doubleArrayOf(130.81, 155.56, 196.0),
            bassHz = 65.41
        )
    )
}

/**
 * Polyphonic on-device PCM synth player generating warm pad chords, pluck melody,
 * bassline, and light dhol percussion for the 4 room tracks without external assets.
 */
class PunjabiBeatPlayer {
    private val sampleRate = 22050
    private var playJob: Job? = null
    private var audioTrack: AudioTrack? = null
    private val scope = CoroutineScope(Dispatchers.Default)
    @Volatile
    private var currentVolume: Float = 1f

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        currentVolume = clamped
        runCatching { audioTrack?.setVolume(clamped) }
    }

    fun play(track: PunjabiTrack) {
        stop()
        playJob = scope.launch {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(sampleRate / 2)

            val trackOut = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            audioTrack = trackOut
            runCatching {
                trackOut.setVolume(currentVolume)
                trackOut.play()
            }

            val stepSamples = (sampleRate * 60.0 / track.bpm / 2.0).toInt().coerceAtLeast(1024)
            val buffer = ShortArray(stepSamples)
            var step = 0

            while (isActive) {
                val melodyFreq = track.melodyHz[step % track.melodyHz.size]
                val harmonicShift = if ((step / 8) % 2 == 0) 1.0 else 0.8909 // subtle bar shift
                val isKick = step % 2 == 0
                val isDholOff = step % 4 == 3
                val bassFreq = track.bassHz * harmonicShift

                for (i in 0 until stepSamples) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-t * 6.5)
                    // Pluck melody with warm 2nd harmonic
                    val f = melodyFreq * harmonicShift
                    val melody = (sin(2.0 * PI * f * t) + 0.3 * sin(4.0 * PI * f * t)) * 0.20 * env
                    // Soft ambient pad chord
                    val pad = (sin(2.0 * PI * track.chordHz[0] * harmonicShift * t) +
                        sin(2.0 * PI * track.chordHz[1] * harmonicShift * t) +
                        sin(2.0 * PI * track.chordHz[2] * harmonicShift * t)) * 0.055
                    // Warm sub bass
                    val bass = sin(2.0 * PI * bassFreq * t) * 0.22 * exp(-t * 4.2)
                    // Soft kick & dhol accent
                    val kick = if (isKick) {
                        val drop = 110.0 * exp(-t * 28.0) + 46.0
                        sin(2.0 * PI * drop * t) * 0.28 * exp(-t * 14.0)
                    } else 0.0
                    val dhol = if (isDholOff) {
                        sin(2.0 * PI * 215.0 * t) * 0.16 * exp(-t * 18.0)
                    } else 0.0

                    val mixed = (melody + pad + bass + kick + dhol).coerceIn(-0.92, 0.92)
                    buffer[i] = (mixed * Short.MAX_VALUE).toInt().toShort()
                }

                val written = runCatching {
                    trackOut.write(buffer, 0, buffer.size)
                }.getOrDefault(-1)
                if (written < 0) break
                step++
            }

            runCatching {
                trackOut.stop()
                trackOut.release()
            }
            if (audioTrack === trackOut) {
                audioTrack = null
            }
        }
    }

    fun stop() {
        playJob?.cancel()
        playJob = null
        val old = audioTrack
        audioTrack = null
        if (old != null) {
            runCatching {
                old.pause()
                old.flush()
                old.stop()
                old.release()
            }
        }
    }
}
