package by.arsy.basicaudioplayer.ui.screen

import android.content.Context
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import by.arsy.basicaudioplayer.AudioViewModel
import kotlinx.coroutines.launch


@Composable
fun AudioScreen(
    context: Context,
    modifier: Modifier = Modifier,
    viewModel: AudioViewModel
) {
    val coroutine = rememberCoroutineScope()
    val audioState by viewModel.audioState.collectAsState()
    val activity = LocalActivity.current
    val textScroll = rememberScrollState()
    val translateTextScroll = rememberScrollState()

    AutoScrollLaunch(
        scrollState = textScroll,
        playState = audioState.playState,
        playedTime = audioState.playedTime,
        endTime = audioState.endTime,
    )
    AutoScrollLaunch(
        scrollState = translateTextScroll,
        playState = audioState.playState,
        playedTime = audioState.playedTime,
        endTime = audioState.endTime,
    )

    DisposableEffect(key1 = audioState.playState) {
        val window = activity?.window
        if (audioState.playState is PlayState.Running) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }

        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    Column(
        modifier = modifier.padding(16.dp)
    ) {
        val currentWordIndex by remember {
            derivedStateOf {
                viewModel.text().indexOfFirst { it.endTime > audioState.playedTime }
            }
        }


        ScrollText(
            wordList = viewModel.text().map { it.text },
            currentWordIndex = currentWordIndex,
            scrollState = textScroll,
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.4f)
        )

        PlayerDriver(
            playState = audioState.playState,
            playedTime = audioState.playedTime,
            endTime = audioState.endTime,
            initPlayer = { viewModel.initPlayer(context = context) },
            playerPlay = { viewModel.play() },
            playerStop = { viewModel.stopAudio() },
            handleUpdatePlayedTime = {
                viewModel.startPlayedTimeChangeHandle()
                viewModel.updateAudioPlayedTime(it)
                coroutine.launch {
                    scrollToCurrentStatePosition(
                        scrollState = textScroll,
                        playedTime = audioState.playedTime,
                        endTime = audioState.endTime,
                    )
                }
                coroutine.launch {
                    scrollToCurrentStatePosition(
                        scrollState = translateTextScroll,
                        playedTime = audioState.playedTime,
                        endTime = audioState.endTime,
                    )
                }
            },
            finishHandleUpdatePlayedTime = { viewModel.endPlayedTimeChangeHandle() },
            modifier = Modifier.fillMaxWidth()
        )

        ScrollText(
            wordList = viewModel.text().map { it.translatedText },
            currentWordIndex = currentWordIndex,
            scrollState = translateTextScroll,
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.4f)
        )
    }
}

@Composable
private fun AutoScrollLaunch(
    scrollState: ScrollState,
    playState: PlayState,
    playedTime: Long,
    endTime: Long
) {
    LaunchedEffect(key1 = playState) {
        if (playState !is PlayState.Running) return@LaunchedEffect

        scrollToCurrentStatePosition(
            scrollState = scrollState,
            playedTime = playedTime,
            endTime = endTime,
        )

        scrollState.animateScrollTo(
            value = scrollState.maxValue,
            animationSpec = TweenSpec(
                durationMillis = (endTime - playedTime).toInt(),
                easing = LinearEasing
            )
        )
    }

    LaunchedEffect(key1 = scrollState.maxValue) {
        scrollToCurrentStatePosition(
            scrollState = scrollState,
            playedTime = playedTime,
            endTime = endTime,
        )
    }
}


private suspend fun scrollToCurrentStatePosition(
    scrollState: ScrollState,
    playedTime: Long,
    endTime: Long
) {
    val scrollMax = scrollState.maxValue
    val currentPosition = scrollMax / (endTime * 1f / playedTime)
    scrollState.scrollTo(currentPosition.toInt())
}