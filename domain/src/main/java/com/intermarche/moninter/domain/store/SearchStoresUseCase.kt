package com.intermarche.moninter.domain.store

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class SearchStoresUseCase(private val storeRepository: StoreRepository) {
    suspend fun fetchStoresFromMapZone(
        latLonBounds: LatLonBounds,
        latLon: LatLon,
        city: String,
        zipCode: String
    ):
        Result<StoreRepository.StoresSearchResult> =
        handleStoreSearchResult(storeSource = {
            storeRepository.fetchStores(
                query = StoreRepository.Query(zone = latLonBounds, minResult = 0, latLon = latLon)
            )
        }, zipCode = zipCode, city = city)

    suspend fun fetchStoresFromLocation(latLon: LatLon, city: String, zipCode: String):
        Result<StoreRepository.StoresSearchResult> =
        handleStoreSearchResult(storeSource = {
            storeRepository.fetchStores(
                query = StoreRepository.Query(latLon = latLon, minResult = 10, radius = 10000)
            )
        }, zipCode = zipCode, city = city)

    private suspend fun handleStoreSearchResult(
        storeSource: suspend () -> Result<StoreRepository.StoresSearchResult>,
        city: String,
        zipCode: String
    ): Result<StoreRepository.StoresSearchResult> = coroutineScope {
        val fetchStoresJob = async {
            storeSource.invoke()
        }
        val deliveringStoresJob = async {
            if (city.isBlank() || zipCode.isBlank()) {
                Result.success(null)
            } else {
                storeRepository.fetchStoresIdDelivered(city, zipCode)
            }
        }
        val stores = fetchStoresJob.await()
        val deliveringStoresResult = deliveringStoresJob.await()
        val deliveringStores = deliveringStoresResult.getOrNull()
        if (deliveringStoresResult.isFailure || deliveringStores == null) {
            stores
        } else {
            stores.mapCatching { result ->
                val filteredStoresList = result.storesList.map { pdv ->
                    val filteredECommerceServices = pdv.eCommerceServices.filterNot {
                        it.accessMode == Store.AccessMode.SHIPPING && pdv.id !in deliveringStores
                    }
                    pdv.copy(eCommerceServices = filteredECommerceServices)
                }
                result.copy(storesList = filteredStoresList)
            }
        }
    }
}
