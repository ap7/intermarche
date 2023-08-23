package com.intermarche.moninter.data.network.store.delivery

import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.domain.store.CityEligibility
import com.intermarche.moninter.domain.store.delivery.DeliveryRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NetworkDeliveryRepository(
    private val api: DeliveryApi,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : DeliveryRepository {
    override suspend fun getAddressesEligibility(
        storeId: String,
        addresses: List<UserAddress>,
    ): Result<List<CityEligibility>> =
        withContext(backgroundDispatcher) {
            executeSafeApiCall {
                api.pdvAddressesEligibility(
                    storeId = storeId,
                    request = PdvAddressesEligibilityRequestJson(
                        addresses = addresses.map {
                            AddressInfoJson(
                                id = it.id,
                                latitude = it.addressInfo.latitude ?: 0.0,
                                longitude = it.addressInfo.longitude ?: 0.0,
                            )
                        },
                    ),
                )
            }.mapCatching { it.addresses.map { address -> address.toDomain() } }
        }
}
