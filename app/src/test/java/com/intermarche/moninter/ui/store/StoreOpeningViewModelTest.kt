package com.intermarche.moninter.ui.store

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.OpeningDay
import com.intermarche.moninter.domain.store.Store.TimeSlot
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.store.details.StoreOpeningViewModel
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.threeten.bp.Clock
import org.threeten.bp.DayOfWeek
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZoneOffset

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class StoreOpeningViewModelTest {

    private val context = mock<Context>()
    private val mockPreferences = mock<SharedPreferences>()

    @Before
    fun setup() {
        FeatureFlippingLocal.init(mockPreferences)
    }

    @Test
    fun should_get_null_when_no_store_openings() {
        // Given
        val storeAddress = Store.Address("", "", LatLon(1.0, 1.0), "", "", "")
        val openings = emptyList<OpeningDay>()
        val store = Store(
            "storeId",
            "storeCode",
            "",
            "",
            null,
            storeAddress,
            emptyList(),
            emptyList(),
            openings,
            null,
            distance = 1,
        )

        // When
        val viewModel = StoreOpeningViewModel(store)

        // Then
        assertThat(viewModel.isShown).isFalse()
    }

    @Test
    fun should_get_open_message_from_context_when_opening_exist_and_is_opened() {
        // Given
        val dateTime = LocalDateTime.of(2017, 3, 1, 14, 30, 0, 0)
        val openingHour = dateTime.toLocalTime().minusHours(5)
        val closingHour = dateTime.toLocalTime().plusHours(5)
        val storeOpening =
            listOf(OpeningDay(DayOfWeek.from(dateTime), listOf(TimeSlot(openingHour, closingHour))))
        val storeAddress = Store.Address("", "", LatLon(1.0, 1.0), "", "", "")
        val store = Store(
            "storeId",
            "storeCode",
            "",
            "",
            null,
            storeAddress,
            emptyList(),
            emptyList(),
            storeOpening,
            null,
            distance = 1,
        )

        given(
            context.getString(
                eq(R.string.store_locator_cell_open_till_msg),
                any(),
            ),
        ).willReturn("Open sentence")

        val clock = Clock.fixed(dateTime.toInstant(ZoneOffset.UTC), ZONE_ID_PARIS)

        // When
        val viewModel = StoreOpeningViewModel(store, clock)

        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(
            viewModel.getCurrentOpenings(
                context,
                now = clock.millis(),
            ),
        ).isEqualTo("Open sentence")
    }

    @Test
    fun should_get_closed_message_from_context_when_opening_exist_and_is_closed() {
        // Given
        val dateTime = LocalDateTime.of(2017, 3, 1, 14, 30, 0, 0)
        val openingHour = dateTime.toLocalTime().minusHours(10)
        val closingHour = dateTime.toLocalTime().minusHours(8)
        val storeOpening =
            listOf(OpeningDay(DayOfWeek.from(dateTime), listOf(TimeSlot(openingHour, closingHour))))
        val storeAddress = Store.Address("", "", LatLon(1.0, 1.0), "", "", "")
        val store = Store(
            "storeId",
            "",
            "",
            "",
            null,
            storeAddress,
            emptyList(),
            emptyList(),
            storeOpening,
            null,
            distance = 1,
        )

        given(
            context.getString(
                eq(R.string.store_locator_cell_closed_will_open_next_days_msg),
                any(),
                any(),
            ),
        ).willReturn("Open next day sentence")

        val clock = Clock.fixed(dateTime.toInstant(ZoneOffset.UTC), ZONE_ID_PARIS)
        // When
        val viewModel = StoreOpeningViewModel(store, clock)

        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(
            viewModel.getCurrentOpenings(
                context,
                now = clock.millis(),
            ),
        ).isEqualTo("Open next day sentence")
    }
}
