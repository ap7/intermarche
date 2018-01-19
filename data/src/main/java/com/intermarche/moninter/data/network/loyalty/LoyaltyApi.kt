package com.intermarche.moninter.data.network.loyalty

import com.google.gson.annotations.SerializedName
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.Response as HttpResponse

interface LoyaltyApi {

    @POST("cartefidelite/ReferentielMetaService/card/env/7/v1/cardbonusinfo")
    fun getLoyaltyInfos(@Body query: Query): Single<HttpResponse<Response>>

    data class Query(@SerializedName("header") val header: Header,
                     @SerializedName("identClient") val clientIdentification: ClientIdentification) {

        data class Header(@SerializedName("requestDate") val requestDate: String,
                          @SerializedName("requestTime") val requestTime: String,
                          @SerializedName("loyaltyCode") val loyaltyCode: String,
                          @SerializedName("Channel") val channel: String,
                          @SerializedName("Lang") val lang: String,
                          @SerializedName("processType") val processType: String)

        data class ClientIdentification(@SerializedName("numfid") val loyaltyNumber: String,
                                        @SerializedName("nom") val lastName: String,
                                        @SerializedName("prenom") val firstName: String,
                                        @SerializedName("dateN") val birthDate: String?)
    }

    data class Response(@SerializedName("num") val loyaltyNumber: String,
                        @SerializedName("nbVisitesEnCours") val visitsInProgress: Int,
                        @SerializedName("nbVisitesPourBonus") val minVisitsForBonus: Int,
                        @SerializedName("tauxBonusEnCours") val currentBonusRate: Int,
                        @SerializedName("bonusEnCours") val currentBonus: Int,
                        @SerializedName("solde") val balance: Long,
                        @SerializedName("numPdv") val storeId: String,
                        @SerializedName("dateHeure") val dateTime: String,
                        @SerializedName("flagRAZ") val isResetPeriod: Boolean = false,
                        /**
                         * Balance (optional) that will be lost when the reset happens
                         */
                        @SerializedName("soldeRaz") val resetBalance: Int?,
                        /**
                         * Date (optional) when the balance to be reset was measured
                         */
                        @SerializedName("dateSoldeRaz") val resetBalanceMeasuredDate: String?,
                        /**
                         * Date (optional) when the reset period will be over
                         */
                        @SerializedName("dateFinRaz") val resetEndDate: String?
    )

    data class Errors(@SerializedName("fidErrors") val errors: List<Error>)

    data class Error(@SerializedName("code") val code: Int,
                     @SerializedName("msg") val message: String)

}
