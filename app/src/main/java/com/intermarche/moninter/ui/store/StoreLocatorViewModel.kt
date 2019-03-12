package com.intermarche.moninter.ui.store

import com.google.android.gms.location.places.AutocompleteFilter
import com.intermarche.moninter.core.decorateStoreNameWithBold
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.LatLonBounds
import com.intermarche.moninter.domain.store.SaveUserDriveStoreInteractor
import com.intermarche.moninter.domain.store.SaveUserLoyaltyStoreInteractor
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.StoreRepository.Query
import com.intermarche.moninter.domain.store.StoresFromSearchOrFavoritesInteractor
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.store.PlaceSearch.AutocompletePrediction
import com.intermarche.moninter.ui.store.SearchLayoutManager.PlaceQuery
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType.DRIVE
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType.LOYALTY
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService
import com.intermarche.moninter.utils.DistanceFormatter
import com.intermarche.moninter.utils.Optional
import com.jakewharton.rxrelay2.BehaviorRelay
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.functions.BiFunction
import io.reactivex.rxkotlin.Observables
import java.util.Locale

class StoreLocatorViewModel(private val  locationSource: LocationSource,
                            private val placeSearch: PlaceSearch,
                            private val storeRepository: StoreRepository,
                            private val locale: Locale,
                            private val userProfile: UserProfile,
                            private val storesManager: UserStoresManager,
                            private val storesFromOrFavoriteInteractor: StoresFromSearchOrFavoritesInteractor,
                            private val saveUserDriveStoreInteractor: SaveUserDriveStoreInteractor,
                            private val saveUserLoyaltyStoreInteractor: SaveUserLoyaltyStoreInteractor,
                            private val syncAccountInteractor: SyncAccountInteractor,
                            private val userStoreType: StoreType) : PlacesViewModel(placeSearch, locationSource) {


    private val storeServiceFilterRelay = BehaviorRelay.createDefault<List<StoreService>>(listOf(StoreService.NONE))


    enum class StoreType(val value: Int) {
        DRIVE(0),
        LOYALTY(1);

        companion object {
            private val map = StoreType.values().associateBy(StoreType::value)
            fun fromInt(type: Int) = map[type]
        }
    }


    fun filterStores(storeServices: List<StoreService>) {
        storeServiceFilterRelay.accept(storeServices)
    }

    fun requestStoresNearby(isStoreSearch: Boolean, latLon: LatLon, latLonBounds: LatLonBounds, minResults: Int): Observable<Pair<StoreServiceFilter.Result, Boolean>> {
        val optionalStore: Observable<Optional<Store>> = when (userStoreType) {
            DRIVE -> storesManager.observeStoreStatus()
                    .map { storeStatus -> Optional((storeStatus as? StorePresent)?.store) }
            LOYALTY -> Observable.just(Optional(userProfile.getLoyaltyStore()))
        }

        val getDeliverableStoreFromPosition: Observable<List<String>> = placeSearch.getZipCodeAndCityFromLatlon(latLon)
                .flatMap { (city, zipCode) ->
                    storeRepository.getStoresIdDelivered(city, zipCode)
                }.toObservable()


        val storesNearBy = Observables.combineLatest(optionalStore, getDeliverableStoreFromPosition,
                                                     storesFromOrFavoriteInteractor.execute(isStoreSearch, Query(latLon, minResults, latLonBounds)).toObservable())
                .map { (userStore, deliverableStores, storeList) ->
                    storeList.map {
                        val distance = it.address.latLon.distance(latLon)
                        val isDeliverable = deliverableStores.contains(it.id)
                        StoreCellLayout.Model(
                                storeDetail = DistanceFormatter.formatDistance(locale, distance),
                                storeLabel = it.decorateStoreNameWithBold,
                                distance = distance,
                                store = it,
                                isUserStore = userStore.value?.id == it.id,
                                canBeDelivered = isDeliverable

                        )
                    }.sortedBy { it.distance }
                            .fold(StoreServiceFilter()) { filter, model -> filter.apply { add(model) } }
                }

        return Observable.combineLatest(storesNearBy,
                                        storeServiceFilterRelay,
                                        BiFunction<StoreServiceFilter, List<StoreService>, Pair<StoreServiceFilter.Result, Boolean>>
                                        { filter, storeServices ->
                                            if (storeServices.isEmpty()) storeServices.toMutableList().apply { add(StoreService.NONE) }
                                            filter.find(storeServices) to isStoreSearch


                                        })
                .doOnError { errorsRelay.accept(it) }
    }


    fun saveStore(store: Store, storeType: StoreType): Completable {
        return when (storeType) {
            DRIVE -> saveUserDriveStoreInteractor.execute(store)
            LOYALTY -> saveUserLoyaltyStoreInteractor.execute(store)
        }
    }

    fun requestAccountSync(): Completable = syncAccountInteractor.doSync()
    fun formatDistance(distance: Int): CharSequence {
        return DistanceFormatter.formatDistance(locale, distance)
    }
}

open class PlacesViewModel(private val placeSearch: PlaceSearch, private val locationSource: LocationSource) {


    val DEFAULT_BOUNDARIES = LatLonBounds(northEast = LatLon(49.668785, 5.217207),
                                          southWest = LatLon(43.322318, -1.588831))
    val filterCountry = AutocompleteFilter.Builder().setCountry("FR").build()
    val autocompleteQueryRelay = PublishRelay.create<String>()
    val geocodeQueryRelay = PublishRelay.create<PlaceQuery>()
    val errorsRelay = PublishRelay.create<Throwable>()
    var shouldFilterByCountry = false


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
        return false
    }

    fun newPlaceQuery(placeQuery: PlaceQuery): Boolean {
        geocodeQueryRelay.accept(placeQuery)
        return false
    }

    fun observePlaceSearchResult(scheduler: Scheduler = ItmSchedulers.io()): Observable<PlaceSearch.Address> {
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
