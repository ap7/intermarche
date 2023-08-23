package com.intermarche.moninter.ui.shared.views.product.filter

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateInt
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.LiveData
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont

@Composable
fun FABFiltersComponent(state: LiveData<RefineFABState>, onClick: () -> Unit) {
    val value by state.observeAsState()

    value.let { currentState ->
        when (currentState) {
            is RefineFABState.RefineAvailable ->
                FABFilters(currentState.count, currentState.expanded, onClick)
            is RefineFABState.NoRefine, null -> Unit
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun FABFilters(filtersCount: Int, expanded: Boolean, onClick: () -> Unit) {
    FabMiddleScreenButton(
        onClick = onClick,
        expanded = expanded,
        label = if (filtersCount == 0) {
            stringResource(
                id = R.string.productsfilters_fab_button_text_zero,
            )
        } else {
            stringResource(
                id = R.string.productsfilters_fab_button_text,
                filtersCount,
            )
        },
        icon = R.drawable.ic_filter_products,
    )
}

sealed class RefineFABState {
    data class RefineAvailable(val count: Int, val expanded: Boolean) : RefineFABState()
    object NoRefine : RefineFABState()
}

@Preview
@Composable
private fun DisplayFab() {
    FABFilters(filtersCount = 12, expanded = true) {}
}

@Composable
fun FabMiddleScreenButton(
    expanded: Boolean = true,
    label: String,
    @DrawableRes icon: Int?,
    onClick: () -> Unit,
) {
    val collapsedWidth = 40.dp
    MonInterTheme {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            val transition = updateTransition(expanded, label = "animate fab")
            val offsetToCenter by transition.animateInt(
                label = "center fab",
                transitionSpec = { tween(durationMillis = 300, easing = FastOutSlowInEasing) },
            ) { expanded ->
                when (expanded) {
                    true -> 0
                    false -> (constraints.maxWidth - with(LocalDensity.current) { collapsedWidth.roundToPx() }) / 2
                }
            }

            Surface(
                modifier = Modifier
                    .absoluteOffset { IntOffset(x = offsetToCenter, y = 0) }
                    .align(Alignment.Center)
                    .clickable(
                        onClick = onClick,
                        indication = rememberRipple(),
                        interactionSource = remember { MutableInteractionSource() },
                    ),
                shape = MaterialTheme.shapes.small.copy(CornerSize(percent = 50)),
                color = ItmColors.shadeBlack80,
                contentColor = ItmColors.white,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .height(collapsedWidth)
                        .padding(start = 12.dp, end = 12.dp),
                ) {
                    if (icon != null) {
                        Icon(
                            painter = painterResource(icon),
                            null,
                            modifier = Modifier
                                .width(16.dp)
                                .height(16.dp),
                        )
                    }
                    AnimatedVisibility(expanded) {
                        Text(
                            label,
                            fontFamily = opensansFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
            }
        }
    }
}
