package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Synthesizes an authentic Indian Electronic Voting Machine (EVM) piezo-buzzer
 * confirmation beep (~1100 Hz continuous sine + soft square wave blend, ~0.92s)
 * and a distinct low error tone for invalid PIN or Voter ID entries.
 */
class EvmAudioEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun playVoteBeep() {
        scope.launch {
            playToneSequence(
                listOf(
                    ToneSegment(
                        freqHz = 1100.0,
                        durationMs = 920,
                        volume = 0.84,
                        buzzerMix = 0.42,
                    ),
                ),
            )
        }
    }

    fun playErrorBeep() {
        scope.launch {
            playToneSequence(
                listOf(
                    ToneSegment(freqHz = 290.0, durationMs = 120, volume = 0.58, buzzerMix = 0.35),
                    ToneSegment(freqHz = 0.0, durationMs = 55, volume = 0.0, buzzerMix = 0.0),
                    ToneSegment(freqHz = 215.0, durationMs = 190, volume = 0.58, buzzerMix = 0.35),
                ),
            )
        }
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
                    // Soft-clipped square character gives the unmistakable continuous EVM buzzer timbre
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

        runCatching {
            val audioTrack = AudioTrack.Builder()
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

            audioTrack.write(buffer, 0, buffer.size)
            audioTrack.play()

            val totalMs = segments.sumOf { it.durationMs }.toLong() + 140L
            Thread.sleep(totalMs)
            audioTrack.stop()
            audioTrack.release()
        }
    }
}
