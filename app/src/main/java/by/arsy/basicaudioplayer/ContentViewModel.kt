package by.arsy.basicaudioplayer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class ContentViewModel(
    val audioPlayer: AudioPlayer,
    val contentStorage: ContentStorage
) : ViewModel() {

    private val _contentState = MutableStateFlow(
        value = ContentState(contentStorage.defaultContent())
    )

    val contentState = _contentState.asStateFlow()

    init {
        audioPlayer.setListeners(
            syncPlayer = { newState ->
                _contentState.update { it.copy(playerState = newState) }
            },
            updateEndPosition = { endPosition ->
                updateEndPosition(endPosition)
            },
            updateCurrentPositon = {
                updateCurrentPositon(currentPosition = it)
            },
            onPlayerError = {
                _contentState.update { it.copy(playerState = PlayState.Error) }
            }
        )
    }

    fun play() {
        audioPlayer.play(_contentState.value.content.audioLink)
    }

    private fun updateCurrentPositon(currentPosition: () -> Long) {
        viewModelScope.launch {
            _contentState
                .map { it.playerState }
                .distinctUntilChanged()
                .collectLatest { playState ->
                    while (playState == PlayState.Running) {
                        if (!_contentState.value.isPlayedTimeChangeHandle) {
                            updateAudioPlayedTime(currentPosition.invoke())
                        }
                        delay(duration = 200.milliseconds)
                    }
                }
        }
    }

    private fun updateEndPosition(endPosition: Long) {
        _contentState.update {
            _contentState.value.copy(endTime = endPosition)
        }
    }

    fun stopAudio() {
        audioPlayer.stopAudio()
    }

    fun updateAudioPlayedTime(time: Long) {
        val index = _contentState.value.content.text.indexOfFirst {
            it.endTime > time
        }
        _contentState.update {
            _contentState.value.copy(
                playedTime = time,
                currentContentItemIndex = index
            )
        }

    }

    fun startPlayedTimeChangeHandle() {
        _contentState.update {
            _contentState.value.copy(isPlayedTimeChangeHandle = true)
        }
    }

    fun endPlayedTimeChangeHandle() {
        audioPlayer.seekTo(positionMs = _contentState.value.playedTime)
        _contentState.update {
            _contentState.value.copy(isPlayedTimeChangeHandle = false)
        }
    }

    companion object {
        const val LOG_TAG = "playerExp"
    }
}
