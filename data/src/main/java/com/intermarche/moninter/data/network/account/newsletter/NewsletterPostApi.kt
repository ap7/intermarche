package com.intermarche.moninter.data.network.account.newsletter

import io.reactivex.Completable
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface NewsletterPostApi {

    @POST("compte/{accountId}/newsletters")
    fun updateNewsletterOptions(@Path("accountId") accountId: String, @Body options: NewsletterOptionsJson): Completable
}