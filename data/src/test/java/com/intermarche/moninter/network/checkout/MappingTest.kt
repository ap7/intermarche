package com.intermarche.moninter.network.checkout

import com.google.common.truth.Truth
import com.intermarche.moninter.data.network.checkout.toCheckoutMethods
import com.intermarche.moninter.data.network.checkout.toSlotStatus
import com.intermarche.moninter.data.network.checkout.toSlotType
import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.domain.checkout.DeliveryMethod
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
        //when
        val checkoutMethods = data.json.responseCheckoutWithZeroDeleiveryOption.toCheckoutMethods()
        //then
        Truth.assertThat(checkoutMethods.deliveryMethods).isEmpty()
    }

    @Test
    fun should_map_time_slot_available_status() {
        Truth.assertThat("Disponible".toSlotStatus()).isEqualTo(DeliveryMethod.TimeSlotStatus.AVAILABLE)
    }

    @Test
    fun should_map_time_slot_unavailable_status() {
        Truth.assertThat("Indisponible".toSlotStatus()).isEqualTo(DeliveryMethod.TimeSlotStatus.UNAVAILABLE)
    }

    @Test
    fun should_map_time_slot_full_status() {
        Truth.assertThat("Complet".toSlotStatus()).isEqualTo(DeliveryMethod.TimeSlotStatus.FULL)
    }

    @Test
    fun should_map_time_slot_holiday_status() {
        Truth.assertThat("Ferie".toSlotStatus()).isEqualTo(DeliveryMethod.TimeSlotStatus.HOLIDAY)
    }

    @Test
    fun should_map_time_slot_null_status_to_unavailable() {
        Truth.assertThat(null.toSlotStatus()).isEqualTo(DeliveryMethod.TimeSlotStatus.UNAVAILABLE)
    }

    @Test
    fun should_map_time_slot_exotic_status_to_unavailable() {
        Truth.assertThat("àCadoc".toSlotStatus()).isEqualTo(DeliveryMethod.TimeSlotStatus.UNAVAILABLE)
    }

    @Test
    fun should_map_time_slot_normal_type() {
        Truth.assertThat("PeriodeNormale".toSlotType()).isEqualTo(DeliveryMethod.TimeSlotPeriodType.NORMAL)
    }

    @Test
    fun should_map_time_slot_increased_type() {
        Truth.assertThat("PeriodeMajoree".toSlotType()).isEqualTo(DeliveryMethod.TimeSlotPeriodType.INCREASED)
    }

    @Test
    fun should_map_time_slot_promo_type() {
        Truth.assertThat("PeriodePromo".toSlotType()).isEqualTo(DeliveryMethod.TimeSlotPeriodType.PROMO)
    }

    @Test
    fun should_map_time_slot_null_type_to_normal() {
        Truth.assertThat(null.toSlotType()).isEqualTo(DeliveryMethod.TimeSlotPeriodType.NORMAL)
    }

    @Test
    fun should_map_time_slot_exotic_type_to_normal() {
        Truth.assertThat("Caradoc".toSlotType()).isEqualTo(DeliveryMethod.TimeSlotPeriodType.NORMAL)
    }

}