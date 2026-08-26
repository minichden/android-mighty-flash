package com.example.util

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sqrt

class AudioBeatDetector(
    private val onBeatDetected: () -> Unit,
    private val onAudioLevelChanged: ((Float) -> Unit)? = null
) {
    private var audioRecord: AudioRecord? = null
    private var listeningJob: Job? = null
    private var isRunning = false

    // Beat detection parameters
    private val sampleRate = 44100
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT

    @SuppressLint("MissingPermission")
    fun start(scope: CoroutineScope) {
        if (isRunning) return

        val minBufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
        if (minBufferSize == AudioRecord.ERROR || minBufferSize == AudioRecord.ERROR_BAD_VALUE) {
            Log.e("AudioBeatDetector", "Invalid buffer size")
            return
        }

        val bufferSize = (minBufferSize * 2).coerceAtLeast(2048)

        try {
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                channelConfig,
                audioFormat,
                bufferSize
            )

            if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
                Log.e("AudioBeatDetector", "AudioRecord not initialized")
                audioRecord?.release()
                audioRecord = null
                return
            }

            audioRecord?.startRecording()
            isRunning = true

            listeningJob = scope.launch(Dispatchers.Default) {
                val buffer = ShortArray(1024)
                var movingAverageEnergy = 500.0
                var lastBeatTimeMs = 0L

                while (isActive && isRunning) {
                    val readSamples = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                    if (readSamples > 0) {
                        // Compute RMS amplitude
                        var sumOfSquares = 0.0
                        for (i in 0 until readSamples) {
                            val sample = buffer[i].toDouble()
                            sumOfSquares += sample * sample
                        }
                        val rms = sqrt(sumOfSquares / readSamples)

                        // Normalize audio level for UI visualizer [0.0 .. 1.0]
                        val normalizedLevel = (rms / 8000.0).toFloat().coerceIn(0f, 1f)
                        onAudioLevelChanged?.invoke(normalizedLevel)

                        val currentTime = System.currentTimeMillis()
                        // Peak threshold: dynamic sensitivity with multiplier and minimum noise floor
                        val dynamicThreshold = (movingAverageEnergy * 1.55).coerceAtLeast(1200.0)

                        if (rms > dynamicThreshold && (currentTime - lastBeatTimeMs) > 120L) {
                            lastBeatTimeMs = currentTime
                            onBeatDetected()
                        }

                        // Smoothly adjust background noise moving average
                        movingAverageEnergy = (movingAverageEnergy * 0.92) + (rms * 0.08)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("AudioBeatDetector", "Error starting AudioRecord", e)
            stop()
        }
    }

    fun stop() {
        isRunning = false
        listeningJob?.cancel()
        listeningJob = null

        try {
            if (audioRecord?.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                audioRecord?.stop()
            }
            audioRecord?.release()
        } catch (e: Exception) {
            Log.e("AudioBeatDetector", "Error releasing AudioRecord", e)
        } finally {
            audioRecord = null
            onAudioLevelChanged?.invoke(0f)
        }
    }
}
