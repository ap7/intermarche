package com.intermarche.moninter.ui.product.details

import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Mode
import com.intermarche.moninter.utils.mock
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class DeliveryModeItemViewModelTest {

    companion object {
        val fakeMode = Mode(
            isPriceFixed = false,
            label = "fakeString",
            code = "777",
            freeDeliveryThresholdAmount = 7777.777,
            price = 77777.77777
        )

        val fakeModePdv = Mode(
            isPriceFixed = false,
            label = "fakeString",
            code = "RETPDV",
            freeDeliveryThresholdAmount = 7777.777,
            price = 77777.77777
        )
    }

    @Test
    fun `ensure shipping price is equals to zero`() {
        val viemModel = DeliveryModeItemViewModel(
            mode = fakeMode,
            shippingPrice = 0.0,
            androidResources = mock()
        )
        Truth.assertThat(viemModel.isFree).isTrue()
    }

    @Test
    fun `ensure shipping price is null`() {
        val viemModel = DeliveryModeItemViewModel(
            mode = fakeMode,
            shippingPrice = null,
            androidResources = mock()
        )
        Truth.assertThat(viemModel.isFree).isTrue()
    }

    @Test
    fun `ensure mode code is RTPDV`() {
        val viemModel = DeliveryModeItemViewModel(
            mode = fakeModePdv,
            shippingPrice = 0.0,
            androidResources = mock()
        )
        Truth.assertThat(viemModel.picto).isEqualTo(R.drawable.ic_retait_pdv)
    }

    @Test
    fun `ensure mode code is not RTPDV`() {
        val viemModel = DeliveryModeItemViewModel(
            mode = fakeMode,
            shippingPrice = 0.0,
            androidResources = mock()
        )
        Truth.assertThat(viemModel.picto).isEqualTo(R.drawable.ic_mode_de_livraison)
    }
}
