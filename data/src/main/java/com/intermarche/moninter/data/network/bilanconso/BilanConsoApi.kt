package com.intermarche.moninter.data.network.bilanconso

import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface BilanConsoApi {

    @GET("{accountId}/savings")
    fun getSavings(
            @Path("accountId") accountId: String,
            @Query("previousMonths") previousMonths: Int?,
            @Query("year") year: Int?
    ): Single<BilanConsoSavingsJson>



    @GET("{accountId}/reports")
    fun getReports(
            @Path("accountId") accountId: String,
            @Query("previousMonths") previousMonths: Int?,
            @Query("year") year: Int?): Single<HashMap<String, List<BilanConsoReportEntryJson>>>
}
