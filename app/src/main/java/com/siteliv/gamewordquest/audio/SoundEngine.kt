package com.siteliv.gamewordquest.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEngine(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050

    @Volatile
    private var musicVolume: Float = 0.3f

    @Volatile
    private var musicEnabled: Boolean = true

    @Volatile
    private var hapticsEnabled: Boolean = true

    private var musicJob: Job? = null
    private var musicTrack: AudioTrack? = null

    fun configure(musicEnabled: Boolean, musicVolume: Float, hapticsEnabled: Boolean) {
        this.musicEnabled = musicEnabled
        this.musicVolume = musicVolume.coerceIn(0f, 1f)
        this.hapticsEnabled = hapticsEnabled
        musicTrack?.setVolume(this.musicVolume * 0.35f)
        if (!musicEnabled) {
            stopMusic()
        }
    }

    fun setMusicVolume(volume: Float) {
        musicVolume = volume.coerceIn(0f, 1f)
        musicTrack?.setVolume(musicVolume * 0.35f)
    }

    fun setMusicEnabled(enabled: Boolean) {
        musicEnabled = enabled
        if (enabled) {
            startMusic()
        } else {
            stopMusic()
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        hapticsEnabled = enabled
    }

    fun vibrateTap(durationMs: Long = 16L) {
        if (!hapticsEnabled) return
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(VibratorManager::class.java)
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return

            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        }
    }

    fun playClick() {
        vibrateTap(12L)
        if (musicEnabled && musicJob == null) {
            startMusic()
        }
        playToneSequence(listOf(ToneSpec(800.0, 0.09, 0.16, WaveType.SINE, 0.0)))
    }

    fun playSuccess() {
        vibrateTap(25L)
        playToneSequence(
            listOf(
                ToneSpec(523.25, 0.25, 0.16, WaveType.SINE, 0.0),
                ToneSpec(659.25, 0.25, 0.16, WaveType.SINE, 0.08),
                ToneSpec(783.99, 0.30, 0.18, WaveType.SINE, 0.16)
            )
        )
    }

    fun playError() {
        vibrateTap(45L)
        playToneSequence(
            listOf(
                ToneSpec(120.0, 0.20, 0.12, WaveType.SQUARE, 0.0),
                ToneSpec(90.0, 0.20, 0.08, WaveType.SAWTOOTH, 0.0)
            )
        )
    }

    fun playVictory() {
        vibrateTap(60L)
        val notes = listOf(261.63, 329.63, 392.00, 523.25, 659.25, 783.99, 1046.50)
        val specs = notes.mapIndexed { idx, freq ->
            ToneSpec(freq, 0.55, 0.16, WaveType.TRIANGLE, idx * 0.09)
        }
        playToneSequence(specs)
    }

    fun startMusic() {
        if (!musicEnabled || musicJob?.isActive == true) return
        musicJob = scope.launch {
            runCatching {
                val freqs = doubleArrayOf(110.0, 164.81, 220.0, 329.63)
                val durationSec = 4
                val totalSamples = sampleRate * durationSec
                val buffer = ShortArray(totalSamples)
                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / sampleRate
                    var sample = 0.0
                    for (idx in freqs.indices) {
                        val lfo = 0.7 + 0.3 * sin(2.0 * PI * (0.25 * (idx + 1)) * t)
                        sample += sin(2.0 * PI * freqs[idx] * t) * lfo * 0.14
                    }
                    val clamped = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    buffer[i] = clamped.toShort()
                }

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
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
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.setLoopPoints(0, totalSamples, -1)
                track.setVolume(musicVolume * 0.35f)
                track.play()
                musicTrack = track

                while (isActive && musicEnabled) {
                    kotlinx.coroutines.delay(500)
                }
            }
        }
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
        runCatching {
            musicTrack?.stop()
            musicTrack?.release()
        }
        musicTrack = null
    }

    fun release() {
        stopMusic()
    }

    private enum class WaveType { SINE, SQUARE, SAWTOOTH, TRIANGLE }

    private data class ToneSpec(
        val freq: Double,
        val durationSec: Double,
        val volume: Double,
        val wave: WaveType,
        val delaySec: Double
    )

    private fun playToneSequence(specs: List<ToneSpec>) {
        scope.launch {
            runCatching {
                val totalDuration = specs.maxOfOrNull { it.delaySec + it.durationSec } ?: return@launch
                val totalSamples = (totalDuration * sampleRate).toInt().coerceAtLeast(1)
                val mix = DoubleArray(totalSamples)

                for (spec in specs) {
                    val startIdx = (spec.delaySec * sampleRate).toInt()
                    val count = (spec.durationSec * sampleRate).toInt()
                    for (i in 0 until count) {
                        val pos = startIdx + i
                        if (pos >= totalSamples) break
                        val t = i.toDouble() / sampleRate
                        val progress = i.toDouble() / count
                        val envelope = exp(-4.0 * progress)
                        val phase = (spec.freq * t) % 1.0
                        val raw = when (spec.wave) {
                            WaveType.SINE -> sin(2.0 * PI * phase)
                            WaveType.SQUARE -> if (phase < 0.5) 1.0 else -1.0
                            WaveType.SAWTOOTH -> 2.0 * phase - 1.0
                            WaveType.TRIANGLE -> 4.0 * kotlin.math.abs(phase - 0.5) - 1.0
                        }
                        mix[pos] += raw * spec.volume * envelope
                    }
                }

                val pcm = ShortArray(totalSamples) { i ->
                    (mix[i].coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }

                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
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
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuf, pcm.size * 2))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                kotlinx.coroutines.delay((totalDuration * 1000).toLong() + 80L)
                track.stop()
                track.release()
            }
        }
    }
}
