package com.intermarche.moninter.data.network.dmp

import io.reactivex.Completable
import retrofit2.http.GET
import retrofit2.http.Query

interface DmpApi {
    @GET("inappstream/")
    fun sendDmpTag(
        @Query("wamid") wamid: String,
        @Query("g.did") uid: String,
        @Query("Wvar") tagJson: String,
        @Query("gdpr") gdpr: Int,
        @Query("gdpr_consent") consent: String?,
    ): Completable
}
