package com.intermarche.moninter.data.network.games

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.games.GameCampaign

@Keep
data class GameCampaignResponseJson(
    @SerializedName("name") val campaignName: String?,
    @SerializedName("startDate") val campaignStartDate: String?,
    @SerializedName("endDate") val campaignEndDate: String?,
    @SerializedName("branded") val brandedCampaign: Boolean?,
    @SerializedName("offerValidityDates") val offerValidityDates: String?,
    @SerializedName("details") val details: GameCampaignDetailsResponseJson?,
)

@Keep
data class GameCampaignDetailsResponseJson(
    @SerializedName("logoApp") val logoApp: String?,
    @SerializedName("backgroundImageApp") val backgroundImageApp: String?,
    @SerializedName("colorCodeHex") val colorCodeHex: String?,
    @SerializedName("title1") val title1: String?,
    @SerializedName("title2") val title2: String?,
    @SerializedName("title3") val title3: String?,
)

fun GameCampaignResponseJson.toDomain(): GameCampaign? {
    return if (brandedCampaign != null &&
        !campaignEndDate.isNullOrBlank() &&
        details != null
    ) {
        GameCampaign(
            campaignName,
            details.logoApp,
            details.backgroundImageApp,
            details.colorCodeHex,
            details.title1,
            details.title2,
            details.title3,
            brandedCampaign,
            offerValidityDates ?: "",
            campaignEndDate,
        )
    } else {
        null
    }
}
