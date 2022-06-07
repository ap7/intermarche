package com.intermarche.moninter.ui.store.storeLocator.address.search.repository

import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.data.util.runSuspendCatching
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.LatLonBounds
import com.intermarche.moninter.domain.store.LatLonBounds.Companion.DEFAULT_RADIUS
import com.intermarche.moninter.domain.store.storeLocator.PlaceSearch
import com.intermarche.moninter.domain.store.storeLocator.SearchAddressSuggestionRepository
import com.intermarche.moninter.domain.utils.LocationSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SearchAddressSuggestionRepositoryImpl(
    private val placeSearch: PlaceSearch,
    private val locationSource: LocationSource,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : SearchAddressSuggestionRepository {
    companion object {
        const val COUNTRY_AUTO_COMPLETE_FILTER: String = BuildConfig.AUTO_COMPLETE_FILTER
    }

    private val defaultBoundaries by lazy {
        LatLonBounds(
            northEast = LatLon(
                BuildConfig.DEFAULT_BOUNDARIES_NE_LATITUDE.toDouble(),
                BuildConfig.DEFAULT_BOUNDARIES_NE_LONGITUDE.toDouble()
            ),
            southWest = LatLon(
                BuildConfig.DEFAULT_BOUNDARIES_SW_LATITUDE.toDouble(),
                BuildConfig.DEFAULT_BOUNDARIES_SW_LONGITUDE.toDouble()
            )
        )
    }

    override suspend fun getAddressSuggestionsForSearch(search: String): Result<List<String>> =
        withContext(backgroundDispatcher) {
            runSuspendCatching {
                if (search.isBlank()) {
                    emptyList()
                } else {
                    val locationBounds = locationSource.getCurrentLocation().getOrNull()?.let {
                        LatLonBounds.create(it, radiusInMeter = DEFAULT_RADIUS)
                    } ?: defaultBoundaries
                    placeSearch.autocomplete(
                        search,
                        locationBounds,
                        COUNTRY_AUTO_COMPLETE_FILTER
                    ).map { it.fullText.toString() }
                }
            }
        }
}
