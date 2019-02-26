package com.intermarche.moninter.data.network.account.activation

import io.reactivex.Completable
import retrofit2.http.GET
import retrofit2.http.Query

interface AccountActivationApi {
    @GET("gestiondecompte/api/v1/client/compte/activation")
    fun activationAccount(@Query("jeton") token: String): Completable
}