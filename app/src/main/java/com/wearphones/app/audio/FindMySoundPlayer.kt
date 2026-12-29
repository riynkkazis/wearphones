package com.wearphones.app.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.sin

class FindMySoundPlayer {
    @Volatile
    private var isPlaying = false

    fun stop() {
        isPlaying = false
    }

    suspend fun playSonarPing(channel: String) = withContext(Dispatchers.Default) {
        isPlaying = true
        val sampleRate = 44100
        val durationSec = 0.45
        val numSamples = (sampleRate * durationSec).toInt()
        val stereoBuffer = ShortArray(numSamples * 2)
        val freqHz = 2600.0

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val env = (1.0 - t / durationSec).coerceIn(0.0, 1.0)
            val sample = (sin(2.0 * PI * freqHz * t) * 24000.0 * env).toInt().toShort()
            stereoBuffer[i * 2] = if (channel == "R") 0 else sample
            stereoBuffer[i * 2 + 1] = if (channel == "L") 0 else sample
        }

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                    .build()
            )
            .setBufferSizeInBytes(stereoBuffer.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            track.write(stereoBuffer, 0, stereoBuffer.size)
            track.play()
            Thread.sleep(500)
        } catch (_: Exception) {
        } finally {
            try {
                track.stop()
                track.release()
            } catch (_: Exception) {
            }
            isPlaying = false
        }
    }
}
