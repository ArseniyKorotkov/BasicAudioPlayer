package by.arsy.basicaudioplayer.ui.screen

data class AudioState(
    val playState: PlayState = PlayState.Paused,
    val isPlayedTimeChangeHandle: Boolean = false,
    val playedTime: Long = 0L,
    val endTime: Long = 0L
)

sealed interface PlayState{
    object Running : PlayState
    object Loading : PlayState
    object Paused : PlayState
    object Error : PlayState
}
