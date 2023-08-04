package com.intermarche.moninter.data.network.gasstation

import retrofit2.http.GET
import retrofit2.http.Path

interface GasStationApi {
    @GET("gasstation/v1/gas_stations/{storeId}/prices")
    suspend fun getPrices(@Path("storeId") storeId: String): GasStationPricesJson

    @GET("gasstation/v1/gas_stations/{storeId}")
    suspend fun gasStationInfos(@Path("storeId") storeId: String): GasStationDetailJson
}
