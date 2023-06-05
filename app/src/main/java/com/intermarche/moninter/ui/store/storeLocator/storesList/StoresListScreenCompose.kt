package com.intermarche.moninter.ui.store.storeLocator.storesList

import android.annotation.SuppressLint
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilterChips
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.atoms.ItmTextButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.designsystem.utils.ChipsState
import com.intermarche.moninter.ui.designsystem.utils.isScrollingUp
import com.intermarche.moninter.ui.shared.views.product.filter.FabMiddleScreenButton
import com.intermarche.moninter.ui.store.storeLocator.StoresResultScreenCompose
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorSearch
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import kotlinx.coroutines.flow.StateFlow

@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun StoresListScreenCompose(
    storeListSearchResultState: StateFlow<StoresListUiState>,
    currentSearchState: StateFlow<StoreLocatorSearch>,
    currentFiltersState: StateFlow<List<UiStoreQuickFilter>>,
    userHasLocalStore: StateFlow<Boolean>,
    showAccountCreationSection: Boolean = false,
    storesListActions: (StoresResultUiActions) -> Unit,
    onBackPressed: () -> Unit,
    onSearchPressed: () -> Unit,
    onFilterSelected: (UiStoreQuickFilter) -> Unit,
    onFabClicked: () -> Unit
) {
    val storeListState = storeListSearchResultState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val showFab by remember {
        derivedStateOf { storeListState.value.showFab() }
    }

    StoresResultScreenCompose(
        currentSearchState = currentSearchState,
        currentFiltersState = currentFiltersState,
        userHasLocalStore = userHasLocalStore,
        showAccountCreationSection = showAccountCreationSection,
        onBackPressed = onBackPressed,
        onSearchPressed = onSearchPressed,
        onFilterSelected = onFilterSelected,
        floatingActionButton = {
            if (showFab) {
                FabMiddleScreenButton(
                    expanded = listState.isScrollingUp(),
                    label = stringResource(id = R.string.store_locator_change_view_mode_map),
                    icon = R.drawable.ic_map_mode
                ) {
                    onFabClicked()
                }
            }
        }
    ) {
        StoresResultBaseContentCompose(storeListState.value, storesListActions) {
            if (it.isEmpty()) {
                EmptyState(
                    titleRes = R.string.store_locator_result_empty_title,
                    descRes = R.string.store_locator_result_empty_description,
                    imageRef = R.drawable.img_shipping_unavailable,
                    modifier = Modifier
                        .background(ItmColors.blueGrey)
                )
            } else {
                StoreLocatorResultListContentCompose(it.content, listState, storesListActions)
                LaunchedEffect(
                    key1 = storeListSearchResultState.collectAsStateWithLifecycle().value,
                    key2 = currentFiltersState.collectAsStateWithLifecycle().value
                ) {
                    listState.scrollToItem(0)
                }
            }
        }
    }
}

@Composable
fun <T> StoresResultBaseContentCompose(
    resultUiState: StoreResultUiState<T>,
    action: (StoresResultUiActions) -> Unit,
    content: @Composable (StoreResultUiState<T>) -> Unit
) {
    val error = resultUiState.error
    when {
        error != null -> {
            EmptyState(
                titleRes = R.string.store_locator_result_error_title,
                descRes = error.throwable.toCommonErrorStringRes(
                    specificMessageRes = R.string.error_tech_message
                ),
                primaryActionLabelRes = R.string.retry,
                primaryAction = {
                    action(StoresResultUiActions.RetryCall(error))
                },
                imageRef = R.drawable.img_store_locator_error,
                modifier = Modifier
                    .background(ItmColors.blueGrey)
            )
        }

        resultUiState.isLoading -> {
            ItmLoaderLarge()
        }

        else -> {
            content(resultUiState)
        }
    }
}

@Composable
fun StoreLocatorResultListContentCompose(
    storesList: List<UiStore>,
    listState: LazyListState,
    action: (StoresResultUiActions) -> Unit
) {
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(ItmColors.blueGrey)
    ) {
        items(storesList, key = {
            it.store.id
        }) { item ->
            StoreListItemCompose(
                item,
                action = {
                    action(it)
                }
            )
        }
    }
}

