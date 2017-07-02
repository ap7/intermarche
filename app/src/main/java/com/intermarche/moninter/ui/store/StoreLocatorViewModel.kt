package com.intermarche.moninter.ui.store

import com.intermarche.moninter.data.UserPreferences
import com.intermarche.moninter.data.store.LatLon
import com.intermarche.moninter.data.store.LatLonBounds
import com.intermarche.moninter.data.store.StoreRepository
import com.intermarche.moninter.data.store.StoreRepository.Query
import com.intermarche.moninter.rx.ItmSchedulers
import com.intermarche.moninter.ui.store.PlaceSearch.AutocompletePrediction
import com.intermarche.moninter.ui.store.PlaceSearch.GeocodeQuery
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.Single
import io.reactivex.functions.BiFunction

class StoreLocatorViewModel(private val locationSource: LocationSource,
                            private val placeSearch: PlaceSearch,
                            private val storeRepository: StoreRepository,
                            private val userPreferences: UserPreferences) {

    companion object {
        private const val MAX_GEOCODE_RESULT = 5
    }

    private val DEFAULT_BOUNDARIES = LatLonBounds(northEast = LatLon(49.668785, 5.217207),
                                                  southWest = LatLon(43.322318, -1.588831))
    private val autocompleteQueryRelay = PublishRelay.create<String>()
    private val geocodeQueryRelay = PublishRelay.create<GeocodeQuery>()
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


    fun newAutoCompleteQuery(text: String): Boolean {
        autocompleteQueryRelay.accept(text)
        return true
    }

    fun requestStoresNearby(latLon: LatLon, latLonBounds: LatLonBounds, minResults: Int): Single<List<StoreCellLayout.Model>> {
        return storeRepository.searchStores(Query(latLon, minResults, latLonBounds))
                .map {
                    it.map {
                        val distance = it.address.latLon.distance(latLon)
                        StoreCellLayout.Model(
                                storeId = it.pos,
                                storeDetail = "${distance}m",
                                storeLabel = "Intermarché ${it.tradeNameLabel}",
                                distance = distance,
                                position = it.address.latLon
                        )
                    }.sortedBy { it.distance }
                }
    }

    fun observeGeocodeResult(scheduler: Scheduler = ItmSchedulers.io()): Observable<List<PlaceSearch.Address>> {
        return geocodeQueryRelay
                .switchMap { query ->
                    placeSearch.obtainGeocodeFromAddressSingle(query)
                            .toObservable()
                            .subscribeOn(scheduler)
                            .doOnError { errorsRelay.accept(it) }
                }

    }

    fun newGeocodeQuery(address: String): Boolean {
        geocodeQueryRelay.accept(GeocodeQuery(address, MAX_GEOCODE_RESULT, DEFAULT_BOUNDARIES))
        return true
    }
//
//    fun newGeocodeQuery(address: String, originLatLonBounds: LatLonBounds) {
//        geocodeQueryRelay.accept(GeocodeQuery(address, MAX_GEOCODE_RESULT, DEFAULT_BOUNDARIES))
//    }
//
//    fun newStoresAroundPointQuery(latLon: LatLon, latLonBounds: LatLonBounds) {
//        storesQueryRelay.accept(Query(latLon, MIN_RESULT, latLonBounds))
//    }

    fun observeErrors(): Observable<Throwable> {
        return errorsRelay
    }
//
//    fun getBoundriesFromLatLon(latLon: LatLon){
//
//    }

    fun saveStore(storeId: String) {
        userPreferences.saveStore(storeId)
    }

}
