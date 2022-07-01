package com.intermarche.moninter.ui.store.storeLocator.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.views.product.filter.FabMiddleScreenButton
import com.intermarche.moninter.ui.store.storeLocator.StoresResultScreenCompose
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorSearch
import com.intermarche.moninter.ui.store.storeLocator.map.utils.rememberMapViewWithLifecycle
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoresListUiState
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoresResultBaseContentCompose
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoresResultUiActions
import com.intermarche.moninter.ui.store.storeLocator.storesList.UiStoreFilter
import kotlinx.coroutines.flow.StateFlow

@Suppress("TooManyFunctions")
@Composable
fun StoresMapScreenCompose(
    storeListSearchResultState: StateFlow<StoresListUiState>,
    currentSearchState: StateFlow<StoreLocatorSearch>,
    currentFiltersState: StateFlow<List<UiStoreFilter>>,
    actions: (StoresResultUiActions) -> Unit,
    onBackPressed: () -> Unit,
    onSearchPressed: () -> Unit,
    onFilterSelected: (UiStoreFilter) -> Unit,
    onFabClicked: () -> Unit,
) {
    val storeListState = storeListSearchResultState.collectAsState()
    val showFab by remember {
        derivedStateOf { storeListState.value.showFab() }
    }
    StoresResultScreenCompose(
        currentSearchState = currentSearchState,
        currentFiltersState = currentFiltersState,
        onBackPressed = onBackPressed,
        onSearchPressed = onSearchPressed,
        onFilterSelected = onFilterSelected,
        floatingActionButton = {
            if (showFab) {
                FabMiddleScreenButton(
                    label = stringResource(id = R.string.store_locator_change_view_mode_liste),
                    icon = R.drawable.ic_liste_mode
                ) {
                    onFabClicked()
                }
            }
        }
    ) {
        StoresResultBaseContentCompose(storeListState.value, actions) { uiData ->
            uiData.position?.let {
                // The MapView lifecycle is handled by this composable. As the MapView also needs to be updated
                // with input from Compose UI, those updates are encapsulated into the MapViewContainer
                // composable. In this way, when an update to the MapView happens, this composable won't
                // recompose and the MapView won't need to be recreated.
                val mapView = rememberMapViewWithLifecycle()
                MapViewContainer(map = mapView, latitude = it.latitude, longitude = it.longitude)
            }
        }
    }
}
