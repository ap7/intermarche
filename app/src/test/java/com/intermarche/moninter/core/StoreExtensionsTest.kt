package com.intermarche.moninter.core

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Typeface
import android.os.Build
import android.text.style.StyleSpan
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.DateSlot
import com.intermarche.moninter.domain.store.Store.ExceptionalDate
import com.intermarche.moninter.domain.store.Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_OPENING
import com.intermarche.moninter.domain.store.Store.OpeningDay
import com.intermarche.moninter.domain.store.Store.TimeSlot
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.store.Data
import com.intermarche.moninter.utils.deepMock
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.localZone
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.now
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.threeten.bp.DayOfWeek.TUESDAY
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class StoreExtensionsTest {

    private val context: Context
        get() = RuntimeEnvironment.application

    private val stringResource = AndroidResources(context)

    private val data = Data()
    private val mockPreferences = mock<SharedPreferences>()

    @Test
    fun should_format_post_code_city_properly() {
        // Given
        val store = deepMock<Store>()
        given(store.address.postCode).willAnswer { "75011" }
        given(store.address.townLabel).willAnswer { "Paris" }
        // When
        val postCodeCity = store.postCodeCity
        // Then
        Truth.assertThat(postCodeCity).isEqualTo("75011 Paris")
    }

    @Test
    fun should_show_city_only_when_postcode_null() {
        // Given
        val store = deepMock<Store>()
        given(store.address.postCode).willAnswer { null }
        given(store.address.townLabel).willAnswer { "Paris" }
        // When
        val postCodeCity = store.postCodeCity
        // Then
        Truth.assertThat(postCodeCity).isEqualTo("Paris")
    }

    @Test
    fun should_format_post_code_city() {
        // When
        val postCodeCity = postCodeCity("75011", "Paris")
        // Then
        Truth.assertThat(postCodeCity).isEqualTo("75011 Paris")
    }

    @Test
    fun should_use_city_when_post_code_null() {
        // Given
        val store = deepMock<Store>()
        given(store.address.postCode).willAnswer { null }
        given(store.address.townLabel).willAnswer { "Paris" }
        // When
        val postCodeCity = postCodeCity(null, "Paris")
        // Then
        Truth.assertThat(postCodeCity).isEqualTo("Paris")
    }

    @Test
    fun should_display_only_address_when_no_additional_address() {
        // Given
        val store = deepMock<Store>()
        val addressString = "34 Rue du chemin pourpre"
        given(store.address.address).willAnswer { addressString }
        given(store.address.additionalAddress).willAnswer { null }
        // When
        val postCodeCity = store.longAddress
        // Then
        Truth.assertThat(postCodeCity).isEqualTo(addressString)
    }

    @Test
    fun should_display_address_and_additional_address() {
        // Given
        val store = deepMock<Store>()
        val addressString = "34 Rue du chemin pourpre"
        val additionalAddressString = "La taverne péremptoire"
        given(store.address.address).willAnswer { addressString }
        given(store.address.additionalAddress).willAnswer { additionalAddressString }
        // When
        val postCodeCity = store.longAddress
        // Then
        Truth.assertThat(postCodeCity).isEqualTo("$addressString $additionalAddressString")
    }

    @Test
    fun should_display_full_address() {
        // Given
        val store = deepMock<Store>()
        val addressString = "34 Rue du chemin pourpre"
        val additionalAddressString = "La taverne péremptoire"
        val townLabel = "Kaamelott"
        val postCode = "XXVII"
        given(store.address.address).willAnswer { addressString }
        given(store.address.additionalAddress).willAnswer { additionalAddressString }
        given(store.address.townLabel).willAnswer { "Kaamelott" }
        given(store.address.postCode).willAnswer { "XXVII" }
        // When
        val fullAddress = store.fullAddress
        // Then
        Truth.assertThat(fullAddress)
            .isEqualTo("$addressString $additionalAddressString, $postCode $townLabel")
    }

    @Test
    fun should_format_full_address() {
        // When
        val fullAddress = fullAddress("34 Rue du chemin pourpre", "75011 Paris")
        // Then
        Truth.assertThat(fullAddress).isEqualTo("34 Rue du chemin pourpre, 75011 Paris")
    }

    @Test
    fun should_display_full_store_name() {
        // Given
        val store = deepMock<Store>()
        val modelLablel = "Express"
        val townLabel = "Paris"
        given(store.modelLabel).willAnswer { modelLablel }
        given(store.address.townLabel).willAnswer { townLabel }
        // When
        val postCodeCity = store.fullStoreName
        // Then
        Truth.assertThat(postCodeCity).isEqualTo("$modelLablel $townLabel")
    }

    @Test
    fun should_format_store_name() {
        // When
        val postCodeCity = fullStoreName("Express", "Paris")
        // Then
        Truth.assertThat(postCodeCity).isEqualTo("Express Paris")
    }

    @Test
    fun should_format_time_slots_slash_separated() {
        // given
        val expectedFormat = "08:00 - 12:45 / 14:00 - 19:45"
        val timeSlots = mutableListOf(TimeSlot(_8_00, _12_45), TimeSlot(_14_00, _19_45))
        // when
        val timeSlotsFormatted = getTimeSlotsMsg(timeSlots)
        // then
        Truth.assertThat(timeSlotsFormatted).isEqualTo(expectedFormat)
    }

    @Test
    fun should_format_single_time_slot() {
        // given
        val expectedFormat = "08:00 - 12:45"
        val timeSlots = mutableListOf(TimeSlot(_8_00, _12_45))
        // when
        val timeSlotFormatted = getTimeSlotsMsg(timeSlots)
        // then
        Truth.assertThat(timeSlotFormatted).isEqualTo(expectedFormat)
    }

    @Test
    fun should_map_drive_delivery_mode_label() {
        Truth.assertThat(Store.AccessMode.DRIVE.toLabel(stringResource)).isEqualTo("Drive")
    }

    @Test
    fun should_map_drive24_delivery_mode_label() {
        Truth.assertThat(Store.AccessMode.DRIVE24.toLabel(stringResource)).isEqualTo("Drive 24/24")
    }

    @Test
    fun should_map_pickup_delivery_mode_label() {
        Truth.assertThat(Store.AccessMode.PICKUP.toLabel(stringResource))
            .isIn(listOf("Drive Piéton", "Ponto de Recolha"))
    }

    @Test
    fun should_map_shipping_delivery_mode_label() {
        Truth.assertThat(Store.AccessMode.SHIPPING.toLabel(stringResource))
            .isIn(listOf("Livraison à domicile", "Entrega ao domicílio"))
    }

    @Test
    fun should_map_drive_delivery_mode_image_res() {
        Truth.assertThat(Store.AccessMode.DRIVE.toImageRes()).isEqualTo(R.drawable.ic_drive)
    }

    @Test
    fun should_map_drive24_delivery_mode_image_res() {
        Truth.assertThat(Store.AccessMode.DRIVE24.toImageRes()).isEqualTo(R.drawable.ic_drive_24)
    }

    @Test
    fun should_map_pickup_delivery_mode_image_res() {
        Truth.assertThat(Store.AccessMode.PICKUP.toImageRes()).isEqualTo(R.drawable.ic_drive_pieton)
    }

    @Test
    fun should_map_shipping_delivery_mode_image_res() {
        Truth.assertThat(Store.AccessMode.SHIPPING.toImageRes())
            .isEqualTo(R.drawable.ic_mode_de_livraison)
    }

    @Test
    fun should_apply_bold_to_model_in_store_name() {
        // given
        val store = data.domain.store
        val modelLastCharIndex = store.tradeNameLabel.length
        // when
        val decorateName = store.decorateStoreNameWithBold
        // then
        val styleSpan = decorateName.getSpans(0, modelLastCharIndex, StyleSpan::class.java)
        Truth.assertThat(styleSpan[0].style).isEqualTo(Typeface.BOLD)
    }

    @Test
    fun should_not_apply_bold_to_store_name_after_model() {
        // given
        val store = data.domain.store
        val modelLastCharIndex = store.tradeNameLabel.length
        // when
        val decorateName = store.decorateStoreNameWithBold
        // then
        val styleSpan = decorateName.getSpans(
            modelLastCharIndex + 1,
            decorateName.length,
            StyleSpan::class.java,
        )
        Truth.assertThat(styleSpan.size).isEqualTo(0)
    }

    @Test
    fun should_formatted_exceptional_dates() {
        val exceptionalDate20days = ExceptionalDate(
            EXCEPTIONAL_OPENING,
            date = DateSlot(
                from = LocalDate.now().plusDays(20),
                to = LocalDate.now().plusDays(20),
            ),
            isRecurring = false,
            slots = mutableListOf(TimeSlot(_8_00, _12_45), TimeSlot(_14_00, _19_45)),
        )
        val exceptionalDate10days = ExceptionalDate(
            EXCEPTIONAL_OPENING,
            date = DateSlot(
                from = LocalDate.now().plusDays(10),
                to = LocalDate.now().plusDays(10),
            ),
            isRecurring = false,
            slots = mutableListOf(TimeSlot(_8_00, _12_45), TimeSlot(_14_00, _19_45)),
        )
        val exceptionalDate1days = ExceptionalDate(
            EXCEPTIONAL_OPENING,
            date = DateSlot(
                from = LocalDate.now().plusDays(1),
                to = LocalDate.now().plusDays(1),
            ),
            isRecurring = false,
            slots = mutableListOf(TimeSlot(_8_00, _12_45), TimeSlot(_14_00, _19_45)),
        )
        val store = data.domain.store.copy(
            exceptionalDates = listOf(
                exceptionalDate10days,
                exceptionalDate20days,
                exceptionalDate1days,
            ),
        )
        Truth.assertThat(store.getNextExceptionalDate()).isEqualTo(exceptionalDate1days)
    }

    @Test
    fun should_drop_past_exceptional_dates() {
        val exceptionalDatePastDay = ExceptionalDate(
            EXCEPTIONAL_OPENING,
            date = DateSlot(
                from = now().plusDays(-1).plusHours(-1).toLocalDate(),
                to = now().plusDays(-1).plusHours(1).toLocalDate(),
            ),
            isRecurring = false,
            slots = mutableListOf(TimeSlot(_8_00, _12_45), TimeSlot(_14_00, _19_45)),
        )
        val store = data.domain.store.copy(exceptionalDates = listOf(exceptionalDatePastDay))

        Truth.assertThat(store.getNextExceptionalDate()).isNull()
    }

    @Test
    fun should_drop_exceptional_dates_after() {
        val exceptionalDate120days = ExceptionalDate(
            EXCEPTIONAL_OPENING,
            date = DateSlot(
                from = now().plusDays(120).plusHours(-1).toLocalDate(),
                to = now().plusDays(120).plusHours(1).toLocalDate(),
            ),
            isRecurring = false,
            slots = mutableListOf(TimeSlot(_8_00, _12_45), TimeSlot(_14_00, _19_45)),
        )
        val store = data.domain.store.copy(exceptionalDates = listOf(exceptionalDate120days))
        Truth.assertThat(store.getNextExceptionalDate()).isNull()
    }

    @Test
    fun computeStateTest1() {
        FeatureFlippingLocal.init(mockPreferences)

        val store = data.domain.store.copy(
            openingDays = listOf(
                OpeningDay(
                    TUESDAY,
                    listOf(TimeSlot(_8_00, _12_45), TimeSlot(_14_00, _20_00)),
                ),
            ),
        )

        // Tuesday, January 28, 2020 1:00:00 AM GMT+01:00
        val testZone1 = ZonedDateTime.of(2020, 1, 28, 1, 0, 0, 0, localZone)
        Truth.assertThat(
            store.toOpenings(testZone1)
                .computeState(),
        )
            .isEqualTo(Triple(StoreState.CLOSED_WILL_OPEN_SAME_DAY, TimeSlot(_8_00, _12_45), ""))
    }

    @Test
    fun computeStateTest2() {
        FeatureFlippingLocal.init(mockPreferences)

        val store = data.domain.store.copy(
            openingDays = listOf(
                OpeningDay(
                    TUESDAY,
                    listOf(TimeSlot(_8_00, _12_45), TimeSlot(_14_00, _20_00)),
                ),
            ),
        )

        // Tuesday, January 28, 2020 7:00:00 AM GMT+01:00
        val testZone2 = ZonedDateTime.of(2020, 1, 28, 7, 0, 0, 0, localZone)
        Truth.assertThat(store.toOpenings(testZone2).computeState())
            .isEqualTo(Triple(StoreState.CLOSED_WILL_OPEN_SAME_DAY, TimeSlot(_8_00, _12_45), ""))
    }

    @Test
    fun computeStateTest3() {
        FeatureFlippingLocal.init(mockPreferences)

        val store = data.domain.store.copy(
            openingDays = listOf(
                OpeningDay(
                    TUESDAY,
                    listOf(TimeSlot(_8_00, _12_45), TimeSlot(_14_00, _20_00)),
                ),
            ),
        )

        // Tuesday, January 28, 2020 1:00:00 PM GMT+01:00
        val testZone3 = ZonedDateTime.of(2020, 1, 28, 13, 0, 0, 0, localZone)
        Truth.assertThat(store.toOpenings(testZone3).computeState())
            .isEqualTo(Triple(StoreState.CLOSED_WILL_OPEN_SAME_DAY, TimeSlot(_14_00, _20_00), ""))
    }

    @Test
    fun computeStateTest4() {
        FeatureFlippingLocal.init(mockPreferences)

        val store = data.domain.store.copy(
            openingDays = listOf(
                OpeningDay(
                    TUESDAY,
                    listOf(TimeSlot(_8_00, _12_45), TimeSlot(_14_00, _20_00)),
                ),
            ),
        )

        // Tuesday, January 28, 2020 9:00:00 PM GMT+01:00
        val testZone4 = ZonedDateTime.of(2020, 1, 28, 21, 0, 0, 0, localZone)

        Truth.assertThat(store.toOpenings(testZone4).computeState())
            .isIn(
                listOf(
                    Triple(
                        StoreState.CLOSED_WILL_OPEN_NEXT_DAYS,
                        TimeSlot(_8_00, _12_45),
                        "mardi",
                    ),
                    Triple(
                        StoreState.CLOSED_WILL_OPEN_NEXT_DAYS,
                        TimeSlot(_8_00, _12_45),
                        "terça-feira",
                    ),
                ),
            )
    }

    private val _9_00 = LocalTime.of(9, 0)
    private val _8_00 = LocalTime.of(8, 0)
    private val _12_45 = LocalTime.of(12, 45)
    private val _14_00 = LocalTime.of(14, 0)
    private val _19_45 = LocalTime.of(19, 45)
    private val _20_00 = LocalTime.of(20, 0)
}
