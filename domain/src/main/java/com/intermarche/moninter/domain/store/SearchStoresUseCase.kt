package com.intermarche.moninter.domain.store

import kotlinx.coroutines.rx2.await

class SearchStoresUseCase(private val storeRepository: StoreRepository) {
    suspend fun fetchStoresFromMapZone(latLonBounds: LatLonBounds):
        Result<StoreRepository.StoresSearchResult> =
        kotlin.runCatching {
            val query = StoreRepository.Query(zone = latLonBounds, minResult = 0)
            storeRepository.searchStores(query)
                .await()
        }

    suspend fun fetchStoresFromLocation(latLon: LatLon):
        Result<StoreRepository.StoresSearchResult> =
        kotlin.runCatching {
            val query = StoreRepository.Query(latLon = latLon, minResult = 10, radius = 10000)
            storeRepository.searchStores(query)
                .await()
        }
}
