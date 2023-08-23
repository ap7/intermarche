package com.intermarche.moninter.ui.product.details

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Mode
import com.intermarche.moninter.ui.product.productcell.price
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
            totalDeliveryMinDays = 4,
            price = 77777.77777,
        )

        val fakeModePdv = Mode(
            isPriceFixed = false,
            label = "fakeString",
            code = "RETPDV",
            freeDeliveryThresholdAmount = 7777.777,
            price = 77777.77777,
        )
    }

    @Test
    fun ensureIsFreeWhenDeliveryThresholdAmountIsEqualsToZero() {
        val viewModel = DeliveryModeItemViewModel(
            mode = fakeMode.copy(freeDeliveryThresholdAmount = 0.0, price = null),
            androidResources = mock(),
        )
        assertThat(viewModel.isFree).isTrue()
        assertThat(viewModel.shouldShowFreeDeliveryThresholdAmount).isFalse()
    }

    @Test
    fun ensureIsFreeWhenDeliveryThresholdAmountIsNull() {
        val viemModel = DeliveryModeItemViewModel(
            mode = fakeMode.copy(freeDeliveryThresholdAmount = null),
            androidResources = mock(),
        )
        assertThat(viemModel.shouldShowFreeDeliveryThresholdAmount).isFalse()
        assertThat(viemModel.isFree).isFalse()
    }

    @Test
    fun ensureIsFreeWhenDeliveryThresholdAmountIsNotnullAndNotEqualToZero() {
        val viemModel = DeliveryModeItemViewModel(
            mode = fakeMode.copy(freeDeliveryThresholdAmount = 7.7),
            androidResources = mock(),
        )
        assertThat(viemModel.isFree).isFalse()
        assertThat(viemModel.shouldShowFreeDeliveryThresholdAmount).isTrue()
    }

    @Test
    fun pictoShouldBeIcdriveWhenModeCodeIsRTPDV() {
        val viemModel = DeliveryModeItemViewModel(
            mode = fakeModePdv,
            androidResources = mock(),
        )
        assertThat(viemModel.picto).isEqualTo(R.drawable.ic_drive)
    }

    @Test
    fun pictoShouldBeIcModeDeLivraisonWhenModeCodeIsNotRTPDV() {
        val viemModel = DeliveryModeItemViewModel(
            mode = fakeMode,
            androidResources = mock(),
        )
        assertThat(viemModel.picto).isEqualTo(R.drawable.ic_mode_de_livraison)
    }

    @Test
    fun testShouldShowTotalDeliveryMinDays() {
        val viemModel = DeliveryModeItemViewModel(
            mode = fakeMode.copy(totalDeliveryMinDays = 4),
            androidResources = mock(),
        )

        assertThat(viemModel.shouldShowTotalDeliveryMinDays).isNotNull()
    }
}
