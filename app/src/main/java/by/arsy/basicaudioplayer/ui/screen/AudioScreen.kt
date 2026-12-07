package by.arsy.basicaudioplayer.ui.screen

import android.content.Context
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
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
    val textScroll = rememberLazyListState()
    val translateTextScroll = rememberLazyListState()
    val currentTextIndex by remember {
        derivedStateOf {
            val index = viewModel.text().indexOfLast { it.endTime < audioState.playedTime }
            if (index < 0) 0 else index
        }
    }

    AutoScrollLaunch(
        scrollState = textScroll,
        current = currentTextIndex,
        last = viewModel.text().size,
        playState = audioState.playState,
        playedTime = audioState.playedTime,
        endTime = audioState.endTime,
    )
    AutoScrollLaunch(
        scrollState = translateTextScroll,
        current = currentTextIndex,
        last = viewModel.text().size,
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

    Column(modifier = modifier) {
        val currentWordIndex by remember {
            derivedStateOf {
                viewModel.text().indexOfFirst { it.endTime > audioState.playedTime }
            }
        }


        ScrollText(
            wordList = viewModel.text(),
            takeText = { it.text },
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
                    textScroll.animateScrollToItem(index = currentTextIndex)
                }
                coroutine.launch {
                    translateTextScroll.animateScrollToItem(index = currentTextIndex)
                }
            },
            finishHandleUpdatePlayedTime = { viewModel.endPlayedTimeChangeHandle() },
            modifier = Modifier.fillMaxWidth()
        )

        ScrollText(
            wordList = viewModel.text(),
            takeText = { it.translatedText },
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
    scrollState: LazyListState,
    current: Int,
    last: Int,
    playState: PlayState,
    playedTime: Long,
    endTime: Long
) {
    LaunchedEffect(key1 = playState) {
        if (playState !is PlayState.Running) return@LaunchedEffect

        scrollState.animateScrollToItem(index = current)

        val offset = scrollState.layoutInfo.visibleItemsInfo.first().size
        scrollState.animateScrollBy(
            value = offset * (last - current).toFloat(),
            animationSpec = TweenSpec(
                durationMillis = (endTime - playedTime).toInt(),
                easing = LinearEasing
            )
        )
    }
}