package com.intermarche.moninter.ui.store.storeLocator.address.search.model

import android.os.Parcelable
import androidx.annotation.Keep
import androidx.compose.runtime.Immutable
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.LatLonBounds
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorUiConstant.MIN_SUGGESTION_LENGTH
import kotlinx.android.parcel.Parcelize

@Immutable
data class SearchAutocompleteAddressUiState(
    val currentSearchInput: String = "",
    val searchSuggestions: List<String> = emptyList(),
    val isAutoCompleteInProgress: Boolean = false,
    val isInEditMode: Boolean = false
) {

    fun hasNoSuggestionResult(): Boolean =
        searchSuggestions.isEmpty() && !isAutoCompleteInProgress && !isInEditMode &&
            currentSearchInput.isNotBlank() &&
            currentSearchInput.length >= MIN_SUGGESTION_LENGTH
}

@Keep
sealed class StoreLocatorQuery : Parcelable {

    @Keep
    @Parcelize
    @Immutable
    object AroundMe : StoreLocatorQuery()

    @Keep
    @Parcelize
    @Immutable
    data class TextAddress(val address: String) : StoreLocatorQuery()

    @Keep
    @Parcelize
    @Immutable
    data class ZonedSearch(val bounds: LatLonBounds, val centerPosition: LatLon) :
        StoreLocatorQuery()
}

@Keep
sealed class StoreLocatorSearch : Parcelable {
    @Keep
    @Parcelize
    @Immutable
    object None : StoreLocatorSearch()

    @Keep
    @Parcelize
    @Immutable
    data class Search(
        val address: String,
        val position: LatLon,
        val zipCode: String,
        val city: String
    ) : StoreLocatorSearch()

    @Keep
    @Parcelize
    @Immutable
    data class SearchByZone(
        val zone: StoreLocatorQuery.ZonedSearch,
        val zipCode: String,
        val city: String
    ) : StoreLocatorSearch()
}

object StoreLocatorUiConstant {
    const val USER_INPUT_DEBOUNCE_DELAY = 300L
    const val MIN_SUGGESTION_LENGTH = 3
}
