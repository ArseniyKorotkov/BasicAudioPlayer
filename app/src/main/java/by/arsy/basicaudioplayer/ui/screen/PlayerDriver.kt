package by.arsy.basicaudioplayer.ui.screen

import android.text.format.DateUtils.formatElapsedTime
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import by.arsy.basicaudioplayer.R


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

        val controlPlaceSize = 36.dp
        if (playState is PlayState.Loading) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(controlPlaceSize)
            )
        } else {
            Icon(
                painter = painterResource(
                    when (playState) {
                        PlayState.Running -> R.drawable.outline_pause_circle_24
                        PlayState.Paused -> R.drawable.outline_play_circle_24
                        else -> R.drawable.baseline_error_outline_24
                    }
                ),
                tint = MaterialTheme.colorScheme.primary,
                contentDescription = null,
                modifier = Modifier
                    .size(controlPlaceSize)
                    .clip(shape = CircleShape)
                    .clickable {
                        initPlayer()
                        if (playState is PlayState.Running) playerStop()
                        else playerPlay()
                    }
            )
        }

        Slider(
            value = playedTime / 1000f,
            onValueChange = { handleUpdatePlayedTime(it.toLong() * 1000) },
            onValueChangeFinished = finishHandleUpdatePlayedTime,
            valueRange = 0f..endTime / 1000f,
            colors = SliderDefaults.colors().copy(
                inactiveTrackColor = MaterialTheme.colorScheme.inversePrimary
            ),
            modifier = Modifier.weight(1f)
        )

        Text(
            text = "${playedTime.getTime()} / ${endTime.getTime()}",
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.primary,
            softWrap = false,
        )
    }
}

private fun Long.getTime(): String {
    return formatElapsedTime( /* elapsedSeconds = */ this / 1000)
}