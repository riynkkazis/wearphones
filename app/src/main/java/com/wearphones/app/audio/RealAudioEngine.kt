package com.wearphones.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.audiofx.Equalizer
import android.os.SystemClock
import android.view.KeyEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Mengontrol pemutaran musik asli sistem (Spotify, YouTube Music, dll) & volume.
 */
class RealMediaController(private val context: Context) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    fun playPause() = dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
    fun next() = dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
    fun previous() = dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
    fun pauseIfPlaying() {
        if (audioManager.isMusicActive) {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PAUSE)
        }
    }

    fun getVolumeFraction(): Float {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        return current.toFloat() / max.toFloat()
    }

    fun setVolumeFraction(fraction: Float) {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val target = (fraction.coerceIn(0f, 1f) * max).toInt()
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
    }

    private fun dispatchMediaKey(keyCode: Int) {
        val now = SystemClock.uptimeMillis()
        audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
        audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
    }
}

/**
 * Equalizer sistem Android sungguhan (menempel pada output global sesi 0).
 */
class RealEqualizerController {
    private var equalizer: Equalizer? = null
    var isAvailable: Boolean = false
        private set
    var bandCount: Int = 5
        private set
    var minLevelMb: Short = -1500
        private set
    var maxLevelMb: Short = 1500
        private set

    fun init(): Boolean {
        return try {
            val eq = Equalizer(0, 0).apply { enabled = true }
            equalizer = eq
            bandCount = eq.numberOfBands.toInt()
            minLevelMb = eq.bandLevelRange[0]
            maxLevelMb = eq.bandLevelRange[1]
            isAvailable = true
            true
        } catch (_: Exception) {
            isAvailable = false
            false
        }
    }

    fun applyCurve(gainsDb: List<Float>) {
        val eq = equalizer ?: return
        try {
            val n = eq.numberOfBands.toInt()
            for (i in 0 until n) {
                val srcIdx = ((i.toFloat() / n.coerceAtLeast(1)) * gainsDb.size)
                    .toInt()
                    .coerceIn(0, gainsDb.lastIndex)
                val normalized = (gainsDb[srcIdx] / 10f).coerceIn(-1f, 1f)
                val levelMb = if (normalized >= 0f) {
                    (normalized * maxLevelMb).toInt()
                } else {
                    (-normalized * minLevelMb).toInt()
                }
                eq.setBandLevel(i.toShort(), levelMb.toShort())
            }
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            equalizer?.release()
        } catch (_: Exception) {
        }
        equalizer = null
        isAvailable = false
    }
}

/**
 * Generator suara tidur ambient sungguhan (White / Pink / Brown Noise) via AudioTrack.
 */
class RealSleepNoisePlayer {
    private var noiseJob: Job? = null
    private var audioTrack: AudioTrack? = null

    fun isRunning(): Boolean = noiseJob?.isActive == true

    fun start(scope: CoroutineScope, mode: String) {
        stop()
        noiseJob = scope.launch(Dispatchers.Default) {
            val sampleRate = 22050
            val bufSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            val track = AudioTrack.Builder()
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
                .setBufferSizeInBytes(bufSize)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            audioTrack = track
            val chunk = ShortArray(1024)
            var lastOut = 0.0
            var b0 = 0.0
            var b1 = 0.0
            var b2 = 0.0

            try {
                track.play()
                while (isActive) {
                    for (i in chunk.indices) {
                        val white = Random.nextDouble(-1.0, 1.0)
                        val sample = when {
                            mode.contains("Hujan", true) -> {
                                b0 = 0.997 * b0 + white * 0.029
                                b1 = 0.985 * b1 + white * 0.032
                                b2 = 0.950 * b2 + white * 0.048
                                (b0 + b1 + b2 + white * 0.05) * 0.7
                            }
                            mode.contains("Ombak", true) -> {
                                lastOut = (lastOut + 0.02 * white) / 1.02
                                lastOut * 2.8
                            }
                            mode.contains("Kafe", true) -> {
                                lastOut = (lastOut + 0.04 * white) / 1.04
                                (lastOut * 1.8) + (white * 0.03)
                            }
                            else -> white * 0.25
                        }
                        chunk[i] = (sample.coerceIn(-1.0, 1.0) * 18000.0).toInt().toShort()
                    }
                    track.write(chunk, 0, chunk.size)
                }
            } catch (_: Exception) {
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun stop() {
        noiseJob?.cancel()
        noiseJob = null
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (_: Exception) {
        }
        audioTrack = null
    }
}
