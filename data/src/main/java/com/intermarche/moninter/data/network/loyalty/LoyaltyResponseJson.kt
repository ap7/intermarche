package com.intermarche.moninter.data.network.loyalty

import com.google.gson.annotations.SerializedName

data class LoyaltyResponseJson(@SerializedName("num") val loyaltyNumber: String,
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
                                @SerializedName("wordingAvtSocle") val bonusSentence: String?
) {
    data class ErrorJson(@SerializedName("code") val code: Int,
                         @SerializedName("msg") val message: String)
}