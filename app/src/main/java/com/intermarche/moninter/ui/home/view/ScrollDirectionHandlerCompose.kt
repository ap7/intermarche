package com.intermarche.moninter.ui.home.view

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import com.intermarche.moninter.ui.home.view.ScrollDirection.BOTTOM_TO_TOP
import com.intermarche.moninter.ui.home.view.ScrollDirection.END_TO_START
import com.intermarche.moninter.ui.home.view.ScrollDirection.START_TO_END
import com.intermarche.moninter.ui.home.view.ScrollDirection.TOP_TO_BOTTOM
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combineTransform
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlin.math.abs

/**
 * LaunchEffect to monitor scroll on Column Row
 */
@OptIn(FlowPreview::class)
@Composable
fun ScrollListenerDirection(
    scrollState: ScrollState,
    isVertical: Boolean = false,
    backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    onScrollChangeListener: (scrollDirection: ScrollDirection, offset: Int) -> Unit,
) {
    LaunchedEffect(key1 = scrollState, block = {
        withContext(backgroundDispatcher) {
            val lastScrollPositionStateFlow = MutableStateFlow(scrollState.value)
            combineTransform(
                flow = lastScrollPositionStateFlow,
                flow2 = snapshotFlow {
                    Pair(
                        scrollState.isScrollInProgress,
                        scrollState.value,
                    )
                }.debounce(USER_SCROLL_DEBOUNCE_DELAY).filterNot { it.first }.distinctUntilChanged(),
            ) { lastScrollPosition, (_, currentScroll) ->
                val offset = lastScrollPosition - currentScroll
                computeDirectionForOffset(offset, isVertical)?.let {
                    emit(
                        ScrollRawData(
                            direction = it,
                            position = currentScroll,
                            offset = abs(offset),
                        ),
                    )
                }
            }.distinctUntilChanged().flowOn(backgroundDispatcher).collectLatest {
                lastScrollPositionStateFlow.update { _ -> it.position }
                onScrollChangeListener.invoke(it.direction, it.offset)
            }
        }
    })
}

private fun computeDirectionForOffset(
    offset: Int,
    isVertical: Boolean,
): ScrollDirection? = if (offset > 0) {
    if (isVertical) {
        BOTTOM_TO_TOP
    } else {
        END_TO_START
    }
} else if (offset < 0) {
    if (isVertical) {
        TOP_TO_BOTTOM
    } else {
        START_TO_END
    }
} else {
    null
}

private data class ScrollRawData(
    val direction: ScrollDirection,
    val position: Int,
    val offset: Int,
)

enum class ScrollDirection {
    START_TO_END,
    END_TO_START,
    TOP_TO_BOTTOM,
    BOTTOM_TO_TOP,
}

const val USER_SCROLL_DEBOUNCE_DELAY = 50L
