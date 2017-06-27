package com.intermarche.moninter.ui.store

import com.intermarche.moninter.rx.ItmSchedulers
import com.intermarche.moninter.ui.store.PlaceSearch.AutocompletePrediction
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.functions.BiFunction

class StoreLocatorViewModel(private val locationSource: LocationSource,
                            private val placeSearch: PlaceSearch) {

    private val DEFAULT_BOUNDARIES = LatLonBounds(northEast = LatLon(49.668785, 5.217207),
                                                  southWest = LatLon(43.322318, -1.588831))
    private val autocompleteQueryRelay = PublishRelay.create<String>()

    fun observeLastKnownLocation(): Maybe<LatLon> {
        return locationSource.observeCurrentLocation()
    }

    fun observeAutoCompletePlaceResult(scheduler: Scheduler = ItmSchedulers.io()): Observable<List<AutocompletePrediction>> {
        return autocompleteQueryRelay
                .observeOn(scheduler)
                .filter { it.isNotEmpty() }
                .withLatestFrom(observeLastKnownLocation()
                                        .map { LatLonBounds.create(it, radiusInMeter = 100) }
                                        .defaultIfEmpty(DEFAULT_BOUNDARIES)
                                        .toObservable(),
                                BiFunction<String, LatLonBounds, Pair<String, LatLonBounds>> { query, bounds -> query to bounds })
                .switchMap { (text, bounds) -> placeSearch.autocompleteSingle(text, bounds).toObservable() }
    }

    fun newAutoCompleteQuery(text: String) {
        autocompleteQueryRelay.accept(text)
    }
}