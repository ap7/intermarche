package com.intermarche.moninter.data.network.account.activation

import io.reactivex.Completable
import retrofit2.http.GET
import retrofit2.http.Query

interface EmailActivationApi {
    @GET("activation")
    fun activationEmail(@Query("jeton") token: String): Completable
}