package com.intermarche.moninter.ui.checkout.shipping

import android.content.Context
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryType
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

        val deliveryMethod = DeliveryMethod(
            hasLocationExtraCost = hasLocationExtraCost,
            locationExtraCostAmount = locationExtraCostAmount,
            floorType = floorType,
            hasVolumeExtraCost = hasVolumeExtraCost,
            volumeExtraCostAmount = volumeExtraCostAmount,
            volumeExtraCost = volumeExtraCost,

            accessMode = Store.AccessMode.SHIPPING,

            // Dummy values.
            deliveryType = DeliveryType.DRIVELIGHT,
            serviceStatus = DeliveryMethod.ServiceStatus.ACTIVE,
            volumeFees = 0.0,
            locationFees = 0.0,
            minAmount = 0.0,
            maxVolume = null,
            firstDeliveryMsg = null,
            smallCartThreshold = 0,
            bigCartThreshold = 0,
            smallCartNormalPricing = 0.0,
            normalCartNormalPricing = 0.0,
            bigCartNormalPricing = 0.0,
            smallCartIncreasedPricing = 0.0,
            normalCartIncreasedPricing = 0.0,
            bigCartIncreasedPricing = 0.0,
            smallCartPromoPricing = 0.0,
            normalCartPromoPricing = 0.0,
            bigCartPromoPricing = 0.0,
            daysList = listOf(),
            paymentsList = listOf(),
            hasMobileParking = false,
            serviceProvidersMetaData = null,
            isMovingForThePlanet = false
        )

        return ShippingExtraCostViewModel(deliveryMethod)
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
