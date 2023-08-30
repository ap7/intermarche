package com.intermarche.moninter.tools.analytics

/**
 * this class is based on open sources project https://github.com/abema/compose-impression-tracker
 * https://github.com/abema/compose-impression-tracker/blob/main/compose-impression/src/main/java/tv/abema/compose/impression/impression.kt
 */

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.toComposeRect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.core.analytics.TagManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

val LocalTagManager = staticCompositionLocalOf<TagManager?> {
    null
}

fun Modifier.resetImpressionWhenResumed(): Modifier = composed {
    val lifecycleOwner = LocalLifecycleOwner.current
    val impressionState = LocalImpressionState.current

    if (impressionState != null) {
        DisposableEffect(lifecycleOwner) {
            val lifecycleObserver = object : DefaultLifecycleObserver {
                override fun onPause(owner: LifecycleOwner) {
                    super.onPause(owner)
                    impressionState.reset()
                }
            }
            lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            }
        }
    }
    this
}

fun <T : Any> Modifier.impression(
    key: T,
    onImpression: (key: T) -> Unit,
) = composed {
    impression(
        key = key,
        impressionState = LocalImpressionState.current ?: run {
            rememberImpressionState()
        },
        onImpression = onImpression,
    )
}

fun <T : Any> Modifier.impression(
    key: T,
    impressionState: ImpressionState,
    onImpression: (key: T) -> Unit,
): Modifier = composed(
    inspectorInfo = {
        properties["key"] = key
    },
) {
    val view = LocalView.current
    LaunchedEffect(key1 = key) {
        impressionState.impressFlow.collect {
            if (key == it) {
                onImpression(key)
            }
        }
    }
    DisposableEffect(key1 = key) {
        onDispose {
            impressionState.onDispose(key)
        }
    }
    onGloballyPositioned { coordinate: LayoutCoordinates ->
        val boundsInWindow = coordinate.boundsInWindow()
        val globalRootRect = android.graphics.Rect()
        view.getGlobalVisibleRect(globalRootRect)
        impressionState.onLayoutCoordinatesChange(
            key = key,
            size = coordinate.size,
            boundsRect = boundsInWindow,
            composeViewRect = globalRootRect.toComposeRect(),
        )
    }
}

val LocalImpressionState = compositionLocalOf<ImpressionState?> { null }

@Composable
fun ProvideImpressionState(value: ImpressionState, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalImpressionState provides value, content = content)
}

@Composable
fun rememberImpressionState(): ImpressionState {
    val lifecycleOwner = LocalLifecycleOwner.current
    return remember { DefaultImpressionState(lifecycleOwner.lifecycle) }
}

@Composable
fun rememberDefaultImpressionState(): DefaultImpressionState {
    val lifecycleOwner = LocalLifecycleOwner.current
    return remember { DefaultImpressionState(lifecycleOwner.lifecycle) }
}

