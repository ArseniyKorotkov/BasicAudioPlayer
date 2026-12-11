package by.arsy.basicaudioplayer.ui.screen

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import by.arsy.basicaudioplayer.ContentViewModel
import by.arsy.basicaudioplayer.PlayState
import kotlinx.coroutines.launch


@Composable
fun ContentScreen(
    modifier: Modifier = Modifier,
    viewModel: ContentViewModel
) {
    val coroutine = rememberCoroutineScope()
    val audioState by viewModel.contentState.collectAsState()
    val activity = LocalActivity.current
    val textScroll = rememberLazyListState()
    val translateTextScroll = rememberLazyListState()


    AutoScrollLaunch(
        scrollState = textScroll,
        current = audioState.currentContentItemIndex,
        last = audioState.content.text.size,
        playState = audioState.playerState,
        playedTime = audioState.playedTime,
        endTime = audioState.endTime,
    )
    AutoScrollLaunch(
        scrollState = translateTextScroll,
        current = audioState.currentContentItemIndex,
        last = audioState.content.text.size,
        playState = audioState.playerState,
        playedTime = audioState.playedTime,
        endTime = audioState.endTime,
    )

    DisposableEffect(key1 = audioState.playerState) {
        val window = activity?.window
        if (audioState.playerState is PlayState.Running) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }

        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    Column(modifier = modifier) {
        ScrollText(
            contentItems = audioState.content.text,
            takeText = { it.text },
            currentItemIndex = audioState.currentContentItemIndex,
            scrollState = textScroll,
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.4f)
        )

        PlayerDriver(
            playState = audioState.playerState,
            playedTime = audioState.playedTime,
            endTime = audioState.endTime,
            playerPlay = { viewModel.play() },
            playerStop = { viewModel.stopAudio() },
            handleUpdatePlayedTime = {
                viewModel.startPlayedTimeChangeHandle()
                viewModel.updateAudioPlayedTime(it)

                coroutine.launch {
                    textScroll.animateScrollToItem(index = audioState.currentContentItemIndex)
                }
                coroutine.launch {
                    translateTextScroll.animateScrollToItem(index = audioState.currentContentItemIndex)
                }
            },
            finishHandleUpdatePlayedTime = { viewModel.endPlayedTimeChangeHandle() },
            modifier = Modifier.fillMaxWidth()
        )

        ScrollText(
            contentItems = audioState.content.text,
            takeText = { it.translatedText },
            currentItemIndex = audioState.currentContentItemIndex,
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