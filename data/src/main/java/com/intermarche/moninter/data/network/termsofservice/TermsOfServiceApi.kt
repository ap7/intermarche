package com.intermarche.moninter.data.network.termsofservice

import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Url


interface TermsOfServiceApi {

    @GET
    fun getTermsOfService(@Url url: String): Single<TermsOfServiceResponseJson>
}