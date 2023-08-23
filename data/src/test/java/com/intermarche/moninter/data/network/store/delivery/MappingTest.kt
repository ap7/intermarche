package com.intermarche.moninter.data.network.store.delivery

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson
import com.intermarche.moninter.data.network.cart.toDate
import com.intermarche.moninter.data.network.checkout.Data
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.checkout.deliveries.deliveriesFixtures
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE24
import com.intermarche.moninter.domain.store.Store.AccessMode.PICKUP
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryType
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.given
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime

@RunWith(MockitoJUnitRunner.Silent::class)
@Suppress("LargeClass")
class MappingTest {
    private lateinit var data: Data

    @Mock
    lateinit var mockPref: SharedPreferences

    @Before
    fun before() {
        data = Data()
        FeatureFlippingLocal.init(mockPref)
    }

    @Test
    fun should_map_checkout_response_to_checkout_methods() {
        val checkoutMethods = data.json.responseCheckout.toCheckoutMethods()
        Truth.assertThat(checkoutMethods).isEqualTo(
            deliveriesFixtures.itmDeliveryMethods!!.let {
                it.copy(
                    cart = it.cart.copy(amount = 0.0),
                    isDiscountActive = true,
                    isLoyaltyActive = true,
                    deliveryMethods = mapOf(
                        DRIVE24 to data.domain.drive24Option,
                        SHIPPING to data.domain.shippingOption,
                    ),
                )
            },
        )
    }

    @Test
    fun should_map_checkout_response_with_all_methods_to_checkout_methods() {
        // Given
        val checkoutMethods = data.json.responseCheckout.copy(
            shipping = data.json.responseShipping,
            drive24 = data.json.responseDrive24,
            drive = data.json.responseDrive24,
            pickup = data.json.responseShipping,
        )
        val expected = deliveriesFixtures.itmDeliveryMethods!!.let {
            it.copy(
                cart = it.cart.copy(amount = 0.0),
                isDiscountActive = true,
                isLoyaltyActive = true,
                deliveryMethods = mapOf(
                    DRIVE24 to data.domain.drive24Option,
                    SHIPPING to data.domain.shippingOption,
                    DRIVE to data.domain.drive24Option.copy(accessMode = DRIVE),
                    PICKUP to data.domain.shippingOption.copy(accessMode = PICKUP),
                ),
            )
        }
        // Then
        Truth.assertThat(checkoutMethods.toCheckoutMethods()).isEqualTo(expected)
    }

    @Test
    fun should_map_checkout_response_to_empty_delivery_methods() {
        // when
        val checkoutMethods = data.json.responseCheckoutWithZeroDeleiveryOption.toCheckoutMethods()
        // then
        Truth.assertThat(checkoutMethods.deliveryMethods).isEmpty()
    }

    @Test
    fun should_map_checkout_response_with_null_values_to_methods() {
        // Given
        val response = data.json.responseCheckout.copy(
            isLoyaltyActive = null,
            isDiscountActive = null,
            shipping = null,
            drive = null,
            drive24 = null,
            pickup = null,
        )
        val expected = deliveriesFixtures.itmDeliveryMethods!!.let {
            it.copy(
                cart = it.cart.copy(amount = 0.0),
                isDiscountActive = false,
                isLoyaltyActive = false,
                deliveryMethods = mapOf(),
            )
        }
        // Then
        Truth.assertThat(response.toCheckoutMethods()).isEqualTo(expected)
    }

