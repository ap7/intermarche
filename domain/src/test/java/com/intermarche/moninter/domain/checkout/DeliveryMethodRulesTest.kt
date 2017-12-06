package com.intermarche.moninter.domain.checkout

import com.google.common.truth.Truth
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import org.threeten.bp.LocalDate
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

class DeliveryMethodRulesTest {

    private val fullSlotsDay1 by lazy {
        DeliveryMethod.Day(date = LocalDate.parse("2017-11-22", DateTimeFormatter.ISO_LOCAL_DATE),
                           timeSlots = listOf(unavailableSlot1, fullSlot1, unavailableSlot2))
    }

    private val fullSlotsDay2 by lazy {
        DeliveryMethod.Day(date = LocalDate.parse("2017-11-24", DateTimeFormatter.ISO_LOCAL_DATE),
                           timeSlots = listOf(fullSlot2, fullSlot3, fullSlot4, fullSlot5))
    }

    private val availableSlotsDay by lazy {
        DeliveryMethod.Day(date = LocalDate.parse("2017-11-23", DateTimeFormatter.ISO_LOCAL_DATE),
                           timeSlots = listOf(availableSlot1, availableSlot2, availableSlot3))
    }

    private val mixedAvailabilitySlotsDay by lazy {
        DeliveryMethod.Day(date = LocalDate.parse("2017-11-23", DateTimeFormatter.ISO_LOCAL_DATE),
                           timeSlots = listOf(fullSlot1, availableSlot2, availableSlot3))
    }

    private val unavailableSlot1 by lazy {
        DeliveryMethod.TimeSlot(start = "08:30",
                                end = "10:30",
                                id = 40010,
                                fees = 0,
                                type = DeliveryMethod.TimeSlotPeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlotStatus.UNAVAILABLE,
                                freeShipping = true)
    }

    private val fullSlot1 by lazy {
        DeliveryMethod.TimeSlot(start = "10:30",
                                end = "12:30",
                                id = 40011,
                                fees = 0,
                                type = DeliveryMethod.TimeSlotPeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlotStatus.FULL,
                                freeShipping = true)
    }

    private val unavailableSlot2 by lazy {
        DeliveryMethod.TimeSlot(start = "12:30",
                                end = "14:30",
                                id = 40012,
                                fees = 0,
                                type = DeliveryMethod.TimeSlotPeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlotStatus.UNAVAILABLE,
                                freeShipping = true)
    }

    private val availableSlot1 by lazy {
        DeliveryMethod.TimeSlot(start = "08:30",
                                end = "10:30",
                                id = 40056,
                                fees = 0,
                                type = DeliveryMethod.TimeSlotPeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlotStatus.AVAILABLE,
                                freeShipping = true)
    }

    private val availableSlot2 by lazy {
        DeliveryMethod.TimeSlot(start = "10:30",
                                end = "12:30",
                                id = 40057,
                                fees = 0,
                                type = DeliveryMethod.TimeSlotPeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlotStatus.AVAILABLE,
                                freeShipping = true)
    }

    private val availableSlot3 by lazy {
        DeliveryMethod.TimeSlot(start = "12:30",
                                end = "14:30",
                                id = 40058,
                                fees = 0,
                                type = DeliveryMethod.TimeSlotPeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlotStatus.AVAILABLE,
                                freeShipping = true)
    }

    private val fullSlot2 by lazy {
        DeliveryMethod.TimeSlot(start = "09:30",
                                end = "11:30",
                                id = 23008784,
                                fees = 0,
                                type = DeliveryMethod.TimeSlotPeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlotStatus.UNAVAILABLE,
                                freeShipping = false)
    }
    private val fullSlot3 by lazy {
        DeliveryMethod.TimeSlot(start = "11:30",
                                end = "13:30",
                                id = 23008251,
                                fees = 0,
                                type = DeliveryMethod.TimeSlotPeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlotStatus.FULL,
                                freeShipping = false)
    }
    private val fullSlot4 by lazy {
        DeliveryMethod.TimeSlot(start = "13:30",
                                end = "15:30",
                                id = 23008252,
                                fees = 0,
                                type = DeliveryMethod.TimeSlotPeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlotStatus.FULL,
                                freeShipping = false)
    }

    private val fullSlot5 by lazy {
        DeliveryMethod.TimeSlot(start = "15:30",
                                end = "17:30",
                                id = 23008253,
                                fees = 0,
                                type = DeliveryMethod.TimeSlotPeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlotStatus.FULL,
                                freeShipping = false)
    }

    private lateinit var deliveryMethod: DeliveryMethod

    @Before
    fun before() {
        deliveryMethod = mock()
    }


    @Test
    fun should_extract_day_with_available_slots() {
        // Given
        given(deliveryMethod.daysList).willAnswer { listOf(fullSlotsDay1, availableSlotsDay) }
        // When
        val availableSlotsDays = deliveryMethod.dayWithAvailableSlotsList
        // Then
        Truth.assertThat(availableSlotsDays.size).isEqualTo(1)
        Truth.assertThat(availableSlotsDays[0]).isEqualTo(availableSlotsDay)
    }

    @Test
    fun should_extract_an_empty_day_list_when_no_slot_available() {
        // Given
        given(deliveryMethod.daysList).willAnswer { listOf(fullSlotsDay1, fullSlotsDay2) }
        // When
        val availableSlotsDays = deliveryMethod.dayWithAvailableSlotsList
        // Then
        Truth.assertThat(availableSlotsDays.isEmpty())
    }

    @Test
    fun should_extract_first_available_slot() {
        // Given
        given(deliveryMethod.daysList).willAnswer { listOf(mixedAvailabilitySlotsDay, availableSlotsDay) }
        // When
        val availableSlot = deliveryMethod.firstAvailableSlot
        // Then
        Truth.assertThat(availableSlot).isEqualTo(availableSlot2)
    }

    @Test
    fun should_extract_null_first_when_no_slot_available() {
        // Given
        given(deliveryMethod.daysList).willAnswer { listOf(fullSlotsDay1, fullSlotsDay2) }
        // When
        val availableSlot = deliveryMethod.firstAvailableSlot
        // Then
        Truth.assertThat(availableSlot).isNull()
    }

    @Test
    fun should_format_first_available_slot_date() {
        // Given
        given(deliveryMethod.daysList).willAnswer { listOf(fullSlotsDay1, availableSlotsDay) }
        // When
        val availableSlotString = deliveryMethod.firstSlotFullDateString(Locale.FRANCE)
        // Then
        Truth.assertThat(availableSlotString).isEqualTo("jeudi 23 novembre 2017")
    }

    @Test
    fun should_format_time_slot_to_begin_dash_end() {
        // Given
        val timeSlot = availableSlot1
        // When
        val timeSlotFormatted = timeSlot.formattedSlot
        // Then
        Truth.assertThat(timeSlotFormatted).isEqualTo("${availableSlot1.start} - ${availableSlot1.end}")
    }
}
