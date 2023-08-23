package com.intermarche.moninter.ui.checkout.delivery

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ui.checkout.TimeSlotInfo
import com.intermarche.moninter.ui.checkout.endTime
import com.intermarche.moninter.ui.checkout.startTime
import com.intermarche.moninter.ui.checkout.toLabel
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZonedDateTime
import java.util.Locale

class TimeSlotInfoTest {

    lateinit var locale: Locale

    @Before
    fun before() {
        locale = Locale.FRANCE
    }

    @Test
    fun should_format_time_slot_info_to_label() {
        // Given
        val timeSlot = mock<DeliveryMethod.TimeSlot>()
        given(timeSlot.start).willAnswer {
            ZonedDateTime.of(
                LocalDateTime.of(2018, 1, 18, 11, 0),
                ZONE_ID_PARIS,
            )
        }
        val timeSlotInfo = TimeSlotInfo(Store.AccessMode.PICKUP, timeSlot, mock())
        val expected = "Jeudi 18/01 à 11:00"
        // Then
        Truth.assertThat(timeSlotInfo.toLabel(locale, "à")).isEqualTo(expected)
    }

    @Test
    fun should_delegate_start_time_to_time_slot_info() {
        // Given
        val timeSlot = mock<DeliveryMethod.TimeSlot>()
        val startTime = ZonedDateTime.of(LocalDateTime.of(2018, 1, 18, 11, 0), ZONE_ID_PARIS)
        given(timeSlot.start).willAnswer { startTime }
        val timeSlotInfo = TimeSlotInfo(Store.AccessMode.PICKUP, timeSlot, mock())
        // Then
        Truth.assertThat(timeSlotInfo.startTime).isEqualTo(startTime)
    }

    @Test
    fun should_delegate_send_time_to_time_slot_info() {
        // Given
        val timeSlot = mock<DeliveryMethod.TimeSlot>()
        val endTime = ZonedDateTime.of(LocalDateTime.of(2018, 1, 18, 13, 0), ZONE_ID_PARIS)
        given(timeSlot.end).willAnswer { endTime }
        val timeSlotInfo = TimeSlotInfo(Store.AccessMode.PICKUP, timeSlot, mock())
        // Then
        Truth.assertThat(timeSlotInfo.endTime).isEqualTo(endTime)
    }
}
