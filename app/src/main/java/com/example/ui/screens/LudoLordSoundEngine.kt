package com.example.ui.screens

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Zero-asset procedural PCM sound engine for Ludo Lord gifts, chai pour, captures, and dice.
 * Uses a single daemon executor and MODE_STATIC AudioTrack with safe fallbacks.
 */
object LudoLordSoundEngine {
    private const val SAMPLE_RATE = 22050
    private val audioExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "LudoLordAudioThread").apply { isDaemon = true }
    }

    @Volatile
    var isMuted: Boolean = false

    fun playGiftSound(throwable: LudoLordThrowable) {
        if (isMuted) return
        val samples = when (throwable) {
            LudoLordThrowable.CHAPPAL -> synthChappalSlap()
            LudoLordThrowable.TAMATAR -> synthTomatoSplat()
            LudoLordThrowable.CHAI -> synthKettleChaiPour()
            LudoLordThrowable.ROSE -> synthRoseChime()
            LudoLordThrowable.BELL -> synthBellRing()
            LudoLordThrowable.THUMBS_UP -> synthThumbsUpPop()
        }
        playPcmAsync(samples)
    }

    fun playCaptureSound() {
        if (isMuted) return
        playPcmAsync(synthGotiCapture())
    }

    fun playDiceRollSound() {
        if (isMuted) return
        playPcmAsync(synthDiceRattle())
    }

    fun playHomeSound() {
        if (isMuted) return
        playPcmAsync(synthHomeFanfare())
    }

    private fun playPcmAsync(samples: ShortArray) {
        if (samples.isEmpty()) return
        audioExecutor.execute {
            try {
                val byteCount = samples.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(byteCount)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                val durationMs = (samples.size * 1000L) / SAMPLE_RATE + 120L
                Thread.sleep(durationMs)
                try {
                    track.stop()
                } catch (_: Throwable) {
                }
                track.release()
            } catch (_: Throwable) {
                // Safe no-op in headless/JVM test environments without audio hardware
            }
        }
    }

    // 1. Chappal: Crisp slap transient + comedic downward-upward boing
    private fun synthChappalSlap(): ShortArray {
        val durationSec = 0.42
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        val rng = Random(11)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val slapEnv = exp(-t * 36.0)
            val slapNoise = (rng.nextDouble() * 2.0 - 1.0) * slapEnv * 0.85
            val boingFreq = if (t < 0.14) {
                440.0 - (t / 0.14) * 260.0
            } else {
                180.0 + ((t - 0.14) / 0.28) * 160.0
            }
            phase += 2.0 * PI * boingFreq / SAMPLE_RATE
            val boingEnv = if (t < 0.04) t / 0.04 else exp(-(t - 0.04) * 7.5)
            val boing = sin(phase) * boingEnv * 0.65
            out[i] = clampToShort((slapNoise + boing) * 0.85)
        }
        return out
    }

    // 2. Tamatar: Low thump + juicy wet squelchy splat
    private fun synthTomatoSplat(): ShortArray {
        val durationSec = 0.38
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        val rng = Random(22)
        var lowPass = 0.0
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val freq = 170.0 * exp(-t * 9.0) + 52.0
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val thud = sin(phase) * exp(-t * 14.0) * 0.75

            val rawNoise = rng.nextDouble() * 2.0 - 1.0
            lowPass = lowPass * 0.72 + rawNoise * 0.28
            val squelchMod = 0.55 + 0.45 * sin(2.0 * PI * 32.0 * t)
            val splatEnv = if (t < 0.02) t / 0.02 else exp(-(t - 0.02) * 11.0)
            val splat = lowPass * squelchMod * splatEnv * 0.95

            out[i] = clampToShort((thud + splat) * 0.85)
        }
        return out
    }

    // 3. Safed Ketli Chai Pour: Warm bubbling pour stream + ceramic cup clink at end
    private fun synthKettleChaiPour(): ShortArray {
        val durationSec = 0.88
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        val rng = Random(33)
        var lp1 = 0.0
        var lp2 = 0.0
        var bubblePhase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            // Pour stream noise smoothed into warm liquid texture
            val white = rng.nextDouble() * 2.0 - 1.0
            lp1 = lp1 * 0.60 + white * 0.40
            lp2 = lp2 * 0.78 + lp1 * 0.22
            val pourWindow = when {
                t < 0.08 -> t / 0.08
                t < 0.66 -> 1.0
                else -> ((0.76 - t) / 0.10).coerceAtLeast(0.0)
            }
            val bubbleFreq = 420.0 + (t * 480.0) + 95.0 * sin(2.0 * PI * 14.0 * t)
            bubblePhase += 2.0 * PI * bubbleFreq / SAMPLE_RATE
            val bubble = sin(bubblePhase) * (0.3 + 0.7 * kotlin.math.abs(sin(2.0 * PI * 9.5 * t)))
            val liquid = (lp1 * 0.45 + lp2 * 0.45 + bubble * 0.22) * pourWindow * 0.65

            // Crisp teacup clink near end (0.64s..0.88s)
            val clink = if (t >= 0.62) {
                val ct = t - 0.62
                val cEnv = exp(-ct * 22.0)
                (sin(2.0 * PI * 1860.0 * ct) * 0.55 + sin(2.0 * PI * 2940.0 * ct) * 0.35) * cEnv * 0.75
            } else {
                0.0
            }
            out[i] = clampToShort((liquid + clink) * 0.88)
        }
        return out
    }

    // 4. Gulab / Rose: Sparkling ascending harp arpeggio
    private fun synthRoseChime(): ShortArray {
        val notes = listOf(1046.5, 1318.5, 1568.0, 1975.5, 2093.0) // C6 E6 G6 B6 C7
        val durationSec = 0.65
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            var sum = 0.0
            notes.forEachIndexed { idx, freq ->
                val start = idx * 0.065
                if (t >= start) {
                    val nt = t - start
                    val env = (if (nt < 0.01) nt / 0.01 else 1.0) * exp(-nt * 8.5)
                    sum += (sin(2.0 * PI * freq * nt) * 0.7 + sin(2.0 * PI * freq * 2.0 * nt) * 0.2) * env
                }
            }
            out[i] = clampToShort(sum * 0.36)
        }
        return out
    }

    // 5. Bell: Classic metallic double alarm bell ring
    private fun synthBellRing(): ShortArray {
        val durationSec = 0.68
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        val strikeTimes = listOf(0.0, 0.06, 0.12, 0.18, 0.30, 0.36, 0.42, 0.48)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            var sum = 0.0
            strikeTimes.forEach { st ->
                if (t >= st) {
                    val dt = t - st
                    val env = exp(-dt * 18.0)
                    sum += (sin(2.0 * PI * 1568.0 * dt) * 0.6 +
                        sin(2.0 * PI * 2349.0 * dt) * 0.45 +
                        sin(2.0 * PI * 3136.0 * dt) * 0.25) * env
                }
            }
            out[i] = clampToShort(sum * 0.35)
        }
        return out
    }

    // 6. Thumbs Up / Like: Bright upbeat 2-note pop chime
    private fun synthThumbsUpPop(): ShortArray {
        val durationSec = 0.34
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val n1 = sin(2.0 * PI * 784.0 * t) * exp(-t * 14.0) * 0.65
            val n2 = if (t >= 0.08) {
                val dt = t - 0.08
                (sin(2.0 * PI * 1174.6 * dt) * 0.7 + sin(2.0 * PI * 1760.0 * dt) * 0.25) * exp(-dt * 11.0)
            } else 0.0
            out[i] = clampToShort((n1 + n2) * 0.7)
        }
        return out
    }

    // 7. Goti Capture ("Goti kaatne par awaz"): Bold smash + crisp slice + victory sting
    private fun synthGotiCapture(): ShortArray {
        val durationSec = 0.52
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        val rng = Random(77)
        var boomPhase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            // Impact punch (0..0.18s)
            val boomFreq = 220.0 * exp(-t * 14.0) + 55.0
            boomPhase += 2.0 * PI * boomFreq / SAMPLE_RATE
            val boom = sin(boomPhase) * exp(-t * 12.0) * 0.85
            val slice = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 28.0) * 0.55

            // Sharp victory double-tone sting (0.06s & 0.17s)
            val sting1 = if (t >= 0.04) {
                val dt = t - 0.04
                sin(2.0 * PI * 880.0 * dt) * exp(-dt * 12.0) * 0.45
            } else 0.0
            val sting2 = if (t >= 0.14) {
                val dt = t - 0.14
                (sin(2.0 * PI * 1318.5 * dt) * 0.65 + sin(2.0 * PI * 1975.5 * dt) * 0.25) * exp(-dt * 9.0) * 0.65
            } else 0.0

            out[i] = clampToShort((boom + slice + sting1 + sting2) * 0.85)
        }
        return out
    }

    // 8. Dice roll wooden rattle
    private fun synthDiceRattle(): ShortArray {
        val durationSec = 0.24
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        val clicks = listOf(0.0, 0.065, 0.135)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            var sum = 0.0
            clicks.forEachIndexed { idx, ct ->
                if (t >= ct) {
                    val dt = t - ct
                    val freq = 620.0 + idx * 140.0
                    sum += sin(2.0 * PI * freq * dt) * exp(-dt * 55.0) * 0.55
                }
            }
            out[i] = clampToShort(sum)
        }
        return out
    }

    // 9. Pawn reaches home center fanfare
    private fun synthHomeFanfare(): ShortArray {
        val notes = listOf(1046.5, 1318.5, 1568.0)
        val durationSec = 0.46
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            var sum = 0.0
            notes.forEachIndexed { idx, f ->
                val st = idx * 0.08
                if (t >= st) {
                    val dt = t - st
                    sum += sin(2.0 * PI * f * dt) * exp(-dt * 9.0) * 0.5
                }
            }
            out[i] = clampToShort(sum * 0.75)
        }
        return out
    }

    private fun clampToShort(v: Double): Short {
        val clamped = v.coerceIn(-1.0, 1.0)
        return (clamped * Short.MAX_VALUE).toInt().toShort()
    }
}
