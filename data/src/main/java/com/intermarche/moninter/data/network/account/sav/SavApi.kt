package com.intermarche.moninter.data.network.account.sav

import io.reactivex.Completable
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path


interface SavApi {
    @POST("/contact/v1/client/{clientId}/messages")
    fun sendMessageToSav(@Path("clientId") clientId: String,
                         @Body sendMessageRequestJson: SendMessageRequestJson): Completable
}