@OptIn(FlowPreview::class)
class DefaultImpressionState(
    coroutinesLauncher: (block: suspend CoroutineScope.() -> Unit) -> Unit,
    private val impressionDurationMs: Long = DEFAULT_IMPRESSION_DURATION_MS,
    private val visibleRatio: Float = DEFAULT_VISIBLE_RATIO,
    private val currentTimeProducer: () -> Long = { System.currentTimeMillis() },
) : ImpressionState {
    constructor(
        lifecycle: Lifecycle,
        impressionDuration: Long = DEFAULT_IMPRESSION_DURATION_MS,
        visibleRatio: Float = DEFAULT_VISIBLE_RATIO,
        currentTimeProducer: () -> Long = { System.currentTimeMillis() },
    ) : this(
        coroutinesLauncher = { block ->
            lifecycle.coroutineScope.launch {
                lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    block()
                }
            }
        },
        impressionDurationMs = impressionDuration,
        visibleRatio = visibleRatio,
        currentTimeProducer = currentTimeProducer,
    )

    private val checkImpressionTicker: MutableSharedFlow<Unit> = MutableSharedFlow(
        replay = 1,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    private val mutableSharedFlow = MutableSharedFlow<Any>()
    override val impressFlow: Flow<Any> = mutableSharedFlow.asSharedFlow()

    private val mutableVisibleItems: MutableMap<Any, VisibleItem> = mutableMapOf()
    private val mutableAlreadySentItems: MutableMap<Any, Impression> = mutableMapOf()

    private data class VisibleItem(val key: Any, val startTime: Long)
    private data class Impression(val key: Any)

    init {
        coroutinesLauncher {
            launch {
                checkImpressionTicker.debounce(
                    impressionDurationMs + DEFAULT_CHECK_INTERVAL_MS,
                ).collectLatest {
                    val time = currentTimeProducer()
                    val impressions = mutableVisibleItems.values.toList().filter {
                        !mutableAlreadySentItems.containsKey(it.key) && it.startTime <= time - impressionDurationMs
                    }
                    impressions.forEach { impression ->
                        mutableAlreadySentItems[impression.key] = Impression(impression.key)
                        mutableSharedFlow.emit(impression.key)
                    }
                }
            }
            launch {
                checkImpressionTicker.emit(Unit)
            }
        }
    }

    override fun onLayoutCoordinatesChange(
        key: Any,
        size: IntSize,
        boundsRect: Rect,
        composeViewRect: Rect,
    ) {
        if (!mutableAlreadySentItems.contains(key)) {
            val (componentArea, visibleHeight) = computeComponentAreaAndVisibleHeight(
                size = size,
                boundsRect = boundsRect,
                composeViewRect = composeViewRect,
            )
            val visibleWidth = if (visibleHeight > 0) {
                computeVisibleWidth(
                    boundsRect = boundsRect,
                    composeViewRect = composeViewRect,
                )
            } else {
                0f
            }
            if (visibleHeight > 0 && visibleWidth > 0) {
                val visibleArea = visibleWidth * visibleHeight
                if (visibleArea / componentArea >= visibleRatio) {
                    mutableVisibleItems.getOrPut(key) {
                        VisibleItem(key, currentTimeProducer())
                    }
                    checkImpressionTicker.tryEmit(Unit)
                } else {
                    onDispose(key)
                }
            } else {
                onDispose(key)
            }
        }
    }

    private fun computeVisibleWidth(
        boundsRect: Rect,
        composeViewRect: Rect,
    ): Float {
        val left = maxOf(boundsRect.left, composeViewRect.left)
        val right = minOf(boundsRect.right, composeViewRect.right)
        return right - left
    }

    private fun computeComponentAreaAndVisibleHeight(
        size: IntSize,
        boundsRect: Rect,
        composeViewRect: Rect,
    ): Pair<Int, Float> {
        val componentArea = size.width * size.height
        val top = maxOf(boundsRect.top, composeViewRect.top)
        val bottom = minOf(boundsRect.bottom, composeViewRect.bottom)
        val visibleHeight = bottom - top
        return Pair(componentArea, visibleHeight)
    }

    override fun onDispose(key: Any) {
        mutableVisibleItems.remove(key)
        checkImpressionTicker.tryEmit(Unit)
    }

    override fun reset() {
        mutableAlreadySentItems.clear()
        mutableVisibleItems.clear()
    }

    companion object {
        const val DEFAULT_IMPRESSION_DURATION_MS: Long = 1000L
        const val DEFAULT_CHECK_INTERVAL_MS: Long = 10L
        const val DEFAULT_VISIBLE_RATIO: Float = 0.5F
    }
}

interface ImpressionState {
    val impressFlow: Flow<Any>
    fun onLayoutCoordinatesChange(
        key: Any,
        size: IntSize,
        boundsRect: Rect,
        composeViewRect: Rect,
    )

    fun onDispose(key: Any)
    fun reset()
}
