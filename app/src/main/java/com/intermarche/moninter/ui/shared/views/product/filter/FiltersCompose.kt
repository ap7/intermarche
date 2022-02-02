package com.intermarche.moninter.ui.shared.views.product.filter

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.BottomAppBar
import androidx.compose.material.Divider
import androidx.compose.material.Scaffold
import androidx.compose.material.Switch
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.ui.shared.composable.Chips
import com.intermarche.moninter.ui.shared.composable.DP_16
import com.intermarche.moninter.ui.shared.composable.DP_8
import com.intermarche.moninter.ui.shared.composable.EmptyState
import com.intermarche.moninter.ui.shared.composable.FlowLayout
import com.intermarche.moninter.ui.shared.composable.ItmColors
import com.intermarche.moninter.ui.shared.composable.Loader
import com.intermarche.moninter.ui.shared.composable.MonInterTheme
import com.intermarche.moninter.ui.shared.composable.PrimaryButton
import com.intermarche.moninter.ui.shared.composable.SecondaryButton
import com.intermarche.moninter.ui.shared.composable.ToggleSection
import com.intermarche.moninter.ui.shared.composable.TopAppBarBack
import com.intermarche.moninter.ui.shared.composable.intermarcheFont
import com.intermarche.moninter.ui.shared.composable.quantityStringResource
import com.intermarche.moninter.ui.shared.composable.toColor

@Composable
fun FiltersScreen(viewModel: FiltersViewModel) {
    val state = viewModel.state.observeAsState()
    FiltersView(
        state = state.value ?: FiltersViewModel.State.Init,
        actions = viewModel::submitAction
    )
}

@Suppress("LongMethod")
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FiltersView(
    state: FiltersViewModel.State,
    actions: (FiltersViewModel.Action) -> Unit
) {
    MonInterTheme {
        Scaffold(
            topBar = {
                TopAppBarBack(
                    title = stringResource(R.string.productsfilters_title),
                    onBack = { actions(FiltersViewModel.Action.Back) }
                )
            },
            bottomBar = {
                BottomAppBar(
                    elevation = 4.dp,
                    backgroundColor = ItmColors.white,
                    modifier = Modifier.height(72.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .height(72.dp)
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        SecondaryButton(
                            label = stringResource(R.string.productsfilters_footer_clear),
                            onClick = { actions(FiltersViewModel.Action.ClearFilters) },
                            enabled = state.hasSelectedFilter
                        )
                        PrimaryButton(
                            label = quantityStringResource(
                                R.plurals.productsfilters_footer_ok,
                                if (state is FiltersViewModel.State.Ready) state.productCount else 2,
                                if (state is FiltersViewModel.State.Ready) state.productCount.toString() else ""
                            ),
                            onClick = { actions(FiltersViewModel.Action.ShowProducts) },
                            enabled = state is FiltersViewModel.State.Ready,
                            modifier = Modifier
                                .padding(start = 16.dp)
                                .weight(1f),
                            contentDesc = stringResource(id = R.string.product_Filter_show_results_button_content_desc)
                        )
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                LazyColumn {
                    items(state.filters) { item ->
                        when (item) {
                            is ChipsGroupModel -> {
                                FilterGroup(item, actions)
                            }
                            is FilterSwitchViewModel -> {
                                SwitchFilter(filterBaseModel = item, actions = actions)
                            }
                        }
                        Divider(color = ItmColors.grey300)
                    }
                }
                when (state) {
                    is FiltersViewModel.State.Init, is FiltersViewModel.State.Loading -> Loader()
                    is FiltersViewModel.State.Error -> EmptyState(
                        imageRef = R.drawable.img_warning_connect,
                        title = R.string.error_no_network_title,
                        primaryActionLabel = R.string.retry,
                        primaryAction = { actions(FiltersViewModel.Action.Retry) }
                    )
                    else -> {
                    }
                }
            }
        }
    }
}

@Composable
fun SwitchFilter(
    filterBaseModel: FilterSwitchViewModel,
    actions: (FiltersViewModel.Action) -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = {
                actions(FiltersViewModel.Action.ToggleFilter(item = filterBaseModel))
            }, enabled = filterBaseModel.filter.state != Query.FilterState.DISABLED)
            .padding(
                all = 24.dp
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = filterBaseModel.label,
            color = filterBaseModel.filter.state.toColor(true),
            fontFamily = intermarcheFont,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            modifier = Modifier
                .wrapContentWidth()
                .wrapContentHeight()
        )
        Switch(
            checked = filterBaseModel.state == Query.FilterState.SELECTED,
            enabled = filterBaseModel.state != Query.FilterState.DISABLED,
            onCheckedChange = {
                actions(FiltersViewModel.Action.ToggleFilter(item = filterBaseModel))
            }
        )
    }
}

@Composable
fun FilterGroup(
    filterGroup: ChipsGroupModel,
    actions: (FiltersViewModel.Action) -> Unit
) {
    ToggleSection(
        label = filterGroup.label,
        expanded = filterGroup.expanded,
        onExpand = { actions(FiltersViewModel.Action.ExpandGroup(filterGroup)) },
        content = { expanded ->
            if (expanded) {
                FlowLayout(
                    horizontalSpacing = DP_8,
                    verticalSpacing = DP_8,
                    modifier = Modifier.padding(horizontal = DP_16)
                ) {
                    filterGroup.filters.forEach { filterViewModel ->
                        Chips(
                            filterViewModel.label,
                            contentDesc = "${filterGroup.label} ${filterViewModel.label}",
                            { actions(FiltersViewModel.Action.ToggleFilter(filterViewModel)) },
                            filterViewModel.state
                        )
                    }
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(DP_8),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    modifier = Modifier.padding(bottom = DP_8)
                ) {
                    items(filterGroup.filters) { filterViewModel ->
                        Chips(
                            label = filterViewModel.label,
                            contentDesc = "${filterGroup.label} ${filterViewModel.label}",
                            onClick = {
                                actions(
                                    FiltersViewModel.Action.ToggleFilter(item = filterViewModel)
                                )
                            },
                            state = filterViewModel.state
                        )
                    }
                }
            }
        }
    )
}
