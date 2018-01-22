package com.intermarche.moninter.ui.store

import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import com.intermarche.moninter.data.network.account.AccountRequestBuilder
import com.intermarche.moninter.data.network.account.AccountService
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.LatLonBounds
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
import com.jakewharton.rxrelay2.BehaviorRelay
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.functions.BiFunction
import timber.log.Timber
import java.util.Locale

class StoreLocatorViewModel(private val locationSource: LocationSource,
                            private val placeSearch: PlaceSearch,
                            private val accountService: AccountService,
                            private val storeRepository: StoreRepository,
                            private val userProfile: UserProfile,
                            private val locale: Locale) {

    private val DEFAULT_BOUNDARIES = LatLonBounds(northEast = LatLon(49.668785, 5.217207),
                                                  southWest = LatLon(43.322318, -1.588831))
    private val autocompleteQueryRelay = PublishRelay.create<String>()
    private val geocodeQueryRelay = PublishRelay.create<PlaceQuery>()
    private val errorsRelay = PublishRelay.create<Throwable>()
    private val storeServiceFilterRelay = BehaviorRelay.createDefault<List<StoreService>>(listOf(StoreService.NONE))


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
        val storesNearBy = storeRepository.searchStores(Query(latLon, minResults, latLonBounds))
                .map {
                    it.map {
                        val distance = it.address.latLon.distance(latLon)
                        StoreCellLayout.Model(
                                storeDetail = DistanceFormatter.formatDistance(locale, distance),
                                storeLabel = SpannableStringBuilder(it.modelLabel)
                                        .apply {
                                            setSpan(StyleSpan(Typeface.BOLD),
                                                    0, it.modelLabel.length,
                                                    Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                                        }.append(" ${it.tradeNameLabel} ${it.address.townLabel}"),
                                distance = distance,
                                store = it
                        )
                    }.fold(StoreServiceFilter(FilterAlgorithm())) { filter, model -> filter.apply { add(model) } }
                }
        return Observable.combineLatest(
                storesNearBy.toObservable(), storeServiceFilterRelay,
                BiFunction<StoreServiceFilter, List<StoreService>, StoreServiceFilter.Result> { filter, storeServices ->
                    if (storeServices.isEmpty()) storeServices.toMutableList().apply { add(StoreService.NONE) }
                    filter.find(storeServices)
                }).doOnError { errorsRelay.accept(it) }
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
        when (storeType) {
            DRIVE -> {
                if (userProfile.getAuthProfile() != null) {
                    return userProfile.getAuthProfile()!!.let {
                        Timber.e("Store: Saving")
                        accountService.updateAccount(it.accountId, AccountRequestBuilder.createAccount {
                            storeId = store.id
                        }).doOnComplete {
                            Timber.e("Store: Saved")
                            userProfile.saveDriveStore(store)
                        }.doOnError {
                            Timber.e("Store: ERROR TO HANDLE")
                        }
                    }
                }
                else {
                        return Completable.create { emitter ->
                            userProfile.saveDriveStore(store)
                            emitter.onComplete()
                        }
                }
            }
            LOYALTY -> {
                return Completable.create { emitter ->
                    userProfile.saveLoyaltyStore(store)
                    emitter.onComplete()
                }
            }
            else -> {
                return Completable.create { emitter ->
                    emitter.onComplete()
                }
            }
        }
    }

    fun getStore(storeType: StoreType): Store? {
        return when (storeType) {
            DRIVE -> userProfile.getDriveStore()
            LOYALTY -> userProfile.getLoyaltyStore()
        }
    }
}
