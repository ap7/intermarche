package com.intermarche.moninter.data.network.bilanconso

import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface BilanConsoApi {

    @GET("consommateur/v1/customers/{accountId}/savings")
    fun getSavings(
        @Path("accountId") accountId: String,
        @Query("previousMonths") previousMonths: Int?,
        @Query("year") year: Int?,
    ): Single<BilanConsoSavingsJson>
}
