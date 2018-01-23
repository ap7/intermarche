package com.intermarche.moninter.data.network.loyalty

import com.google.gson.annotations.SerializedName
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.Response as HttpResponse

interface LoyaltyApi {

    @POST("cartefidelite/ReferentielMetaService/card/env/7/v1/cardbonusinfo")
    fun getLoyaltyInfos(@Body query: LoyaltyRequestJson): Single<HttpResponse<LoyaltyResponseJson>>

    data class Errors(@SerializedName("fidErrors") val errors: List<Error>)

    data class Error(@SerializedName("code") val code: Int,
                     @SerializedName("msg") val message: String)

}
