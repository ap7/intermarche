package com.intermarche.moninter.data.network.loyalty

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
sealed class LoyaltyResponse

@Keep
data class LoyaltyResponseExtendedJson(
    @SerializedName(value = "num", alternate = ["numFid"]) val loyaltyNumber: String,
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
    @SerializedName("operationsBalances") val operationsBalances: List<OperationBalance>?,
    // PT Fields
    @SerializedName("soldeDec") val totalBalancePT: Long? = null,
    @SerializedName("listeSoldeImm") val balanceAvailable: List<BalanceAvailable>? = null,
    @SerializedName("listeSoldeAtt") val pendingBalances: List<PendingBalances>? = null,
    @SerializedName("listeSoldeDiff") val deferredBalances: List<DeferredBalances>? = null
) : LoyaltyResponse() {

    @Keep
    data class OperationBalance(
        @SerializedName("code") val code: String,
        @SerializedName("balance") val balance: Int,
        @SerializedName("dateTime") val dateTime: String?
    )

    @Keep
    data class BalanceAvailable(
        @SerializedName("soldeImm") val balance: Long?,
        @SerializedName("codeCanalDecagnot") val channelCode: String?
    )

    @Keep
    data class DeferredBalances(
        @SerializedName("soldeAtt") val balance: Long?,
        @SerializedName("dateDebutUtil") val startDate: String?,
        @SerializedName("dateFinUtil") val endDate: String?,
        @SerializedName("codeCanalDecagnot") val channelCode: String?
    )

    @Keep
    data class PendingBalances(
        @SerializedName("soldeAtt") val balance: Long?,
        @SerializedName("dateDebutUtil") val startDate: String?,
        @SerializedName("codeCanalDecagnot") val channelCode: String?
    )

    companion object {

        // case fid card or already activated ls card
        @Keep
        val STATUS_CARD_OPERATIONAL = "OPE"
    }
}

@Keep
data class LoyaltyResponseMinimumJson(
    @SerializedName(value = "num", alternate = ["numFid"]) val loyaltyNumber: String,
    @SerializedName("statut") val cardStatus: String?,
    @SerializedName("numPdv") val storeId: String
) : LoyaltyResponse()
