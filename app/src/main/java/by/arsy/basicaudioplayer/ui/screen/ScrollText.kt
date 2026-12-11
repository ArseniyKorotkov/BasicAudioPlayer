package by.arsy.basicaudioplayer.ui.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import by.arsy.basicaudioplayer.ContentStorage


@Composable
fun ScrollText(
    contentItems: List<ContentStorage.ContentItem>,
    takeText: (ContentStorage.ContentItem) -> String,
    currentItemIndex: Int,
    scrollState: LazyListState,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier) {
        val halfHeight = maxHeight / 2

        LazyColumn(
            state = scrollState,
            contentPadding = PaddingValues(vertical = halfHeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
        ) {
            items(
                items = contentItems,
                key = { it.endTime }
            ) {
                val index = contentItems.indexOf(it)
                val wordColor = animateColorAsState(
                    targetValue = when {
                        currentItemIndex == index -> MaterialTheme.colorScheme.primary
                        currentItemIndex > index -> MaterialTheme.colorScheme.outlineVariant
                        else -> MaterialTheme.colorScheme.inversePrimary
                    },
                    animationSpec = tween(durationMillis = 300),
                    label = "wordColor"
                )
                Text(
                    text = takeText(it),
                    fontSize = 24.sp,
                    textAlign = TextAlign.Center,
                    color = wordColor.value,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}