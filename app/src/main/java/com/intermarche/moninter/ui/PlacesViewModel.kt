package com.intermarche.moninter.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.LatLonBounds
import com.intermarche.moninter.domain.store.LatLonBounds.Companion.DEFAULT_RADIUS
import com.intermarche.moninter.domain.store.storeLocator.PlaceSearch
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.store.SearchLayoutManager.PlaceQuery
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Maybe
import io.reactivex.Observable
import java.util.Locale
import kotlin.properties.Delegates
import timber.log.Timber

open class PlacesViewModel(
    private val placeSearch: PlaceSearch,
    private val locationSource: LocationSource,
    application: Application
) : AndroidViewModel(application) {

    val DEFAULT_BOUNDARIES = LatLonBounds(
        northEast = LatLon(
            BuildConfig.DEFAULT_BOUNDARIES_NE_LATITUDE.toDouble(),
            BuildConfig.DEFAULT_BOUNDARIES_NE_LONGITUDE.toDouble()
        ),
        southWest = LatLon(
            BuildConfig.DEFAULT_BOUNDARIES_SW_LATITUDE.toDouble(),
            BuildConfig.DEFAULT_BOUNDARIES_SW_LONGITUDE.toDouble()
        )
    )

    val autocompleteQueryRelay = PublishRelay.create<String>()
    val geocodeQueryRelay = PublishRelay.create<PlaceQuery>()
    var countryAutoCompleteFilter: String? = BuildConfig.AUTO_COMPLETE_FILTER

    var countryFilterCode by Delegates.observable("") { _, _, newValue ->
        Locale.getISOCountries()
            .map {
                return@map Locale("", it)
            }.filter {
                it.isO3Country.equals(newValue, ignoreCase = true)
            }
    }

    fun observeLastKnownLocation(): Maybe<LatLon> {
        return locationSource.observeCurrentLocation()
    }

    fun observeAutoCompletePlaceResult(filter: PlaceSearch.TypeFilter? = null):
        Observable<List<PlaceSearch.AutocompletePrediction>> {
        return autocompleteQueryRelay
            .filter {
                it.isNotBlank() && it.length >= 2
            }
            .withLatestFrom(
                observeLastKnownLocation()
                    .map { LatLonBounds.create(it, radiusInMeter = DEFAULT_RADIUS) }
                    .onErrorComplete()
                    .defaultIfEmpty(DEFAULT_BOUNDARIES)
                    .toObservable()
            ) { query, bounds ->
                query to bounds
            }
            .switchMap { (text, bounds) ->
                placeSearch.autocompleteSingle(
                    text,
                    bounds,
                    countryAutoCompleteFilter,
                    filter
                )
            }
    }

    fun observeAutoCompletePlaceResultRestrictedByCity(latLonBounds: LatLonBounds):
        Observable<List<PlaceSearch.AutocompletePrediction>> {
        return autocompleteQueryRelay
            .filter {
                it.isNotEmpty()
            }
            .switchMap {
                placeSearch.autocompleteSingle(
                    it,
                    latLonBounds,
                    countryAutoCompleteFilter,
                    filter = PlaceSearch.TypeFilter.ADDRESS
                )
            }
    }

    fun observePlaceQuerysResutlDistinct(filter: PlaceSearch.TypeFilter?): Observable<List<PlaceQuery>> {
        return observeAutoCompletePlaceResult(filter)
            .map {
                it.map {
                    PlaceQuery(it.placeId, it.fullText.toString(), it.primaryText.toString())
                }
            }
            .distinct()
    }

    open fun newAutoCompleteQuery(text: String): Boolean {
        autocompleteQueryRelay.accept(text)
        return false
    }

    fun newPlaceQuery(placeQuery: PlaceQuery): Boolean {
        geocodeQueryRelay.accept(placeQuery)
        return false
    }

    fun observePlaceSearchResult(): Observable<Optional<PlaceSearch.Address>> {
        return geocodeQueryRelay
            .flatMapSingle { (_, text) ->
                placeSearch.getPlaceByTextMaybe(text).map { Optional(it) }.toSingle(empty())
                    .onErrorReturn {
                        Timber.e(it.toString())
                        empty()
                    }
            }.subscribeOn(ItmSchedulers.io())
    }
}
