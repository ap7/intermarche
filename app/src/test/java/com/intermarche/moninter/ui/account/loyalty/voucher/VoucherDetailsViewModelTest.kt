package com.intermarche.moninter.ui.account.loyalty.voucher

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.ZonedDateTime

@RunWith(MockitoJUnitRunner::class)
class VoucherDetailsViewModelTest {

    private lateinit var viewModel: VoucherDetailsViewModel

    @Before
    fun setUp() {
        viewModel = VoucherDetailsViewModel(voucher(id = "idVoucher"))
    }

    @Test
    fun should_set_details_voucher_value_when_opening() {
        // Given
        val label = "myLabel"
        val description = "my Description"
        val amount = 0.80
        val thumbnailUrl = "myThumbnailURL"
        viewModel = VoucherDetailsViewModel(
            (
                voucher(
                    id = "idVoucher",
                    label = label,
                    amount = amount,
                    description = description,
                    thumbnailUrl = thumbnailUrl
                )
                )
        )
        // When

        // Then
        assertThat(viewModel.amount).isEqualTo(
            PriceFormatter.format(
                countryLocale,
                currency,
                amount
            )
        )
        assertThat(viewModel.label).isEqualTo(label)
        assertThat(viewModel.description).isEqualTo(description)
        assertThat(viewModel.imageUrl).isEqualTo(thumbnailUrl)
    }

    private fun voucher(
        id: String,
        label: String = "LABEL",
        description: String = "Description",
        amount: Double = 0.0,
        thumbnailUrl: String = "thumbnailURl"
    ): DownloadableVoucher {
        return DownloadableVoucher(
            id = id,
            itmId = "itm_$id",
            label = label,
            amount = amount,
            description = description,
            endAvailability = ZonedDateTime.now(),
            startAvailability = ZonedDateTime.now(),
            headline = "headline",
            imageUrl = "imageUrl",
            thumbnailUrl = thumbnailUrl,
            uri = "uri",
            brands = listOf("1", "2"),
            categories = listOf("3", "4")

        )
    }
}
