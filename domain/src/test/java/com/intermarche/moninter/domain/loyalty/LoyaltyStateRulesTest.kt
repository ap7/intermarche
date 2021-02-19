package com.intermarche.moninter.domain.loyalty

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.utils.now
import org.junit.Test

class LoyaltyStateRulesTest {

    val commonInfo = LoyaltyState.Infos(loyaltyNumber = "number",
                                        bonusSentence = null,
                                        balance = 10,
                                        dateTime = now(),
                                        storeId = "storeId",
                                        balanceReset = null,
                                        minVisitsForBonus = 4,
                                        visitsInProgress = 0,
                                        operational = true,
                                        stickersBalances = emptyList())

    @Test
    fun should_get_5percent_bonus_when_loyalty_info_has_0_visits_in_progress() {
        // Given
        val info = commonInfo.copy(minVisitsForBonus = 4, visitsInProgress = 0)

        // When
        val advPercent = info.currentAdvantagePercent

        // Then
        assertThat(advPercent).isEqualTo(5)
    }

    @Test
    fun should_get_10percent_bonus_when_loyalty_info_has_4_visits_in_progress_out_of_4() {
        // Given
        val info = commonInfo.copy(minVisitsForBonus = 4, visitsInProgress = 4)

        // When
        val advPercent = info.currentAdvantagePercent

        // Then
        assertThat(advPercent).isEqualTo(10)
    }

    /**
     * Because if user buys a new basket, this will lead to 4/4 visits, then user will have full advantage
     */
    @Test
    fun should_get_10percent_bonus_when_loyalty_info_has_3_visits_in_progress_out_of_4() {
        // Given
        val info = commonInfo.copy(minVisitsForBonus = 4, visitsInProgress = 4)

        // When
        val advPercent = info.currentAdvantagePercent

        // Then
        assertThat(advPercent).isEqualTo(10)
    }
}