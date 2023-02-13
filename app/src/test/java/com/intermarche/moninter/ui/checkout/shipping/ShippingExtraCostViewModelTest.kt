package com.intermarche.moninter.ui.checkout.shipping

import android.content.Context
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.checkout.deliveries.deliveryMethodFixture
import com.intermarche.moninter.domain.checkout.deliveries.housingExtraCostsFixture
import com.intermarche.moninter.domain.checkout.deliveries.volumeExtraCostsFixture
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ShippingExtraCostViewModelTest {
    private val resources = ApplicationProvider.getApplicationContext<Context>().resources

    private fun buildViewModel(
        hasLocationExtraCost: Boolean,
        hasVolumeExtraCost: Boolean,
        locationExtraCostAmount: Double = 0.0,
        floorType: Int = 0,
        volumeExtraCostAmount: Double = 0.0,
        volumeExtraCost: Int = 0
    ): ShippingExtraCostViewModel {
        return ShippingExtraCostViewModel(
            deliveryMethodFixture
                .volumeExtraCostsFixture(
                    hasVolumeExtraCost = hasVolumeExtraCost,
                    volumeExtraCostAmount = volumeExtraCostAmount,
                    volumeExtraCost = volumeExtraCost
                )
                .housingExtraCostsFixture(
                    hasLocationExtraCost = hasLocationExtraCost,
                    locationExtraCostAmount = locationExtraCostAmount,
                    floorType = floorType
                )
        )
    }

    @Test
    fun getLabel_one_criteria_when_no_extra_cost() {
        val viewModel = buildViewModel(
            hasLocationExtraCost = false,
            hasVolumeExtraCost = false
        )

        assertEquals(
            viewModel.getLabel(resources),
            """Les frais de livraison varieront en fonction du/des critère(s) suivant(s) :
• le prix établi par le livreur"""
        )
    }

    @Test
    fun getLabel_two_criteria_when_extra_cost_location() {
        val viewModel = buildViewModel(
            hasLocationExtraCost = true,
            locationExtraCostAmount = 2.0,
            floorType = 4,
            hasVolumeExtraCost = false
        )

        assertEquals(
            viewModel.getLabel(resources),
            """Les frais de livraison varieront en fonction du/des critère(s) suivant(s) :
• le nombre d’étages (plus de 4 étages = +2,00 €)
• le prix établi par le livreur"""
        )
    }

    @Test
    fun getLabel_two_criteria_when_extra_cost_volume() {
        val viewModel = buildViewModel(
            hasLocationExtraCost = false,
            hasVolumeExtraCost = true,
            volumeExtraCost = 10,
            volumeExtraCostAmount = 3.0
        )

        assertEquals(
            viewModel.getLabel(resources),
            """Les frais de livraison varieront en fonction du/des critère(s) suivant(s) :
• la quantité de liquides lourds (+3,00 € tous les 10 litres)
• le prix établi par le livreur"""
        )
    }

    @Test
    fun getLabel_three_criteria_when_extra_cost_both() {
        val viewModel = buildViewModel(
            hasLocationExtraCost = true,
            locationExtraCostAmount = 5.0,
            floorType = 3,
            hasVolumeExtraCost = true,
            volumeExtraCost = 20,
            volumeExtraCostAmount = 2.0
        )

        assertEquals(
            viewModel.getLabel(resources),
            """Les frais de livraison varieront en fonction du/des critère(s) suivant(s) :
• le nombre d’étages (plus de 3 étages = +5,00 €)
• la quantité de liquides lourds (+2,00 € tous les 20 litres)
• le prix établi par le livreur"""
        )
    }
}
