package com.intermarche.moninter.data.network.loyalty

import com.intermarche.moninter.data.network.loyalty.loyaltyRequest.LoyaltyRequestJson
import io.reactivex.Completable
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.Response as HttpResponse


interface LoyaltyApi {

    @POST("{info_endpoint}")
    fun getLoyaltyInfos(@Path("info_endpoint", encoded = true) info_endpoint: String, @Body query: LoyaltyRequestJson): Single<HttpResponse<LoyaltyResponseJson>>

    @POST("activate_card/account/{accountNumber}")
    fun activateLoyaltyCard(@Path("accountNumber") accountNumber: String, @Body query: LoyaltyActivationRequest): Single<HttpResponse<LoyaltyActivationResponse>>

}
