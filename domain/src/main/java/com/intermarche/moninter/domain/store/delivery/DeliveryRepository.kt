package com.intermarche.moninter.domain.store.delivery

import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.domain.store.CityEligibility

fun interface DeliveryRepository {
    suspend fun getAddressesEligibility(
        storeId: String,
        addresses: List<UserAddress>,
    ): Result<List<CityEligibility>>
}
