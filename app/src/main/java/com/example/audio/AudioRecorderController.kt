package com.example.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.min

data class RecordingState(
    val isRecording: Boolean = false,
    val elapsedSeconds: Int = 0,
    val amplitudeLevels: List<Float> = List(24) { 0.12f },
    val outputPath: String = "",
    val errorMessage: String? = null
)

class AudioRecorderController(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var pollJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(RecordingState())
    val state: StateFlow<RecordingState> = _state.asStateFlow()

    private val recordingsDir: File by lazy {
        File(context.filesDir, "recordings").apply { mkdirs() }
    }

    fun startRecording(): Result<String> {
        return try {
            stopInternal(keepOutput = false)
            val fileName = "tilawah_${System.currentTimeMillis()}.m4a"
            val outputFile = File(recordingsDir, fileName)

            val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

            mediaRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44100)
                setAudioEncodingBitRate(128000)
                setOutputFile(outputFile.absolutePath)
                prepare()
                start()
            }
            recorder = mediaRecorder

            _state.value = RecordingState(
                isRecording = true,
                elapsedSeconds = 0,
                amplitudeLevels = List(24) { 0.12f },
                outputPath = outputFile.absolutePath,
                errorMessage = null
            )

            val startedAt = System.currentTimeMillis()
            pollJob = scope.launch {
                while (isActive && recorder != null) {
                    val rawAmp = runCatching { recorder?.maxAmplitude ?: 0 }.getOrDefault(0)
                    val normalized = min(1f, (rawAmp / 22000f).coerceAtLeast(0.08f))
                    val current = _state.value
                    val updatedLevels = (current.amplitudeLevels.drop(1) + normalized)
                    val seconds = ((System.currentTimeMillis() - startedAt) / 1000L).toInt()
                    _state.value = current.copy(
                        elapsedSeconds = seconds,
                        amplitudeLevels = updatedLevels
                    )
                    delay(90L)
                }
            }

            Result.success(outputFile.absolutePath)
        } catch (e: Exception) {
            stopInternal(keepOutput = false)
            val msg = "Gagal memulai perekaman: ${e.localizedMessage ?: "mikrofon tidak tersedia"}"
            _state.value = RecordingState(errorMessage = msg)
            Result.failure(e)
        }
    }

    fun stopRecording(): RecordingState {
        return stopInternal(keepOutput = true)
    }

    fun resetRecording(deleteFile: Boolean = true) {
        val currentPath = _state.value.outputPath
        stopInternal(keepOutput = false)
        if (deleteFile && currentPath.isNotBlank()) {
            runCatching { File(currentPath).delete() }
        }
        _state.value = RecordingState()
    }

    private fun stopInternal(keepOutput: Boolean): RecordingState {
        pollJob?.cancel()
        pollJob = null
        val previous = _state.value
        val activeRecorder = recorder
        recorder = null
        if (activeRecorder != null) {
            runCatching { activeRecorder.stop() }
            runCatching { activeRecorder.reset() }
            runCatching { activeRecorder.release() }
        }
        val finalState = if (keepOutput) {
            previous.copy(isRecording = false)
        } else {
            RecordingState()
        }
        _state.value = finalState
        return finalState
    }

    fun release() {
        stopInternal(keepOutput = false)
    }
}
