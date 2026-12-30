package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Low-latency synthesized sound effects engine using Android AudioTrack.
 * Generates crisp, musical casino & arcade feedback sounds offline with zero asset bloat.
 */
object SoundEffectsManager {
    private const val SAMPLE_RATE = 22050
    private const val PREFS_NAME = "fantastic_bet_audio_prefs"
    private const val KEY_SOUND_ENABLED = "sound_enabled"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _soundEnabled = MutableStateFlow(true)
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    @Volatile
    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        initialized = true
        runCatching {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            _soundEnabled.value = prefs.getBoolean(KEY_SOUND_ENABLED, true)
        }
    }

    fun toggleSound(context: Context): Boolean {
        val next = !_soundEnabled.value
        _soundEnabled.value = next
        runCatching {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putBoolean(KEY_SOUND_ENABLED, next).apply()
        }
        if (next) {
            playTap()
        }
        return next
    }

    fun playTap() = playAsync {
        toneBuffer(freqStart = 760.0, freqEnd = 520.0, durationMs = 42, volume = 0.22f, decay = 7.5)
    }

    fun playCoin() = playAsync {
        val a = toneBuffer(freqStart = 988.0, freqEnd = 988.0, durationMs = 70, volume = 0.28f, decay = 5.0)
        val b = toneBuffer(freqStart = 1318.5, freqEnd = 1318.5, durationMs = 150, volume = 0.30f, decay = 4.2)
        concat(a, b)
    }

    fun playWin() = playAsync {
        val n1 = toneBuffer(523.25, 523.25, 85, 0.28f, 4.0) // C5
        val n2 = toneBuffer(659.25, 659.25, 85, 0.30f, 4.0) // E5
        val n3 = toneBuffer(783.99, 783.99, 95, 0.32f, 3.8) // G5
        val n4 = toneBuffer(1046.50, 1060.0, 260, 0.34f, 3.0) // C6 shimmer
        concat(n1, n2, n3, n4)
    }

    fun playLoss() = playAsync {
        val a = toneBuffer(280.0, 210.0, 130, 0.28f, 3.2)
        val b = toneBuffer(190.0, 110.0, 220, 0.28f, 2.8)
        concat(a, b)
    }

    fun playCrashBoom() = playAsync {
        val sub = toneBuffer(145.0, 42.0, 320, 0.42f, 3.4)
        val noise = noiseBurst(durationMs = 280, volume = 0.30f, decay = 4.2)
        mix(sub, noise)
    }

    fun playTakeoff() = playAsync {
        toneBuffer(freqStart = 220.0, freqEnd = 820.0, durationMs = 240, volume = 0.26f, decay = 2.0)
    }

    fun playTick(pitchFactor: Float = 1.0f) = playAsync {
        val f = 1120.0 * pitchFactor.coerceIn(0.6f, 1.8f)
        toneBuffer(freqStart = f, freqEnd = f * 0.72, durationMs = 28, volume = 0.20f, decay = 9.0)
    }

    fun playBallPop(index: Int = 0) = playAsync {
        val base = 480.0 + (index % 8) * 55.0
        toneBuffer(freqStart = base, freqEnd = base * 1.38, durationMs = 55, volume = 0.20f, decay = 6.5)
    }

    fun playSpinStart() = playAsync {
        toneBuffer(freqStart = 320.0, freqEnd = 680.0, durationMs = 170, volume = 0.24f, decay = 2.4)
    }

    fun playPegBounce(row: Int) = playAsync {
        val base = 620.0 + row * 68.0
        toneBuffer(freqStart = base, freqEnd = base * 0.85, durationMs = 38, volume = 0.22f, decay = 8.0)
    }

    fun playStepSafe(lane: Int) = playAsync {
        val base = 440.0 + lane * 70.0
        val a = toneBuffer(base, base * 1.12, 65, 0.26f, 5.2)
        val b = toneBuffer(base * 1.25, base * 1.25, 85, 0.26f, 5.2)
        concat(a, b)
    }

    private fun playAsync(builder: () -> ShortArray) {
        if (!_soundEnabled.value) return
        scope.launch {
            runCatching {
                val samples = builder()
                if (samples.isEmpty()) return@runCatching
                val byteSize = samples.size * 2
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
                    .setBufferSizeInBytes(byteSize.coerceAtLeast(1024))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.play()
                val playMs = (samples.size * 1000L) / SAMPLE_RATE
                Thread.sleep(playMs + 60L)
                track.stop()
                track.release()
            }
        }
    }

    private fun toneBuffer(
        freqStart: Double,
        freqEnd: Double,
        durationMs: Int,
        volume: Float,
        decay: Double
    ): ShortArray {
        val count = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = freqStart + (freqEnd - freqStart) * t
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val attack = (i / (SAMPLE_RATE * 0.004)).coerceAtMost(1.0)
            val env = attack * exp(-decay * t)
            // Blend fundamental with slight 2nd harmonic for warmer arcade bell tone
            val wave = sin(phase) * 0.82 + sin(phase * 2.0) * 0.18
            val sample = (wave * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            out[i] = sample.toShort()
        }
        return out
    }

    private fun noiseBurst(durationMs: Int, volume: Float, decay: Double): ShortArray {
        val count = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val env = exp(-decay * t)
            val n = Random.nextDouble(-1.0, 1.0)
            out[i] = (n * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun concat(vararg arrays: ShortArray): ShortArray {
        val total = arrays.sumOf { it.size }
        val result = ShortArray(total)
        var offset = 0
        for (arr in arrays) {
            arr.copyInto(result, offset)
            offset += arr.size
        }
        return result
    }

    private fun mix(a: ShortArray, b: ShortArray): ShortArray {
        val len = maxOf(a.size, b.size)
        val result = ShortArray(len)
        for (i in 0 until len) {
            val sa = if (i < a.size) a[i].toInt() else 0
            val sb = if (i < b.size) b[i].toInt() else 0
            result[i] = (sa + sb).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return result
    }
}
