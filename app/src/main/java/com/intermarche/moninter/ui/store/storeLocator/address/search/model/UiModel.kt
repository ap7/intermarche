package com.intermarche.moninter.ui.store.storeLocator.address.search.model

import androidx.compose.runtime.Immutable
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorUiConstant.MIN_SUGGESTION_LENGTH

@Immutable
data class SearchAutocompleteAddressUiState(
    val currentSearchInput: String = "",
    val searchSuggestions: List<String> = emptyList(),
    val isAutoCompleteInProgress: Boolean = false,
    val isInEditMode: Boolean = false
) {

    fun hasNoSuggestionResult(): Boolean =
        searchSuggestions.isEmpty() && !isAutoCompleteInProgress && !isInEditMode &&
            currentSearchInput.trim().isNotBlank() &&
            currentSearchInput.trim().length > MIN_SUGGESTION_LENGTH
}

sealed class StoreLocatorQuery {
    @Immutable
    object AroundMe : StoreLocatorQuery()

    @Immutable
    data class TextAddress(val address: String) : StoreLocatorQuery()
}

sealed class StoreLocatorSearch {
    @Immutable
    object None : StoreLocatorSearch()

    @Immutable
    data class Search(val address: String, val position: LatLon) : StoreLocatorSearch()
}

object StoreLocatorUiConstant {
    const val USER_INPUT_DEBOUNCE_DELAY = 300L
    const val MIN_SUGGESTION_LENGTH = 2
}
