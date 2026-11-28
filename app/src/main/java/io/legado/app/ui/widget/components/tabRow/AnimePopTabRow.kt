package io.legado.app.ui.widget.components.tabRow

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.AnimePop
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.ParallelogramShape

private val TabShape = ParallelogramShape(8.dp)

/** Anime Pop 的斜切标签：选中 = 主色光泽底，未选中 = 白底墨线。 */
@Composable
internal fun AnimePopTabRow(
    tabTitles: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier,
    isScrollable: Boolean,
) {
    if (isScrollable) {
        val listState = rememberLazyListState()
        LaunchedEffect(selectedTabIndex) {
            if (selectedTabIndex in tabTitles.indices) listState.animateScrollToItem(selectedTabIndex)
        }
        LazyRow(
            state = listState,
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            itemsIndexed(tabTitles) { index, title ->
                AnimePopTab(title, index == selectedTabIndex, { onTabSelected(index) })
            }
        }
    } else {
        Row(
            modifier = modifier.padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabTitles.forEachIndexed { index, title ->
                AnimePopTab(title, index == selectedTabIndex, { onTabSelected(index) }, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AnimePopTab(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val surface = if (selected) {
        Modifier
            .background(AnimePop.gloss(colors.primary), TabShape)
            .border(AnimePop.OutlineWidth, AnimePop.edge(colors.primary), TabShape)
    } else {
        Modifier
            .background(AnimePop.rim, TabShape)
            .border(AnimePop.OutlineWidth, AnimePop.ink, TabShape)
    }
    Box(
        modifier = modifier
            .heightIn(min = 36.dp)
            .clip(TabShape)
            .then(surface)
            .semantics { this.selected = selected }
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            style = LegadoTheme.typography.labelLarge,
            color = if (selected) colors.onPrimary else AnimePop.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
