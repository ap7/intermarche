package com.intermarche.moninter.network.account

import io.reactivex.Completable
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface AccountApi {

    @POST("api/moncompte/validation")
    fun validateFields(@Body fields: AccountJson): Completable

    @POST("api/moncompte")
    fun createAccount(@Body account: AccountJson): Completable

    @GET("api/moncompte/{accountId}")
    fun getAccount(@Path("accountId") accountId: String): Single<AccountJson>

    @PUT("api/moncompte/{accountId}")
    fun updateAccount(@Path("accountId") accountId: String, @Body account: AccountJson): Completable
}


