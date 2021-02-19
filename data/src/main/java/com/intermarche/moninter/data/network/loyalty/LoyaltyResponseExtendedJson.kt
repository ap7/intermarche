package com.intermarche.moninter.data.network.loyalty

import com.google.gson.annotations.SerializedName

sealed class LoyaltyResponse()
data class LoyaltyResponseExtendedJson(@SerializedName(value = "num", alternate = ["numFid"]) val loyaltyNumber: String,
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
                                       @SerializedName("dateFinRaz") val resetEndDate: String?,
                                       /**
                                        * Sentence that announces what's up with the current bonus
                                        */
                                       @SerializedName("wordingAvtSocle") val bonusSentence: String?,
                                       @SerializedName("statut") val cardStatus: String?,
                                       @SerializedName("operationsBalances") val operationsBalances : List<OperationBalance>?
) : LoyaltyResponse() {
    data class ErrorJsonLegacy(@SerializedName("code") val code: Int,
                               @SerializedName("msg") val message: String)

    data class OperationBalance (
            @SerializedName("code") val code : String,
            @SerializedName("balance") val balance : Int,
            @SerializedName("dateTime") val dateTime : String?
    )


    companion object {
        // status enumeration
        //case ls card
        val STATUS_CARD_LS = "ENC"
        //case fid card or already activated ls card
        val STATUS_CARD_OPERATIONAL = "OPE"
    }
}

data class LoyaltyResponseMinimumJson(@SerializedName(value = "num", alternate = ["numFid"]) val loyaltyNumber: String,
                                      @SerializedName("statut") val cardStatus: String?,
                                      @SerializedName("numPdv") val storeId: String
) : LoyaltyResponse()
