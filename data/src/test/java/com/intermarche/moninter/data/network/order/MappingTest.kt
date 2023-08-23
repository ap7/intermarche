package com.intermarche.moninter.data.network.order

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrderPlaced.Status
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryType
import org.junit.Before
import org.junit.Test
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

class MappingTest {

    private lateinit var data: Data

    @Before
    fun before() {
        data = Data()
    }

    @Test
    fun should_map_response_to_orders() {
        val orders = data.domain.orders
        // when
        val mapped = data.json.response.toOrders()
        Truth.assertThat(mapped[0]).isEqualTo(orders[0])
        Truth.assertThat(mapped[1]).isEqualTo(orders[1])
        Truth.assertThat(mapped[2]).isEqualTo(orders[2])
    }

    @Test
    fun should_map_time_slot() {
        val timeSlotJson =
            OrdersPlacedResponse.OrderPlacedJson.TimeSlotJson("2017-03-06", "10:30", "12:30")

        Truth.assertThat(timeSlotJson.toTimeSlot()).isEqualTo(
            OrderPlaced.TimeSlot(
                ZonedDateTime.parse(
                    "2017-03-06T10:30:00+01:00",
                    DateTimeFormatter.ISO_OFFSET_DATE_TIME,
                ),
                ZonedDateTime.parse(
                    "2017-03-06T12:30:00+01:00",
                    DateTimeFormatter.ISO_OFFSET_DATE_TIME,
                ),
            ),
        )
    }

    @Test
    fun should_map_drive_access_mode_to_delivery_method() {
        Truth.assertThat(DeliveryType.DRIVE.toAccessMode()).isEqualTo(Store.AccessMode.DRIVE)
    }

    @Test
    fun should_map_drive_solo_access_mode_to_drive_method() {
        Truth.assertThat(DeliveryType.DRIVESOLO.toAccessMode()).isEqualTo(Store.AccessMode.DRIVE)
    }

    @Test
    fun should_map_drive_light_access_mode_to_drive_method() {
        Truth.assertThat(DeliveryType.DRIVELIGHT.toAccessMode()).isEqualTo(Store.AccessMode.DRIVE)
    }

    @Test
    fun should_map_drive24_access_mode_to_delivery_method() {
        Truth.assertThat(DeliveryType.DRIVE24.toAccessMode()).isEqualTo(Store.AccessMode.DRIVE24)
    }

    @Test
    fun should_map_pickup_access_mode_to_delivery_method() {
        Truth.assertThat(DeliveryType.DRIVEPIETON.toAccessMode()).isEqualTo(Store.AccessMode.PICKUP)
    }

    @Test
    fun should_map_delivery_access_mode_to_delivery_method() {
        Truth.assertThat(DeliveryType.DOMICILE.toAccessMode()).isEqualTo(Store.AccessMode.SHIPPING)
    }

    @Test
    fun should_map_terminal_payment_type() {
        Truth.assertThat("BORNE".toPaymentType()).isEqualTo(OrderPlaced.PaymentOption.Type.TERMINAL)
    }

    @Test
    fun should_map_online_payment_type() {
        Truth.assertThat("EN_LIGNE".toPaymentType())
            .isEqualTo(OrderPlaced.PaymentOption.Type.ONLINE)
    }

    @Test
    fun should_map_pickup_payment_type() {
        Truth.assertThat("RECEPTION".toPaymentType())
            .isEqualTo(OrderPlaced.PaymentOption.Type.PICKUP)
    }

    @Test
    fun should_map_delivery_payment_type() {
        Truth.assertThat("LIVRAISON".toPaymentType())
            .isEqualTo(OrderPlaced.PaymentOption.Type.DELIVERY)
    }

    @Test(expected = IllegalArgumentException::class)
    fun should_throw_exception_when_exotic_payment_type() {
        "YUXI".toPaymentType()
    }

    @Test(expected = IllegalArgumentException::class)
    fun should_throw_exception_when_empty_payment_type() {
        "".toPaymentType()
    }

    @Test(expected = IllegalArgumentException::class)
    fun should_throw_exception_when_null_payment_type() {
        null.toPaymentType()
    }

