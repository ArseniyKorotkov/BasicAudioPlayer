package by.arsy.basicaudioplayer.ui.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp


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