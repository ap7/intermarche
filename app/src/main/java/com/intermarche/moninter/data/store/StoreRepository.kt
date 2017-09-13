package com.intermarche.moninter.data.store

import com.intermarche.moninter.network.store.StoreApi
import io.reactivex.Single

interface
StoreRepository {
    fun searchStores(query: Query): Single<List<Store>>
    data class Query(val latLon: LatLon, val minResult: Int, val zone: LatLonBounds)
}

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
}