    @Test
    fun should_map_payment_methods() {
        Truth.assertThat("CB".toPaymentMethodOrNull())
            .isEqualTo(OrderPlaced.PaymentOption.Method.CARD)
        Truth.assertThat("CHEQUE".toPaymentMethodOrNull())
            .isEqualTo(OrderPlaced.PaymentOption.Method.CHECK)
        Truth.assertThat("AUCUN".toPaymentMethodOrNull())
            .isEqualTo(OrderPlaced.PaymentOption.Method.NONE)
        Truth.assertThat("BON_SOGEC".toPaymentMethodOrNull())
            .isEqualTo(OrderPlaced.PaymentOption.Method.BON_SOGEC)
        Truth.assertThat("BON_ACHAT".toPaymentMethodOrNull())
            .isEqualTo(OrderPlaced.PaymentOption.Method.BON_ACHAT)
        Truth.assertThat("FID".toPaymentMethodOrNull())
            .isEqualTo(OrderPlaced.PaymentOption.Method.FID)
        Truth.assertThat("BRI".toPaymentMethodOrNull())
            .isEqualTo(OrderPlaced.PaymentOption.Method.BRI)
        Truth.assertThat("CD_REDUCTION".toPaymentMethodOrNull())
            .isEqualTo(OrderPlaced.PaymentOption.Method.CD_REDUCTION)
        Truth.assertThat("E_VIREMENT".toPaymentMethodOrNull())
            .isEqualTo(OrderPlaced.PaymentOption.Method.E_VIREMENT)
    }

    @Test
    fun should_mapToNull_when_exotic_payment_method() {
        Truth.assertThat("YUXI".toPaymentMethodOrNull()).isNull()
    }

    @Test
    fun should_mapToNull_when_empty_payment_method() {
        Truth.assertThat("".toPaymentMethodOrNull()).isNull()
    }

    @Test
    fun should_throw_exception_when_null_payment_method() {
        Truth.assertThat(null?.toPaymentMethodOrNull()).isNull()
    }

    @Test
    fun should_map_pending_validation_order_status_to_delivery_method() {
        Truth.assertThat("ATTENTE_VALIDATION".toStatus()).isEqualTo(Status.PENDING_VALIDATION)
    }

    @Test
    fun should_map_confirmed_order_status_to_delivery_method() {
        Truth.assertThat("VALIDEE".toStatus()).isEqualTo(Status.CONFIRMED)
    }

    @Test
    fun should_map_in_preparation_order_status_to_delivery_method() {
        Truth.assertThat("EN_PREPARATION".toStatus()).isEqualTo(Status.IN_PREPARATION)
    }

    @Test
    fun should_map_ready_order_status_to_delivery_method() {
        Truth.assertThat("PREPAREE".toStatus()).isEqualTo(Status.READY)
    }

    @Test
    fun should_map_in_delivery_order_status_to_delivery_method() {
        Truth.assertThat("EN_LIVRAISON".toStatus()).isEqualTo(Status.IN_DELIVERY)
    }

    @Test
    fun should_map_delivered_order_status_to_delivery_method() {
        Truth.assertThat("LIVREE".toStatus()).isEqualTo(Status.DELIVERED)
    }

    @Test
    fun should_map_denied_order_status_to_delivery_method() {
        Truth.assertThat("REFUSEE".toStatus()).isEqualTo(Status.DENIED)
    }

    @Test
    fun should_map_canceled_order_status_to_delivery_method() {
        Truth.assertThat("ANNULEE".toStatus()).isEqualTo(Status.CANCELED)
    }

    @Test
    fun should_map_contact_store_order_status_to_delivery_method() {
        Truth.assertThat("CONTACT_MAGASIN".toStatus()).isEqualTo(Status.CONTACT_STORE)
    }

    @Test(expected = IllegalArgumentException::class)
    fun should_throw_exception_when_exotic_order_status() {
        "KEL".toStatus()
    }

    @Test(expected = IllegalArgumentException::class)
    fun should_throw_exception_when_empty_order_status() {
        "".toStatus()
    }

    @Test(expected = IllegalArgumentException::class)
    fun should_throw_exception_when_null_order_status() {
        null.toStatus()
    }
}
