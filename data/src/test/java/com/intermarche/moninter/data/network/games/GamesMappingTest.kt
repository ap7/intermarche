package com.intermarche.moninter.data.network.games

import com.google.common.truth.Truth
import org.junit.Test

class GamesMappingTest {

    @Test
    fun should_get_null_campaign_when_mandatory_attribute_is_missing() {
        Truth.assertThat(campaignResponse.copy(offerValidityDates = null).toDomain()).isNull()
        Truth.assertThat(campaignResponse.copy(brandedCampaign = null).toDomain()).isNull()
        Truth.assertThat(campaignResponse.copy(offerValidityDates = null).toDomain()).isNull()
    }

    @Test
    fun should_get_campaign_when_mandatory_attribute_is_present() {
        Truth.assertThat(campaignResponse.toDomain()).isNotNull()
    }
}

private val campaignResponse = GameCampaignResponseJson(
    "Campaign Test",
    "2023-02-03T00:00:00+02:00",
    "2023-06-09T00:00:00+02:00",
    "https://images.ctfassets.net/visuel_bannier_mobile.jpg",
    "https://images.ctfassets.net/visuel_bannier_mobile.jpg",
    "https://images.ctfassets.net/visuel_bannier_mobile.jpg",
    "https://images.ctfassets.net/visuel_bannier_mobile.jpg",
    "#CD5C5C",
    "6500 euros à gager",
    "Allez les bleus",
    "tentez votre chance",
    true,
    "Du 03 février au 09 juin 2023"
)
