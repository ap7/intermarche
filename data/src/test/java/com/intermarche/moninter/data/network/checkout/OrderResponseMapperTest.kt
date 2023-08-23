package com.intermarche.moninter.data.network.checkout

import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
import org.junit.Assert.assertEquals
import org.junit.Test

class OrderResponseMapperTest {

    private val orderJson = OfflineOrderResponseJson.OrderJson(
        id = null,
        backOfficeOrderId = null,
        amount = null,
        paidAmount = null,
        catalog = null,
        seller = SynchronizeCartResponseJson.ShoppingCartJson.CartSellerJson(
            id = ITM_SELLER_ID,
            name = ITM_SELLER_NAME,
        ),
        status = null,
        itemsNumber = null,
        deliveryType = null,
        totalBriAmount = null,
        discountCodeAmount = null,
        voucherAmount = null,
        usedLoyaltyAmount = null,
        leadTimeToShip = null,
        deliveryTime = null,
        totalDeliveryTime = null,
        selectedShippingType = null,
        selectedShippingName = null,
        selectedShippingPrice = null,
        smsInfos = null,
        valuations = null,
        deliveryDate = null,
        luckyCartUrl = null,
        luckyCartImage = null,
        carrierLabel = null,
        deliveryCost = null,
        volumeExtraCost = null,
        housingExtraCost = null,
        shippingAddress = null,
    )

    @Test
    fun should_substract_cashback_from_paid_amount() {
        // Given
        val json = orderJson.copy(
            usedLoyaltyAmount = 2.0,
            paidAmount = 10.0,
        )

        // When
        val order = json.toOrder()

        // Then
        assertEquals(8.0, order.paidAmount, 0.001)
    }

    @Test
    fun should_substract_all_itm_delivery_costs_from_amount() {
        // Given
        val json = orderJson.copy(
            amount = 20.0,
            deliveryCost = 1.0,
            volumeExtraCost = 1.0,
            housingExtraCost = 1.0,
        )

        // When
        val order = json.toOrder()

        // Then
        assertEquals(17.0, order.amount, 0.001)
    }

    @Test
    fun should_substract_mkp_delivery_costs_from_amount() {
        // Given
        val json = orderJson.copy(
            amount = 20.0,
            selectedShippingPrice = 1.0,
        )

        // When
        val order = json.toOrder()

        // Then
        assertEquals(19.0, order.amount, 0.001)
    }

    @Test
    fun should_not_add_totalBriAmount_to_amount() {
        // Given
        val json = orderJson.copy(
            amount = 20.0,
            totalBriAmount = 2.0,
            valuations = SynchronizeCartResponseJson.ShoppingCartJson.ValorizationJson(
                totalDiscount = 2.0,
                totalLoyaltyCardBenefit = 0.0,
                discountStatus = null,
                loyaltyStatus = null,
                collectors = null,
            ),
        )

        // When
        val order = json.toOrder()

        // Then
        assertEquals(20.0, order.amount, 0.001)
    }

    @Test
    fun should_add_mkp_bri_to_amount() {
        // Given
        val json = orderJson.copy(
            amount = 20.0,
            totalBriAmount = null,
            valuations = SynchronizeCartResponseJson.ShoppingCartJson.ValorizationJson(
                totalDiscount = 2.0,
                totalLoyaltyCardBenefit = 0.0,
                discountStatus = null,
                loyaltyStatus = null,
                collectors = null,
            ),
        )

        // When
        val order = json.toOrder()

        // Then
        assertEquals(22.0, order.amount, 0.001)
    }
}
