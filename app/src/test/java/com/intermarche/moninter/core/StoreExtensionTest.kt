package com.intermarche.moninter.core

import android.content.Context
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.domain.store.Store.Contact
import com.intermarche.moninter.domain.store.Store.TimeSlot
import com.intermarche.moninter.system.StringResource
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
import org.threeten.bp.LocalDateTime
import org.threeten.bp.Month
import org.threeten.bp.ZonedDateTime
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class StoreExtensionTest {

    private val dateFormatter = SimpleDateFormat("EEEE HH:mm dd/MM/yyyy", Locale.ENGLISH)
    private val context: Context
        get() = RuntimeEnvironment.application

    private val stringResource = StringResource(context)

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
        Truth.assertThat(postCodeCity).isEqualTo("$modelLablel $tradeNameLabel $townLabel")
    }

    @Test
    fun should_format_time_slots_slash_separated() {
        //given
        val expectedFormat = "08:00 - 12:45 / 14:00 - 19:45"
        val store = mock<Store>()
        val timeSlots = mutableListOf(TimeSlot("08:00", "12:45"), TimeSlot("14:00", "19:45"))
        //when
        val timeSlotsFormatted = store.getTimeSlotsMsg(timeSlots)
        //then
        Truth.assertThat(timeSlotsFormatted).isEqualTo(expectedFormat)
    }

    @Test
    fun should_format_single_time_slot() {
        //given
        val expectedFormat = "08:00 - 12:45"
        val store = mock<Store>()
        val timeSlots = mutableListOf(TimeSlot("08:00", "12:45"))
        //when
        val timeSlotFormatted = store.getTimeSlotsMsg(timeSlots)
        //then
        Truth.assertThat(timeSlotFormatted).isEqualTo(expectedFormat)
    }

    @Test
    fun should_display_closed_msg() {
        //given
        val now = Calendar.getInstance().apply { time = dateFormatter.parse("Tuesday 20:27 22/08/2017") }
        val store = mock<Store>()
        given(store.openingDays).willReturn(linkedMapOf("tuesday" to mutableListOf(TimeSlot("09:00", "20:00"))))
        //when
        val message = store.getOpeningHoursMsg(context, now.timeInMillis)
        //then
        Truth.assertThat(message).isEqualTo(context.getString(R.string.store_locator_cell_closed_msg))
    }

    @Test
    fun should_display_closed_msg_when_no_closing_time_found() {
        //given
        val now = Calendar.getInstance().apply { time = dateFormatter.parse("Tuesday 20:27 22/08/2017") }
        val store = mock<Store>()
        //when
        val message = store.getOpeningHoursMsg(context, now.timeInMillis)
        //then
        Truth.assertThat(message).isEqualTo(context.getString(R.string.store_locator_cell_closed_msg))
    }

    @Test
    fun should_display_open_msg() {
        //given
        val now = Calendar.getInstance().apply { time = dateFormatter.parse("Tuesday 19:59 22/08/2017") }
        val store = mock<Store>()
        given(store.openingDays).willReturn(linkedMapOf("tuesday" to mutableListOf(TimeSlot("09:00", "20:00"))))
        //when
        val message = store.getOpeningHoursMsg(context, now.timeInMillis)
        //then
        Truth.assertThat(message).isEqualTo(context.getString(R.string.store_locator_cell_open_till_msg, "20:00"))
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
                                            mobile = null),
                          distance = 22834,
                          openingDays = linkedMapOf("monday" to mutableListOf(TimeSlot("09:00", "20:00")),
                                                    "tuesday" to mutableListOf(TimeSlot("09:00", "20:00")),
                                                    "wednesday" to mutableListOf(TimeSlot("09:00", "20:00"))),
                          services = emptyList(),
                          eCommerceServices = emptyList())

        val now = ZonedDateTime.of(LocalDateTime.of(2017, Month.DECEMBER, 21, 8, 0), ZONE_ID_PARIS)
        Truth.assertThat(store.openTill(now.toEpochMilli())).isNull()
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
                                            mobile = null),
                          distance = 22834,
                          openingDays = linkedMapOf("monday" to mutableListOf(TimeSlot("09:00", "20:00")),
                                                    "tuesday" to mutableListOf(TimeSlot("09:00", "20:00")),
                                                    "wednesday" to mutableListOf(TimeSlot("09:00", "20:00")),
                                                    "thursday" to mutableListOf()),
                          services = emptyList(),
                          eCommerceServices = emptyList())

        val now = ZonedDateTime.of(LocalDateTime.of(2017, Month.DECEMBER, 21, 10, 0), ZONE_ID_PARIS)
        Truth.assertThat(store.openTill(now.toEpochMilli())).isNull()
    }

    @Test
    fun should_map_drive_delivery_mode_label() {
        Truth.assertThat(Store.AccessMode.DRIVE.toLabel(stringResource)).isEqualTo("Drive")
    }

    @Test
    fun should_map_drive24_delivery_mode_label() {
        Truth.assertThat(Store.AccessMode.DRIVE24.toLabel(stringResource)).isEqualTo("Consigne 24/24")
    }

    @Test
    fun should_map_pickup_delivery_mode_label() {
        Truth.assertThat(Store.AccessMode.PICKUP.toLabel(stringResource)).isEqualTo("Drive Piéton")
    }

    @Test
    fun should_map_shipping_delivery_mode_label() {
        Truth.assertThat(Store.AccessMode.SHIPPING.toLabel(stringResource)).isEqualTo("Livraison")
    }

}