@Composable
fun StoreListItemCompose(
    uiStore: UiStore,
    action: (StoresResultUiActions) -> Unit
) {
    ItmCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        withElevation = true
    ) {
        Column {
            Column(
                Modifier
                    .padding(16.dp)
                    .background(ItmColors.white)
            ) {
                uiStore.storeTypeUi.valueRes?.let {
                    StoreSpecialTypeLabelCompose(it)
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = CenterVertically
                ) {
                    StoreNameCompose(
                        store = uiStore.store,
                        modifier = Modifier.weight(1F)
                    )
                    Spacer(modifier = Modifier.width(32.dp))
                    uiStore.distanceUi?.let {
                        DistanceInformationCompose(
                            it
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextContentSR(
                        labelString = uiStore.addressUi,
                        modifier = Modifier.width(176.dp),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    val storeState = uiStore.openingHour
                    storeState?.let { state ->
                        Column(horizontalAlignment = Alignment.End) {
                            TextContentSB(
                                labelString = stringResource(id = state.state.state),
                                color = state.state.colorRes
                            )
                            TextContentSR(
                                labelString = state.hourMessage,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                StoreServiceListCompose(storeServicesUi = uiStore.servicesList)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ItmTextButton(
                        labelRes = R.string.store_locator_list_item_secondary_button_text,
                        onClick = {
                            action.invoke(StoresResultUiActions.OpenStoreDetails(uiStore = uiStore))
                        }
                    )
                    ItmFilledButton(
                        labelRes = R.string.store_locator_list_item_primary_button_text,
                        onClick = {
                            action.invoke(StoresResultUiActions.ChooseStore(uiStore = uiStore))
                        },
                        isLarge = false,
                        withAutoSize = false
                    )
                }
            }
            StoreGasStationInfoCompose(gasStationUiState = uiStore.gasStationInfo)
        }
    }
}

@Composable
fun StoreGasStationInfoCompose(gasStationUiState: StoreGasStationUiState) {
    when (gasStationUiState) {
        StoreGasStationUiState.NONE -> Unit
        StoreGasStationUiState.GAS -> StoreGasStationCompose(false)
        StoreGasStationUiState.GAS_24 -> StoreGasStationCompose(true)
    }
}

@Composable
fun StoreGasStationCompose(is24: Boolean = false) {
    Column(
        Modifier
            .background(color = ItmColors.grey50)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_service_station_filled),
                    tint = ItmColors.bluePetrol,
                    contentDescription = null
                )
                TextContentSB(
                    labelRes = R.string.store_locator_list_item_gas_station,
                    color = ItmColors.bluePetrol
                )
            }
            if (is24) {
                TextContentSB(
                    labelRes = R.string.store_locator_list_item_gas_station_type,
                    color = ItmColors.bluePetrol
                )
            }
        }
    }
}

@Composable
fun StoreNameCompose(store: Store, modifier: Modifier = Modifier) {
    TextTitle2(
        labelAnnotatedString = buildAnnotatedString {
            val vocation = store.modelLabel
            val storeName = store.fullStoreName
            append(storeName)
            addStyle(
                SpanStyle(color = ItmColors.primary),
                start = storeName.indexOf(vocation),
                end = storeName.indexOf(vocation) + vocation.length
            )
        },
        modifier = modifier,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        color = ItmColors.defaultTextColor
    )
}

@Composable
fun StoreSpecialTypeLabelCompose(@StringRes textRes: Int) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(ItmColors.warningColor)
    ) {
        TextContentSB(
            labelString = stringResource(id = textRes),
            color = ItmColors.white,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun DistanceInformationCompose(distance: String) {
    Card(
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .defaultMinSize(minWidth = 88.dp),
        border = BorderStroke(1.dp, ItmColors.outline)
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = CenterVertically
        ) {
            TextContentSB(
                labelAnnotatedString = buildAnnotatedString {
                    val text = stringResource(
                        id = R.string.store_locator_list_item_distance,
                        distance
                    )

                    val styledText = stringResource(
                        id = R.string.store_locator_list_item_distance_unit
                    )
                    append(text)
                    addStyle(
                        SpanStyle(
                            fontFamily = opensansFont,
                            fontWeight = FontWeight.Normal,
                            fontSize = 9.sp
                        ),
                        start = text.indexOf(styledText),
                        end = text.indexOf(styledText) + styledText.length
                    )
                },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp)
            )
            Image(
                painter = painterResource(id = R.drawable.ic_itineraires),
                contentDescription = "",
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun StoreServiceItemCompose(storeServiceUi: StoreServiceUi) {
    Row(
        modifier = Modifier
            .height(56.dp),
        verticalAlignment = CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(color = ItmColors.grey50, shape = CircleShape)
        ) {
            Image(
                painter = painterResource(id = storeServiceUi.blackImageRes),
                contentDescription = "",
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxSize()
            )
        }
        TextContentSR(
            labelRes = storeServiceUi.text,
            modifier = Modifier.padding(8.dp)
        )
    }
}

@Composable
fun StoreServiceListCompose(storeServicesUi: List<StoreServiceUi>) {
    if (storeServicesUi.isNotEmpty()) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = if (storeServicesUi.size > 2) {
                Arrangement.SpaceBetween
            } else Arrangement.Start
        ) {
            storeServicesUi.forEach {
                StoreServiceItemCompose(storeServiceUi = it)
            }
        }
    }
}

@Composable
fun QuickFiltersCompose(
    currentFiltersState: StateFlow<List<UiStoreQuickFilter>>,
    onFilterSelected: (UiStoreQuickFilter) -> Unit
) {
    val filtersState = currentFiltersState.collectAsStateWithLifecycle()
    val quickFilterList = filtersState.value
    if (quickFilterList.isNotEmpty()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
        ) {
            quickFilterList.forEachIndexed { index, uiStoreQuickFilter ->
                val addSpace = index == quickFilterList.lastIndex || index == 0
                FilterChips(filter = uiStoreQuickFilter, onFilterSelected = {
                    onFilterSelected(it)
                })
                if (addSpace) {
                    Spacer(modifier = Modifier.width(16.dp))
                }
            }
        }
    }
}

@Composable
fun FilterChips(
    filter: UiStoreQuickFilter,
    onFilterSelected: (UiStoreQuickFilter) -> Unit
) {
    ItmFilterChips(
        label = filter.label,
        state = filter.state,
        onClick = {
            onFilterSelected(
                filter.copy(
                    state =
                    if (it) ChipsState.SELECTED else ChipsState.ENABLED
                )
            )
        }
    )
}

@Preview
@Composable
fun PreviewDistanceInformationCompose() {
    MonInterTheme {
        Box(modifier = Modifier.padding(8.dp)) {
            DistanceInformationCompose(distance = "132.35")
        }
    }
}
