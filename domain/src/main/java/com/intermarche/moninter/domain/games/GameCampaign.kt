package com.intermarche.moninter.domain.games

import androidx.annotation.Keep

@Keep
data class GameCampaign(
    val campaignName: String?,
    val logo: String?,
    val backgroundImage: String?,
    val colorCodeHex: String?,
    val prefix: String?,
    val description: String?,
    val suffix: String?,
    val brandedCampaign: Boolean,
    val offerValidityDates: String,
    val offerEndDate: String,
)
