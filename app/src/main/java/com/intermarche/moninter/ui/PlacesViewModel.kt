package com.intermarche.moninter.ui

import android.location.Address
import androidx.lifecycle.ViewModel
import com.google.android.libraries.places.api.model.TypeFilter
import com.google.android.libraries.places.api.model.TypeFilter.ADDRESS
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.LatLonBounds
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.ui.store.PlaceSearch
import com.intermarche.moninter.ui.store.PlaceSearch.AutocompletePrediction
import com.intermarche.moninter.ui.store.SearchLayoutManager.PlaceQuery
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.functions.BiFunction
import java.util.Locale
import kotlin.properties.Delegates
import timber.log.Timber

open class PlacesViewModel(
    private val placeSearch: PlaceSearch,
    private val locationSource: LocationSource
) : ViewModel() {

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

    var countryFilterCode by Delegates.observable("") { property, oldValue, newValue ->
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

    fun observeAutoCompletePlaceResult(filter: TypeFilter? = null): Observable<List<AutocompletePrediction>> {
        return autocompleteQueryRelay
            .filter {
                it.isNotBlank() && it.length >= 2
            }
            .withLatestFrom(
                observeLastKnownLocation()
                    .map { LatLonBounds.create(it, radiusInMeter = 100) }
                    .defaultIfEmpty(DEFAULT_BOUNDARIES)
                    .toObservable(),
                BiFunction<String, LatLonBounds, Pair<String, LatLonBounds>> { query, bounds -> query to bounds }
            )
            .switchMap { (text, bounds) ->
                placeSearch.autocompleteSingle(
                    text,
                    bounds,
                    countryAutoCompleteFilter,
                    filter
                )
            }
    }

    fun observeAutoCompletePlaceResultRestrictedByCity(latLonBounds: LatLonBounds): Observable<List<AutocompletePrediction>> {
        return autocompleteQueryRelay
            .filter {
                it.isNotEmpty()
            }
            .switchMap {
                placeSearch.autocompleteSingle(
                    it,
                    latLonBounds,
                    countryAutoCompleteFilter,
                    filter = ADDRESS
                )
            }
    }

    fun observePlaceQuerysResutlDistinct(filter: TypeFilter?): Observable<PlaceQuery> {
        return observeAutoCompletePlaceResult(filter)
            .flatMap {
                Observable.fromIterable(it)
            }
            .map {
                PlaceQuery(it.placeId, it.fullText.toString(), it.primaryText.toString())
            }
            .distinct()
    }

    fun observePlaceQuerysResult(filter: TypeFilter?): Observable<PlaceQuery> {
        return observeAutoCompletePlaceResult(filter)
            .flatMap {
                Observable.fromIterable(it)
            }
            .map {
                PlaceQuery(it.placeId, it.fullText.toString(), it.primaryText.toString())
            }
    }

    open fun newAutoCompleteQuery(text: String): Boolean {
        autocompleteQueryRelay.accept(text)
        return false
    }

    fun newPlaceQuery(placeQuery: PlaceQuery): Boolean {
        geocodeQueryRelay.accept(placeQuery)
        return false
    }

    fun observePlaceSearchResult(): Observable<Optional<Address>> {
        return geocodeQueryRelay
            .flatMap { (_, text) ->
                placeSearch.getPlaceByTextSingle(text).map { Optional(it) }.toObservable()
                    .onErrorReturn {
                        Timber.e(it.toString())
                        empty<Address>()
                    }
            }
    }
}
