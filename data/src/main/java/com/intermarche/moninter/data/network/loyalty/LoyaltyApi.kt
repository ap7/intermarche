package com.intermarche.moninter.data.network.loyalty

import com.intermarche.moninter.data.network.loyalty.loyaltyRequest.LoyaltyRequestJson
import com.intermarche.moninter.data.network.loyalty.loyaltyRequest.ShareStickersRequestJson
import io.reactivex.Completable
import io.reactivex.Single
import retrofit2.Response as HttpResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface LoyaltyApi {

    @GET("operations?type=STICKER")
    fun getStickers(): Single<PromoStickersResponseJson>

    @POST("operations/{operationCode}/share")
    fun shareStickers(
        @Path("operationCode") code: String,
        @Body query: ShareStickersRequestJson
    ): Completable

    @POST("{infoEndpoint}")
    fun getLoyaltyInfos(
        @Path("infoEndpoint", encoded = true) info_endpoint: String,
        @Body query: LoyaltyRequestJson
    ): Single<HttpResponse<LoyaltyResponseExtendedJson>>

    @POST("{infoEndpoint}")
    fun checkCardStatus(
        @Path("infoEndpoint", encoded = true) info_endpoint: String,
        @Body query: LoyaltyRequestJson
    ): Single<HttpResponse<LoyaltyResponseMinimumJson>>

    @POST("activate_card/account/{accountNumber}")
    fun activateLoyaltyCard(
        @Path("accountNumber") accountNumber: String,
        @Body query: LoyaltyActivationRequest
    ): Single<HttpResponse<LoyaltyActivationResponse>>

    @GET("customers/{customerId}/loyalty_card/issue_pass")
    suspend fun getWalletActivationUrl(
        @Path("customerId") customerId: String
    ): HttpResponse<LoyaltyWalletResponse>
}
