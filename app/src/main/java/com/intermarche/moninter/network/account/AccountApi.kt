package com.intermarche.moninter.network.account

import io.reactivex.Completable
import retrofit2.http.Body
import retrofit2.http.POST

interface AccountApi {

    @POST("api/moncompte/validation")
    fun validateFields(@Body fields: Account): Completable
}