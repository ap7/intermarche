package com.intermarche.moninter.ui.store.storeLocator.map

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.views.product.filter.FabMiddleScreenButton
import com.intermarche.moninter.ui.store.storeLocator.StoresResultScreenCompose
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorQuery
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorSearch
import com.intermarche.moninter.ui.store.storeLocator.map.utils.rememberMapViewWithLifecycle
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoreListItemCompose
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoreMapPin
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoreMapUiContent
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoreResultUiState
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoresResultBaseContentCompose
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoresResultUiActions
import com.intermarche.moninter.ui.store.storeLocator.storesList.UiStoreQuickFilter
import kotlinx.coroutines.flow.StateFlow

@Suppress("TooManyFunctions", "LongParameterList")
@Composable
fun StoresMapScreenCompose(
    storeListSearchResultState: StateFlow<StoreResultUiState<StoreMapUiContent>>,
    currentSearchState: StateFlow<StoreLocatorSearch>,
    currentFiltersState: StateFlow<List<UiStoreQuickFilter>>,
    userHasLocalStore: StateFlow<Boolean>,
    showAccountCreationSection: Boolean = false,
    actions: (StoresResultUiActions) -> Unit,
    onBackPressed: () -> Unit,
    onSearchPressed: () -> Unit,
    onFilterSelected: (UiStoreQuickFilter) -> Unit,
    onFabClicked: () -> Unit,
    onStorePinSelected: (StoreMapPin?) -> Unit,
    onZoneSearchRequest: (StoreLocatorQuery.ZonedSearch) -> Unit,
) {
    val storeListState = storeListSearchResultState.collectAsStateWithLifecycle()
    val showFab by remember {
        derivedStateOf { storeListState.value.showFab() }
    }
    Box(modifier = Modifier.fillMaxSize()) {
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
                        label = stringResource(id = R.string.store_locator_change_view_mode_liste),
                        icon = R.drawable.ic_liste_mode,
                    ) {
                        onFabClicked()
                    }
                }
            },
        ) {
            StoresResultBaseContentCompose(storeListState.value, actions) { uiData ->
                uiData.position?.let {
                    // The MapView lifecycle is handled by this composable. As the MapView also needs to be updated
                    // with input from Compose UI, those updates are encapsulated into the MapViewContainer
                    // composable. In this way, when an update to the MapView happens, this composable won't
                    // recompose and the MapView won't need to be recreated.
                    val mapView = rememberMapViewWithLifecycle()

                    MapViewContainer(
                        map = mapView,
                        latitude = it.latitude,
                        longitude = it.longitude,
                        content = uiData.content,
                        onZoneSearchRequest = onZoneSearchRequest,
                        onPinClickListener = onStorePinSelected,
                    )
                }
            }
        }
        BackHandler(enabled = storeListState.value.content.selectedStore != null) {
            onStorePinSelected(null)
        }
        ShowSelectedStore(storeListState.value.content.selectedStore, actions) {
            onStorePinSelected(null)
        }
    }
}

@Composable
fun ShowSelectedStore(
    store: StoreMapPin?,
    action: (StoresResultUiActions) -> Unit,
    onDismiss: () -> Unit,
) {
    if (store != null) {
        Popup(
            alignment = Alignment.BottomCenter,
            onDismissRequest = onDismiss,
            properties = PopupProperties(
                focusable = false,
                dismissOnBackPress = true,
                dismissOnClickOutside = true,
            ),
        ) {
            StoreListItemCompose(
                store.store,
                action = {
                    action(it)
                },
            )
        }
    }
}
