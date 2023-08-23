package com.intermarche.moninter.domain.store.delivery

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.checkout.deliveries.deliveryMethodFixture
import com.intermarche.moninter.domain.checkout.deliveries.deliveryTypeFixture
import com.intermarche.moninter.domain.store.Data
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE24
import com.intermarche.moninter.domain.store.Store.AccessMode.PICKUP
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import java.util.Locale

class DeliveryMethodRulesTest {

    private val data = Data

    private lateinit var deliveryMethod: DeliveryMethod

    @Before
    fun before() {
        deliveryMethod = mock()
    }

    @Test
    fun should_extract_day_with_available_slots() {
        // Given
        given(deliveryMethod.daysList).willAnswer {
            listOf(
                data.fullSlotsDay1,
                data.availableSlotsDay,
            )
        }
        // When
        val availableSlotsDays = deliveryMethod.dayWithAvailableSlotsList
        // Then
        Truth.assertThat(availableSlotsDays.size).isEqualTo(1)
        Truth.assertThat(availableSlotsDays[0]).isEqualTo(data.availableSlotsDay)
    }

    @Test
    fun should_extract_an_empty_day_list_when_no_slot_available() {
        // Given
        given(deliveryMethod.daysList).willAnswer { listOf(data.fullSlotsDay1, data.fullSlotsDay2) }
        // When
        val availableSlotsDays = deliveryMethod.dayWithAvailableSlotsList
        // Then
        Truth.assertThat(availableSlotsDays.isEmpty())
    }

    @Test
    fun should_extract_first_available_slot() {
        // Given
        given(deliveryMethod.daysList).willAnswer {
            listOf(
                data.mixedAvailabilitySlotsDay,
                data.availableSlotsDay,
            )
        }
        // When²
        val availableSlot = deliveryMethod.firstAvailableSlot
        // Then
        Truth.assertThat(availableSlot).isEqualTo(data.availableSlot2)
    }

    @Test
    fun should_extract_null_first_when_no_slot_available() {
        // Given
        given(deliveryMethod.daysList).willAnswer { listOf(data.fullSlotsDay1, data.fullSlotsDay2) }
        // When
        val availableSlot = deliveryMethod.firstAvailableSlot
        // Then
        Truth.assertThat(availableSlot).isNull()
    }

    @Test
    fun should_format_first_available_slot_date() {
        // Given
        given(deliveryMethod.daysList).willAnswer {
            listOf(
                data.fullSlotsDay1,
                data.availableSlotsDay,
            )
        }
        // When
        val availableSlotString = deliveryMethod.firstSlotFormattedDay(Locale.FRANCE)
        // Then
        Truth.assertThat(availableSlotString).isEqualTo("jeudi 23 novembre 2017")
    }

    @Test
    fun should_format_time_slot_to_begin_dash_end() {
        // Given
        val timeSlot = data.availableSlot1
        // When
        val timeSlotFormatted = timeSlot.formattedSlot
        // Then
        Truth.assertThat(timeSlotFormatted).isEqualTo("08:30 - 10:30")
    }

    @Test
    fun should_format_date_to_full_day_label() {
        // Given
        val date = data.availableSlot1.start
        // When
        val dayFormatted = date.formatDay(Locale.FRANCE)
        // Then
        Truth.assertThat(dayFormatted).isEqualTo("jeudi 23 novembre 2017")
    }

    @Test
    fun should_format_day_to_full_day_label() {
        // When
        val dayFormatted = data.availableSlotsDay.format(Locale.FRANCE)
        // Then
        Truth.assertThat(dayFormatted).isEqualTo("jeudi 23 novembre 2017")
    }

    @Test
    fun should_format_localdate_to_full_day_label() {
        // When
        val dayFormatted = data.availableSlotsDay.date.formatDay(Locale.FRANCE)
        // Then
        Truth.assertThat(dayFormatted).isEqualTo("jeudi 23 novembre 2017")
    }

    @Test
    fun should_format_zoned_date_time_to_full_day_label() {
        // When
        val dayFormatted = data.availableSlot1.start.formatDay(Locale.FRANCE)
        // Then
        Truth.assertThat(dayFormatted).isEqualTo("jeudi 23 novembre 2017")
    }

    @Test
    fun should_extract_day_available_slots() {
        // When
        val availableSlots = data.mixedAvailabilitySlotsDay.availableSlots
        // Then
        Truth.assertThat(availableSlots.size).isEqualTo(2)
        Truth.assertThat(availableSlots[0]).isEqualTo(data.availableSlot2)
        Truth.assertThat(availableSlots[1]).isEqualTo(data.availableSlot3)
    }

    @Test
    fun should_extract_0_day_available_slots() {
        // When
        val availableSlots = data.fullSlotsDay2.availableSlots
        // Then
        Truth.assertThat(availableSlots.size).isEqualTo(0)
    }

    @Test
    fun should_sort_delivery_methods() {
        // given
        val deliveryMethods = data.deliveryMethods
        val expected = listOf(
            deliveryMethods.deliveryMethods[DRIVE],
            deliveryMethods.deliveryMethods[PICKUP],
            deliveryMethods.deliveryMethods[DRIVE24],
            deliveryMethods.deliveryMethods[SHIPPING],
        )

        // when
        val result = deliveryMethods.toSortedList()
        // then
        Truth.assertThat(result).containsAllIn(expected).inOrder()
    }

    @Test
    fun should_return_empty_list_when_no_delivery_methods() {
        // given
        val deliveryMethods = data.deliveryMethods.copy(deliveryMethods = mapOf())

        // when
        val result = deliveryMethods.toSortedList()
        // then
        Truth.assertThat(result).isEmpty()
    }

    @Test
    fun should_get_access_mode_position_from_delivery_methods() {
        // given
        val deliveryMethods = data.deliveryMethods
        val expected = 2

        // when
        val result = deliveryMethods.getAccessModePosition(DRIVE24)
        // then
        Truth.assertThat(result).isEqualTo(expected)
    }

    @Test
    fun should_get_invalid_position_when_delivery_method_not_present() {
        // given
        val deliveryMethods =
            data.deliveryMethods.copy(
                deliveryMethods = mapOf(
                    DRIVE24 to deliveryMethodFixture.deliveryTypeFixture(
                        DeliveryType.DRIVE24,
                    ),
                ),
            )
        val expected = -1

        // when
        val result = deliveryMethods.getAccessModePosition(PICKUP)
        // then
        Truth.assertThat(result).isEqualTo(expected)
    }

    @Test
    fun should_get_invalid_position_when_no_delivery_methods() {
        // given
        val deliveryMethods = data.deliveryMethods.copy(deliveryMethods = mapOf())
        val expected = -1

        // when
        val result = deliveryMethods.getAccessModePosition(DRIVE24)
        // then
        Truth.assertThat(result).isEqualTo(expected)
    }
}
