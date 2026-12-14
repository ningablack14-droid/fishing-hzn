package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var ambientJob: Job? = null

    @Volatile
    var isMuted: Boolean = false
        private set

    fun setMuted(muted: Boolean) {
        isMuted = muted
        if (muted) {
            stopAmbientOcean()
        } else {
            startAmbientOcean()
        }
    }

    fun startAmbientOcean() {
        if (isMuted || ambientJob?.isActive == true) return
        ambientJob = scope.launch {
            runCatching {
                val sampleRate = 22050
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                if (minBuf <= 0) return@launch
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track.play()
                val chunk = ShortArray(2048)
                var lp = 0f
                var phase = 0f
                val rnd = Random(42)
                try {
                    while (isActive && !isMuted) {
                        for (i in chunk.indices) {
                            phase += 0.000045f
                            val waveEnv = 0.35f + 0.65f * ((sin(phase.toDouble()).toFloat() + 1f) * 0.5f)
                            val white = rnd.nextFloat() * 2f - 1f
                            lp += 0.035f * (white - lp)
                            val sample = (lp * waveEnv * 1400f).toInt().coerceIn(-32767, 32767)
                            chunk[i] = sample.toShort()
                        }
                        track.write(chunk, 0, chunk.size)
                    }
                } finally {
                    runCatching {
                        track.stop()
                        track.release()
                    }
                }
            }
        }
    }

    fun stopAmbientOcean() {
        ambientJob?.cancel()
        ambientJob = null
    }

    fun playCastSplash() {
        if (isMuted) return
        playSynthesizedEffect(durationMs = 260) { t, rnd ->
            val env = exp(-t * 9.0)
            val noise = (rnd.nextDouble() * 2.0 - 1.0) * 0.45
            val dropTone = sin(2.0 * PI * (480.0 - 280.0 * t) * t) * 0.55
            (noise + dropTone) * env * 0.45
        }
    }

    fun playHookCatch() {
        if (isMuted) return
        playSynthesizedEffect(durationMs = 190) { t, _ ->
            val freq = if (t < 0.08) 587.3 else 880.0
            val env = exp(-t * 14.0)
            sin(2.0 * PI * freq * t) * env * 0.5
        }
    }

    fun playHaulComplete() {
        if (isMuted) return
        playSynthesizedEffect(durationMs = 320) { t, _ ->
            val freq = when {
                t < 0.10 -> 523.25
                t < 0.20 -> 659.25
                else -> 783.99
            }
            val env = exp(-t * 6.0)
            sin(2.0 * PI * freq * t) * env * 0.5
        }
    }

    fun playRockCrash() {
        if (isMuted) return
        playSynthesizedEffect(durationMs = 300) { t, rnd ->
            val env = exp(-t * 10.0)
            val thud = sin(2.0 * PI * (130.0 - 70.0 * t) * t) * 0.7
            val crunch = (rnd.nextDouble() * 2.0 - 1.0) * 0.4
            (thud + crunch) * env * 0.65
        }
    }

    fun playKitchenChop() {
        if (isMuted) return
        playSynthesizedEffect(durationMs = 110) { t, rnd ->
            val env = exp(-t * 28.0)
            val click = sin(2.0 * PI * 760.0 * t) * 0.4 + (rnd.nextDouble() * 2.0 - 1.0) * 0.4
            click * env * 0.5
        }
    }

    fun playKitchenSparkle() {
        if (isMuted) return
        playSynthesizedEffect(durationMs = 240) { t, _ ->
            val freq = if (t < 0.11) 740.0 else 1108.7
            val env = exp(-t * 10.0)
            sin(2.0 * PI * freq * t) * env * 0.45
        }
    }

    fun playCoinSell() {
        if (isMuted) return
        playSynthesizedEffect(durationMs = 250) { t, _ ->
            val freq = if (t < 0.09) 987.77 else 1318.51
            val env = exp(-t * 11.0)
            sin(2.0 * PI * freq * t) * env * 0.45
        }
    }

    fun playLevelUp() {
        if (isMuted) return
        playSynthesizedEffect(durationMs = 480) { t, _ ->
            val freq = when {
                t < 0.11 -> 523.25
                t < 0.22 -> 659.25
                t < 0.33 -> 783.99
                else -> 1046.5
            }
            val env = exp(-t * 4.5)
            sin(2.0 * PI * freq * t) * env * 0.55
        }
    }

    fun playError() {
        if (isMuted) return
        playSynthesizedEffect(durationMs = 170) { t, _ ->
            val env = exp(-t * 14.0)
            sin(2.0 * PI * 210.0 * t) * env * 0.45
        }
    }

    private fun playSynthesizedEffect(
        durationMs: Int,
        generator: (tSec: Double, rnd: Random) -> Double
    ) {
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val count = (sampleRate * durationMs) / 1000
                val samples = ShortArray(count)
                val rnd = Random(System.nanoTime())
                for (i in 0 until count) {
                    val t = i.toDouble() / sampleRate
                    val value = generator(t, rnd).coerceIn(-1.0, 1.0)
                    samples[i] = (value * 32767.0).toInt().toShort()
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(samples.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.play()
                kotlinx.coroutines.delay(durationMs.toLong() + 80L)
                track.stop()
                track.release()
            }
        }
    }
}
