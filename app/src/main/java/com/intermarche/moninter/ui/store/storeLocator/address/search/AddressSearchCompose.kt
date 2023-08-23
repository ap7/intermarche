package com.intermarche.moninter.ui.store.storeLocator.address.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.organisms.HorizontalLoadingBar
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.SearchAutocompleteAddressUiState
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorQuery

@Composable
fun AddressSearchCompose(
    searchText: String,
    placeholderText: String = "",
    onSearchTextChanged: (String) -> Unit = {},
    onClearClick: () -> Unit = {},
    onNavigateBack: () -> Unit = {},
    onSearchAction: () -> Boolean = { false },
    content: @Composable () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .background(ItmColors.blueGrey)
            .fillMaxSize(),
    ) {
        SearchAppBar(
            searchText = searchText,
            placeholderText = placeholderText,
            onSearchTextChanged = onSearchTextChanged,
            onClearClick = onClearClick,
            onNavigateBack = onNavigateBack,
            onSearchAction = onSearchAction,
        )
        content()
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun StoreLocatorSearchAddressScreenCompose(
    uiState: SearchAutocompleteAddressUiState,
    onSearchTextChanged: (String) -> Unit = {},
    onNavigateBack: () -> Unit = {},
    onQuerySelected: (StoreLocatorQuery) -> Unit = {},
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    AddressSearchCompose(
        searchText = uiState.currentSearchInput,
        placeholderText = stringResource(id = R.string.store_locator_search_address_hint),
        onSearchTextChanged = onSearchTextChanged,
        onClearClick = { onSearchTextChanged("") },
        onNavigateBack = onNavigateBack,
        onSearchAction = {
            if (uiState.searchSuggestions.isEmpty()) {
                false
            } else {
                onQuerySelected(StoreLocatorQuery.TextAddress(uiState.searchSuggestions.first()))
                true
            }
        },
    ) {
        LazyColumn(modifier = Modifier.background(ItmColors.white)) {
            item {
                SearchSuggestionPositionItem {
                    onQuerySelected(StoreLocatorQuery.AroundMe)
                    keyboardController?.hide()
                }
            }
            if (uiState.isAutoCompleteInProgress) {
                item { HorizontalLoadingBar() }
            }
            items(items = uiState.searchSuggestions, key = { it.name }) { value ->
                SearchSuggestionTextItem(value.name) {
                    onQuerySelected(StoreLocatorQuery.TextAddress(value))
                    keyboardController?.hide()
                }
            }
            if (uiState.hasNoSuggestionResult()) {
                item {
                    NoSuggestionTextItem()
                }
            }
        }
    }
}