    @Test
    fun should_map_delivery_method_with_null_values() {
        // Given
        val json = DeliveryMethodJson(
            serviceStatus = null,
            deliveryType = DeliveryType.DRIVE24,
            volumeFees = null,
            locationFees = null,
            minAmount = 40.0,
            firstDeliveryMsg = null,
            smallCartThreshold = null,
            bigCartThreshold = null,
            smallCartNormalPricing = null,
            normalCartNormalPricing = null,
            bigCartNormalPricing = null,
            smallCartIncreasedPricing = null,
            normalCartIncreasedPricing = null,
            bigCartIncreasedPricing = null,
            smallCartPromoPricing = null,
            normalCartPromoPricing = null,
            bigCartPromoPricing = null,
            hasLocationExtraCost = null,
            locationExtraCostAmount = null,
            floorType = null,
            hasVolumeExtraCost = null,
            volumeExtraCostAmount = null,
            volumeExtraCost = null,
            daysList = null,
            paymentsList = null,
            exceptionalPaymentTypes = null,
            hasMobileParking = null,
            isMovingForThePlanet = false,
        )
        val expected = DeliveryMethod(
            accessMode = DRIVE24,
            deliveryType = DeliveryType.DRIVE24,
            serviceStatus = DeliveryMethod.ServiceStatus.TEMPORARILY_UNAVAILABLE,
            volumeFees = 0.0,
            locationFees = 0.0,
            minAmount = 40.0,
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
            hasLocationExtraCost = false,
            locationExtraCostAmount = 0.0,
            floorType = 0,
            hasVolumeExtraCost = false,
            volumeExtraCostAmount = 0.0,
            volumeExtraCost = 1,
            daysList = listOf(),
            days = emptyList(),
            paymentsList = listOf(),
            hasMobileParking = false,
            isMovingForThePlanet = false,
            shippingAddress = null,
            pickupAddress = null,
        )
        // Then
        Truth.assertThat(json.toDeliveryMethod(Store.AccessMode.DRIVE24, null)).isEqualTo(expected)
    }

    @Test
    fun should_map_day_with_null_values() {
        // Given
        val json = data.json.day1.copy(timeSlots = null)
        val expected = data.domain.day1.copy(timeSlots = listOf())
        // Then
        Truth.assertThat(json.toDay()).isEqualTo(expected)
    }

    @Test
    fun should_map_time_slot_available_status() {
        Truth.assertThat("DISPONIBLE".toSlotStatus())
            .isEqualTo(DeliveryMethod.TimeSlot.Status.AVAILABLE)
    }

    @Test
    fun should_map_time_slot_unavailable_status() {
        Truth.assertThat("INDISPONIBLE".toSlotStatus())
            .isEqualTo(DeliveryMethod.TimeSlot.Status.UNAVAILABLE)
    }

    @Test
    fun should_map_time_slot_full_status() {
        Truth.assertThat("COMPLET".toSlotStatus()).isEqualTo(DeliveryMethod.TimeSlot.Status.FULL)
    }

    @Test
    fun should_map_time_slot_holiday_status() {
        Truth.assertThat("FERIE".toSlotStatus()).isEqualTo(DeliveryMethod.TimeSlot.Status.HOLIDAY)
    }

    @Test
    fun should_map_time_slot_null_status_to_unavailable() {
        Truth.assertThat(null.toSlotStatus()).isEqualTo(DeliveryMethod.TimeSlot.Status.UNAVAILABLE)
    }

    @Test
    fun should_map_time_slot_exotic_status_to_unavailable() {
        Truth.assertThat("àCadoc".toSlotStatus())
            .isEqualTo(DeliveryMethod.TimeSlot.Status.UNAVAILABLE)
    }

    @Test
    fun should_map_time_slot_normal_type() {
        Truth.assertThat("NORMALE".toSlotType())
            .isEqualTo(DeliveryMethod.TimeSlot.PeriodType.NORMAL)
    }

    @Test
    fun should_map_time_slot_increased_type() {
        Truth.assertThat("MAJOREE".toSlotType())
            .isEqualTo(DeliveryMethod.TimeSlot.PeriodType.INCREASED)
    }

    @Test
    fun should_map_time_slot_promo_type() {
        Truth.assertThat("PROMO".toSlotType()).isEqualTo(DeliveryMethod.TimeSlot.PeriodType.PROMO)
    }

    @Test
    fun should_map_time_slot_null_type_to_normal() {
        Truth.assertThat(null.toSlotType()).isEqualTo(DeliveryMethod.TimeSlot.PeriodType.NORMAL)
    }

    @Test
    fun should_map_time_slot_exotic_type_to_normal() {
        Truth.assertThat("Caradoc".toSlotType())
            .isEqualTo(DeliveryMethod.TimeSlot.PeriodType.NORMAL)
    }

    @Test
    fun should_map_active_service_status() {
        Truth.assertThat("ACTIF".toServiceStatus()).isEqualTo(DeliveryMethod.ServiceStatus.ACTIVE)
    }

