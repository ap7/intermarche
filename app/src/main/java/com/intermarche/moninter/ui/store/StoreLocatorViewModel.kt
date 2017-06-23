package com.intermarche.moninter.ui.store

import com.intermarche.moninter.rx.ItmSchedulers
import com.intermarche.moninter.ui.store.PlaceSearch.AutocompletePrediction
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.Single
import io.reactivex.functions.BiFunction

class StoreLocatorViewModel(private val locationSource: LocationSource,
                            private val placeSearch: PlaceSearch) {

    private val autocompleteQueryRelay = PublishRelay.create<String>()

    fun observeLastKnownLocation(): Single<LatLon> {
        return locationSource.observeCurrentLocation().firstOrError().map { LatLon(it.latitude, it.longitude) }
    }

    fun observeAutoCompletePlaceResult(scheduler: Scheduler = ItmSchedulers.io()): Observable<List<AutocompletePrediction>> {
        return autocompleteQueryRelay
                .observeOn(scheduler)
                .filter { it.isNotEmpty() }
                .withLatestFrom(observeLastKnownLocation().toObservable(),
                                BiFunction<String, LatLon, Pair<String, LatLon>> { query, latLon -> query to latLon })
                .switchMap { (text, latLon) -> placeSearch.autocompleteSingle(text, latLon).toObservable() }
    }

    fun newAutoCompleteQuery(text: String) {
        autocompleteQueryRelay.accept(text)
    }
}