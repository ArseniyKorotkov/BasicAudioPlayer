package by.arsy.basicaudioplayer

data class ContentState(
    val content: ContentStorage.Content,
    val currentContentItemIndex: Int = 0,

    val playerState: PlayState = PlayState.Paused,
    val isPlayedTimeChangeHandle: Boolean = false,
    val playedTime: Long = 0L,
    val endTime: Long = 0L
)

sealed interface PlayState {
    object Running : PlayState
    object Loading : PlayState
    object Paused : PlayState
    object Error : PlayState
}
