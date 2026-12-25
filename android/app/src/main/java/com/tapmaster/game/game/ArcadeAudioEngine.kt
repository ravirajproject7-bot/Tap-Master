package com.tapmaster.game.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin

private enum class WaveType {
    SINE,
    TRIANGLE,
}

private data class ToneSpec(
    val startFreqHz: Double,
    val endFreqHz: Double,
    val durationSec: Double,
    val waveType: WaveType,
    val volume: Double,
    val delaySec: Double = 0.0,
)

/**
 * Low-latency procedural arcade synthesizer matching the exact frequencies,
 * envelopes, pitch escalation, and timing from the TAP MASTER web audio engine.
 */
class ArcadeAudioEngine {
    private val sampleRate = 44_100
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var muted: Boolean = false

    fun setMuted(muted: Boolean) {
        this.muted = muted
    }

    fun isMuted(): Boolean = muted

    fun playStart() {
        playSequence(
            listOf(
                ToneSpec(392.0, 392.0, 0.09, WaveType.TRIANGLE, 0.14, 0.0),
                ToneSpec(523.25, 523.25, 0.09, WaveType.TRIANGLE, 0.14, 0.07),
                ToneSpec(659.25, 783.99, 0.16, WaveType.TRIANGLE, 0.16, 0.14),
            ),
        )
    }

    fun playHit(streak: Int, isBonus: Boolean) {
        val semitoneBoost = streak.coerceAtMost(10)
        val pitchMult = 2.0.pow(semitoneBoost / 12.0)
        if (isBonus) {
            playSequence(
                listOf(
                    ToneSpec(659.25, 987.77, 0.11, WaveType.SINE, 0.18, 0.0),
                    ToneSpec(987.77, 1318.5, 0.16, WaveType.TRIANGLE, 0.14, 0.05),
                ),
            )
        } else {
            val base = 420.0 * pitchMult
            playSequence(
                listOf(
                    ToneSpec(base, base * 1.28, 0.09, WaveType.TRIANGLE, 0.16, 0.0),
                ),
            )
        }
    }

    fun playMiss() {
        playSequence(
            listOf(
                ToneSpec(170.0, 110.0, 0.11, WaveType.SINE, 0.11, 0.0),
            ),
        )
    }

    fun playUrgentTick() {
        playSequence(
            listOf(
                ToneSpec(880.0, 660.0, 0.055, WaveType.SINE, 0.09, 0.0),
            ),
        )
    }

    fun playGameOver(isNewBest: Boolean) {
        if (isNewBest) {
            playSequence(
                listOf(
                    ToneSpec(523.25, 523.25, 0.12, WaveType.TRIANGLE, 0.15, 0.0),
                    ToneSpec(659.25, 659.25, 0.12, WaveType.TRIANGLE, 0.15, 0.09),
                    ToneSpec(783.99, 783.99, 0.14, WaveType.TRIANGLE, 0.16, 0.18),
                    ToneSpec(1046.5, 1046.5, 0.28, WaveType.TRIANGLE, 0.18, 0.28),
                ),
            )
        } else {
            playSequence(
                listOf(
                    ToneSpec(523.25, 440.0, 0.15, WaveType.TRIANGLE, 0.14, 0.0),
                    ToneSpec(392.0, 329.63, 0.26, WaveType.TRIANGLE, 0.14, 0.12),
                ),
            )
        }
    }

    fun release() {
        scope.cancel()
    }

    private fun playSequence(tones: List<ToneSpec>) {
        if (muted || tones.isEmpty()) return
        scope.launch {
            val pcm = synthesizeMix(tones)
            playPcm(pcm)
        }
    }

    private fun synthesizeMix(tones: List<ToneSpec>): ShortArray {
        val totalDurationSec = tones.maxOf { it.delaySec + it.durationSec } + 0.02
        val totalSamples = max(1, (totalDurationSec * sampleRate).toInt())
        val mix = DoubleArray(totalSamples)

        for (tone in tones) {
            val startIdx = (tone.delaySec * sampleRate).toInt().coerceAtLeast(0)
            val toneSamples = (tone.durationSec * sampleRate).toInt().coerceAtLeast(1)
            val endFreq = max(40.0, tone.endFreqHz)
            val attackSamples = (0.01 * sampleRate).coerceAtLeast(1.0)
            var phase = 0.0

            for (i in 0 until toneSamples) {
                val outIdx = startIdx + i
                if (outIdx >= totalSamples) break

                val t = i.toDouble() / toneSamples.toDouble()
                val freq = if (endFreq != tone.startFreqHz) {
                    tone.startFreqHz * (endFreq / tone.startFreqHz).pow(t)
                } else {
                    tone.startFreqHz
                }
                phase += (2.0 * PI * freq) / sampleRate

                val rawSample = when (tone.waveType) {
                    WaveType.SINE -> sin(phase)
                    WaveType.TRIANGLE -> (2.0 / PI) * asin(sin(phase))
                }

                val envelope = if (i < attackSamples) {
                    i / attackSamples
                } else {
                    val decayT = (i - attackSamples) / max(1.0, toneSamples - attackSamples)
                    0.0001.pow(decayT)
                }

                mix[outIdx] += rawSample * tone.volume * envelope
            }
        }

        return ShortArray(totalSamples) { idx ->
            val clamped = mix[idx].coerceIn(-0.98, 0.98)
            (clamped * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun playPcm(pcm: ShortArray) {
        var track: AudioTrack? = null
        try {
            val bufferSizeBytes = pcm.size * 2
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(bufferSizeBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()

            val sleepMs = ((pcm.size.toDouble() / sampleRate.toDouble()) * 1000.0).toLong() + 40L
            Thread.sleep(sleepMs)
        } catch (_: Throwable) {
            // Gracefully ignore audio unavailability on muted emulators or headless test environments
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
                // Ignore release errors
            }
        }
    }
}
