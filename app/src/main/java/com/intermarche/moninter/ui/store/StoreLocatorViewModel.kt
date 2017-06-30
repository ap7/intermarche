package com.intermarche.moninter.ui.store

import com.intermarche.moninter.data.store.LatLon
import com.intermarche.moninter.data.store.LatLonBounds
import com.intermarche.moninter.data.store.StoreLight
import com.intermarche.moninter.data.store.StoreRepository
import com.intermarche.moninter.data.store.StoreRepository.Query
import com.intermarche.moninter.rx.ItmSchedulers
import com.intermarche.moninter.ui.store.PlaceSearch.AutocompletePrediction
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.functions.BiFunction

class StoreLocatorViewModel(private val locationSource: LocationSource,
                            private val placeSearch: PlaceSearch,
                            private val storeRepository: StoreRepository) {

    companion object {
        private const val MIN_RESULT = 10
    }
    private val DEFAULT_BOUNDARIES = LatLonBounds(northEast = LatLon(49.668785, 5.217207),
                                                  southWest = LatLon(43.322318, -1.588831))
    private val autocompleteQueryRelay = PublishRelay.create<String>()
    private val storesQueryRelay = PublishRelay.create<Query>()
    private val errorsRelay = PublishRelay.create<Throwable>()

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

    fun observeStoreNearbyResult(scheduler: Scheduler = ItmSchedulers.io()): Observable<List<StoreLight>> {
        return storesQueryRelay
                .switchMap { query ->
                    storeRepository.searchStores(query).toObservable()
                            .subscribeOn(scheduler)
                            .doOnError { errorsRelay.accept(it) }
                }

    }

    fun newAutoCompleteQuery(text: String) {
        autocompleteQueryRelay.accept(text)
    }

    fun newStoresQuery(latLon: LatLon, latLonBounds: LatLonBounds){
        storesQueryRelay.accept(Query(latLon, MIN_RESULT, latLonBounds))
    }

    fun observeErrors(): Observable<Throwable> {
        return errorsRelay
    }

}
