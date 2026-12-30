package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlaybackState(
    val isPlaying: Boolean = false,
    val isPreparing: Boolean = false,
    val activeKey: String? = null,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val errorMessage: String? = null
)

class AudioPlayerController {
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    fun play(
        source: String,
        key: String,
        onCompleted: (() -> Unit)? = null
    ) {
        if (source.isBlank()) {
            _state.value = PlaybackState(errorMessage = "Sumber audio tidak tersedia.")
            return
        }
        // Toggle pause/resume if same key is active
        val current = _state.value
        val existing = mediaPlayer
        if (current.activeKey == key && existing != null && !current.isPreparing) {
            if (current.isPlaying) {
                runCatching { existing.pause() }
                _state.value = current.copy(isPlaying = false)
            } else {
                runCatching { existing.start() }
                _state.value = current.copy(isPlaying = true)
                startProgressLoop()
            }
            return
        }

        stop()
        _state.value = PlaybackState(isPreparing = true, activeKey = key)

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(source)
                setOnPreparedListener { prepared ->
                    prepared.start()
                    _state.value = PlaybackState(
                        isPlaying = true,
                        isPreparing = false,
                        activeKey = key,
                        positionMs = 0,
                        durationMs = prepared.duration.coerceAtLeast(0)
                    )
                    startProgressLoop()
                }
                setOnCompletionListener {
                    progressJob?.cancel()
                    _state.value = PlaybackState(activeKey = null)
                    onCompleted?.invoke()
                }
                setOnErrorListener { _, _, _ ->
                    stop()
                    _state.value = PlaybackState(
                        errorMessage = "Gagal memutar audio. Periksa koneksi internet atau file rekaman."
                    )
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            stop()
            _state.value = PlaybackState(
                errorMessage = "Tidak dapat memutar audio: ${e.localizedMessage ?: "kesalahan sistem"}"
            )
        }
    }

    fun seekTo(positionMs: Int) {
        mediaPlayer?.let { mp ->
            runCatching {
                mp.seekTo(positionMs.coerceIn(0, _state.value.durationMs))
                _state.value = _state.value.copy(positionMs = mp.currentPosition)
            }
        }
    }

    fun stop() {
        progressJob?.cancel()
        progressJob = null
        val mp = mediaPlayer
        mediaPlayer = null
        if (mp != null) {
            runCatching { if (mp.isPlaying) mp.stop() }
            runCatching { mp.reset() }
            runCatching { mp.release() }
        }
        _state.value = PlaybackState()
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive && mediaPlayer != null) {
                val mp = mediaPlayer ?: break
                if (runCatching { mp.isPlaying }.getOrDefault(false)) {
                    _state.value = _state.value.copy(
                        positionMs = runCatching { mp.currentPosition }.getOrDefault(0),
                        durationMs = runCatching { mp.duration }.getOrDefault(0).coerceAtLeast(0)
                    )
                }
                delay(250L)
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    fun release() = stop()
}
