package com.intermarche.moninter.ui.shared.views.product.filter

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.ui.designsystem.TextButtonS
import com.intermarche.moninter.ui.designsystem.ToggleSection
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.atoms.ItmSuggestionChip
import com.intermarche.moninter.ui.designsystem.atoms.ItmSwitch
import com.intermarche.moninter.ui.designsystem.atoms.ItmTextButton
import com.intermarche.moninter.ui.designsystem.atoms.toTextColor
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.SubtitleB
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.designsystem.organisms.TopAppBarBack
import com.intermarche.moninter.ui.designsystem.utils.ChipsState
import com.intermarche.moninter.ui.designsystem.utils.DP_16
import com.intermarche.moninter.ui.designsystem.utils.DP_8
import com.intermarche.moninter.ui.designsystem.utils.FlowLayout
import com.intermarche.moninter.ui.designsystem.utils.quantityStringResourceWithZero
import timber.log.Timber

@Composable
fun FiltersScreen(viewModel: FiltersViewModel) {
    val state = viewModel.state.observeAsState()
    FiltersView(
        state = state.value ?: FiltersViewModel.State.Init,
        actions = viewModel::submitAction,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiltersView(
    state: FiltersViewModel.State,
    actions: (FiltersViewModel.Action) -> Unit,
) {
    MonInterTheme {
        Scaffold(
            topBar = {
                TopAppBarBack(
                    titleRes = R.string.productsfilters_title,
                    onBack = { actions(FiltersViewModel.Action.Back) },
                )
            },
            bottomBar = {
                BottomAppBar(
                    tonalElevation = 4.dp,
                    containerColor = ItmColors.white,
                    modifier = Modifier.height(72.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .height(72.dp)
                            .fillMaxWidth()
                            .padding(16.dp),
                    ) {
                        ItmTextButton(
                            labelRes = R.string.productsfilters_footer_clear,
                            onClick = { actions(FiltersViewModel.Action.ClearFilters) },
                            enabled = state.hasSelectedFilter,
                        )
                        ItmFilledButton(
                            labelString = quantityStringResourceWithZero(
                                id = R.plurals.productsfilters_footer_ok,
                                quantity = if (state is FiltersViewModel.State.Ready) state.productCount else 2,
                                zeroId = R.string.productsfilters_footer_ok_zero,
                                if (state is FiltersViewModel.State.Ready) state.productCount.toString() else "",
                            ),
                            onClick = { actions(FiltersViewModel.Action.ShowProducts) },
                            modifier = Modifier
                                .padding(start = 16.dp)
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp)),
                            enabled = state is FiltersViewModel.State.Ready,
                            contentDesc = stringResource(
                                id = R.string.product_Filter_show_results_button_content_desc,
                            ),
                        )
                    }
                }
            },
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                LazyColumn {
                    items(state.filters) { item ->
                        when (item) {
                            is ChipsGroupModel -> FilterGroup(item, actions)
                            is FilterSwitchViewModel -> SwitchFilter(
                                checked = item.filter.state == Query.FilterState.SELECTED,
                                label = item.label,
                                color = item.filter.state.toChipsState().toTextColor(true),
                                actions = {
                                    actions(
                                        FiltersViewModel.Action.ToggleFilter(item = item),
                                    )
                                },
                                enabled = item.filter.state != Query.FilterState.DISABLED &&
                                    state !is FiltersViewModel.State.Loading,
                                filterInfoViewModel = item.filterInfo,
                                filterInfoAction = {
                                    actions(FiltersViewModel.Action.FilterInfoAction(it))
                                },
                            )
                            is OptinFilterViewModel -> SwitchFilter(
                                checked = item.checked,
                                enabled = state !is FiltersViewModel.State.Loading,
                                actions = item.onCheckAction,
                                label = item.label,
                            )
                        }
                        ItmDivider()
                    }
                }
                when (state) {
                    is FiltersViewModel.State.Init, is FiltersViewModel.State.Loading -> ItmLoaderLarge()
                    is FiltersViewModel.State.Error -> EmptyState(
                        imageRef = R.drawable.img_warning_connect,
                        titleRes = R.string.error_no_network_title,
                        primaryActionLabelRes = R.string.retry,
                        primaryAction = { actions(FiltersViewModel.Action.Retry) },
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
    checked: Boolean,
    label: String,
    color: Color = ItmColors.defaultTextColor,
    enabled: Boolean = true,
    filterInfoViewModel: FilterInfoViewModel? = null,
    actions: (Boolean) -> Unit,
    filterInfoAction: (FilterInfoViewModel) -> Unit = {},
) {
    Timber.e("filter $label enabled $enabled")
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(
                onClick = {
                    actions(!checked)
                },
                enabled = enabled,
            )
            .padding(
                all = 24.dp,
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (filterInfoViewModel != null) {
            Column(Modifier.weight(1.0F)) {
                FilterSwitchLabelText(
                    label,
                    modifier = Modifier
                        .fillMaxWidth(),
                    color,
                )
                Spacer(modifier = Modifier.height(4.dp))
                TextButtonS(
                    labelRes = filterInfoViewModel.ctaTitle,
                    textColor = ItmColors.shadeBlack55,
                    contentPadding = PaddingValues(4.dp),
                    onClick = {
                        filterInfoAction(filterInfoViewModel)
                    },
                )
            }
        } else {
            FilterSwitchLabelText(
                label,
                modifier = Modifier
                    .weight(1.0F),
                color,
            )
        }
        ItmSwitch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = {
                actions(it)
            },
        )
    }
}

@Composable
fun FilterSwitchLabelText(label: String, modifier: Modifier, color: Color) {
    SubtitleB(
        labelString = label,
        color = color,
        modifier = modifier,
    )
}

@Composable
fun FilterGroup(
    filterGroup: ChipsGroupModel,
    actions: (FiltersViewModel.Action) -> Unit,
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
                    modifier = Modifier.padding(horizontal = DP_16),
                ) {
                    filterGroup.filters.forEach { filterViewModel ->
                        ItmSuggestionChip(
                            label = filterViewModel.label,
                            contentDesc = "${filterGroup.label} ${filterViewModel.label}",
                            onClick = {
                                actions(
                                    FiltersViewModel.Action.ToggleFilter(filterViewModel),
                                )
                            },
                            state = filterViewModel.state.toChipsState(),
                        )
                    }
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(DP_8),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    modifier = Modifier.padding(bottom = DP_8),
                ) {
                    items(filterGroup.filters) { filterViewModel ->
                        ItmSuggestionChip(
                            label = filterViewModel.label,
                            contentDesc = "${filterGroup.label} ${filterViewModel.label}",
                            onClick = {
                                actions(
                                    FiltersViewModel.Action.ToggleFilter(item = filterViewModel),
                                )
                            },
                            state = filterViewModel.state.toChipsState(),
                        )
                    }
                }
            }
        },
    )
}

fun Query.FilterState.toChipsState(): ChipsState {
    return when (this) {
        Query.FilterState.ENABLED -> ChipsState.ENABLED
        Query.FilterState.DISABLED -> ChipsState.DISABLED
        Query.FilterState.SELECTED -> ChipsState.SELECTED
    }
}
