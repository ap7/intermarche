package com.intermarche.moninter.data.network.store

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.ItmInterceptor
import com.intermarche.moninter.data.network.UnauthorizedException
import com.intermarche.moninter.data.network.account.management.AccountApi
import com.intermarche.moninter.data.network.store.delivery.toCheckoutMethods
import com.intermarche.moninter.data.network.store.delivery.toNextTimeSlot
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import io.reactivex.Single

class NetworkStoreRepository(private val storeApi: StoreApi,
                             private val accountApi: AccountApi,
                             private val storeDetailsCache: Cache<Store>,
                             private val nextSlotsCache: Cache<List<NextTimeSlot>>,
                             private val onlinePreferences: OnlinePreferences,
                             private val itmInterceptor: ItmInterceptor) : StoreRepository {

    override fun searchStores(query: StoreRepository.Query): Single<List<Store>> {
        return storeApi.search(query.zone.northEast.latitude,
                               query.zone.southWest.longitude,
                               query.zone.southWest.latitude,
                               query.zone.northEast.longitude,
                               query.minResult,
                               query.latLon.latitude,
                               query.latLon.longitude).map { response ->
            response.body()?.let { it.results.map { it.toStore() } } ?: listOf()
        }
    }

    override fun getStoreDetails(id: String, forceLoad: Boolean): Single<Store> {
        if (!forceLoad) {
            storeDetailsCache.get(id)?.let {
                return Single.just(it)
            }
        }

        return storeApi.storeDetails(id)
                .map { response ->
                    val store = response.toStore()
                    storeDetailsCache.put(id, store)
                    store
                }

    }

    override fun checkPassword(storeId: String, accessCode: String): Single<Boolean> {
        //Don't relaunch service call when 401 error occurs
        itmInterceptor.shouldReturnResponse = true
        return storeApi.checkPassword(storeId, accessCode)
                .toSingle { true }
                .onErrorResumeNext { throwable ->
                    when (throwable) {
                        is UnauthorizedException -> Single.just(false)
                        else -> Single.error(throwable)
                    }
                }
    }

    override fun getNextTimeSlot(storeId: String, forceLoad: Boolean): Single<List<NextTimeSlot>> {
        if (!forceLoad) {
            nextSlotsCache.get(storeId)?.let {
                return Single.just(it)
            }
        }

        return storeApi.storeNextTimeSlots(storeId)
                .map { list ->
                    list.map { it.toNextTimeSlot() }
                }
                .doOnSuccess { nextSlotsCache.put(storeId, it) }
    }

    override fun storeTimeSlots(storeId: String): Single<DeliveryMethods> {
        return storeApi.storeTimeSlots(storeId).map {
            it.toCheckoutMethods()
        }
    }

    /**
     * get StoresDelivered by city, zipcode. This Webservice usually fail as some cities are not referenced.
     * The repository will return an emptyList in that case.
     */
    override fun getStoresIdDelivered(city: String, zipCode: String): Single<List<String>> {
        return storeApi.getStoresShippingInCity(city, zipCode)
                .map { storeIds ->
                    storeIds.map {
                        it.storeId
                    }
                }.onErrorReturn { emptyList() }
    }

    /**
     *
     */
    override fun getStoresHistoryForUser(): Single<List<Store>> {

        return onlinePreferences.getAuthProfile()?.let { authProfile ->
            accountApi.getUserFavoriteStores(authProfile.accountId)
                    .map { storesJson: List<StoreJson> -> storesJson.map { it.toStore() } }
        }
                ?: Single.error(IllegalStateException("An account should be defined to get the favorite stores of the user"))

    }


}