    @Test
    fun should_map_unavailable_service_status() {
        Truth.assertThat("TEMPORAIREMENT_INDISPO".toServiceStatus())
            .isEqualTo(DeliveryMethod.ServiceStatus.TEMPORARILY_UNAVAILABLE)
    }

    @Test
    fun should_map_is_not_served_service_status() {
        Truth.assertThat("NON_DESSERVI".toServiceStatus())
            .isEqualTo(DeliveryMethod.ServiceStatus.IS_NOT_SERVED)
    }

    @Test
    fun should_map_null_service_status() {
        Truth.assertThat(null.toServiceStatus())
            .isEqualTo(DeliveryMethod.ServiceStatus.TEMPORARILY_UNAVAILABLE)
    }

    @Test
    fun should_map_exotic_service_status() {
        Truth.assertThat("Caradoc".toServiceStatus())
            .isEqualTo(DeliveryMethod.ServiceStatus.TEMPORARILY_UNAVAILABLE)
    }

    @Test
    fun should_map_payment_options() {
        // Given
        val json = listOf(
            data.json.payment1,
            data.json.payment2,
            data.json.payment2.copy(paymentMethod = "CB"),
        )

        val expected = listOf(
            data.domain.payment,
            data.domain.payment.copy(
                type = DeliveryMethod.PaymentOption.Type.PICKUP,
                methods = listOf(
                    DeliveryMethod.PaymentOption.Method.CHECK,
                    DeliveryMethod.PaymentOption.Method.CARD,
                ),
                acceptedPaymentCards = null,
            ),
        )

        // Then
        assertEquals(expected, json.toPaymentOptions())
    }

    @Test
    fun should_map_payment_terminal_type() {
        Truth.assertThat("BORNE".toPaymentType())
            .isEqualTo(DeliveryMethod.PaymentOption.Type.TERMINAL)
    }

    @Test
    fun should_map_payment_online_type() {
        Truth.assertThat("EN_LIGNE".toPaymentType())
            .isEqualTo(DeliveryMethod.PaymentOption.Type.ONLINE)
    }

    @Test
    fun should_map_payment_pickup_type() {
        Truth.assertThat("RECEPTION".toPaymentType())
            .isEqualTo(DeliveryMethod.PaymentOption.Type.PICKUP)
    }

    @Test
    fun should_map_payment_delivery_type() {
        Truth.assertThat("LIVRAISON".toPaymentType())
            .isEqualTo(DeliveryMethod.PaymentOption.Type.DELIVERY)
    }

    @Test
    fun should_map_payment_null_type_to_online() {
        Truth.assertThat(null.toPaymentType()).isEqualTo(DeliveryMethod.PaymentOption.Type.ONLINE)
    }

    @Test
    fun should_map_payment_exotic_type_to_online() {
        Truth.assertThat("Caradoc".toPaymentType())
            .isEqualTo(DeliveryMethod.PaymentOption.Type.ONLINE)
    }

    @Test
    fun should_map_payment_card_method() {
        Truth.assertThat("CB".toPaymentMethod()).isEqualTo(DeliveryMethod.PaymentOption.Method.CARD)
    }

    @Test
    fun should_map_payment_check_method() {
        Truth.assertThat("CHEQUE".toPaymentMethod())
            .isEqualTo(DeliveryMethod.PaymentOption.Method.CHECK)
    }

    @Test
    fun should_map_payment_null_method_to_cb() {
        Truth.assertThat(null.toPaymentMethod()).isEqualTo(DeliveryMethod.PaymentOption.Method.CARD)
    }

    @Test
    fun should_map_payment_exotic_method_to_cb() {
        Truth.assertThat("Caradoc".toPaymentMethod())
            .isEqualTo(DeliveryMethod.PaymentOption.Method.CARD)
    }

    @Test
    fun should_map_null_start_time_slot_json_to_unavailable_status() {
        val date = LocalDate.of(2018, 1, 18)
        val timeSlotJson = DeliveryMethodJson.TimeSlotJson(
            start = null,
            end = "20:00",
            id = 1223,
            fees = 1.0,
            type = null,
            status = "DISPONIBLE",
            freeShipping = false,
        )

        Truth.assertThat(timeSlotJson.toTimeSlot(date).status)
            .isEqualTo(DeliveryMethod.TimeSlot.Status.UNAVAILABLE)
    }

