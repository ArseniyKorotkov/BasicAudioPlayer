package by.arsy.basicaudioplayer.ui.screen

import android.text.format.DateUtils.formatElapsedTime
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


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
                text = when (playState) {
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

private fun Long.getTime(): String {
    return formatElapsedTime( /* elapsedSeconds = */ this / 1000)
}