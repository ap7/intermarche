package com.intermarche.moninter.data.network.account.sav

import io.reactivex.Completable
import io.reactivex.Single
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*


interface SavApi {

    @POST("/relation-client/v1/client/{clientId}/messages")
    fun sendMessageToSav(@Path("clientId") clientId: String,
                         @Body sendMessageRequestJson: SendMessageRequestJson): Completable

    @GET("/relation-client/v1/thematiques")
    fun getThemesForSav(): Single<SavThemesListJson>

    @GET("/consommateur/v1/consommateurs/formulaires_contact")
    fun getContactFormThemes(): Single<ContactFormThemesListJson>

    @Multipart
    @POST("/consommateur/v1/consommateurs/contact")
    fun uploadContactForm(@Part("demande") demand: RequestBody, @Part("file") file: MultipartBody.Part): Completable
}
