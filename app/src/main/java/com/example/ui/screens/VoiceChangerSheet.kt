package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Exact 8 Voice Changer modes matching the user's screenshot:
 * Original, Ethereal, Female, Male, Childish, Heavy Metal, Machinery, Electric Current
 */
enum class VoiceChangerMode(
    val labelEn: String,
    val labelHi: String,
    val ttsPitch: Float,
    val ttsRate: Float,
    val samplePhrase: String,
    val pitchShift: Float,
    val badgeColor: Color
) {
    ORIGINAL(
        labelEn = "Original",
        labelHi = "ओरिजिनल",
        ttsPitch = 1.0f,
        ttsRate = 1.0f,
        samplePhrase = "Hello! Original voice mode is active.",
        pitchShift = 1.0f,
        badgeColor = Color(0xFF38BDF8)
    ),
    ETHEREAL(
        labelEn = "Ethereal",
        labelHi = "ईथेरियल",
        ttsPitch = 1.18f,
        ttsRate = 0.80f,
        samplePhrase = "Welcome to the ethereal spirit voice.",
        pitchShift = 1.08f,
        badgeColor = Color(0xFF22D3EE)
    ),
    FEMALE(
        labelEn = "Female",
        labelHi = "फीमेल",
        ttsPitch = 1.62f,
        ttsRate = 1.04f,
        samplePhrase = "Hi friends! Female voice is on now.",
        pitchShift = 1.38f,
        badgeColor = Color(0xFFFB923C)
    ),
    MALE(
        labelEn = "Male",
        labelHi = "मेल",
        ttsPitch = 0.62f,
        ttsRate = 0.94f,
        samplePhrase = "Hello everyone, deep male voice is ready.",
        pitchShift = 0.74f,
        badgeColor = Color(0xFFDC6B4A)
    ),
    CHILDISH(
        labelEn = "Childish",
        labelHi = "बच्चा",
        ttsPitch = 1.92f,
        ttsRate = 1.24f,
        samplePhrase = "Yay! Cute baby voice activated!",
        pitchShift = 1.62f,
        badgeColor = Color(0xFFFB7185)
    ),
    HEAVY_METAL(
        labelEn = "Heavy Metal",
        labelHi = "हेवी मेटल",
        ttsPitch = 0.50f,
        ttsRate = 0.88f,
        samplePhrase = "Heavy metal rock voice power!",
        pitchShift = 0.68f,
        badgeColor = Color(0xFF3B82F6)
    ),
    MACHINERY(
        labelEn = "Machinery",
        labelHi = "मशीनरी",
        ttsPitch = 0.78f,
        ttsRate = 0.88f,
        samplePhrase = "Machinery robot voice online.",
        pitchShift = 0.86f,
        badgeColor = Color(0xFF64748B)
    ),
    ELECTRIC_CURRENT(
        labelEn = "Electric Current",
        labelHi = "इलेक्ट्रिक करंट",
        ttsPitch = 1.36f,
        ttsRate = 1.16f,
        samplePhrase = "Zap! Electric current voice mode!",
        pitchShift = 1.22f,
        badgeColor = Color(0xFFFACC15)
    )
}

/**
 * Offline real-time Voice Changer engine:
 * 1) Plays an unmistakable PCM DSP signature sound + pitched TTS preview immediately when any mode is tapped.
 * 2) When RECORD_AUDIO permission is granted and Live Mic FX is ON, processes real microphone audio
 *    through per-mode DSP (pitch shift, reverb echo, overdrive growl, robot ring-mod, electric zap).
 */
class VoiceChangerAudioEngine(private val context: Context) {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var currentMode: VoiceChangerMode = VoiceChangerMode.ORIGINAL

    @Volatile
    private var isLiveRunning: Boolean = false

    private var previewJob: Job? = null
    private var liveJob: Job? = null
    private var tts: TextToSpeech? = null
    @Volatile
    private var ttsReady: Boolean = false
    @Volatile
    private var ttsInitAttempted: Boolean = false

