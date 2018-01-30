package com.intermarche.moninter.data.network.loyalty

import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.Response as HttpResponse

interface LoyaltyApi {

    @POST("cartefidelite/ReferentielMetaService/card/env/7/v1/cardbonusinfo")
    fun getLoyaltyInfos(@Body query: LoyaltyRequestJson): Single<HttpResponse<LoyaltyResponseJson>>

}
