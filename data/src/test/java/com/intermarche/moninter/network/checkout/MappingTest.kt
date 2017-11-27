package com.intermarche.moninter.network.checkout

import com.google.common.truth.Truth
import com.intermarche.moninter.data.network.checkout.toCheckoutMethods
import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.domain.store.Store
import org.junit.Before
import org.junit.Test

class MappingTest {

    private lateinit var data: Data

    @Before
    fun before() {
        data = Data()
    }

    @Test
    fun should_map_checkout_response_to_checkout_methods() {
        val checkoutMethods = data.json.responseCheckout.toCheckoutMethods()

        Truth.assertThat(checkoutMethods).isEqualTo(
                CheckoutMethods(isDiscountActive = true,
                                isLoyaltyActive = true,
                                deliveryMethods = mapOf(Store.AccessMode.DRIVE24 to data.domain.drive24Option,
                                                               Store.AccessMode.SHIPPING to data.domain.shippingOption))
        )
    }

    @Test
    fun should_map_checkout_response_to_empty_delivery_methods() {
        val checkoutMethods = data.json.responseCheckoutWithZeroDeleiveryOption.toCheckoutMethods()

        Truth.assertThat(checkoutMethods.deliveryMethods).isEmpty()
    }
}