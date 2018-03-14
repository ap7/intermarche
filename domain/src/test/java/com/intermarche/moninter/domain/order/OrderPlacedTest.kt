package com.intermarche.moninter.domain.order

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.order.OrderPlaced.PaymentOption
import com.intermarche.moninter.domain.order.OrderPlaced.PaymentOption.Method
import com.intermarche.moninter.domain.order.OrderPlaced.PaymentOption.Type
import com.intermarche.moninter.domain.order.OrderPlaced.Status
import com.intermarche.moninter.domain.order.OrderPlaced.TimeSlot
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import org.junit.Before
import org.junit.Test
import org.mockito.MockitoAnnotations
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Currency

class OrderPlacedTest {

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
    }

    @Test
    fun should_nearest_order_be_one_with_nearest_pickup_date() {
        val start1 = ZonedDateTime.of(LocalDateTime.of(2017, 3, 1, 9, 30), ZONE_ID_PARIS)
        val start2 = ZonedDateTime.of(LocalDateTime.of(2017, 3, 1, 10, 30), ZONE_ID_PARIS)
        val start3 = ZonedDateTime.of(LocalDateTime.of(2017, 3, 1, 14, 30), ZONE_ID_PARIS)

        val order1 = orderPlaced.copy(pickupTimeSlot = orderPlaced.pickupTimeSlot.copy(start = start1))

        val order2 = orderPlaced.copy(pickupTimeSlot = orderPlaced.pickupTimeSlot.copy(start = start2))

        val order3 = orderPlaced.copy(pickupTimeSlot = orderPlaced.pickupTimeSlot.copy(start = start3))

        val orders = listOf<OrderPlaced>(order3, order2, order1)

        Truth.assertThat(orders.nearestPickupTimeOrder()).isEqualTo(order1)
    }

    @Test
    fun should_nearest_order_be_most_recently_created_when_same_time_slot() {
        val startDateTimeForTwoOrders = ZonedDateTime.of(LocalDateTime.of(2017, 3, 4, 10, 30), ZONE_ID_PARIS)
        val start2 = ZonedDateTime.of(LocalDateTime.of(2017, 3, 4, 11, 30), ZONE_ID_PARIS)


        val creationDate1 = ZonedDateTime.of(LocalDateTime.of(2017, 3, 1, 9, 30), ZONE_ID_PARIS)
        val creationDate2 = ZonedDateTime.of(LocalDateTime.of(2017, 3, 1, 11, 30), ZONE_ID_PARIS)
        val creationDate3 = ZonedDateTime.of(LocalDateTime.of(2017, 3, 1, 17, 30), ZONE_ID_PARIS)

        val order1 = orderPlaced.copy(creationDateTime = creationDate1, pickupTimeSlot = orderPlaced.pickupTimeSlot.copy(start = startDateTimeForTwoOrders))

        val order2 = orderPlaced.copy(creationDateTime = creationDate2, pickupTimeSlot = orderPlaced.pickupTimeSlot.copy(start = start2))

        val order3 = orderPlaced.copy(creationDateTime = creationDate3, pickupTimeSlot = orderPlaced.pickupTimeSlot.copy(start = startDateTimeForTwoOrders))

        val orders = listOf<OrderPlaced>(order1, order2, order3)

        Truth.assertThat(orders.nearestPickupTimeOrder()).isEqualTo(order3)
    }

    @Test
    fun should_nearest_pickup_time_order_be_null_when_orders_empty() {
        Truth.assertThat(listOf<OrderPlaced>().nearestPickupTimeOrder()).isNull()
    }

    @Test
    fun should_delegate_pickup_time_order() {
        val start = ZonedDateTime.parse("2017-03-04T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME)
        val order = orderPlaced.copy(pickupTimeSlot = orderPlaced.pickupTimeSlot.copy(start = start))
        Truth.assertThat(order.pickupDateTime).isEqualTo(start)
    }

    @Test
    fun should_zoned_date_time_parsing_method_not_affect_time_slot_equals_result() {
        //given
        val startDateWithOffset = ZonedDateTime.parse("2017-01-01T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME)
        val endDateWithOffset = ZonedDateTime.parse("2017-01-01T12:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME)

        val startDateWithZoneId = ZonedDateTime.of(LocalDateTime.of(2017, 1, 1, 10, 30), ZONE_ID_PARIS)
        val endDateWithZoneId = ZonedDateTime.of(LocalDateTime.of(2017, 1, 1, 12, 30), ZONE_ID_PARIS)

        val timeSlotWithOffset = TimeSlot(startDateWithOffset, endDateWithOffset)
        val timeSlotWithZoneId = TimeSlot(startDateWithZoneId, endDateWithZoneId)
        //when
        val isTimeSlotEqual = timeSlotWithOffset.equals(timeSlotWithZoneId)

        //then
        Truth.assertThat(startDateWithOffset != startDateWithZoneId).isTrue()
        Truth.assertThat(endDateWithOffset != endDateWithZoneId).isTrue()
        Truth.assertThat(isTimeSlotEqual).isTrue()
    }

    @Test
    fun should_time_slot_equals_return_true_when_compared_with_itself() {
        //given
        val startDate = ZonedDateTime.of(LocalDateTime.of(2017, 1, 1, 10, 30), ZONE_ID_PARIS)
        val endDate = ZonedDateTime.of(LocalDateTime.of(2017, 1, 1, 12, 30), ZONE_ID_PARIS)

        val timeSlot = TimeSlot(startDate, endDate)

        //when
        val isEqual = timeSlot.equals(timeSlot)

        //then
        Truth.assertThat(isEqual).isTrue()
    }

    @Test
    fun should_time_slot_equals_return_true_when_same_start_and_end_time() {
        //given
        val startDate = ZonedDateTime.of(LocalDateTime.of(2017, 1, 1, 10, 30), ZONE_ID_PARIS)
        val endDate = ZonedDateTime.of(LocalDateTime.of(2017, 1, 1, 12, 30), ZONE_ID_PARIS)

        val timeSlot = TimeSlot(startDate, endDate)
        val otherTimeSlot = TimeSlot(startDate, endDate)

        //when
        val isEqual = timeSlot.equals(otherTimeSlot)

        //then
        Truth.assertThat(isEqual).isTrue()
    }

    @Test
    fun should_time_slot_equals_return_false_when_compared_with_object_of_other_class() {
        //given
        val startDate = ZonedDateTime.of(LocalDateTime.of(2017, 1, 1, 10, 30), ZONE_ID_PARIS)
        val endDate = ZonedDateTime.of(LocalDateTime.of(2017, 1, 1, 12, 30), ZONE_ID_PARIS)

        val timeSlot = TimeSlot(startDate, endDate)

        data class MockType(val type: Int)

        //when
        val isEqual = timeSlot.equals(MockType(5))

        //then
        Truth.assertThat(isEqual).isFalse()
    }

    @Test
    fun should_time_slot_equals_return_false_when_compared_with_null_object() {
        //given
        val startDate = ZonedDateTime.of(LocalDateTime.of(2017, 1, 1, 10, 30), ZONE_ID_PARIS)
        val endDate = ZonedDateTime.of(LocalDateTime.of(2017, 1, 1, 12, 30), ZONE_ID_PARIS)

        val timeSlot = TimeSlot(startDate, endDate)

        //when
        val isEqual = timeSlot.equals(null)

        //then
        Truth.assertThat(isEqual).isFalse()
    }

    @Test
    fun should_time_slot_equals_return_false_when_start_date_different() {
        //given
        val startDate = ZonedDateTime.of(LocalDateTime.of(2017, 1, 1, 10, 30), ZONE_ID_PARIS)
        val endDate = ZonedDateTime.of(LocalDateTime.of(2017, 1, 1, 12, 30), ZONE_ID_PARIS)

        val otherStartDate = ZonedDateTime.of(LocalDateTime.of(2017, 1, 1, 10, 0), ZONE_ID_PARIS)

        val timeSlot = TimeSlot(startDate, endDate)
        val otherTimeSlot = TimeSlot(otherStartDate, endDate)

        //when
        val isEqual = timeSlot.equals(otherTimeSlot)

        //then
        Truth.assertThat(isEqual).isFalse()
    }

    @Test
    fun should_time_slot_equals_return_false_when_end_date_different() {
        //given
        val startDate = ZonedDateTime.of(LocalDateTime.of(2017, 1, 1, 10, 30), ZONE_ID_PARIS)
        val endDate = ZonedDateTime.of(LocalDateTime.of(2017, 1, 1, 12, 30), ZONE_ID_PARIS)

        val otherEndDate = ZonedDateTime.of(LocalDateTime.of(2017, 1, 1, 12, 0), ZONE_ID_PARIS)

        val timeSlot = TimeSlot(startDate, endDate)
        val otherTimeSlot = TimeSlot(startDate, otherEndDate)

        //when
        val isEqual = timeSlot.equals(otherTimeSlot)

        //then
        Truth.assertThat(isEqual).isFalse()
    }

    @Test
    fun should_time_slot_equals_return_false_when_different_start_and_end_date() {
        //given
        val startDate = ZonedDateTime.of(LocalDateTime.of(2017, 1, 1, 10, 30), ZONE_ID_PARIS)
        val endDate = ZonedDateTime.of(LocalDateTime.of(2017, 1, 1, 12, 30), ZONE_ID_PARIS)

        val otherStartDate = ZonedDateTime.of(LocalDateTime.of(2017, 1, 1, 10, 0), ZONE_ID_PARIS)
        val otherEndDate = ZonedDateTime.of(LocalDateTime.of(2017, 1, 1, 12, 0), ZONE_ID_PARIS)

        val timeSlot = TimeSlot(startDate, endDate)
        val otherTimeSlot = TimeSlot(otherStartDate, otherEndDate)

        //when
        val isEqual = timeSlot.equals(otherTimeSlot)

        //then
        Truth.assertThat(isEqual).isFalse()
    }

    @Test
    fun should_suffix_store_name_with_intermarche() {
        //given
        val order = orderPlaced.copy(storeName = "a_store_name")
        //then
        Truth.assertThat(order.storeLabel).isEqualTo("Intermarché a_store_name")
    }

    @Test
    fun should_order_be_inactive_for_canceled_order_status() {
        val order = orderPlaced.copy(status = OrderPlaced.Status.CANCELED)

        Truth.assertThat(order.isActive).isFalse()
    }

    @Test
    fun should_order_be_inactive_for_denied_order_status() {
        val order = orderPlaced.copy(status = OrderPlaced.Status.DENIED)

        Truth.assertThat(order.isActive).isFalse()
    }

    @Test
    fun should_order_be_inactive_for_delivered_order_status() {
        val order = orderPlaced.copy(status = OrderPlaced.Status.DELIVERED)

        Truth.assertThat(order.isActive).isFalse()
    }

    @Test
    fun should_order_be_active_for_pending_validation_order_status() {
        val order = orderPlaced.copy(status = OrderPlaced.Status.PENDING_VALIDATION)

        Truth.assertThat(order.isActive).isTrue()
    }

    @Test
    fun should_order_be_active_for_confirmed_order_status() {
        val order = orderPlaced.copy(status = OrderPlaced.Status.CONFIRMED)

        Truth.assertThat(order.isActive).isTrue()
    }

    @Test
    fun should_order_be_active_for_in_preparation_order_status() {
        val order = orderPlaced.copy(status = OrderPlaced.Status.IN_PREPARATION)

        Truth.assertThat(order.isActive).isTrue()
    }

    @Test
    fun should_order_be_active_for_ready_order_status() {
        val order = orderPlaced.copy(status = OrderPlaced.Status.READY)

        Truth.assertThat(order.isActive).isTrue()
    }

    @Test
    fun should_order_be_active_for_in_delivery_order_status() {
        val order = orderPlaced.copy(status = OrderPlaced.Status.IN_DELIVERY)

        Truth.assertThat(order.isActive).isTrue()
    }

    @Test
    fun should_order_be_active_for_contact_store_order_status() {
        val order = orderPlaced.copy(status = OrderPlaced.Status.CONTACT_STORE)

        Truth.assertThat(order.isActive).isTrue()
    }
    

    private val orderPlaced = OrderPlaced(
            orderNumber = "orderNumber",
            storeName = "a_store_name",
            deliveryMethod = Store.AccessMode.DRIVE,
            status = Status.CONFIRMED,
            creationDateTime = ZonedDateTime.of(LocalDateTime.of(2017, 3, 1, 9, 30), ZONE_ID_PARIS),
            itemCount = 3,
            pickupTimeSlot = TimeSlot(ZonedDateTime.of(LocalDateTime.of(2017, 3, 4, 10, 30), ZONE_ID_PARIS),
                                      ZonedDateTime.of(LocalDateTime.of(2017, 3, 4, 12, 30), ZONE_ID_PARIS)),
            deliveryDateTime = null,
            paymentOption = PaymentOption(Method.CARD, Type.TERMINAL),
            totalPayable = 35.5,
            isCancelable = false,
            items = listOf(),
            currency = Currency.getInstance("EUR"))

}