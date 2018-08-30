package com.intermarche.moninter.domain.loyalty.voucher

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.utils.now
import org.junit.Test

class VoucherRulesTest {


    @Test
    fun should_have_30_items_loaded_maximum() {
        // Given
        val downloadableVouchers = DownloadableVouchers(emptyList(), emptyList())

        // When
        val count = maxLoadedVouchers

        // Then
        assertThat(count).isEqualTo(30)
    }


    @Test
    fun should_not_be_full_when_loaded_vouchers_has_size_29() {
        // Given
        val loaded = (1..29).map { voucher(it.toString()) }
        val downloadableVouchers = DownloadableVouchers(emptyList(), loaded)

        // When
        val full = downloadableVouchers.isFull

        // Then
        assertThat(full).isFalse()
    }

    @Test
    fun should_be_full_when_loaded_vouchers_has_size_30() {
        // Given
        val loaded = (1..30).map { voucher(it.toString()) }
        val downloadableVouchers = DownloadableVouchers(emptyList(), loaded)

        // When
        val full = downloadableVouchers.isFull

        // Then
        assertThat(full).isTrue()
    }

    private fun voucher(id: String = "id"): DownloadableVoucher = DownloadableVoucher(id, "itm_$id", "label", null, null, now(), now(), 1.0, null, null, null)
}