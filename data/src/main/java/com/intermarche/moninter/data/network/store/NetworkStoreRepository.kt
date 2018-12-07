package com.intermarche.moninter.data.network.store

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.UnauthorizedException
import com.intermarche.moninter.data.network.store.delivery.toCheckoutMethods
import com.intermarche.moninter.data.network.store.delivery.toNextTimeSlot
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import io.reactivex.Single

class NetworkStoreRepository(private val storeApi: StoreApi,
                             private val storeDetailsCache: Cache<Store>,
                             private val nextSlotsCache: Cache<NextTimeSlot>) : StoreRepository {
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
                .map { response -> response.toStore() }
                .doOnSuccess { storeDetailsCache.put(id, it) }
    }

    override fun checkPassword(storeId: String, accessCode: String): Single<Boolean> =
            storeApi.checkPassword(storeId, accessCode)
                    .toSingle { true }
                    .onErrorResumeNext { throwable ->
                        when (throwable) {
                            is UnauthorizedException -> Single.just(false)
                            else -> Single.error(throwable)
                        }
                    }

    override fun getNextTimeSlot(storeId: String, forceLoad: Boolean): Single<NextTimeSlot> {
        if (!forceLoad) {
            nextSlotsCache.get(storeId)?.let {
                return Single.just(it)
            }
        }

        return storeApi.storeNextTimeSlots(storeId)
                .map { it.first().toNextTimeSlot() }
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

}
