package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Synthesizes an authentic Indian Electronic Voting Machine (EVM) piezo-buzzer
 * confirmation beep (~1100 Hz continuous sine + soft square wave blend, ~0.86s)
 * with safe AudioTrack lifecycle cleanup and error isolation.
 */
class EvmAudioEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activeJob = AtomicReference<Job?>(null)
    private val activeTrack = AtomicReference<AudioTrack?>(null)

    fun playVoteBeep() {
        runCatching {
            stopCurrentTone()
            val job = scope.launch {
                playToneSequence(
                    listOf(
                        ToneSegment(
                            freqHz = 1100.0,
                            durationMs = 860,
                            volume = 0.84,
                            buzzerMix = 0.42,
                        ),
                    ),
                )
            }
            activeJob.set(job)
        }
    }

    fun playErrorBeep() {
        runCatching {
            stopCurrentTone()
            val job = scope.launch {
                playToneSequence(
                    listOf(
                        ToneSegment(freqHz = 290.0, durationMs = 115, volume = 0.56, buzzerMix = 0.35),
                        ToneSegment(freqHz = 0.0, durationMs = 50, volume = 0.0, buzzerMix = 0.0),
                        ToneSegment(freqHz = 215.0, durationMs = 180, volume = 0.56, buzzerMix = 0.35),
                    ),
                )
            }
            activeJob.set(job)
        }
    }

    fun stopCurrentTone() {
        runCatching { activeJob.getAndSet(null)?.cancel() }
        releaseActiveTrack()
    }

    fun release() {
        stopCurrentTone()
        runCatching { scope.cancel() }
    }

    private fun releaseActiveTrack() {
        val track = activeTrack.getAndSet(null) ?: return
        runCatching {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.stop()
            }
        }
        runCatching { track.release() }
    }

    private data class ToneSegment(
        val freqHz: Double,
        val durationMs: Int,
        val volume: Double,
        val buzzerMix: Double,
    )

    private fun playToneSequence(segments: List<ToneSegment>) {
        val sampleRate = 44100
        val totalSamples = segments.sumOf { (sampleRate * it.durationMs) / 1000 }
        if (totalSamples <= 0) return

        val buffer = ShortArray(totalSamples)
        var offset = 0

        for (seg in segments) {
            val count = (sampleRate * seg.durationMs) / 1000
            val fadeSamples = (sampleRate * 0.010).toInt().coerceIn(1, (count / 4).coerceAtLeast(1))

            for (i in 0 until count) {
                val sampleVal = if (seg.freqHz <= 0.0) {
                    0.0
                } else {
                    val envelope = when {
                        i < fadeSamples -> i.toDouble() / fadeSamples
                        i > count - fadeSamples -> (count - i).toDouble() / fadeSamples
                        else -> 1.0
                    }
                    val phase = 2.0 * PI * seg.freqHz * i / sampleRate
                    val sineWave = sin(phase)
                    val softSquare = tanh(2.6 * sineWave)
                    val blended = (1.0 - seg.buzzerMix) * sineWave + seg.buzzerMix * softSquare
                    blended * seg.volume * envelope
                }
                val pcm = (sampleVal * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
                buffer[offset++] = pcm
            }
        }

        val byteSize = buffer.size * 2
        if (byteSize <= 0) return

        var audioTrack: AudioTrack? = null
        try {
            audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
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
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(byteSize)
                .build()

            activeTrack.set(audioTrack)
            audioTrack.write(buffer, 0, buffer.size)
            audioTrack.play()

            val totalMs = segments.sumOf { it.durationMs }.toLong() + 120L
            Thread.sleep(totalMs)
        } catch (_: Throwable) {
            // Safely ignore unavailable/suspended audio hardware or thread interruption
        } finally {
            if (activeTrack.compareAndSet(audioTrack, null) && audioTrack != null) {
                runCatching {
                    if (audioTrack.playState == AudioTrack.PLAYSTATE_PLAYING) {
                        audioTrack.stop()
                    }
                }
                runCatching { audioTrack.release() }
            }
        }
    }
}
