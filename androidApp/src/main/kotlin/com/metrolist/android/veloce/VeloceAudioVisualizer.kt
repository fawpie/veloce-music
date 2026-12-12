package com.metrolist.android.veloce

import android.Manifest
import android.content.pm.PackageManager
import android.media.audiofx.Visualizer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.metrolist.shared.ui.theme.VeloceAudioEnergy
import kotlin.math.hypot

@Composable
fun VeloceAudioVisualizerEffect(
    audioSessionId: Int,
    isPlaying: Boolean,
    enabled: Boolean,
) {
    val context = LocalContext.current
    val hasPermission =
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED

    DisposableEffect(audioSessionId, isPlaying, enabled, hasPermission) {
        if (!enabled || !isPlaying || !hasPermission || audioSessionId <= 0) {
            VeloceAudioEnergy.reset()
            onDispose { }
        } else {
            var smoothBass = 0f
            var smoothMid = 0f
            var smoothTreble = 0f
            val visualizer =
                runCatching {
                    Visualizer(audioSessionId).apply {
                        val range = Visualizer.getCaptureSizeRange()
                        captureSize = range[0].coerceAtLeast(128)
                        setDataCaptureListener(
                            object : Visualizer.OnDataCaptureListener {
                                override fun onWaveFormDataCapture(
                                    visualizer: Visualizer?,
                                    waveform: ByteArray?,
                                    samplingRate: Int,
                                ) = Unit

                                override fun onFftDataCapture(
                                    visualizer: Visualizer?,
                                    fft: ByteArray?,
                                    samplingRate: Int,
                                ) {
                                    if (fft == null || fft.size < 16) return
                                    val bins = fft.size / 2
                                    var bassSum = 0f
                                    var midSum = 0f
                                    var trebleSum = 0f
                                    var bassCount = 0
                                    var midCount = 0
                                    var trebleCount = 0

                                    for (i in 1 until bins) {
                                        val re = fft[2 * i].toFloat()
                                        val im = fft[2 * i + 1].toFloat()
                                        val mag = hypot(re, im) / 128f
                                        when {
                                            i <= 5 -> {
                                                bassSum += mag
                                                bassCount++
                                            }
                                            i <= 18 -> {
                                                midSum += mag
                                                midCount++
                                            }
                                            i <= 44 -> {
                                                trebleSum += mag
                                                trebleCount++
                                            }
                                        }
                                    }

                                    val rawBass = if (bassCount > 0) (bassSum / bassCount).coerceIn(0f, 1f) else 0f
                                    val rawMid = if (midCount > 0) (midSum / midCount * 1.35f).coerceIn(0f, 1f) else 0f
                                    val rawTreble = if (trebleCount > 0) (trebleSum / trebleCount * 1.8f).coerceIn(0f, 1f) else 0f

                                    smoothBass = smoothBass * 0.62f + rawBass * 0.38f
                                    smoothMid = smoothMid * 0.65f + rawMid * 0.35f
                                    smoothTreble = smoothTreble * 0.60f + rawTreble * 0.40f
                                    VeloceAudioEnergy.update(smoothBass, smoothMid, smoothTreble)
                                }
                            },
                            Visualizer.getMaxCaptureRate().coerceAtMost(20000),
                            false,
                            true,
                        )
                        this.enabled = true
                    }
                }.getOrNull()

            onDispose {
                runCatching {
                    visualizer?.enabled = false
                    visualizer?.release()
                }
                VeloceAudioEnergy.reset()
            }
        }
    }
}