    private fun ensureTtsInitialized(pendingMode: VoiceChangerMode? = null) {
        if (ttsInitAttempted) return
        ttsInitAttempted = true
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    runCatching {
                        tts?.language = Locale("en", "IN")
                    }
                    ttsReady = true
                    if (pendingMode != null) {
                        runCatching {
                            tts?.setPitch(pendingMode.ttsPitch)
                            tts?.setSpeechRate(pendingMode.ttsRate)
                            tts?.speak(pendingMode.samplePhrase, TextToSpeech.QUEUE_FLUSH, null, "vc_${pendingMode.name}")
                        }
                    }
                }
            }
        }
    }

    fun hasMicPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun updateMode(mode: VoiceChangerMode) {
        currentMode = mode
    }

    fun playPreview(mode: VoiceChangerMode) {
        currentMode = mode
        previewJob?.cancel()
        previewJob = scope.launch {
            // Always play unmistakable offline DSP sound effect first
            playSignaturePcm(mode)
            // Lazily initialize and speak a short phrase using matching pitch & speed
            if (ttsReady) {
                runCatching {
                    tts?.setPitch(mode.ttsPitch)
                    tts?.setSpeechRate(mode.ttsRate)
                    tts?.speak(mode.samplePhrase, TextToSpeech.QUEUE_FLUSH, null, "vc_${mode.name}")
                }
            } else {
                ensureTtsInitialized(mode)
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun startLiveMic(mode: VoiceChangerMode): Boolean {
        currentMode = mode
        if (!hasMicPermission()) return false
        if (isLiveRunning) return true

        isLiveRunning = true
        liveJob?.cancel()
        liveJob = scope.launch {
            val minRec = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val minPlay = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            if (minRec <= 0 || minPlay <= 0) {
                isLiveRunning = false
                return@launch
            }
            val chunkSize = max(1024, min(minRec, 4096) / 2)
            var recorder: AudioRecord? = null
            var player: AudioTrack? = null
            try {
                recorder = AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    max(minRec, chunkSize * 4)
                )
                if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                    isLiveRunning = false
                    return@launch
                }
                player = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(max(minPlay, chunkSize * 4))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                val inBuf = ShortArray(chunkSize)
                val outBuf = ShortArray(chunkSize)
                val delayLine = FloatArray(sampleRate / 2) // 0.5s echo buffer for Ethereal
                var delayIdx = 0
                var phase = 0.0

                recorder.startRecording()
                player.play()

                while (isActive && isLiveRunning) {
                    val read = recorder.read(inBuf, 0, inBuf.size)
                    if (read <= 0) continue

                    val modeNow = currentMode
                    val pitch = modeNow.pitchShift
                    for (i in 0 until read) {
                        val srcPos = (i * pitch)
                        val i0 = srcPos.toInt().coerceIn(0, read - 1)
                        val i1 = (i0 + 1).coerceIn(0, read - 1)
                        val frac = srcPos - i0
                        var s = ((inBuf[i0] * (1f - frac) + inBuf[i1] * frac) / 32768f)

                        phase += 1.0 / sampleRate
                        when (modeNow) {
                            VoiceChangerMode.ORIGINAL -> Unit
                            VoiceChangerMode.ETHEREAL -> {
                                val tap1 = delayLine[(delayIdx + delayLine.size - 3800) % delayLine.size]
                                val tap2 = delayLine[(delayIdx + delayLine.size - 7900) % delayLine.size]
                                val shimmer = 1f + 0.14f * sin(2.0 * PI * 4.5 * phase).toFloat()
                                val mixed = s * 0.72f + tap1 * 0.42f + tap2 * 0.28f
                                delayLine[delayIdx] = (s + tap1 * 0.35f).coerceIn(-1f, 1f)
                                delayIdx = (delayIdx + 1) % delayLine.size
                                s = mixed * shimmer
                            }
                            VoiceChangerMode.FEMALE -> {
                                s *= 1.15f
                            }
                            VoiceChangerMode.MALE -> {
                                s = tanh((s * 1.45f).toDouble()).toFloat()
                            }
                            VoiceChangerMode.CHILDISH -> {
                                s *= 1.18f
                            }
                            VoiceChangerMode.HEAVY_METAL -> {
                                val subGrowl = sin(2.0 * PI * 58.0 * phase).toFloat()
                                s = tanh((s * 4.6f + subGrowl * abs(s) * 0.9f).toDouble()).toFloat()
                            }
                            VoiceChangerMode.MACHINERY -> {
                                val carrier = sin(2.0 * PI * 92.0 * phase).toFloat()
                                val quant = (s * carrier * 7f).roundToInt() / 7f
                                s = quant * 1.25f
                            }
                            VoiceChangerMode.ELECTRIC_CURRENT -> {
                                val lfo = sin(2.0 * PI * 22.0 * phase).toFloat()
                                val zap = sin(2.0 * PI * (155.0 + 45.0 * lfo) * phase).toFloat()
                                s = (s * (0.65f + 0.55f * zap)).coerceIn(-1f, 1f)
                            }
                        }
                        outBuf[i] = (s.coerceIn(-1f, 1f) * 30000f).toInt().toShort()
                    }
                    player.write(outBuf, 0, read)
                }
            } catch (_: SecurityException) {
                // Mic permission revoked at runtime
            } catch (_: Throwable) {
                // Gracefully stop if mic hardware unavailable on emulator/device
            } finally {
                isLiveRunning = false
                runCatching { recorder?.stop() }
                runCatching { recorder?.release() }
                runCatching { player?.stop() }
                runCatching { player?.release() }
            }
        }
        return true
    }

    fun stopLiveMic() {
        isLiveRunning = false
        liveJob?.cancel()
        liveJob = null
    }

    fun release() {
        stopLiveMic()
        previewJob?.cancel()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        scope.cancel()
    }

    private fun playSignaturePcm(mode: VoiceChangerMode) {
        val durationMs = 580
        val totalSamples = (sampleRate * durationMs) / 1000
        val buffer = ShortArray(totalSamples)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val env = when {
                t < 0.03 -> t / 0.03
                t > 0.44 -> ((0.58 - t) / 0.14).coerceIn(0.0, 1.0)
                else -> 1.0
            }

            val raw: Double = when (mode) {
                VoiceChangerMode.ORIGINAL -> {
                    // Clean warm two-note vocal chime (C4 -> E4)
                    val f = if (t < 0.25) 262.0 else 330.0
                    sin(2.0 * PI * f * t) * 0.58 + sin(2.0 * PI * f * 2 * t) * 0.16
                }
                VoiceChangerMode.ETHEREAL -> {
                    // Airy cosmic ghost shimmer with echo wave
                    val f = 520.0 + 70.0 * sin(2.0 * PI * 3.8 * t)
                    val tail = 0.55 + 0.45 * sin(2.0 * PI * 5.2 * t)
                    (sin(2.0 * PI * f * t) * 0.46 + sin(2.0 * PI * f * 1.5 * t) * 0.26) * tail
                }
                VoiceChangerMode.FEMALE -> {
                    // Bright graceful ascending chime (E5 -> G#5 -> B5)
                    val f = when {
                        t < 0.18 -> 659.0
                        t < 0.36 -> 830.0
                        else -> 988.0
                    }
                    sin(2.0 * PI * f * t) * 0.50 + sin(2.0 * PI * f * 2 * t) * 0.12
                }
                VoiceChangerMode.MALE -> {
                    // Deep resonant bassy baritone tone (A2 -> F#2)
                    val f = if (t < 0.26) 110.0 else 92.5
                    sin(2.0 * PI * f * t) * 0.72 + sin(2.0 * PI * f * 2 * t) * 0.22
                }
                VoiceChangerMode.CHILDISH -> {
                    // Playful bouncy toy-voice melody (C6 -> E6 -> G6 -> E6)
                    val f = when {
                        t < 0.14 -> 1046.0
                        t < 0.28 -> 1318.0
                        t < 0.42 -> 1568.0
                        else -> 1318.0
                    }
                    sin(2.0 * PI * f * t) * 0.48
                }
                VoiceChangerMode.HEAVY_METAL -> {
                    // Distorted heavy rock power-chord growl
                    val wave = sin(2.0 * PI * 82.4 * t) +
                        0.7 * sin(2.0 * PI * 123.5 * t) +
                        0.5 * sin(2.0 * PI * 164.8 * t)
                    tanh(wave * 3.1) * 0.65
                }
                VoiceChangerMode.MACHINERY -> {
                    // Robotic ring-modulated beep-boop sequence
                    val f = when {
                        t < 0.15 -> 240.0
                        t < 0.30 -> 340.0
                        t < 0.45 -> 210.0
                        else -> 390.0
                    }
                    val carrier = sin(2.0 * PI * f * t)
                    val mod = if (sin(2.0 * PI * 76.0 * t) >= 0) 1.0 else -1.0
                    ((carrier * mod) * 4.0).roundToInt() / 6.0
                }
                VoiceChangerMode.ELECTRIC_CURRENT -> {
                    // High-voltage crackling electric zap sweep
                    val f = 420.0 + 380.0 * sin(2.0 * PI * 18.0 * t) + 180.0 * t
                    val buzz = sin(2.0 * PI * f * t) * sin(2.0 * PI * 95.0 * t)
                    tanh(buzz * 2.4) * 0.58
                }
            }
            buffer[i] = (raw * env * 22000.0).toInt().coerceIn(-32767, 32767).toShort()
        }

        var track: AudioTrack? = null
        try {
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 80L)
        } catch (_: Throwable) {
            // Silently ignore if audio output unavailable
        } finally {
            runCatching { track?.stop() }
            runCatching { track?.release() }
        }
    }
}

