package com.intermarche.moninter.data.network.account.sav

import io.reactivex.Completable
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path


interface SavApi {

    @POST("/relation-client/v1/client/{clientId}/messages")
    fun sendMessageToSav(@Path("clientId") clientId: String,
                         @Body sendMessageRequestJson: SendMessageRequestJson): Completable

    @GET("/relation-client/v1/thematiques")
    fun getThemesForSav(): Single<List<SavThemeJson>>
}