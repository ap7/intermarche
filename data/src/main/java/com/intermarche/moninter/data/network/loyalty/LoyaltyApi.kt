package com.intermarche.moninter.data.network.loyalty

import com.intermarche.moninter.data.network.loyalty.loyaltyRequest.IssueCardRequestJson
import com.intermarche.moninter.data.network.loyalty.loyaltyRequest.LoyaltyRequestJson
import com.intermarche.moninter.data.network.loyalty.loyaltyRequest.ShareStickersRequestJson
import io.reactivex.Completable
import io.reactivex.Single
import retrofit2.Response as HttpResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface LoyaltyApi {

    @GET("cartefidelite/v1/operations?type=STICKER")
    fun getStickers(): Single<PromoStickersResponseJson>

    @POST("cartefidelite/v1/operations/{operationCode}/share")
    fun shareStickers(
        @Path("operationCode") code: String,
        @Body query: ShareStickersRequestJson
    ): Completable

    @POST("cartefidelite/v1/{infoEndpoint}")
    fun getLoyaltyInfos(
        @Path("infoEndpoint", encoded = true) info_endpoint: String,
        @Body query: LoyaltyRequestJson
    ): Single<HttpResponse<LoyaltyResponseExtendedJson>>

    @POST("cartefidelite/v1/{infoEndpoint}")
    fun checkCardStatus(
        @Path("infoEndpoint", encoded = true) info_endpoint: String,
        @Body query: LoyaltyRequestJson
    ): Single<HttpResponse<LoyaltyResponseMinimumJson>>

    @POST("cartefidelite/v1/activate_card/account/{accountNumber}")
    fun activateLoyaltyCard(
        @Path("accountNumber") accountNumber: String,
        @Body query: LoyaltyActivationRequest
    ): Single<HttpResponse<LoyaltyActivationResponse>>

    @GET("cartefidelite/v1/customers/{customerId}/loyalty_card/issue_pass")
    suspend fun getWalletActivationUrl(
        @Path("customerId") customerId: String
    ): HttpResponse<LoyaltyWalletResponse>

    @GET("cartefidelite/v1/customers/{customerId}/loyalty_card/issue_token")
    suspend fun getTokenForWinningChallenges(
        @Path("customerId") customerId: String
    ): HttpResponse<LoyaltyTokenResponse>

    @DELETE("profile/v1/profiles/{accountId}/loyalty_card")
    suspend fun detachLoyaltyCardFromProfile(
        @Path("accountId") accountId: String
    ): HttpResponse<Unit>

    @POST("profile/v1/profiles/{accountId}/loyalty_card/issue")
    suspend fun issueLoyaltyCard(
        @Path("accountId") accountId: String,
        @Body issueCardRequest: IssueCardRequestJson
    ): IssueLoyaltyCardResponseJson
}
