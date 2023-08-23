package com.intermarche.moninter.data.network.store.delivery

import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface DeliveryApi {
    @POST("delivery/v1/stores/{storeId}/addresses/eligibility")
    suspend fun pdvAddressesEligibility(
        @Path("storeId") storeId: String,
        @Body request: PdvAddressesEligibilityRequestJson,
    ): PdvAddressesEligibilityResponseJson
}
