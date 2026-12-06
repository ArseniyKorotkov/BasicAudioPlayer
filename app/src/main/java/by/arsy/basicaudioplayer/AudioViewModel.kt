package by.arsy.basicaudioplayer

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import by.arsy.basicaudioplayer.ui.screen.AudioState
import by.arsy.basicaudioplayer.ui.screen.PlayState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class AudioViewModel(val historyStorage: HistoryStorage) : ViewModel() {

    private var exoPlayer: ExoPlayer? = null

    private val _audioState = MutableStateFlow(value = AudioState())

    val audioState = _audioState.asStateFlow()

    private val _currentHistory = MutableStateFlow(value = historyStorage.defaultHistory())

    fun initPlayer(context: Context) {
        if (exoPlayer != null) return

        exoPlayer = ExoPlayer.Builder(context).build().apply {
            addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    syncPlayerState()
                    updateCurrentPositon()
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    syncPlayerState()
                    if (playbackState == Player.STATE_READY) {
                        updateEndPosition()
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    Log.e(LOG_TAG, "Ошибка ExoPlayer: ${error.message}", error)
                    _audioState.update { it.copy(playState = PlayState.Error) }
                }
            })
        }
    }

    fun play() {
        exoPlayer?.run {
            if (mediaItemCount == 0) {
                val audioItem = MediaItem.fromUri(_currentHistory.value.audioLink)
                setMediaItem(audioItem)
                prepare()
            }
            play()
        }
    }

    private fun Player.syncPlayerState() {
        val newState = when {
            playbackState == Player.STATE_BUFFERING -> PlayState.Loading
            isPlaying -> PlayState.Running
            else -> PlayState.Paused
        }
        _audioState.update { it.copy(playState = newState) }
    }

    private fun updateCurrentPositon() {
        viewModelScope.launch {
            _audioState
                .map { it.playState }
                .distinctUntilChanged()
                .collectLatest { playState ->
                    while (playState == PlayState.Running) {
                        if (!_audioState.value.isPlayedTimeChangeHandle) {
                            exoPlayer?.currentPosition?.let {
                                updateAudioPlayedTime(it)
                            }
                        }
                        delay(duration = 200.milliseconds)
                    }
                }
        }
    }

    private fun updateEndPosition() {
        _audioState.value = _audioState.value.copy(endTime = exoPlayer?.duration ?: 0L)
    }

    fun stopAudio() {
        exoPlayer?.pause()
    }

    fun updateAudioPlayedTime(time: Long) {
        _audioState.value = _audioState.value.copy(playedTime = time)
    }

    fun startPlayedTimeChangeHandle() {
        _audioState.value = _audioState.value.copy(isPlayedTimeChangeHandle = true)
    }

    fun endPlayedTimeChangeHandle() {
        exoPlayer?.seekTo(_audioState.value.playedTime)
        _audioState.value = _audioState.value.copy(isPlayedTimeChangeHandle = false)
    }

    fun text(): List<HistoryStorage.TextEntity> {
        return _currentHistory.value.text
    }

    companion object {
        const val LOG_TAG = "playerExp"
    }
}
