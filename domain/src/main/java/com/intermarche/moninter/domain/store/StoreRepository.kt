package com.intermarche.moninter.domain.store

import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.StoreRepository.StoreFilter.StoreDeliveryType
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import io.reactivex.Single

interface StoreRepository {

    suspend fun fetchStores(query: Query): Result<StoresSearchResult>
    suspend fun fetchStoresIdDelivered(city: String, zipCode: String): Result<List<String>>
    fun searchStores(query: Query): Single<List<Store>>
    fun getStoreDetails(id: String, forceLoad: Boolean = false): Single<Store>
    fun checkPassword(storeId: String, accessCode: String): Single<Boolean>
    suspend fun getNextTimeSlot(
        storeId: String,
        forceLoad: Boolean = false
    ): Result<List<NextTimeSlot>>

    fun storeTimeSlots(storeId: String): Single<DeliveryMethods>
    fun getStoresIdDelivered(city: String, zipCode: String): Single<List<String>>
    fun getStoresHistoryForUser(): Single<List<Store>>

    data class Query(
        val latLon: LatLon? = null,
        val minResult: Int? = null,
        val zone: LatLonBounds? = null,
        val radius: Int? = null
    )

    data class StoresSearchResult(
        val storesList: List<Store>,
        val filtersList: List<StoreFilter> = storesListLocalFilters
    )

    sealed class StoreFilter(
        open val id: String,
        open val name: String
    ) {
        data class StoreType(
            override val id: String,
            override val name: String
        ) : StoreFilter(id, name)

        data class StoreDeliveryType(
            override val id: String,
            override val name: String
        ) : StoreFilter(id, name)

        data class StoreServiceType(
            override val id: String,
            override val name: String
        ) : StoreFilter(id, name)
    }
}

// Will be changed to service response value.
val storesListLocalFilters = listOf<StoreRepository.StoreFilter>(
    StoreDeliveryType(id = AccessMode.DRIVE.value, name = "Drive"),
    StoreDeliveryType(id = AccessMode.SHIPPING.value, name = "Livraison"),
    StoreDeliveryType(id = AccessMode.PICKUP.value, name = "Drive piéton"),
    StoreDeliveryType(id = AccessMode.DRIVE24.value, name = "Drive 24")
)
