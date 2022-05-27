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
            freeDeliveryThresholdAmount = 0.0,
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
    fun `ensure is free when delivery threshold amount is equals to zero`() {
        val viemModel = DeliveryModeItemViewModel(
            mode = fakeMode.copy(freeDeliveryThresholdAmount = 0.0),
            shippingPrice = 0.0,
            androidResources = mock()
        )
        Truth.assertThat(viemModel.isFree).isTrue()
    }

    @Test
    fun `ensure is free when delivery threshold amount is null`() {
        val viemModel = DeliveryModeItemViewModel(
            mode = fakeMode.copy(freeDeliveryThresholdAmount = null),
            shippingPrice = 0.0,
            androidResources = mock()
        )
        Truth.assertThat(viemModel.isFree).isTrue()
    }

    @Test
    fun `ensure is free when delivery threshold amount is not null & not equal to zero`() {
        val viemModel = DeliveryModeItemViewModel(
            mode = fakeMode.copy(freeDeliveryThresholdAmount = 7.7),
            shippingPrice = 0.0,
            androidResources = mock()
        )
        Truth.assertThat(viemModel.isFree).isFalse()
    }

    @Test
    fun `picto should be ic_retait_pdv when mode code is RTPDV`() {
        val viemModel = DeliveryModeItemViewModel(
            mode = fakeModePdv,
            shippingPrice = 0.0,
            androidResources = mock()
        )
        Truth.assertThat(viemModel.picto).isEqualTo(R.drawable.ic_retait_pdv)
    }

    @Test
    fun `picto should be ic_mode_de_livraison when mode code is not RTPDV`() {
        val viemModel = DeliveryModeItemViewModel(
            mode = fakeMode,
            shippingPrice = 0.0,
            androidResources = mock()
        )
        Truth.assertThat(viemModel.picto).isEqualTo(R.drawable.ic_mode_de_livraison)
    }
}
