package com.intermarche.moninter.ui.shared.views.product.filter

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.LiveData
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.composable.MonInterTheme
import com.intermarche.moninter.ui.shared.composable.semiboldOpen

@Composable
fun FABFiltersComponent(state: LiveData<Pair<Int, Boolean>>, onClick: () -> Unit) {
    val stateCompose = state.observeAsState()
    stateCompose.value?.first?.let {
        if (it >= 0) {
            FABFilters(it, stateCompose.value?.second?: false, onClick)
        }
    }
}

@Composable
fun FABFilters(filtersCount: Int, expanded: Boolean, onClick: () -> Unit) {
    MonInterTheme {
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)) {
            Box(
                modifier = (if (expanded) Modifier else Modifier.fillMaxWidth())
                //.animateContentSize()
            ) {
                Surface(
                    modifier = Modifier
                        .clickable(
                            onClick = onClick,
                            indication = rememberRipple(),
                            interactionSource = remember { MutableInteractionSource() }
                        )
                        .align(Alignment.CenterEnd)
                        .animateContentSize(),
                    shape = MaterialTheme.shapes.small.copy(CornerSize(percent = 50)),
                    color = colorResource(id = R.color.black_eighty),
                    contentColor = Color.White,
                    elevation = 0.dp) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .height(40.dp)
                            .padding(start = 12.dp, end = 12.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_filter_products),
                            null,
                            modifier = Modifier
                                .width(16.dp)
                                .height(16.dp)
                        )
                        if (expanded) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (filtersCount == 0) stringResource(id = R.string.productsfilters_fab_button_text_zero)
                                else stringResource(
                                    id = R.string.productsfilters_fab_button_text,
                                    filtersCount
                                ),
                                fontFamily = semiboldOpen,
                                fontSize = 13.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun displayFab() {
    FABFilters(filtersCount = 12, expanded = false) {}
}
