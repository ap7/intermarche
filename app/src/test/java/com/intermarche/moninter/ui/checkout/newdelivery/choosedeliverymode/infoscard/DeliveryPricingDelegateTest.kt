package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode.infoscard

import android.os.Build
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.checkout.deliveries.deliveryMethodFixture
import com.intermarche.moninter.domain.checkout.deliveries.deliveryTypeFixture
import com.intermarche.moninter.domain.store.delivery.DeliveryType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class DeliveryPricingDelegateTest {

    lateinit var delegate: DeliveryPricingDelegate

    private val baseDeliveryMethod = deliveryMethodFixture
        .deliveryTypeFixture(DeliveryType.DOMICILE)
        .copy(
            smallCartNormalPricing = 9.0,
            normalCartNormalPricing = 6.0,
            bigCartNormalPricing = 3.0,

            smallCartIncreasedPricing = 10.0,
            normalCartIncreasedPricing = 7.0,
            bigCartIncreasedPricing = 4.0,

            smallCartPromoPricing = 8.0,
            normalCartPromoPricing = 5.0,
            bigCartPromoPricing = 2.0,

            smallCartThreshold = 30,
            bigCartThreshold = 120,

            minAmount = 20.0,

            locationFees = 10.0,
            volumeFees = 20.0,
        )

    @Test
    fun should_show_one_line_when_all_free() {
        // Given
        val deliveryMethod = baseDeliveryMethod.copy(
            smallCartNormalPricing = 0.0,
            normalCartNormalPricing = 0.0,
            bigCartNormalPricing = 0.0,
            locationFees = 0.0,
            volumeFees = 0.0,
        )

        // When
        delegate = DeliveryPricingDelegate(deliveryMethod, null)
        delegate.buildDeliveryCostPricing()

        // Then
        assertEquals(
            DeliveryPricingDelegate.PriceByCartSize(
                price = 0.0,
                hasDeliveryCostsConditions = true,
                lowThreshold = 20.0,
                highThreshold = Double.MAX_VALUE,
            ),
            delegate.allFreePricing,
        )
        assertEquals(1, delegate.pricing.size)
    }

    @Test
    fun should_show_one_line_when_all_all_free() {
        // Given
        val deliveryMethod = baseDeliveryMethod.copy(
            smallCartNormalPricing = 0.0,
            normalCartNormalPricing = 0.0,
            bigCartNormalPricing = 0.0,

            smallCartIncreasedPricing = 0.0,
            normalCartIncreasedPricing = 0.0,
            bigCartIncreasedPricing = 0.0,

            smallCartPromoPricing = 0.0,
            normalCartPromoPricing = 0.0,
            bigCartPromoPricing = 0.0,

            locationFees = 0.0,
            volumeFees = 0.0,
        )

        // When
        delegate = DeliveryPricingDelegate(deliveryMethod, null)
        delegate.buildDeliveryCostPricing()

        // Then
        assertEquals(
            DeliveryPricingDelegate.PriceByCartSize(
                price = 0.0,
                hasDeliveryCostsConditions = true,
                lowThreshold = 20.0,
                highThreshold = Double.MAX_VALUE,
            ),
            delegate.allFreePricing,
        )
        assertEquals(1, delegate.pricing.size)
    }

    @Test
    fun should_show_1_lines() {
        val deliveryMethod = baseDeliveryMethod.copy(
            smallCartNormalPricing = 3.0,
            normalCartNormalPricing = 3.0,
            bigCartNormalPricing = 3.0,
        )

        // When
        delegate = DeliveryPricingDelegate(deliveryMethod, null)
        delegate.buildDeliveryCostPricing()

        // Then
        assertNull(delegate.allFreePricing)
        assertEquals(1, delegate.pricing.size)
        assertEquals(
            DeliveryPricingDelegate.PriceByCartSize(
                price = 3.0 + 10.0 + 20.0,
                hasDeliveryCostsConditions = true,
                lowThreshold = 20.0,
                highThreshold = Double.MAX_VALUE,
            ),
            delegate.pricing[0],
        )
    }

    @Test
    fun should_show_2_lines() {
        val deliveryMethod = baseDeliveryMethod
            .copy(
                smallCartNormalPricing = 9.0,
                normalCartNormalPricing = 3.0,
                bigCartNormalPricing = 3.0,
            )

        // When
        delegate = DeliveryPricingDelegate(deliveryMethod, null)
        delegate.buildDeliveryCostPricing()

        // Then
        assertNull(delegate.allFreePricing)
        assertEquals(2, delegate.pricing.size)
        assertEquals(
            DeliveryPricingDelegate.PriceByCartSize(
                price = 3.0 + 10.0 + 20.0,
                hasDeliveryCostsConditions = true,
                lowThreshold = 30.0,
                highThreshold = Double.MAX_VALUE,
            ),
            delegate.pricing[1],
        )
        assertEquals(
            DeliveryPricingDelegate.PriceByCartSize(
                price = 9.0 + 10.0 + 20.0,
                hasDeliveryCostsConditions = true,
                lowThreshold = 20.0,
                highThreshold = 30.0,
            ),
            delegate.pricing[0],
        )
    }

    @Test
    fun should_show_3_lines() {
        val deliveryMethod = baseDeliveryMethod

        // When
        delegate = DeliveryPricingDelegate(deliveryMethod, null)
        delegate.buildDeliveryCostPricing()

        // Then
        assertNull(delegate.allFreePricing)
        assertEquals(3, delegate.pricing.size)
        assertEquals(
            DeliveryPricingDelegate.PriceByCartSize(
                price = 3.0 + 10.0 + 20.0,
                hasDeliveryCostsConditions = true,
                lowThreshold = 120.0,
                highThreshold = Double.MAX_VALUE,
            ),
            delegate.pricing[2],
        )
        assertEquals(
            DeliveryPricingDelegate.PriceByCartSize(
                price = 6.0 + 10.0 + 20.0,
                hasDeliveryCostsConditions = true,
                lowThreshold = 30.0,
                highThreshold = 120.0,
            ),
            delegate.pricing[1],
        )
        assertEquals(
            DeliveryPricingDelegate.PriceByCartSize(
                price = 9.0 + 10.0 + 20.0,
                hasDeliveryCostsConditions = true,
                lowThreshold = 20.0,
                highThreshold = 30.0,
            ),
            delegate.pricing[0],
        )
    }

    @Test
    fun should_show_1st_offered_4_lines() {
        val deliveryMethod = baseDeliveryMethod

        // When
        delegate = DeliveryPricingDelegate(deliveryMethod, 140.0)
        delegate.buildDeliveryCostPricing()

        // Then
        assertNull(delegate.allFreePricing)
        assertEquals(4, delegate.pricing.size)
        assertEquals(
            DeliveryPricingDelegate.PriceByCartSize(
                price = 0.0,
                hasDeliveryCostsConditions = false,
                isFirstDeliveryOffered = true,
                lowThreshold = 140.0,
                highThreshold = Double.MAX_VALUE,
            ),
            delegate.pricing[3],
        )
        assertEquals(
            DeliveryPricingDelegate.PriceByCartSize(
                price = 3.0 + 10.0 + 20.0,
                hasDeliveryCostsConditions = true,
                lowThreshold = 120.0,
                highThreshold = 140.0,
            ),
            delegate.pricing[2],
        )
        assertEquals(
            DeliveryPricingDelegate.PriceByCartSize(
                price = 6.0 + 10.0 + 20.0,
                hasDeliveryCostsConditions = true,
                lowThreshold = 30.0,
                highThreshold = 120.0,
            ),
            delegate.pricing[1],
        )
        assertEquals(
            DeliveryPricingDelegate.PriceByCartSize(
                price = 9.0 + 10.0 + 20.0,
                hasDeliveryCostsConditions = true,
                lowThreshold = 20.0,
                highThreshold = 30.0,
            ),
            delegate.pricing[0],
        )
    }

    @Test
    fun should_show_1st_offered_3_lines() {
        val deliveryMethod = baseDeliveryMethod

        // When
        delegate = DeliveryPricingDelegate(deliveryMethod, 120.0)
        delegate.buildDeliveryCostPricing()

        // Then
        assertNull(delegate.allFreePricing)
        assertEquals(3, delegate.pricing.size)
        assertEquals(
            DeliveryPricingDelegate.PriceByCartSize(
                price = 0.0,
                hasDeliveryCostsConditions = false,
                isFirstDeliveryOffered = true,
                lowThreshold = 120.0,
                highThreshold = Double.MAX_VALUE,
            ),
            delegate.pricing[2],
        )
        assertEquals(
            DeliveryPricingDelegate.PriceByCartSize(
                price = 6.0 + 10.0 + 20.0,
                hasDeliveryCostsConditions = true,
                lowThreshold = 30.0,
                highThreshold = 120.0,
            ),
            delegate.pricing[1],
        )
        assertEquals(
            DeliveryPricingDelegate.PriceByCartSize(
                price = 9.0 + 10.0 + 20.0,
                hasDeliveryCostsConditions = true,
                lowThreshold = 20.0,
                highThreshold = 30.0,
            ),
            delegate.pricing[0],
        )
    }

    @Test
    fun should_show_1st_offered_one_line_when_all_free() {
        // Given
        val deliveryMethod = baseDeliveryMethod

        // When
        delegate = DeliveryPricingDelegate(deliveryMethod, 0.0)
        delegate.buildDeliveryCostPricing()

        // Then
        assertEquals(
            DeliveryPricingDelegate.PriceByCartSize(
                price = 0.0,
                hasDeliveryCostsConditions = false,
                isFirstDeliveryOffered = true,
                lowThreshold = 20.0,
                highThreshold = Double.MAX_VALUE,
            ),
            delegate.allFreePricing,
        )
        assertEquals(1, delegate.pricing.size)
    }

    @Test
    fun should_show_1_line_no_min_command_1_line_1st_delivery() {
        // Cas : rennes en prod : 1e livraison 2023-03-20

        // Given
        val deliveryMethod = baseDeliveryMethod.copy(
            smallCartThreshold = 80,
            bigCartThreshold = 180,
            smallCartNormalPricing = 9.0,
            normalCartNormalPricing	= 9.0,
            bigCartNormalPricing = 9.0,
            smallCartIncreasedPricing = 9.0,
            normalCartIncreasedPricing = 9.0,
            bigCartIncreasedPricing = 9.0,
            smallCartPromoPricing = 9.0,
            normalCartPromoPricing = 9.0,
            bigCartPromoPricing = 9.0,

            minAmount = 0.0,

            locationFees = 0.0,
            volumeFees = 0.0,
        )

        // When
        delegate = DeliveryPricingDelegate(deliveryMethod, 80.0)
        delegate.buildDeliveryCostPricing()

        // Then
        assertEquals(2, delegate.pricing.size)
        assertEquals(
            listOf(
                DeliveryPricingDelegate.PriceByCartSize(
                    price = 9.0,
                    hasDeliveryCostsConditions = true,
                    lowThreshold = 0.0,
                    highThreshold = 80.0,
                ),
                DeliveryPricingDelegate.PriceByCartSize(
                    price = 0.0,
                    hasDeliveryCostsConditions = false,
                    isFirstDeliveryOffered = true,
                    lowThreshold = 80.0,
                    highThreshold = Double.MAX_VALUE,
                ),
            ),
            delegate.pricing,
        )
    }
}
