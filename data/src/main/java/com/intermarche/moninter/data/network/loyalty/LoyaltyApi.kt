package com.intermarche.moninter.data.network.loyalty

import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.Response as HttpResponse


interface LoyaltyApi {

    @POST("cardbonusinfo2")
    fun getLoyaltyInfos(@Body query: LoyaltyRequestJson): Single<HttpResponse<LoyaltyResponseJson>>

}
