package com.intermarche.moninter.data.network.loyalty

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import org.junit.Test
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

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
        Truth.assertThat(loyaltyResponse.copy(resetBalanceMeasuredDate = null).getBalanceReset())
            .isNull()
    }

    @Test
    fun should_balance_reset_be_null_when_reset_end_date_is_null_() {
        Truth.assertThat(loyaltyResponse.copy(resetEndDate = null).getBalanceReset()).isNull()
    }

    @Test
    fun should_map_birth_date() {
        Truth.assertThat(LocalDate.of(2012, 6, 12).toJson(true)).isEqualTo("2012-06-12")
    }

    @Test
    fun should_map_pt_balance() {
        Truth.assertThat(
            loyaltyResponse.copy(
                totalBalancePT = 32,
                balance = 4,
                dateTime = "2023-03-12T13:05:00Z",
            ).toLoyaltyState(isPTFlavor = true).infos?.balance,
        ).isEqualTo(32)
    }

    @Test
    fun should_drop_pt_balance() {
        Truth.assertThat(
            loyaltyResponse.copy(
                totalBalancePT = 32,
                balance = 4,
                dateTime = "2023-03-12T13:05:00Z",
            ).toLoyaltyState(isPTFlavor = false).infos?.balance,
        ).isEqualTo(4)
    }

    @Test
    fun should_map_availble_pt_balances_with_right_order() {
        Truth.assertThat(
            loyaltyResponse.copy(
                dateTime = "2023-03-12T13:05:00Z",
                balanceAvailable = listOf(
                    LoyaltyResponseExtendedJson.BalanceAvailable(
                        3,
                        "POC",
                    ),
                    LoyaltyResponseExtendedJson.BalanceAvailable(
                        1,
                        "",
                    ),
                    LoyaltyResponseExtendedJson.BalanceAvailable(
                        2,
                        "PDV",
                    ),
                    LoyaltyResponseExtendedJson.BalanceAvailable(
                        channelCode = "",
                        balance = null,
                    ),
                ),
            ).toLoyaltyState(true).infos?.balanceList,
        ).isEqualTo(
            listOf(
                LoyaltyState.LoyaltyBalance.Available(1, LoyaltyState.LoyaltyChannel.COMMON),
                LoyaltyState.LoyaltyBalance.Available(2, LoyaltyState.LoyaltyChannel.PDV),
                LoyaltyState.LoyaltyBalance.Available(3, LoyaltyState.LoyaltyChannel.POSTO),
            ),
        )
    }

    @Test
    fun should_map_pending_pt_balances_with_right_order() {
        val expectedStartDate = ZonedDateTime.parse(
            "2023-03-31T00:00Z",
            DateTimeFormatter.ISO_OFFSET_DATE_TIME,
        )
        Truth.assertThat(
            loyaltyResponse.copy(
                dateTime = "2023-03-12T13:05:00Z",
                pendingBalances = listOf(
                    LoyaltyResponseExtendedJson.PendingBalances(
                        3,
                        "2023-03-31",
                        "POC",
                    ),
                    LoyaltyResponseExtendedJson.PendingBalances(
                        1,
                        "2023-03-31",
                        "",
                    ),
                    LoyaltyResponseExtendedJson.PendingBalances(
                        2,
                        "2023-03-31",
                        "PDV",
                    ),
                    LoyaltyResponseExtendedJson.PendingBalances(
                        12,
                        "2023-031",
                        "PDV",
                    ),
                    LoyaltyResponseExtendedJson.PendingBalances(
                        channelCode = "",
                        balance = 5,
                        startDate = null,
                    ),
                    LoyaltyResponseExtendedJson.PendingBalances(
                        channelCode = "",
                        balance = null,
                        startDate = "2023-03-31",
                    ),
                ),
            ).toLoyaltyState(true).infos?.balanceList,
        ).isEqualTo(
            listOf(
                LoyaltyState.LoyaltyBalance.Pending(
                    1,
                    expectedStartDate,
                    LoyaltyState.LoyaltyChannel.COMMON,
                ),
                LoyaltyState.LoyaltyBalance.Pending(
                    2,
                    expectedStartDate,
                    LoyaltyState.LoyaltyChannel.PDV,
                ),
                LoyaltyState.LoyaltyBalance.Pending(
                    3,
                    expectedStartDate,
                    LoyaltyState.LoyaltyChannel.POSTO,
                ),
            ),
        )
    }

    @Suppress("LongMethod")
    @Test
    fun should_map_deferred_pt_balances_with_right_order() {
        val expectedStartDate = ZonedDateTime.parse(
            "2023-03-31T00:00Z",
            DateTimeFormatter.ISO_OFFSET_DATE_TIME,
        )
        val expectedEndDate = ZonedDateTime.parse(
            "2023-04-01T00:00Z",
            DateTimeFormatter.ISO_OFFSET_DATE_TIME,
        )
        Truth.assertThat(
            loyaltyResponse.copy(
                dateTime = "2023-03-12T13:05:00Z",
                deferredBalances = listOf(
                    LoyaltyResponseExtendedJson.DeferredBalances(
                        3,
                        "2023-03-31",
                        "2023-04-01",
                        "POC",
                    ),
                    LoyaltyResponseExtendedJson.DeferredBalances(
                        1,
                        "2023-03-31",
                        "2023-04-01",
                        "",
                    ),
                    LoyaltyResponseExtendedJson.DeferredBalances(
                        2,
                        "2023-03-31",
                        "2023-04-01",
                        "PDV",
                    ),
                    LoyaltyResponseExtendedJson.DeferredBalances(
                        12,
                        "2023-031",
                        "2023-04-01",
                        "PDV",
                    ),
                    LoyaltyResponseExtendedJson.DeferredBalances(
                        channelCode = "",
                        balance = 5,
                        endDate = "2023-04-01",
                        startDate = null,
                    ),
                    LoyaltyResponseExtendedJson.DeferredBalances(
                        channelCode = "",
                        balance = 6,
                        endDate = null,
                        startDate = "2023-03-31",
                    ),
                ),
            ).toLoyaltyState(true).infos?.balanceList,
        ).isEqualTo(
            listOf(
                LoyaltyState.LoyaltyBalance.Deferred(
                    1,
                    expectedStartDate,
                    expectedEndDate,
                    LoyaltyState.LoyaltyChannel.COMMON,
                ),
                LoyaltyState.LoyaltyBalance.Deferred(
                    2,
                    expectedStartDate,
                    expectedEndDate,
                    LoyaltyState.LoyaltyChannel.PDV,
                ),
                LoyaltyState.LoyaltyBalance.Deferred(
                    3,
                    expectedStartDate,
                    expectedEndDate,
                    LoyaltyState.LoyaltyChannel.POSTO,
                ),
            ),
        )
    }

    @Test
    fun should_order_mix_loyalty_balances() {
        val expectedStartDate = ZonedDateTime.parse(
            "2023-03-31T00:00Z",
            DateTimeFormatter.ISO_OFFSET_DATE_TIME,
        )
        val expectedEndDate = ZonedDateTime.parse(
            "2023-04-01T00:00Z",
            DateTimeFormatter.ISO_OFFSET_DATE_TIME,
        )
        Truth.assertThat(
            loyaltyResponse.copy(
                dateTime = "2023-03-12T13:05:00Z",
                balanceAvailable = listOf(LoyaltyResponseExtendedJson.BalanceAvailable(1, "")),
                pendingBalances = listOf(
                    LoyaltyResponseExtendedJson.PendingBalances(
                        2,
                        "2023-03-31",
                        "",
                    ),
                ),
                deferredBalances = listOf(
                    LoyaltyResponseExtendedJson.DeferredBalances(
                        3,
                        "2023-03-31",
                        "2023-04-01",
                        "",
                    ),
                ),
            ).toLoyaltyState(true).infos?.balanceList,
        ).isEqualTo(
            listOf(
                LoyaltyState.LoyaltyBalance.Available(1, LoyaltyState.LoyaltyChannel.COMMON),
                LoyaltyState.LoyaltyBalance.Pending(
                    2,
                    expectedStartDate,
                    LoyaltyState.LoyaltyChannel.COMMON,
                ),
                LoyaltyState.LoyaltyBalance.Deferred(
                    3,
                    expectedStartDate,
                    expectedEndDate,
                    LoyaltyState.LoyaltyChannel.COMMON,
                ),
            ),
        )
    }
}

private val loyaltyResponse = LoyaltyResponseExtendedJson(
    loyaltyNumber = "number",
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
    operationsBalances = null,
)
