package com.example.bingwahybrid.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun PagedTextNavigator(
    items: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    title: String,
    textStyle: TextStyle = MaterialTheme.typography.bodySmall,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    itemColors: List<Color>? = null,
) {
    if (items.isEmpty()) return

    val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
        )

        val pagerState = rememberPagerState(
            initialPage = safeIndex,
            pageCount = { items.size },
        )
        val scope = rememberCoroutineScope()

        LaunchedEffect(safeIndex) {
            if (pagerState.currentPage != safeIndex) {
                pagerState.scrollToPage(safeIndex)
            }
        }

        LaunchedEffect(pagerState.currentPage, pagerState.isScrollInProgress) {
            if (!pagerState.isScrollInProgress && pagerState.currentPage != selectedIndex) {
                onSelectedIndexChange(pagerState.currentPage)
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            Text(
                text = items[page],
                style = textStyle,
                color = itemColors?.getOrNull(page) ?: textColor,
            )
        }

        if (items.size > 1) {
            PageDotIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                count = items.size,
                selectedIndex = pagerState.currentPage,
                onDotClick = { index ->
                    onSelectedIndexChange(index)
                    scope.launch { pagerState.scrollToPage(index) }
                },
            )
        }
    }
}

@Composable
private fun PageDotIndicator(
    count: Int,
    selectedIndex: Int,
    onDotClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { index ->
            val isSelected = index == selectedIndex
            Box(
                modifier = Modifier
                    .size(if (isSelected) 8.dp else 6.dp)
                    .background(
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                        shape = CircleShape,
                    )
                    .clickable(role = Role.Button) { onDotClick(index) },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PagedTextNavigatorPreview() {
    var selectedIndex by remember { mutableIntStateOf(2) }
    PagedTextNavigator(
        modifier = Modifier.padding(16.dp),
        title = "Response",
        items = listOf(
            "Request failed. Insufficient airtime balance.",
            "Request Submitted Successfully. You have purchased 1GB for 24hrs.",
            "Failed after 3 retries.",
        ),
        selectedIndex = selectedIndex,
        onSelectedIndexChange = { selectedIndex = it },
    )
}