    @Test
    fun should_map_null_end_time_slot_json_to_unavailable_status() {
        val date = LocalDate.of(2018, 1, 18)
        val timeSlotJson = DeliveryMethodJson.TimeSlotJson(
            start = "08:00",
            end = null,
            id = 1223,
            fees = 1.0,
            type = null,
            status = "DISPONIBLE",
            freeShipping = false,
        )

        Truth.assertThat(timeSlotJson.toTimeSlot(date).status)
            .isEqualTo(DeliveryMethod.TimeSlot.Status.UNAVAILABLE)
    }

    @Test
    fun should_map_null_time_slot_json_to_default_00_00_value() {
        val date = LocalDate.of(2018, 1, 18)
        val timeSlotJson = DeliveryMethodJson.TimeSlotJson(
            start = null,
            end = null,
            id = 1223,
            fees = 1.0,
            type = null,
            status = "DISPONIBLE",
            freeShipping = false,
        )

        Truth.assertThat(timeSlotJson.toTimeSlot(date).start)
            .isEqualTo(ZonedDateTime.of(date, LocalTime.of(0, 0), ZONE_ID_PARIS))
        Truth.assertThat(timeSlotJson.toTimeSlot(date).end)
            .isEqualTo(ZonedDateTime.of(date, LocalTime.of(0, 0), ZONE_ID_PARIS))
    }

    @Test
    fun should_map_time_slot_with_null_values() {
        // Given
        val date = LocalDate.of(2018, 1, 18)
        val timeSlotJson = DeliveryMethodJson.TimeSlotJson(
            start = null,
            end = null,
            id = 1223,
            fees = null,
            type = null,
            status = "DISPONIBLE",
            freeShipping = null,
        )
        val expected = DeliveryMethod.TimeSlot(
            start = ZonedDateTime.of(LocalDate.of(2018, 1, 18), LocalTime.of(0, 0), ZONE_ID_PARIS),
            end = ZonedDateTime.of(LocalDate.of(2018, 1, 18), LocalTime.of(0, 0), ZONE_ID_PARIS),
            id = 1223,
            fees = 0.0,
            minFees = null,
            serviceProviders = emptyList(),
            type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
            status = DeliveryMethod.TimeSlot.Status.UNAVAILABLE,
            freeShipping = false,
        )
        // Then
        Truth.assertThat(timeSlotJson.toTimeSlot(date)).isEqualTo(expected)
    }

    @Test
    fun should_map_deliveries_no_error() {
        // Given
        val json = null

        // When
        val obtained = json.toDeliveryMethodError(DRIVE)

        // Then
        assertNull(obtained)
    }

    @Test
    fun should_map_deliveries_volume_error() {
        // Given
        val json = SynchronizeCartResponseJson.ShoppingCartJson.MetaDataJson(
            invalid = SynchronizeCartResponseJson.ShoppingCartJson.CheckoutConflictsJson(
                volumeConflict = listOf(
                    SynchronizeCartResponseJson.ShoppingCartJson.VolumeConflict(
                        listOf(
                            SynchronizeCartResponseJson.ShoppingCartJson.DeliveryTypeAuthorizedVolume(
                                deliveryType = DeliveryType.DRIVE,
                                authorizedVolume = 60,
                            ),
                        ),
                    ),
                ),
            ),
            unsynchronized = null,
        )

        // When
        val obtained = json.toDeliveryMethodError(DRIVE)

        // Then
        assertEquals(DeliveryMethod.Error.VolumeConflict(60), obtained)
    }

