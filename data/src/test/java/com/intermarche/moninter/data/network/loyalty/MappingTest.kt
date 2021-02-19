package com.intermarche.moninter.data.network.loyalty

import com.google.common.truth.Truth
import org.junit.Test
import org.threeten.bp.LocalDate

class MappingTest {

    @Test
    fun should_balance_reset_be_null_when_not_is_reset_period_() {
        Truth.assertThat(loyaltyResponse.copy(isResetPeriod = false).getBalanceReset()).isNull()
    }

    @Test
    fun should_balance_reset_be_null_when_reset_balance_is_null_() {
        Truth.assertThat(loyaltyResponse.copy(resetBalance = null).getBalanceReset()).isNull()
    }

    @Test
    fun should_balance_reset_be_null_when_reset_balance_measured_date_is_null_() {
        Truth.assertThat(loyaltyResponse.copy(resetBalanceMeasuredDate = null).getBalanceReset()).isNull()
    }

    @Test
    fun should_balance_reset_be_null_when_reset_end_date_is_null_() {
        Truth.assertThat(loyaltyResponse.copy(resetEndDate = null).getBalanceReset()).isNull()
    }

    @Test
    fun should_map_birth_date() {
        Truth.assertThat(LocalDate.of(2012, 6, 12).toJson(true)).isEqualTo("2012-06-12")
    }
}

private val loyaltyResponse = LoyaltyResponseExtendedJson(loyaltyNumber = "number",
                                                          visitsInProgress = 1,
                                                          minVisitsForBonus = 2,
                                                          currentBonusRate = 3,
                                                          currentBonus = 4,
                                                          balance = 5,
                                                          storeId = "store id",
                                                          dateTime = "",
                                                          isResetPeriod = true,
                                                          resetBalance = 6,
                                                          resetBalanceMeasuredDate = "",
                                                          resetEndDate = "",
                                                          bonusSentence = null,
                                                          cardStatus = null,
                                                          operationsBalances = null)