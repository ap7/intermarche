package com.intermarche.moninter.data.network.games

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.games.GameCampaign

@Keep
data class GameCampaignResponseJson(
    @SerializedName("campaignName") val campaignName: String?,
    @SerializedName("campaignStartDate") val campaignStartDate: String?,
    @SerializedName("campaignEndDate") val campaignEndDate: String?,
    @SerializedName("logoApp") val logoApp: String?,
    @SerializedName("logoWeb") val logoWeb: String?,
    @SerializedName("backgroundImageWeb") val backgroundImageWeb: String?,
    @SerializedName("backgroundImageApp") val backgroundImageApp: String?,
    @SerializedName("colorCodeHex") val colorCodeHex: String?,
    @SerializedName("title1") val title1: String?,
    @SerializedName("title2") val title2: String?,
    @SerializedName("title3") val title3: String?,
    @SerializedName("brandedCampaign") val brandedCampaign: Boolean?,
    @SerializedName("offerValidityDates") val offerValidityDates: String?,
)

fun GameCampaignResponseJson.toDomain(): GameCampaign? {
    return if (brandedCampaign != null &&
        !offerValidityDates.isNullOrBlank() &&
        !campaignEndDate.isNullOrBlank()
    )
        GameCampaign(
            campaignName,
            logoApp,
            backgroundImageApp,
            colorCodeHex,
            title1,
            title2,
            title3,
            brandedCampaign,
            offerValidityDates,
            campaignEndDate
        ) else null
}
