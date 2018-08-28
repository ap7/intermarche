package com.intermarche.moninter.data.network.loyalty.voucher

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

class VoucherMappingsKtTest {

    @Test
    fun should_get_01012018_at_0100_when_unix_1514764800() {
        // Given

        // When
        val zonedDateTime = 1514764800L.unixToZonedFR()

        // Then
        assertThat(zonedDateTime.year).isEqualTo(2018)
        assertThat(zonedDateTime.monthValue).isEqualTo(1)
        assertThat(zonedDateTime.dayOfMonth).isEqualTo(1)
        assertThat(zonedDateTime.hour).isEqualTo(1)
        assertThat(zonedDateTime.minute).isEqualTo(0)
        assertThat(zonedDateTime.second).isEqualTo(0)
        assertThat(zonedDateTime.nano).isEqualTo(0)
        assertThat(zonedDateTime.zone).isEqualTo(ZONE_ID_PARIS)
    }
}