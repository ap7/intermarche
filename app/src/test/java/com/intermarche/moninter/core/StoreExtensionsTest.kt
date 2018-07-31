package com.intermarche.moninter.core

import android.content.Context
import android.graphics.Typeface
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.domain.store.Store.Contact
import com.intermarche.moninter.domain.store.Store.OpeningDay
import com.intermarche.moninter.domain.store.Store.TimeSlot
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.store.Data
import com.intermarche.moninter.ui.store.getLatestOpeningHour
import com.intermarche.moninter.ui.store.getOpeningHoursMsg
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.deepMock
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.toEpochMilli
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.threeten.bp.DayOfWeek
import org.threeten.bp.DayOfWeek.MONDAY
import org.threeten.bp.DayOfWeek.THURSDAY
import org.threeten.bp.DayOfWeek.TUESDAY
import org.threeten.bp.DayOfWeek.WEDNESDAY
import org.threeten.bp.LocalDateTime
import org.threeten.bp.LocalTime
import org.threeten.bp.Month
import org.threeten.bp.ZonedDateTime
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class StoreExtensionsTest {

    private val dateFormatter = SimpleDateFormat("EEEE HH:mm dd/MM/yyyy", Locale.ENGLISH)
    private val context: Context
        get() = RuntimeEnvironment.application

    private val stringResource = AndroidResources(context)

    private val data = Data()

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
        Truth.assertThat(fullAddress).isEqualTo("$addressString $additionalAddressString, $postCode $townLabel")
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
        val tradeNameLabel = "Intermarché"
        val townLabel = "Paris"
        given(store.modelLabel).willAnswer { modelLablel }
        given(store.tradeNameLabel).willAnswer { tradeNameLabel }
        given(store.address.townLabel).willAnswer { townLabel }
        // When
        val postCodeCity = store.fullStoreName
        // Then
        Truth.assertThat(postCodeCity).isEqualTo("$tradeNameLabel $modelLablel $townLabel")
    }

    @Test
    fun should_format_store_name() {
        // When
        val postCodeCity = fullStoreName("Express", "Intermarché", "Paris")
        // Then
        Truth.assertThat(postCodeCity).isEqualTo("Express Intermarché Paris")
    }

    @Test
    fun should_format_time_slots_slash_separated() {
        //given
        val expectedFormat = "08:00 - 12:45 / 14:00 - 19:45"
        val timeSlots = mutableListOf(TimeSlot(_8_00, _12_45), TimeSlot(_14_00, _19_45))
        //when
        val timeSlotsFormatted = getTimeSlotsMsg(timeSlots)
        //then
        Truth.assertThat(timeSlotsFormatted).isEqualTo(expectedFormat)
    }

    @Test
    fun should_format_single_time_slot() {
        //given
        val expectedFormat = "08:00 - 12:45"
        val timeSlots = mutableListOf(TimeSlot(_8_00, _12_45))
        //when
        val timeSlotFormatted = getTimeSlotsMsg(timeSlots)
        //then
        Truth.assertThat(timeSlotFormatted).isEqualTo(expectedFormat)
    }

    @Test
    fun should_display_closed_msg() {
        //given
        val now = Calendar.getInstance().apply { time = dateFormatter.parse("Tuesday 20:27 22/08/2017") }
        val store = mock<Store>()
        given(store.openingDays).willReturn(listOf(OpeningDay(TUESDAY, listOf(TimeSlot(_9_00, _20_00)))))
        //when
        val message = store.openingDays.getOpeningHoursMsg(context, now.timeInMillis)
        //then
        Truth.assertThat(message).isEqualTo(context.getString(R.string.store_locator_cell_closed_msg))
    }

    @Test
    fun should_display_closed_msg_when_no_closing_time_found() {
        //given
        val now = Calendar.getInstance().apply { time = dateFormatter.parse("Tuesday 20:27 22/08/2017") }
        val store = mock<Store>()
        //when
        val message = store.openingDays.getOpeningHoursMsg(context, now.timeInMillis)
        //then
        Truth.assertThat(message).isEqualTo(context.getString(R.string.store_locator_cell_closed_msg))
    }

    @Test
    fun should_display_open_msg() {
        //given
        val now = ZonedDateTime.of(2017, 8, 22, 19, 59, 0, 0, ZONE_ID_PARIS)
        val store = mock<Store>()
        given(store.openingDays).willReturn(listOf(OpeningDay(TUESDAY, mutableListOf(TimeSlot(LocalTime.of(9, 0), LocalTime.of(20, 0))))))
        //when
        val message = store.openingDays.getOpeningHoursMsg(context, now.toEpochMilli())
        //then
        Truth.assertThat(message).isEqualTo(context.getString(R.string.store_locator_cell_open_till_msg, _20_00))
    }

    @Test
    fun should_parse_open_till_to_null_when_store_closed_for_that_day() {

        val store = Store(id = "50302",
                          tradeNameLabel = "INTERMARCHE",
                          modelLabel = "CONTACT",
                          address = Address(address = "AVENUE DE LORRAINE",
                                            additionalAddress = "LE REPEROUX",
                                            postCode = "87290",
                                            latLon = LatLon(46.13396, 1.27541),
                                            townLabel = "CHATEAUPONSAC",
                                            region = null),
                          contact = Contact(tel = "0555765758",
                                            mail = "PDV50302@MOUSQUETAIRES.COM",
                                            fax = "0555765900",
                                            web = null),
                          distance = 22834,
                          openingDays = listOf(OpeningDay(DayOfWeek.MONDAY, mutableListOf(TimeSlot(LocalTime.of(9, 0), LocalTime.of(20, 0)))),
                                               OpeningDay(TUESDAY, mutableListOf(TimeSlot(LocalTime.of(9, 0), LocalTime.of(20, 0)))),
                                               OpeningDay(WEDNESDAY, mutableListOf(TimeSlot(LocalTime.of(9, 0), LocalTime.of(20, 0))))),
                          services = emptyList(),
                          eCommerceServices = emptyList())

        val now = ZonedDateTime.of(LocalDateTime.of(2017, Month.DECEMBER, 21, 8, 0), ZONE_ID_PARIS)
        Truth.assertThat(store.openingDays.getLatestOpeningHour(now.dayOfWeek)).isNull()
    }

    @Test
    fun should_parse_open_till_to_null_when_no_opening_hours() {

        val store = Store(id = "50302",
                          tradeNameLabel = "INTERMARCHE",
                          modelLabel = "CONTACT",
                          address = Address(address = "AVENUE DE LORRAINE",
                                            additionalAddress = "LE REPEROUX",
                                            postCode = "87290",
                                            latLon = LatLon(46.13396, 1.27541),
                                            townLabel = "CHATEAUPONSAC",
                                            region = null),
                          contact = Contact(tel = "0555765758",
                                            mail = "PDV50302@MOUSQUETAIRES.COM",
                                            fax = "0555765900",
                                            web = null),
                          distance = 22834,
                          openingDays = listOf(OpeningDay(MONDAY, mutableListOf(TimeSlot(_9_00, _20_00))),
                                               OpeningDay(TUESDAY, mutableListOf(TimeSlot(_9_00, _20_00))),
                                               OpeningDay(WEDNESDAY, mutableListOf(TimeSlot(_9_00, _20_00))),
                                               OpeningDay(THURSDAY, mutableListOf())),
                          services = emptyList(),
                          eCommerceServices = emptyList())

        val now = ZonedDateTime.of(LocalDateTime.of(2017, Month.DECEMBER, 21, 10, 0), ZONE_ID_PARIS)
        Truth.assertThat(store.openingDays.getLatestOpeningHour(now.dayOfWeek)).isNull()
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
        Truth.assertThat(Store.AccessMode.PICKUP.toLabel(stringResource)).isEqualTo("Drive Piéton")
    }

    @Test
    fun should_map_shipping_delivery_mode_label() {
        Truth.assertThat(Store.AccessMode.SHIPPING.toLabel(stringResource)).isEqualTo("Livraison")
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
        Truth.assertThat(Store.AccessMode.PICKUP.toImageRes()).isEqualTo(R.drawable.ic_pickup)
    }

    @Test
    fun should_map_shipping_delivery_mode_image_res() {
        Truth.assertThat(Store.AccessMode.SHIPPING.toImageRes()).isEqualTo(R.drawable.ic_shipping)
    }

    @Test
    fun should_apply_bold_to_model_in_store_name() {
        //given
        val store = data.domain.store
        val modelLastCharIndex = store.tradeNameLabel.length
        //when
        val decorateName = store.decorateStoreNameWithBold
        //then
        val styleSpan = decorateName.getSpans(0, modelLastCharIndex, StyleSpan::class.java)
        Truth.assertThat(styleSpan[0].style).isEqualTo(Typeface.BOLD)
    }

    @Test
    fun should_not_apply_bold_to_store_name_after_model() {
        //given
        val store = data.domain.store
        val modelLastCharIndex = store.tradeNameLabel.length
        //when
        val decorateName = store.decorateStoreNameWithBold
        //then
        val styleSpan = decorateName.getSpans(modelLastCharIndex + 1, decorateName.length, StyleSpan::class.java)
        Truth.assertThat(styleSpan.size).isEqualTo(0)
    }

    @Test
    fun should_apply_color_to_town_in_store_name() {
        //given
        val store = data.domain.store
        val townFirstChar = store.tradeNameLabel.length + store.modelLabel.length + 1
        val colorRes = 12345
        //when
        val decorateName = store.decorateStoreNameWithColor(colorRes)
        //then
        val colorSpans = decorateName.getSpans(townFirstChar, store.fullStoreName.length, ForegroundColorSpan::class.java)
        Truth.assertThat(colorSpans[0].foregroundColor).isEqualTo(colorRes)
    }

    @Test
    fun should_not_apply_color_to_store_name_after_town() {
        //given
        val store = data.domain.store
        val townFirstChar = store.tradeNameLabel.length + store.modelLabel.length + 1
        val colorRes = 12345
        //when
        val decorateName = store.decorateStoreNameWithColor(colorRes)
        //then
        val colorSpans = decorateName.getSpans(0, townFirstChar - 1, ForegroundColorSpan::class.java)
        Truth.assertThat(colorSpans.size).isEqualTo(0)
    }


    private val _9_00 = LocalTime.of(9, 0)
    private val _8_00 = LocalTime.of(8, 0)
    private val _12_45 = LocalTime.of(12, 45)
    private val _14_00 = LocalTime.of(14, 0)
    private val _19_45 = LocalTime.of(19, 45)
    private val _20_00 = LocalTime.of(20, 0)

}