private val SheetYellowRing = Color(0xFFFACC15)
private val SheetHeaderGray = Color(0xFF8C919C)
private val SheetTextDark = Color(0xFF1F2937)

/**
 * Exact white "Voice Changer" bottom sheet matching the user's screenshot:
 * - Header: "Voice Changer"
 * - 4x2 grid: Original, Ethereal, Female, Male, Childish, Heavy Metal, Machinery, Electric Current
 * - Yellow ring highlight around active voice + instant sound & live mic FX!
 */
@Composable
fun VoiceChangerSheet(
    selectedMode: VoiceChangerMode,
    micOn: Boolean,
    isHindi: Boolean,
    onSelectMode: (VoiceChangerMode) -> Unit,
    onTestVoice: () -> Unit,
    onToggleLiveMic: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val infinite = rememberInfiniteTransition(label = "vc_pulse")
    val pulseScale by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulseScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(onClick = onDismiss)
            .testTag("voice_changer_sheet_backdrop"),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            color = PureWhite,
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {}
                .testTag("voice_changer_sheet")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = bottomInset + 16.dp)
            ) {
                // Header Row matching screenshot: "Voice Changer" + Live Mic FX toggle pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHindi) "Voice Changer • वॉइस चेंजर" else "Voice Changer",
                        color = SheetHeaderGray,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Small Test Sound button
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color(0xFFF3F4F6))
                                .clickable(onClick = onTestVoice)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("vc_test_voice_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VolumeUp,
                                    contentDescription = "Test Voice",
                                    tint = SheetTextDark,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (isHindi) "सुनें" else "Test",
                                    color = SheetTextDark,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                )
                            }
                        }

                        // Live Mic FX indicator/toggle
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(if (micOn) Color(0xFF22C55E) else Color(0xFFFFF8DB))
                                .border(
                                    1.dp,
                                    if (micOn) Color(0xFF16A34A) else SheetYellowRing,
                                    RoundedCornerShape(50.dp)
                                )
                                .clickable(onClick = onToggleLiveMic)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("vc_live_mic_toggle")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (micOn) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                                    contentDescription = "Live Mic",
                                    tint = if (micOn) PureWhite else Color(0xFF92400E),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (micOn) "MIC ON" else "MIC OFF",
                                    color = if (micOn) PureWhite else Color(0xFF92400E),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.5.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Row 1: Original, Ethereal, Female, Male
                val row1 = listOf(
                    VoiceChangerMode.ORIGINAL,
                    VoiceChangerMode.ETHEREAL,
                    VoiceChangerMode.FEMALE,
                    VoiceChangerMode.MALE
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    row1.forEach { mode ->
                        VoiceModeTile(
                            mode = mode,
                            selected = mode == selectedMode,
                            pulseScale = if (mode == selectedMode && micOn) pulseScale else 1f,
                            isHindi = isHindi,
                            onClick = { onSelectMode(mode) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Row 2: Childish, Heavy Metal, Machinery, Electric Current
                val row2 = listOf(
                    VoiceChangerMode.CHILDISH,
                    VoiceChangerMode.HEAVY_METAL,
                    VoiceChangerMode.MACHINERY,
                    VoiceChangerMode.ELECTRIC_CURRENT
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    row2.forEach { mode ->
                        VoiceModeTile(
                            mode = mode,
                            selected = mode == selectedMode,
                            pulseScale = if (mode == selectedMode && micOn) pulseScale else 1f,
                            isHindi = isHindi,
                            onClick = { onSelectMode(mode) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Compact active voice description line
                Text(
                    text = if (isHindi) {
                        "चुनी गई आवाज़: ${selectedMode.labelEn} (${selectedMode.labelHi}) • टैप करें और आवाज़ सुनें"
                    } else {
                        "Selected: ${selectedMode.labelEn} • Tap any voice to hear & apply live"
                    },
                    color = Color(0xFF6B7280),
                    fontFamily = PoppinsFontFamily,
                    fontSize = 11.5.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun VoiceModeTile(
    mode: VoiceChangerMode,
    selected: Boolean,
    pulseScale: Float,
    isHindi: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("vc_mode_${mode.name.lowercase()}")
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(if (mode == VoiceChangerMode.ORIGINAL) PureWhite else Color(0xFFF3F4F6))
                .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) SheetYellowRing else Color(0xFFE5E7EB),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            VoiceAvatarIllustration(mode = mode, modifier = Modifier.size(54.dp))
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = mode.labelEn,
            color = if (selected) Color(0xFF111827) else SheetTextDark,
            fontFamily = PoppinsFontFamily,
            fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Custom crisp Compose vector illustrations matching all 8 characters in the screenshot:
 * 1. Original (Sky blue mic)
 * 2. Ethereal (Cute cyan floating spirit)
 * 3. Female (Smiling blonde/orange-haired girl)
 * 4. Male (Bearded smiling man)
 * 5. Childish (Cute smiling baby face)
 * 6. Heavy Metal (Blue cool robot)
 * 7. Machinery (Silver-grey boxy retro robot)
 * 8. Electric Current (Yellow lightning-eared electric creature)
 */
@Composable
private fun VoiceAvatarIllustration(mode: VoiceChangerMode, modifier: Modifier = Modifier) {
    if (mode == VoiceChangerMode.ORIGINAL) {
        Box(
            modifier = modifier.clip(CircleShape).background(PureWhite),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Mic,
                contentDescription = "Original Voice",
                tint = Color(0xFF5BC6F2),
                modifier = Modifier.size(30.dp)
            )
        }
        return
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        when (mode) {
            VoiceChangerMode.ETHEREAL -> {
                // Soft sky-blue outer aura + cute floating cyan spirit
                drawCircle(Color(0xFFE0F7FA), radius = w * 0.48f, center = Offset(cx, cy))
                val body = Path().apply {
                    moveTo(cx - w * 0.28f, cy + h * 0.20f)
                    lineTo(cx - w * 0.28f, cy - h * 0.05f)
                    cubicTo(cx - w * 0.28f, cy - h * 0.34f, cx + w * 0.28f, cy - h * 0.34f, cx + w * 0.28f, cy - h * 0.05f)
                    lineTo(cx + w * 0.28f, cy + h * 0.20f)
                    quadraticBezierTo(cx + w * 0.16f, cy + h * 0.34f, cx + w * 0.08f, cy + h * 0.20f)
                    quadraticBezierTo(cx, cy + h * 0.36f, cx - w * 0.08f, cy + h * 0.20f)
                    quadraticBezierTo(cx - w * 0.16f, cy + h * 0.34f, cx - w * 0.28f, cy + h * 0.20f)
                    close()
                }
                drawPath(body, color = Color(0xFF5CD6E8))
                // Floating arms
                drawCircle(Color(0xFF7BE3F2), radius = w * 0.09f, center = Offset(cx - w * 0.30f, cy + h * 0.05f))
                drawCircle(Color(0xFF7BE3F2), radius = w * 0.09f, center = Offset(cx + w * 0.30f, cy + h * 0.05f))
                // Little head dots / highlight
                drawCircle(Color(0xFF38B2CC), radius = w * 0.045f, center = Offset(cx - w * 0.08f, cy - h * 0.22f))
                drawCircle(Color(0xFF38B2CC), radius = w * 0.03f, center = Offset(cx + w * 0.09f, cy - h * 0.19f))
                // Cute eyes & blush
                drawCircle(Color(0xFF0E7490), radius = w * 0.045f, center = Offset(cx - w * 0.10f, cy - h * 0.03f))
                drawCircle(Color(0xFF0E7490), radius = w * 0.045f, center = Offset(cx + w * 0.10f, cy - h * 0.03f))
                drawCircle(PureWhite, radius = w * 0.017f, center = Offset(cx - w * 0.115f, cy - h * 0.045f))
                drawCircle(PureWhite, radius = w * 0.017f, center = Offset(cx + w * 0.085f, cy - h * 0.045f))
                // Tiny smile
                drawArc(
                    color = Color(0xFF0E7490),
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(cx - w * 0.06f, cy + h * 0.02f),
                    size = Size(w * 0.12f, h * 0.08f),
                    style = Stroke(width = 3f, cap = StrokeCap.Round)
                )
            }
            VoiceChangerMode.FEMALE -> {
                drawCircle(Color(0xFFFFF3E0), radius = w * 0.48f, center = Offset(cx, cy))
                // Orange-gold bob hair behind face
                drawRoundRect(
                    color = Color(0xFFF59E0B),
                    topLeft = Offset(cx - w * 0.30f, cy - h * 0.32f),
                    size = Size(w * 0.60f, h * 0.66f),
                    cornerRadius = CornerRadius(w * 0.28f, w * 0.28f)
                )
                // Face
                drawOval(
                    color = Color(0xFFFFD1B3),
                    topLeft = Offset(cx - w * 0.22f, cy - h * 0.16f),
                    size = Size(w * 0.44f, h * 0.44f)
                )
                // Swept bangs
                drawArc(
                    color = Color(0xFFFBBF24),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - w * 0.24f, cy - h * 0.28f),
                    size = Size(w * 0.48f, h * 0.32f)
                )
                // Coral collar/shirt hint
                drawArc(
                    color = Color(0xFFEC4899),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - w * 0.24f, cy + h * 0.20f),
                    size = Size(w * 0.48f, h * 0.30f)
                )
                // Rosy cheeks + eyes + open smile
                drawCircle(Color(0xFFFDA4AF), radius = w * 0.055f, center = Offset(cx - w * 0.13f, cy + h * 0.08f))
                drawCircle(Color(0xFFFDA4AF), radius = w * 0.055f, center = Offset(cx + w * 0.13f, cy + h * 0.08f))
                drawCircle(Color(0xFF3E2723), radius = w * 0.036f, center = Offset(cx - w * 0.09f, cy + h * 0.01f))
                drawCircle(Color(0xFF3E2723), radius = w * 0.036f, center = Offset(cx + w * 0.09f, cy + h * 0.01f))
                drawArc(
                    color = Color(0xFFDC2626),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - w * 0.09f, cy + h * 0.08f),
                    size = Size(w * 0.18f, h * 0.12f)
                )
            }
            VoiceChangerMode.MALE -> {
                drawCircle(Color(0xFFFFEDE5), radius = w * 0.48f, center = Offset(cx, cy))
                // Hair top
                drawRoundRect(
                    color = Color(0xFFC2593F),
                    topLeft = Offset(cx - w * 0.25f, cy - h * 0.34f),
                    size = Size(w * 0.50f, h * 0.34f),
                    cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
                )
                // Face
                drawRoundRect(
                    color = Color(0xFFFFD1B3),
                    topLeft = Offset(cx - w * 0.23f, cy - h * 0.18f),
                    size = Size(w * 0.46f, h * 0.48f),
                    cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
                )
                // Beard & jaw
                drawArc(
                    color = Color(0xFFC2593F),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - w * 0.24f, cy + h * 0.04f),
                    size = Size(w * 0.48f, h * 0.32f)
                )
                // Eyes
                drawCircle(Color(0xFF3E2723), radius = w * 0.036f, center = Offset(cx - w * 0.09f, cy - h * 0.02f))
                drawCircle(Color(0xFF3E2723), radius = w * 0.036f, center = Offset(cx + w * 0.09f, cy - h * 0.02f))
                // White happy grin inside beard
                drawArc(
                    color = PureWhite,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - w * 0.09f, cy + h * 0.09f),
                    size = Size(w * 0.18f, h * 0.11f)
                )
            }
            VoiceChangerMode.CHILDISH -> {
                drawCircle(Color(0xFFFFEBEE), radius = w * 0.48f, center = Offset(cx, cy))
                // Ears
                drawCircle(Color(0xFFFFCCB0), radius = w * 0.08f, center = Offset(cx - w * 0.28f, cy + h * 0.02f))
                drawCircle(Color(0xFFFFCCB0), radius = w * 0.08f, center = Offset(cx + w * 0.28f, cy + h * 0.02f))
                // Round chubby baby head
                drawCircle(Color(0xFFFFD8C2), radius = w * 0.28f, center = Offset(cx, cy + h * 0.02f))
                // Cute coral hair cap / curl
                drawArc(
                    color = Color(0xFFEA7256),
                    startAngle = 185f,
                    sweepAngle = 170f,
                    useCenter = true,
                    topLeft = Offset(cx - w * 0.25f, cy - h * 0.29f),
                    size = Size(w * 0.50f, h * 0.34f)
                )
                drawCircle(Color(0xFFEA7256), radius = w * 0.07f, center = Offset(cx + w * 0.02f, cy - h * 0.26f))
                // Rosy cheeks + eyes + cute big mouth
                drawCircle(Color(0xFFFB7185).copy(alpha = 0.7f), radius = w * 0.06f, center = Offset(cx - w * 0.14f, cy + h * 0.08f))
                drawCircle(Color(0xFFFB7185).copy(alpha = 0.7f), radius = w * 0.06f, center = Offset(cx + w * 0.14f, cy + h * 0.08f))
                drawCircle(Color(0xFF3E2723), radius = w * 0.04f, center = Offset(cx - w * 0.10f, cy - h * 0.01f))
                drawCircle(Color(0xFF3E2723), radius = w * 0.04f, center = Offset(cx + w * 0.10f, cy - h * 0.01f))
                drawArc(
                    color = Color(0xFFE11D48),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - w * 0.10f, cy + h * 0.08f),
                    size = Size(w * 0.20f, h * 0.13f)
                )
            }
            VoiceChangerMode.HEAVY_METAL -> {
                drawCircle(Color(0xFFEFF6FF), radius = w * 0.48f, center = Offset(cx, cy))
                // Antenna
                drawLine(Color(0xFF3B82F6), Offset(cx, cy - h * 0.24f), Offset(cx, cy - h * 0.38f), strokeWidth = 5f)
                drawCircle(Color(0xFF60A5FA), radius = w * 0.06f, center = Offset(cx, cy - h * 0.39f))
                // Side ear bolts
                drawRoundRect(Color(0xFF60A5FA), Offset(cx - w * 0.35f, cy - h * 0.06f), Size(w * 0.10f, h * 0.20f), CornerRadius(6f, 6f))
                drawRoundRect(Color(0xFF60A5FA), Offset(cx + w * 0.25f, cy - h * 0.06f), Size(w * 0.10f, h * 0.20f), CornerRadius(6f, 6f))
                // Robot metallic blue helmet
                drawRoundRect(Color(0xFF7BB8F7), Offset(cx - w * 0.27f, cy - h * 0.22f), Size(w * 0.54f, h * 0.48f), CornerRadius(w * 0.16f, w * 0.16f))
                // Dark visor screen
                drawRoundRect(Color(0xFF0F294A), Offset(cx - w * 0.21f, cy - h * 0.11f), Size(w * 0.42f, h * 0.22f), CornerRadius(w * 0.08f, w * 0.08f))
                // Glowing cyan eyes
                drawCircle(Color(0xFF38BDF8), radius = w * 0.055f, center = Offset(cx - w * 0.10f, cy))
                drawCircle(Color(0xFF38BDF8), radius = w * 0.055f, center = Offset(cx + w * 0.10f, cy))
                // Sharp rock grin line
                drawLine(Color(0xFFE0F2FE), Offset(cx - w * 0.10f, cy + h * 0.17f), Offset(cx + w * 0.10f, cy + h * 0.17f), strokeWidth = 4f, cap = StrokeCap.Round)
            }
            VoiceChangerMode.MACHINERY -> {
                drawCircle(Color(0xFFF1F5F9), radius = w * 0.48f, center = Offset(cx, cy))
                // Twin retro antennas
                drawLine(Color(0xFF64748B), Offset(cx - w * 0.14f, cy - h * 0.22f), Offset(cx - w * 0.22f, cy - h * 0.36f), strokeWidth = 4f)
                drawLine(Color(0xFF64748B), Offset(cx + w * 0.14f, cy - h * 0.22f), Offset(cx + w * 0.22f, cy - h * 0.36f), strokeWidth = 4f)
                drawCircle(Color(0xFF94A3B8), radius = w * 0.05f, center = Offset(cx - w * 0.22f, cy - h * 0.36f))
                drawCircle(Color(0xFF94A3B8), radius = w * 0.05f, center = Offset(cx + w * 0.22f, cy - h * 0.36f))
                // Side ears
                drawRoundRect(Color(0xFF64748B), Offset(cx - w * 0.35f, cy - h * 0.05f), Size(w * 0.10f, h * 0.22f), CornerRadius(5f, 5f))
                drawRoundRect(Color(0xFF64748B), Offset(cx + w * 0.25f, cy - h * 0.05f), Size(w * 0.10f, h * 0.22f), CornerRadius(5f, 5f))
                // Silver boxy robot head
                drawRoundRect(Color(0xFFCBD5E1), Offset(cx - w * 0.27f, cy - h * 0.22f), Size(w * 0.54f, h * 0.50f), CornerRadius(w * 0.09f, w * 0.09f))
                drawRoundRect(Color(0xFF475569), Offset(cx - w * 0.27f, cy - h * 0.22f), Size(w * 0.54f, h * 0.50f), CornerRadius(w * 0.09f, w * 0.09f), style = Stroke(3.5f))
                // Round mechanical eyes
                drawCircle(Color(0xFF334155), radius = w * 0.075f, center = Offset(cx - w * 0.11f, cy - h * 0.03f))
                drawCircle(Color(0xFF334155), radius = w * 0.075f, center = Offset(cx + w * 0.11f, cy - h * 0.03f))
                drawCircle(PureWhite, radius = w * 0.035f, center = Offset(cx - w * 0.11f, cy - h * 0.03f))
                drawCircle(PureWhite, radius = w * 0.035f, center = Offset(cx + w * 0.11f, cy - h * 0.03f))
                // Grill mouth
                drawRoundRect(Color(0xFF475569), Offset(cx - w * 0.14f, cy + h * 0.11f), Size(w * 0.28f, h * 0.10f), CornerRadius(4f, 4f))
                drawLine(PureWhite, Offset(cx - w * 0.05f, cy + h * 0.11f), Offset(cx - w * 0.05f, cy + h * 0.21f), strokeWidth = 2.5f)
                drawLine(PureWhite, Offset(cx + w * 0.05f, cy + h * 0.11f), Offset(cx + w * 0.05f, cy + h * 0.21f), strokeWidth = 2.5f)
            }
            VoiceChangerMode.ELECTRIC_CURRENT -> {
                drawCircle(Color(0xFFFEF9C3), radius = w * 0.48f, center = Offset(cx, cy))
                // Pointed electric ears
                val leftEar = Path().apply {
                    moveTo(cx - w * 0.15f, cy - h * 0.12f)
                    lineTo(cx - w * 0.34f, cy - h * 0.38f)
                    lineTo(cx - w * 0.04f, cy - h * 0.22f)
                    close()
                }
                val rightEar = Path().apply {
                    moveTo(cx + w * 0.15f, cy - h * 0.12f)
                    lineTo(cx + w * 0.34f, cy - h * 0.38f)
                    lineTo(cx + w * 0.04f, cy - h * 0.22f)
                    close()
                }
                drawPath(leftEar, color = Color(0xFFFACC15))
                drawPath(rightEar, color = Color(0xFFFACC15))
                // Brown ear tips
                drawCircle(Color(0xFF451A03), radius = w * 0.06f, center = Offset(cx - w * 0.28f, cy - h * 0.32f))
                drawCircle(Color(0xFF451A03), radius = w * 0.06f, center = Offset(cx + w * 0.28f, cy - h * 0.32f))
                // Yellow round head
                drawCircle(Color(0xFFFDE047), radius = w * 0.28f, center = Offset(cx, cy + h * 0.02f))
                // Lightning bolt tuft on forehead
                val bolt = Path().apply {
                    moveTo(cx + w * 0.02f, cy - h * 0.30f)
                    lineTo(cx - w * 0.08f, cy - h * 0.12f)
                    lineTo(cx + w * 0.01f, cy - h * 0.12f)
                    lineTo(cx - w * 0.03f, cy - h * 0.02f)
                    lineTo(cx + w * 0.09f, cy - h * 0.17f)
                    lineTo(cx, cy - h * 0.17f)
                    close()
                }
                drawPath(bolt, color = Color(0xFFF59E0B))
                // Red electric cheeks
                drawCircle(Color(0xFFEF4444), radius = w * 0.065f, center = Offset(cx - w * 0.16f, cy + h * 0.10f))
                drawCircle(Color(0xFFEF4444), radius = w * 0.065f, center = Offset(cx + w * 0.16f, cy + h * 0.10f))
                // Eyes + nose + happy mouth
                drawCircle(Color(0xFF1F2937), radius = w * 0.042f, center = Offset(cx - w * 0.09f, cy + h * 0.01f))
                drawCircle(Color(0xFF1F2937), radius = w * 0.042f, center = Offset(cx + w * 0.09f, cy + h * 0.01f))
                drawCircle(PureWhite, radius = w * 0.016f, center = Offset(cx - w * 0.10f, cy - h * 0.005f))
                drawCircle(PureWhite, radius = w * 0.016f, center = Offset(cx + w * 0.08f, cy - h * 0.005f))
                drawArc(
                    color = Color(0xFF1F2937),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(cx - w * 0.07f, cy + h * 0.08f),
                    size = Size(w * 0.14f, h * 0.09f),
                    style = Stroke(width = 3f, cap = StrokeCap.Round)
                )
            }
            VoiceChangerMode.ORIGINAL -> Unit
        }
    }
}
