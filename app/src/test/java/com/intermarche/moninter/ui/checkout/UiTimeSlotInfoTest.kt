package com.intermarche.moninter.ui.checkout

import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.checkout.DeliveryMethod
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.threeten.bp.LocalDate
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class UiTimeSlotInfoTest {

    lateinit var locale: Locale

    @Before
    fun before() {
        locale = Locale.FRANCE
    }

    @Test
    fun should_format_time_slot_info_to_label() {
        // Given
        val timeSlot = mock<DeliveryMethod.TimeSlot>()
        given(timeSlot.date).willAnswer { LocalDate.of(2018, 1, 18) }
        given(timeSlot.start).willAnswer { "11:00" }
        val timeSlotInfo = TimeSlotInfo(Store.AccessMode.PICKUP, timeSlot, mock())
        val expected = "Jeudi 18/01 à 11:00"
        //Then
        Truth.assertThat(timeSlotInfo.toLabel(locale)).isEqualTo(expected)
    }

}