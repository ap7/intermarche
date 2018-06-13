package com.intermarche.moninter.data.network.store;

import com.intermarche.moninter.data.network.UnauthorizedException
import com.intermarche.moninter.data.network.store.delivery.toCheckoutMethods
import com.intermarche.moninter.data.network.store.delivery.toNextTimeSlot
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import io.reactivex.Single

class NetworkStoreRepository(private val storeApi: StoreApi) : StoreRepository {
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

    override fun getStoreDetails(id: String): Single<Store> = storeApi.storeDetails(id).map { response -> response.toStore() }

    override fun checkPassword(storeId: String, accessCode: String): Single<Boolean> =
            storeApi.checkPassword(storeId, accessCode)
                    .toSingle { true }
                    .onErrorResumeNext { throwable ->
                        when (throwable) {
                            is UnauthorizedException -> Single.just(false)
                            else -> Single.error(throwable)
                        }
                    }

    override fun getNextTimeSlot(storeId: String): Single<NextTimeSlot> {
        return storeApi.storeNextTimeSlots(storeId).map { it.first().toNextTimeSlot() }
    }

    override fun storeTimeSlots(storeId: String): Single<DeliveryMethods> {
        return storeApi.storeTimeSlots(storeId).map {
            it.toCheckoutMethods()
        }
    }
}
