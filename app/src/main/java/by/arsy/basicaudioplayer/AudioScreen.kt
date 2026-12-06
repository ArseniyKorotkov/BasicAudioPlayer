package by.arsy.basicaudioplayer

import android.content.Context
import android.text.format.DateUtils.formatElapsedTime
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
fun AutoScrollLaunch(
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

@Composable
fun PlayerDriver(
    playState: PlayState,
    playedTime: Long,
    endTime: Long,
    initPlayer: () -> Unit,
    playerPlay: () -> Unit,
    playerStop: () -> Unit,
    handleUpdatePlayedTime: (Long) -> Unit,
    finishHandleUpdatePlayedTime: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Button(
            onClick = {
                initPlayer()
                if (playState is PlayState.Running) playerStop()
                else playerPlay()
            }
        ) {
            Text(
                text = when(playState) {
                    PlayState.Running -> "||"
                    PlayState.Paused -> ">"
                    PlayState.Loading -> "o"
                    PlayState.Error -> "X"
                },
                fontSize = 42.sp
            )
        }
        Slider(
            value = playedTime / 1000f,
            onValueChange = { handleUpdatePlayedTime(it.toLong() * 1000) },
            onValueChangeFinished = finishHandleUpdatePlayedTime,
            valueRange = 0f..endTime / 1000f,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "${playedTime.getTime()} / ${endTime.getTime()}",
            softWrap = false,
        )
    }
}

@Composable
fun ScrollText(
    wordList: List<String>,
    currentWordIndex: Int,
    scrollState: ScrollState,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier) {
        val halfHeight = maxHeight / 2

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(state = scrollState)
                .padding(vertical = halfHeight)
        ) {
            wordList.forEachIndexed { index, text ->
                val wordColor = animateColorAsState(
                    targetValue = when {
                        currentWordIndex == index -> Color.Black
                        currentWordIndex > index -> Color.LightGray
                        else -> Color.Gray
                    },
                    animationSpec = tween(durationMillis = 30),
                    label = "wordColor"
                )
                Text(
                    text = text,
                    color = wordColor.value
                )
            }
        }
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

private fun Long.getTime(): String {
    return formatElapsedTime( /* elapsedSeconds = */ this / 1000)
}