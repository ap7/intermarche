package com.intermarche.moninter.ui.store.storeLocator.storesList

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.ui.designsystem.atoms.Chips
import com.intermarche.moninter.ui.designsystem.atoms.PrimaryButton
import com.intermarche.moninter.ui.designsystem.atoms.SecondaryButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.designsystem.organisms.Loader
import com.intermarche.moninter.ui.designsystem.organisms.TopAppBarBack
import com.intermarche.moninter.ui.store.storeLocator.address.search.RoundSearchView
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorSearch
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@Composable
fun StoresListScreenCompose(
    storeListSearchResultState: StateFlow<StoresListUiState>,
    currentSearchState: StateFlow<StoreLocatorSearch>,
    currentFiltersState: StateFlow<List<UiStoreFilter>>,
    storesListActions: (StoresListUiActions) -> Unit,
    onBackPressed: () -> Unit,
    onSearchPressed: () -> Unit,
    onFilterSelected: (UiStoreFilter) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBarBack(
                title = stringResource(R.string.store_locator_flow_title),
                onBack = { onBackPressed() }
            )
        },
        modifier = Modifier.fillMaxSize()
    ) {
        Column {
            SearchBarCompose(currentSearchState) {
                onSearchPressed()
            }
            QuickFiltersCompose(currentFiltersState, onFilterSelected = {
                onFilterSelected(it)
            })
            StoresListCompose(storeListSearchResultState) {
                storesListActions(it)
            }
        }
    }
}

@Composable
fun SearchBarCompose(
    currentSearchState: StateFlow<StoreLocatorSearch>,
    onSearchPressed: () -> Unit
) {
    val searchState = currentSearchState.collectAsState()
    RoundSearchView(onClick = {
        onSearchPressed()
    }, content = {
        val textParameters = when (val query = searchState.value) {
            StoreLocatorSearch.None -> stringResource(
                id = R.string.store_locator_search_address_hint
            ) to ItmColors.grey500
            is StoreLocatorSearch.Search ->
                query.address to ItmColors.grey900
        }
        TextContentMR(
            label = textParameters.first,
            color = textParameters.second,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    })
}

@Composable
fun StoresListCompose(
    storeListSearchResultState: StateFlow<StoresListUiState>,
    action: (StoresListUiActions) -> Unit
) {
    val storeListState = storeListSearchResultState.collectAsState()
    val listRes = storeListState.value
    when {
        listRes.error != null -> {
            EmptyState(
                title = listRes.error.throwable.toCommonErrorStringRes(),
                desc = null,
                primaryActionLabel = R.string.retry,
                primaryAction = {
                    action(StoresListUiActions.RetryCall(listRes.error))
                }
            )
        }
        listRes.isLoading -> {
            Loader()
        }
        listRes.storesList.isNotEmpty() -> {
            val listState = rememberLazyListState()
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .background(ItmColors.blueGrey)
            ) {
                items(listRes.storesList, key = {
                    it.store.id
                }) { item ->
                    StoreListItemCompose(
                        item,
                        action = {
                            action(it)
                        }
                    )
                }
                CoroutineScope(Dispatchers.Main).launch {
                    listState.scrollToItem(0)
                }
            }
        }
    }
}

@Composable
fun StoreListItemCompose(
    uiStore: UiStore,
    action: (StoresListUiActions) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = 4.dp
    ) {
        Column(Modifier.padding(16.dp)) {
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
                    label = uiStore.addressUi,
                    modifier = Modifier.width(176.dp),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                val storeState = uiStore.openingHour
                storeState?.let { state ->
                    Column(horizontalAlignment = Alignment.End) {
                        TextContentSB(
                            label = stringResource(id = state.state.state),
                            color = state.state.colorRes
                        )
                        TextContentSR(
                            label = state.hourMessage,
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
                SecondaryButton(
                    label = stringResource(
                        id = R.string.store_locator_list_item_secondary_button_text
                    ),
                    onClick = {
                        action.invoke(StoresListUiActions.OpenStoreDetails(store = uiStore.store))
                    }
                )
                PrimaryButton(
                    label = if (uiStore.store.isPrivate) {
                        R.string.store_locator_list_item_primary_button_text_private_store
                    } else R.string.store_locator_list_item_primary_button_text,
                    withAutoSizeText = true,
                    onClick = {
                        action.invoke(StoresListUiActions.ChooseStore(store = uiStore.store))
                    }
                )
            }
        }
    }
}

@Composable
fun StoreNameCompose(store: Store, modifier: Modifier = Modifier) {
    TextTitle2(
        label = buildAnnotatedString {
            val vocation = store.modelLabel
            val storeName = store.fullStoreName
            append(storeName)
            addStyle(
                SpanStyle(color = ItmColors.red500),
                start = storeName.indexOf(vocation),
                end = storeName.indexOf(vocation) + vocation.length
            )
        },
        modifier = modifier,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        color = ItmColors.grey900
    )
}

@Composable
fun StoreSpecialTypeLabelCompose(@StringRes textRes: Int) {
    Card(
        shape = RoundedCornerShape(16.dp),
        backgroundColor = ItmColors.orange500
    ) {
        TextContentSB(
            label = stringResource(id = textRes),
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
        border = BorderStroke(1.dp, ItmColors.grey200)
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = CenterVertically
        ) {
            TextContentSB(
                label = buildAnnotatedString {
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
                painter = painterResource(id = storeServiceUi.image),
                contentDescription = "",
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxSize()
            )
        }
        TextContentSR(
            label = storeServiceUi.text,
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
            horizontalArrangement = if (storeServicesUi.size > 2)
                Arrangement.SpaceBetween else Arrangement.Start
        ) {
            storeServicesUi.forEach {
                StoreServiceItemCompose(storeServiceUi = it)
            }
        }
    }
}

@Composable
fun QuickFiltersCompose(
    currentFiltersState: StateFlow<List<UiStoreFilter>>,
    onFilterSelected: (UiStoreFilter) -> Unit
) {
    val filtersState = currentFiltersState.collectAsState()
    val driveFilter = filtersState.value.firstOrNull {
        it.filter.id == Store.AccessMode.DRIVE.value
    }
    val deliveryFilter = filtersState.value.firstOrNull {
        it.filter.id == Store.AccessMode.SHIPPING.value
    }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
    ) {
        deliveryFilter?.let { filter ->
            FilterChips(filter = filter, onFilterSelected = {
                onFilterSelected(it)
            })
            Spacer(modifier = Modifier.width(16.dp))
        }
        driveFilter?.let { filter ->
            FilterChips(filter = filter, onFilterSelected = {
                onFilterSelected(it)
            })
        }
    }
}

@Composable
fun FilterChips(
    filter: UiStoreFilter,
    onFilterSelected: (UiStoreFilter) -> Unit
) {
    Chips(
        label = filter.filter.name,
        state = filter.state,
        onClick = {
            onFilterSelected(
                filter.copy(
                    state =
                    if (it) Query.FilterState.SELECTED else Query.FilterState.ENABLED
                )
            )
        }
    )
}

@Preview
@Composable
fun PreviewDistanceInformationCompose() {
    Box(modifier = Modifier.padding(8.dp)) {
        DistanceInformationCompose(distance = "132.35")
    }
}
