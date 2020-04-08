package com.intermarche.moninter.ui.store

import android.content.Context
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store.OpeningDay
import com.intermarche.moninter.domain.store.Store.TimeSlot
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Test
import org.threeten.bp.Clock
import org.threeten.bp.DayOfWeek
import org.threeten.bp.DayOfWeek.TUESDAY
import org.threeten.bp.DayOfWeek.WEDNESDAY
import org.threeten.bp.LocalTime
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime

class StoreOpeningViewModelTest {

    private val context = mock<Context>()

    @Test
    fun should_get_null_when_no_store_openings() {
        // Given
        val openings = emptyList<OpeningDay>()

        // When
        val viewModel = StoreOpeningViewModel(openings)

        // Then
        assertThat(viewModel.isShown).isFalse()
    }

    @Test
    fun should_get_open_message_from_context_when_opening_exist_and_is_opened() {
        // Given
        val dateTime = ZonedDateTime.of(2017, 3, 1, 14, 30, 0, 0, ZONE_ID_PARIS)

        val openingHour = dateTime.toLocalTime().minusHours(1)
        val closingHour = dateTime.toLocalTime().plusHours(1)
        val storeOpening = listOf(OpeningDay(DayOfWeek.from(dateTime), listOf(TimeSlot(openingHour, closingHour))))

        given(context.getString(eq(R.string.store_locator_cell_open_till_msg), any())).willReturn("Open now sentence")

        val clock = Clock.fixed(dateTime.toInstant(), ZoneId.of("Europe/Paris"))

        // When
        val viewModel = StoreOpeningViewModel(storeOpening, clock)


        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(viewModel.getCurrentOpenings(context)).isEqualTo("Open now sentence")
    }

    @Test
    fun should_get_closed_message_from_context_when_opening_exist_and_is_closed() {
        // Given
        val dateTime = ZonedDateTime.of(2017, 3, 1, 14, 30, 0, 0, ZONE_ID_PARIS)

        val openingHour = dateTime.toLocalTime().minusHours(2)
        val closingHour = dateTime.toLocalTime().minusHours(1)
        val storeOpening = listOf(OpeningDay(DayOfWeek.from(dateTime), listOf(TimeSlot(openingHour, closingHour))))

        given(context.getString(eq(R.string.store_locator_cell_closed_will_open_next_days_msg))).willReturn("Closed now sentence")

        val clock = Clock.fixed(dateTime.toInstant(), ZoneId.of("Europe/Paris"))
        // When
        val viewModel = StoreOpeningViewModel(storeOpening, clock)


        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(viewModel.getCurrentOpenings(context)).isEqualTo("Closed now sentence")
    }

    @Test
    fun should_store_be_open_when_closing_time_after_midnight() {
        // Given
        val dateTime = ZonedDateTime.of(2017, 3, 1, 23, 30, 0, 0, ZONE_ID_PARIS)

        val openingHour = dateTime.toLocalTime().minusHours(1)
        val closingHour = dateTime.toLocalTime().plusHours(1)
        val storeOpening = listOf(OpeningDay(DayOfWeek.from(dateTime), listOf(TimeSlot(openingHour, closingHour))))

        given(context.getString(eq(R.string.store_locator_cell_open_till_msg), any())).willReturn("Open now sentence")

        val clock = Clock.fixed(dateTime.toInstant(), ZoneId.of("Europe/Paris"))

        // When
        val viewModel = StoreOpeningViewModel(storeOpening, clock)

        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(viewModel.getCurrentOpenings(context)).isEqualTo("Open now sentence")
    }


    @Test
    fun should_store_be_closed_when_closing_time_after_midnight() {
        // Given
        val dateTime = ZonedDateTime.of(2017, 3, 1, 23, 30, 0, 0, ZONE_ID_PARIS)

        val openingHour = dateTime.toLocalTime().minusHours(1)
        val closingHour = dateTime.toLocalTime().plusHours(1)
        val storeOpening = listOf(OpeningDay(DayOfWeek.from(dateTime), listOf(TimeSlot(openingHour, closingHour))))

        given(context.getString(eq(R.string.store_locator_cell_open_till_msg), any())).willReturn("Open now sentence")

        val clock = Clock.fixed(dateTime.toInstant(), ZoneId.of("Europe/Paris"))

        // When
        val viewModel = StoreOpeningViewModel(storeOpening, clock)

        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(viewModel.getCurrentOpenings(context)).isEqualTo("Open now sentence")
    }



    @Test
    fun should_be_today_when_provided_opening_matches_currentDay() {
        // Given
        val openingDay = OpeningDay(TUESDAY, listOf(TimeSlot(LocalTime.of(12, 0), LocalTime.of(18, 0))))
        val today = TUESDAY

        // When
        val viewModel = StoreOpeningDayViewModel(openingDay, today)

        // Then
        assertThat(viewModel.isToday).isTrue()
    }

    @Test
    fun should_not_be_today_when_provided_opening_does_not_match_currentDay() {
        // Given
        val openingDay = OpeningDay(WEDNESDAY, listOf(TimeSlot(LocalTime.of(12, 0), LocalTime.of(18, 0))))
        val today = TUESDAY

        // When
        val viewModel = StoreOpeningDayViewModel(openingDay, today)

        // Then
        assertThat(viewModel.isToday).isFalse()
    }
}
