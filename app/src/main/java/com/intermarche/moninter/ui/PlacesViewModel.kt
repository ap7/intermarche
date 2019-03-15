package com.intermarche.moninter.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.android.gms.location.places.AutocompleteFilter
import com.google.android.gms.location.places.Place
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.LatLonBounds
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.store.PlaceSearch
import com.intermarche.moninter.ui.store.PlaceSearch.Address
import com.intermarche.moninter.ui.store.PlaceSearch.AutocompletePrediction
import com.intermarche.moninter.ui.store.SearchLayoutManager.PlaceQuery
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.functions.BiFunction
import java.util.Locale
import kotlin.properties.Delegates

open class PlacesViewModel(private val placeSearch: PlaceSearch, private val locationSource: LocationSource) : ViewModel() {


    val DEFAULT_BOUNDARIES = LatLonBounds(northEast = LatLon(49.668785, 5.217207),
                                          southWest = LatLon(43.322318, -1.588831))

    val autocompleteQueryRelay = PublishRelay.create<String>()
    val geocodeQueryRelay = PublishRelay.create<PlaceQuery>()
    val errorsRelay = PublishRelay.create<Throwable>()
    var countryAutoCompleteFilter: AutocompleteFilter? = AutocompleteFilter.Builder().setTypeFilter(Place.TYPE_COUNTRY).setCountry("FR").build()

    var countryFilterCode by Delegates.observable("") { property, oldValue, newValue ->
        Locale.getISOCountries()
                .map {
                    return@map Locale("", it)
                }.filter {
                    it.isO3Country.toUpperCase() == newValue.toUpperCase()
                }
                .map { locale ->
                    locale.country?.let {
                        countryAutoCompleteFilter = AutocompleteFilter.Builder().setTypeFilter(Place.TYPE_COUNTRY).setCountry(it).build()
                    }

                }
    }

    fun observeLastKnownLocation(): Maybe<LatLon> {
        return locationSource.observeCurrentLocation()
    }

    fun observeAutoCompletePlaceResult(scheduler: Scheduler = ItmSchedulers.io()): Observable<List<AutocompletePrediction>> {
        return autocompleteQueryRelay
                .observeOn(scheduler)
                .filter {
                    Log.e("PlaceResult", it)
                    it.isNotEmpty()
                }
                .withLatestFrom(observeLastKnownLocation()
                                        .map { LatLonBounds.create(it, radiusInMeter = 100) }
                                        .defaultIfEmpty(DEFAULT_BOUNDARIES)
                                        .toObservable(),
                                BiFunction<String, LatLonBounds, Pair<String, LatLonBounds>> { query, bounds -> query to bounds })
                .switchMap { (text, bounds) -> placeSearch.autocompleteSingle(text, bounds, countryAutoCompleteFilter).toObservable() }
    }

    fun observeAutoCompletePlaceResultRestrictedByCity(scheduler: Scheduler = ItmSchedulers.io(), latLonBounds: LatLonBounds): Observable<List<AutocompletePrediction>> {
        return autocompleteQueryRelay
                .observeOn(scheduler)
                .filter {
                    Log.e("PlaceResult", it)
                    it.isNotEmpty()
                }
                .switchMap {
                    placeSearch.autocompleteSingle(it, latLonBounds, countryAutoCompleteFilter).toObservable()
                }
    }

    fun observePlaceQuerysResutl(scheduler: Scheduler = ItmSchedulers.io()): Observable<PlaceQuery> {
        return observeAutoCompletePlaceResult(scheduler)
                .flatMap {
                    Observable.fromIterable(it)
                }
                .map {
                    PlaceQuery(it.placeId, it.fullText.toString(), it.primaryText.toString())
                }
                .distinct()
    }

    open fun newAutoCompleteQuery(text: String): Boolean {
        Log.e("newAutoCompleteQuery", text)
        autocompleteQueryRelay.accept(text)
        return false
    }

    fun newPlaceQuery(placeQuery: PlaceQuery): Boolean {
        geocodeQueryRelay.accept(placeQuery)
        return false
    }

    fun observePlaceSearchResult(scheduler: Scheduler = ItmSchedulers.io()): Observable<Address> {
        return geocodeQueryRelay
                .flatMap { (id, text) ->
                    when {
                        id != null -> placeSearch.getPlaceByIdSingle(id).toObservable()
                        else -> placeSearch.geocodeSingle(text, DEFAULT_BOUNDARIES).toObservable()
                    }.subscribeOn(scheduler)
                            .doOnError { errorsRelay.accept(it) }
                            .onErrorResumeNext(Observable.empty())
                }
    }

    fun getFullAddressByLatLon(scheduler: Scheduler = ItmSchedulers.io()): Observable<android.location.Address?> {
        return observePlaceSearchResult(scheduler)
                .flatMap {
                    placeSearch.getFullAddress(latLon = it.latLon)
                }

    }

    fun observeErrors(): Observable<Throwable> {
        return errorsRelay
    }
}
