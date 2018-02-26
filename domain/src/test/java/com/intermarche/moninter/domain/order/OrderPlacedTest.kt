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
        val start1 = ZonedDateTime.parse("2017-01-01T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME)
        val start2 = ZonedDateTime.parse("2017-01-01T14:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME)
        val start3 = ZonedDateTime.parse("2017-01-01T16:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME)

        val order1 = createOrder(start1, start1)

        val order2 = createOrder(start2, start2)

        val order3 = createOrder(start3, start3)

        val orders = listOf<OrderPlaced>(order3, order2, order1)

        Truth.assertThat(orders.nearestPickupTimeOrder()).isEqualTo(order1)
    }

    @Test
    fun should_nearest_order_be_most_recently_created_when_same_time_slot() {
        val start1 = ZonedDateTime.parse("2017-03-04T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME)
        val start2 = ZonedDateTime.parse("2017-03-04T11:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME)

        val creationDate1 = ZonedDateTime.parse("2017-03-01T09:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME)
        val creationDate2 = ZonedDateTime.parse("2017-03-01T11:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME)
        val creationDate3 = ZonedDateTime.parse("2017-03-01T17:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME)

        val order1 = createOrder(creationDate1, start1)

        val order2 = createOrder(creationDate2, start2)

        val order3 = createOrder(creationDate3, start1)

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
        val order = createOrder(start, start)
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
        val isStringEqual = timeSlotWithOffset.toString() == timeSlotWithZoneId.toString()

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

    private fun createOrder(creationDateTime: ZonedDateTime, pickupDateTime: ZonedDateTime): OrderPlaced {
        return OrderPlaced("name",
                           Store.AccessMode.DRIVE,
                           Status.CONFIRMED,
                           creationDateTime,
                           3,
                           TimeSlot(pickupDateTime,
                                    pickupDateTime),
                           null,
                           PaymentOption(Method.CARD, Type.TERMINAL),
                           35.5,
                           currency = Currency.getInstance("EUR"))
    }

}