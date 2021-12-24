package com.intermarche.moninter.data.network.gasstation

import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Path

interface GasStationApi {
    @GET("v1/gas_stations/{storeId}/prices")
    fun getPrices(@Path("storeId") storeId: String): Single<GasStationPricesJson>
}