    @Test
    fun should_map_deliveries_authorized_payment_type_error() {
        // Given
        val json = SynchronizeCartResponseJson.ShoppingCartJson.MetaDataJson(
            invalid = SynchronizeCartResponseJson.ShoppingCartJson.CheckoutConflictsJson(
                deliveryMethods = listOf(
                    SynchronizeCartResponseJson.ShoppingCartJson.InvalidDeliveryMethod(
                        items = null,
                        authorizedPaymentTypes = listOf("EN_LIGNE"),
                        deliveryMethod = "DRIVE",
                    ),
                    SynchronizeCartResponseJson.ShoppingCartJson.InvalidDeliveryMethod(
                        items = null,
                        authorizedPaymentTypes = listOf("EN_LIGNE"),
                        deliveryMethod = "DRIVE_24",
                    ),
                    SynchronizeCartResponseJson.ShoppingCartJson.InvalidDeliveryMethod(
                        items = null,
                        authorizedPaymentTypes = listOf("EN_LIGNE"),
                        deliveryMethod = "STORE_PICK_UP",
                    ),
                    SynchronizeCartResponseJson.ShoppingCartJson.InvalidDeliveryMethod(
                        items = null,
                        authorizedPaymentTypes = listOf("EN_LIGNE"),
                        deliveryMethod = "HOME_DELIVERY",
                    ),
                ),
            ),
            unsynchronized = null,
        )

        // When
        val obtainedDrive = json.toDeliveryMethodError(DRIVE)
        val obtainedDrive24 = json.toDeliveryMethodError(DRIVE24)
        val obtainedPickup = json.toDeliveryMethodError(PICKUP)
        val obtainedShipping = json.toDeliveryMethodError(SHIPPING)

        // Then
        val expected = DeliveryMethod.Error.AuthorizedPaymentTypes(
            listOf(DeliveryMethod.PaymentOption.Type.ONLINE),
        )

        assertEquals(expected, obtainedDrive)
        assertEquals(expected, obtainedDrive24)
        assertEquals(expected, obtainedPickup)
        assertEquals(expected, obtainedShipping)
    }

    private val product = com.intermarche.moninter.data.network.product.Data().domain.puProduct
    private val cartItem = ShoppingCart.Item(
        product,
        12,
        product.isSubstitutable,
        true,
    )

    private val dateTime = ZonedDateTime.of(
        2017,
        3,
        17,
        8,
        42,
        23,
        0,
        ZONE_ID_PARIS,
    )

    private val expectedDateTimeStr = "2017-03-17T08:42:23+01:00"

    @Test
    fun should_convert_date_to_json() {
        Truth.assertThat(dateTime.toJson()).isEqualTo(expectedDateTimeStr)
    }

    @Test
    fun should_map_valorization_success_ff_on() {
        given(mockPref.getBoolean(FeatureFlippingConfig.getAdvantagesCartId(), false))
            .willReturn(
                true,
            )
        // Given
        val response = StoreDeliveryJson.ShoppingCartJson(
            lastSynchronizedDate = "2017-08-31T15:00:53+01:00".toDate(),
            products = emptyList(),
            valorization = StoreDeliveryJson.ShoppingCartJson.ValorizationJson(
                totalDiscount = 2.02,
                totalDiscountStatus = "SUCCESS",
                totalLoyaltyCardBenefit = 1.01,
                totalLoyaltyCardBenefitStatus = "SUCCESS",
                collectors = emptyList(),
            ),
            acceptsSubstitution = true,
            totalPrice = 7.43,
            animations = emptyList(),
            metaData = null,
            detailPaniers = null,
        )
        val expected = SynchronizedItems.FilledSynchronizedItems(
            lastSynchronizedDateTime = ZonedDateTime.of(
                2017,
                8,
                31,
                15,
                0,
                53,
                0,
                ZoneId.of("+01:00"),
            ),
            items = ArrayList(),
            totalLoyaltyCardBenefit = 1.01,
            totalDiscount = 2.02,
            acceptsSubstitution = true,
            amount = 7.43,
            itemsCount = 0,
            animations = emptyList(),
            lotProductsList = emptyList(),
        )
        // When
        val synchronizedItems = response.toSynchronizedItems()
        // Then
        Truth.assertThat(synchronizedItems).isEqualTo(expected)
    }

