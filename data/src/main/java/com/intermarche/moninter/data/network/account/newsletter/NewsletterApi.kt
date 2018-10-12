package com.intermarche.moninter.data.network.account.newsletter

import io.reactivex.Completable
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface NewsletterApi {

    @GET("gestiondecompte/v1/moncompte/{accountId}/newsletters")
    fun getNewsletterOptions(@Path("accountId") accountId: String) : Single<NewsletterOptionsJson>

    @POST("gestiondecompte/ReferentielClient/env/10/v1/compte/{accountId}/newsletters")
    fun updateNewsletterOptions(@Path("accountId") accountId: String, @Body options: NewsletterOptionsJson) : Completable
}