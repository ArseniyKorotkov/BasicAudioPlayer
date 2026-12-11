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

    private val _audioState = MutableStateFlow(value = AudioState())

    val audioState = _audioState.asStateFlow()

    private val _currentHistory = MutableStateFlow(value = contentStorage.defaultContent())

    init {
        audioPlayer.setListeners(
            syncPlayer = { newState ->
                _audioState.update { it.copy(playState = newState) }
            },
            updateEndPosition = { endPosition ->
                updateEndPosition(endPosition)
            },
            updateCurrentPositon = {
                updateCurrentPositon(it )
            },
            onPlayerError = {
                _audioState.update { it.copy(playState = PlayState.Error) }
            }
        )
    }

    fun play() {
        audioPlayer.play(_currentHistory.value.audioLink)
    }

    private fun updateCurrentPositon(currentPosition: () -> Long) {
        viewModelScope.launch {
            _audioState
                .map { it.playState }
                .distinctUntilChanged()
                .collectLatest { playState ->
                    while (playState == PlayState.Running) {
                        if (!_audioState.value.isPlayedTimeChangeHandle) {
                            updateAudioPlayedTime(currentPosition.invoke())
                        }
                        delay(duration = 200.milliseconds)
                    }
                }
        }
    }

    private fun updateEndPosition(endPosition: Long) {
        _audioState.value = _audioState.value.copy(endTime = endPosition)
    }

    fun stopAudio() {
        audioPlayer.stopAudio()
    }

    fun updateAudioPlayedTime(time: Long) {
        _audioState.value = _audioState.value.copy(playedTime = time)
    }

    fun startPlayedTimeChangeHandle() {
        _audioState.value = _audioState.value.copy(isPlayedTimeChangeHandle = true)
    }

    fun endPlayedTimeChangeHandle() {
        audioPlayer.seekTo(positionMs = _audioState.value.playedTime)
        _audioState.value = _audioState.value.copy(isPlayedTimeChangeHandle = false)
    }

    fun text(): List<ContentStorage.ContentItem> {
        return _currentHistory.value.text
    }

    companion object {
        const val LOG_TAG = "playerExp"
    }
}