    @Test
    fun should_map_valorization_success_ff_off() {
        given(mockPref.getBoolean(FeatureFlippingConfig.getAdvantagesCartId(), false))
            .willReturn(
                false,
            )
        // Given
        val response = StoreDeliveryJson.ShoppingCartJson(
            lastSynchronizedDate = "2017-08-31T15:00:53+01:00".toDate(),
            products = emptyList(),
            valorization = StoreDeliveryJson.ShoppingCartJson.ValorizationJson(
                totalDiscount = 2.02,
                totalDiscountStatus = "SUCCESS",
                totalLoyaltyCardBenefit = 1.01,
                totalLoyaltyCardBenefitStatus = "SUCCESS",
                collectors = emptyList(),
            ),
            acceptsSubstitution = true,
            totalPrice = 7.43,
            animations = emptyList(),
            metaData = null,
            detailPaniers = null,
        )
        val expected = SynchronizedItems.FilledSynchronizedItems(
            lastSynchronizedDateTime = ZonedDateTime.of(
                2017,
                8,
                31,
                15,
                0,
                53,
                0,
                ZoneId.of("+01:00"),
            ),
            items = ArrayList(),
            totalLoyaltyCardBenefit = 1.01,
            totalDiscount = null,
            acceptsSubstitution = true,
            amount = 7.43,
            itemsCount = 0,
            animations = emptyList(),
            lotProductsList = emptyList(),
        )
        // When
        val synchronizedItems = response.toSynchronizedItems()
        // Then
        Truth.assertThat(synchronizedItems).isEqualTo(expected)
    }

    @Test
    fun should_map_json_price_when_it_exists_inside_response() {
        // Given
        val response = StoreDeliveryJson.ShoppingCartJson(
            lastSynchronizedDate = "2017-08-31T15:00:53+01:00".toDate(),
            products = listOf(
                com.intermarche.moninter.data.network.cart.Data.Json().responseCartItem1.copy(price = 12.5),
            ),
            valorization = null,
            acceptsSubstitution = true,
            totalPrice = 7.43,
            animations = emptyList(),
            metaData = null,
            detailPaniers = null,
        )

        // When
        val synchronizedItems = response.toSynchronizedItems()

        // Then
        Truth.assertThat(synchronizedItems)
            .isInstanceOf(SynchronizedItems.FilledSynchronizedItems::class.java)
        Truth.assertThat((synchronizedItems).items[0].price).isEqualTo(12.5)
    }

    @Test
    fun should_map_default_computation_when_product_price_does_not_exist_inside_response() {
        // Given
        val response = StoreDeliveryJson.ShoppingCartJson(
            lastSynchronizedDate = "2017-08-31T15:00:53+01:00".toDate(),
            products = listOf(
                com.intermarche.moninter.data.network.cart.Data.Json().responseCartItem1.let {
                    it.copy(price = null, product = it.product.copy(price = 3.6), quantity = 2)
                },
            ),
            valorization = null,
            acceptsSubstitution = true,
            totalPrice = 7.19,
            animations = emptyList(),
            metaData = null,
            detailPaniers = null,
        )

        // When
        val synchronizedItems = response.toSynchronizedItems()

        // Then
        Truth.assertThat(synchronizedItems)
            .isInstanceOf(SynchronizedItems.FilledSynchronizedItems::class.java)
        Truth.assertThat((synchronizedItems).items[0].price).isEqualTo(7.2)
    }

    @Test
    fun should_map_valorization_fail() {
        // Given
        val response = StoreDeliveryJson.ShoppingCartJson(
            lastSynchronizedDate = "2017-08-31T15:00:53+01:00".toDate(),
            products = emptyList(),
            valorization = StoreDeliveryJson.ShoppingCartJson.ValorizationJson(
                totalDiscount = 2.02,
                totalDiscountStatus = "FAIL",
                totalLoyaltyCardBenefit = 1.01,
                totalLoyaltyCardBenefitStatus = "FAIL",
                collectors = emptyList(),
            ),
            acceptsSubstitution = true,
            totalPrice = 7.43,
            animations = null,
            metaData = null,
            detailPaniers = null,
        )
        val expected = SynchronizedItems.FilledSynchronizedItems(
            lastSynchronizedDateTime = ZonedDateTime.of(
                2017,
                8,
                31,
                15,
                0,
                53,
                0,
                ZoneId.of("+01:00"),
            ),
            items = ArrayList(),
            totalLoyaltyCardBenefit = null,
            totalDiscount = null,
            acceptsSubstitution = true,
            amount = 7.43,
            itemsCount = 0,
            animations = null,
            lotProductsList = emptyList(),
        )
        // When
        val synchronizedItems = response.toSynchronizedItems()
        // Then
        assertEquals(expected, synchronizedItems)
    }
}
