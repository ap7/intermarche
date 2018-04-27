package com.intermarche.moninter.ui.store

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
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.store.PlaceSearch.AutocompletePrediction
import com.intermarche.moninter.ui.store.SearchLayoutManager.PlaceQuery
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType.DRIVE
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType.LOYALTY
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService
import com.intermarche.moninter.utils.DistanceFormatter
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.map
import com.jakewharton.rxrelay2.BehaviorRelay
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.functions.BiFunction
import io.reactivex.rxkotlin.Observables
import java.util.Locale

class StoreLocatorViewModel(private val locationSource: LocationSource,
                            private val placeSearch: PlaceSearch,
                            private val storeRepository: StoreRepository,
                            private val locale: Locale,
                            private val userProfile: UserProfile,
                            private val saveUserDriveStoreInteractor: SaveUserDriveStoreInteractor,
                            private val saveUserLoyaltyStoreInteractor: SaveUserLoyaltyStoreInteractor,
                            private val syncAccountInteractor: SyncAccountInteractor) {

    private val DEFAULT_BOUNDARIES = LatLonBounds(northEast = LatLon(49.668785, 5.217207),
                                                  southWest = LatLon(43.322318, -1.588831))
    private val autocompleteQueryRelay = PublishRelay.create<String>()
    private val geocodeQueryRelay = PublishRelay.create<PlaceQuery>()
    private val errorsRelay = PublishRelay.create<Throwable>()
    private val storeServiceFilterRelay = BehaviorRelay.createDefault<List<StoreService>>(listOf(StoreService.NONE))

    // private var userStore: Store? = null
    private var userStoreType = BehaviorRelay.create<StoreType>()


    enum class StoreType(val value: Int) {
        DRIVE(0),
        LOYALTY(1);

        companion object {
            private val map = StoreType.values().associateBy(StoreType::value)
            fun fromInt(type: Int) = map[type]
        }
    }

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

    fun filterStores(storeServices: List<StoreService>) {
        storeServiceFilterRelay.accept(storeServices)
    }

    fun requestStoresNearby(latLon: LatLon, latLonBounds: LatLonBounds, minResults: Int): Observable<StoreServiceFilter.Result> {
        val storesNearBy = Observables.combineLatest(userStoreType.observeOn(ItmSchedulers.io())
                                                             .map {
                                                                 when (it) {
                                                                     DRIVE -> Optional(userProfile.getDriveStore())
                                                                     LOYALTY -> Optional(userProfile.getLoyaltyStore())
                                                                 }
                                                             }
                                                             .map { store -> store.map { it.id } },
                                                     storeRepository.searchStores(Query(latLon, minResults, latLonBounds)).toObservable())
                .map { (userStoreId, storeList) ->
                    storeList.map {
                        val distance = it.address.latLon.distance(latLon)
                        StoreCellLayout.Model(
                                storeDetail = DistanceFormatter.formatDistance(locale, distance),
                                storeLabel = it.decorateStoreNameWithBold,
                                distance = distance,
                                store = it,
                                isUserStore = userStoreId.isPresent && it.id == userStoreId.value
                        )
                    }.fold(StoreServiceFilter()) { filter, model -> filter.apply { add(model) } }
                }

        return Observable.combineLatest(storesNearBy,
                                        storeServiceFilterRelay,
                                        BiFunction<StoreServiceFilter, List<StoreService>, StoreServiceFilter.Result>
                                        { filter, storeServices ->
                                            if (storeServices.isEmpty()) storeServices.toMutableList().apply { add(StoreService.NONE) }
                                            filter.find(storeServices)
                                        })
                .doOnError { errorsRelay.accept(it) }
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

    fun newPlaceQuery(placeQuery: PlaceQuery): Boolean {
        geocodeQueryRelay.accept(placeQuery)
        return true
    }

    fun observeErrors(): Observable<Throwable> {
        return errorsRelay
    }

    fun saveStore(store: Store, storeType: StoreType): Completable {
        return when (storeType) {
            DRIVE -> saveUserDriveStoreInteractor.execute(store)
            LOYALTY -> saveUserLoyaltyStoreInteractor.execute(store)
        }
    }

    fun setStoreType(storeType: StoreType): Unit = userStoreType.accept(storeType)

    fun requestAccountSync(): Completable = syncAccountInteractor.doSync()
}
