package by.arsy.basicaudioplayer

import android.content.Context
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import by.arsy.basicaudioplayer.AudioViewModel.Companion.LOG_TAG
import by.arsy.basicaudioplayer.ui.screen.PlayState
import kotlinx.coroutines.flow.update

class AudioPlayer(context: Context) {

    private var exoPlayer: ExoPlayer = ExoPlayer.Builder(context).build()

    fun play(audioLink: String) {
        exoPlayer.run {
            if (mediaItemCount == 0) {
                val audioItem = MediaItem.fromUri(audioLink)
                setMediaItem(audioItem)
                prepare()
            }
            play()
        }
    }

    fun setListeners(
        syncPlayer: (PlayState) -> Unit,
        updateCurrentPositon: (() -> Long) -> Unit,
        updateEndPosition: (Long) -> Unit,
        onPlayerError: () -> Unit,
    ) {
        exoPlayer.apply {
            addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    syncPlayerState(syncPlayer)
                    updateCurrentPositon { currentPosition }
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    syncPlayerState(syncPlayer)
                    if (playbackState == Player.STATE_READY) {
                        updateEndPosition(duration)
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    Log.e(LOG_TAG, "Ошибка ExoPlayer: ${error.message}", error)
                    onPlayerError()
                }
            })
        }
    }

    private fun Player.syncPlayerState(syncPlayer: (PlayState) -> Unit) {
        val newState = when {
            playbackState == Player.STATE_BUFFERING -> PlayState.Loading
            isPlaying -> PlayState.Running
            else -> PlayState.Paused
        }
        syncPlayer(newState)
    }

    fun seekTo(positionMs: Long) {
        exoPlayer.seekTo(positionMs)
    }

    fun stopAudio() {
        exoPlayer.pause()
    }

}