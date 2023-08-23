package com.intermarche.moninter.data.network.datalayer

import retrofit2.http.GET
import retrofit2.http.Query

interface DataLayerApi {
    @GET("data-layer/v1/principal")
    suspend fun getDataLayerUser(
        @Query("pdv") pdvId: String,
        @Query("userId") userId: String?,
    ): DataLayerJson
}
