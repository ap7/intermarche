package com.intermarche.moninter.domain.store

class SearchStoresUseCase(private val storeRepository: StoreRepository) {
    suspend fun fetchStoresFromMapZone(latLonBounds: LatLonBounds, latLon: LatLon):
        Result<StoreRepository.StoresSearchResult> =
        storeRepository.fetchStores(
            query = StoreRepository.Query(zone = latLonBounds, minResult = 0, latLon = latLon)
        )

    suspend fun fetchStoresFromLocation(latLon: LatLon):
        Result<StoreRepository.StoresSearchResult> =
        storeRepository.fetchStores(
            query = StoreRepository.Query(latLon = latLon, minResult = 10, radius = 10000)
        )
}
