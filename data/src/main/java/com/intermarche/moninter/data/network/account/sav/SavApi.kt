package com.intermarche.moninter.data.network.account.sav

import com.intermarche.moninter.data.network.store.StoreAutocompleteResponseJson
import io.reactivex.Completable
import io.reactivex.Single
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface SavApi {

    @POST("/relation-client/v1/client/{clientId}/messages")
    fun sendMessageToSav(
        @Path("clientId") clientId: String,
        @Body sendMessageRequestJson: SendMessageRequestJson,
    ): Completable

    @GET("/relation-client/v1/thematiques")
    fun getThemesForSav(): Single<SavThemesListJson>

    @GET("/consommateur/v1/consommateurs/formulaires_contact")
    fun getContactFormThemes(): Single<ContactFormThemesListJson>

    @Multipart
    @POST("/consommateur/v1/consommateurs/contact")
    fun uploadContactForm(
        @Part("demande") demand: RequestBody,
        @Part file: MultipartBody.Part?,
    ): Completable

    @GET("/pdvs/v1/stores")
    fun getPdvsAutocomplete(
        @Query("scope") scope: String,
        @Query("postalCodeOrCity") request: String,
    ): Single<StoreAutocompleteResponseJson>
}
