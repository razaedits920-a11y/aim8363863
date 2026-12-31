package com.example.media

import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

const val REQUESTED_SONG_TITLE = "Seenay Say Tum Mere Aa Ke Lag Jao Na ❤️"

data class MusicPlayerState(
    val songTitle: String = REQUESTED_SONG_TITLE,
    val isLoaded: Boolean = false,
    val fileName: String? = null,
    val filePath: String? = null,
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val volume: Float = 0.85f,
    val isMuted: Boolean = false,
    val errorMessage: String? = null
)

class MusicPlayerController {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _state = MutableStateFlow(MusicPlayerState())
    val state: StateFlow<MusicPlayerState> = _state.asStateFlow()

    fun bindSavedFile(path: String?, fileName: String?) {
        if (path.isNullOrBlank()) {
            clearAudio()
            return
        }
        val file = File(path)
        if (!file.exists()) {
            clearAudio()
            return
        }
        if (_state.value.filePath == path && _state.value.isLoaded) return

        prepareInternal(path, fileName ?: file.name)
    }

    private fun prepareInternal(path: String, fileName: String) {
        releasePlayer()
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(path)
                isLooping = true
                prepare()
                val effectiveVol = if (_state.value.isMuted) 0f else _state.value.volume
                setVolume(effectiveVol, effectiveVol)
            }
            mediaPlayer = mp
            // Explicitly NO autoplay before user interaction
            _state.update {
                it.copy(
                    isLoaded = true,
                    filePath = path,
                    fileName = fileName,
                    isPlaying = false,
                    currentPositionMs = 0L,
                    durationMs = mp.duration.coerceAtLeast(0).toLong(),
                    errorMessage = null
                )
            }
        } catch (e: Exception) {
            releasePlayer()
            _state.update {
                it.copy(
                    isLoaded = false,
                    filePath = null,
                    fileName = null,
                    isPlaying = false,
                    currentPositionMs = 0L,
                    durationMs = 0L,
                    errorMessage = "Could not open this audio file. Please pick a valid MP3 or audio file."
                )
            }
        }
    }

    fun togglePlayPause(): Boolean {
        val mp = mediaPlayer ?: return false
        return if (mp.isPlaying) {
            mp.pause()
            stopTicker()
            _state.update {
                it.copy(
                    isPlaying = false,
                    currentPositionMs = mp.currentPosition.toLong()
                )
            }
            true
        } else {
            mp.start()
            _state.update { it.copy(isPlaying = true, errorMessage = null) }
            startTicker()
            true
        }
    }

    fun seekTo(positionMs: Long) {
        val mp = mediaPlayer ?: return
        val clamped = positionMs.coerceIn(0L, _state.value.durationMs.coerceAtLeast(0L))
        try {
            mp.seekTo(clamped.toInt())
            _state.update { it.copy(currentPositionMs = clamped) }
        } catch (_: Exception) {
        }
    }

    fun seekBy(deltaMs: Long) {
        seekTo(_state.value.currentPositionMs + deltaMs)
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        val muted = clamped == 0f
        mediaPlayer?.setVolume(clamped, clamped)
        _state.update { it.copy(volume = clamped, isMuted = muted) }
    }

    fun toggleMute() {
        val current = _state.value
        val nextMuted = !current.isMuted
        val effective = if (nextMuted) 0f else current.volume.takeIf { it > 0f } ?: 0.8f
        mediaPlayer?.setVolume(effective, effective)
        _state.update {
            it.copy(
                isMuted = nextMuted,
                volume = if (!nextMuted && it.volume == 0f) 0.8f else it.volume
            )
        }
    }

    fun clearAudio() {
        stopTicker()
        releasePlayer()
        _state.update {
            MusicPlayerState(
                volume = it.volume,
                isMuted = it.isMuted
            )
        }
    }

    private fun startTicker() {
        stopTicker()
        progressJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null && mp.isPlaying) {
                    _state.update {
                        it.copy(
                            currentPositionMs = mp.currentPosition.toLong(),
                            durationMs = mp.duration.coerceAtLeast(0).toLong()
                        )
                    }
                }
                delay(250L)
            }
        }
    }

    private fun stopTicker() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun releasePlayer() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    fun release() {
        stopTicker()
        releasePlayer()
    }
}

fun formatMillis(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "%d:%02d".format(minutes, seconds)
}
