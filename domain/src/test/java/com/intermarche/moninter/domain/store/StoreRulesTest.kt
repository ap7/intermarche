package com.intermarche.moninter.domain.store

import com.google.common.truth.Truth
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class StoreRulesTest {

    private val dateFormatter = SimpleDateFormat("EEEE HH:mm dd/MM/yyyy", Locale.ENGLISH)

    @Test
    fun should_format_post_code_city_properly() {
        // Given
        val store = mock<Store>()
        val address = mock<Store.Address>()
        given(store.address).willAnswer { address }
        given(address.postCode).willAnswer { "75011" }
        given(address.townLabel).willAnswer { "Paris" }
        // When
        val postCodeCity = store.postCodeCity
        // Then
        Truth.assertThat(postCodeCity).isEqualTo("75011 Paris")
    }

    @Test
    fun should_display_only_address_when_no_additional_address() {
        // Given
        val store = mock<Store>()
        val address = mock<Store.Address>()
        val addressString = "34 Rue du chemin pourpre"
        given(store.address).willAnswer { address }
        given(address.address).willAnswer { addressString }
        given(address.additionalAddress).willAnswer { null }
        // When
        val postCodeCity = store.fullAddress
        // Then
        Truth.assertThat(postCodeCity).isEqualTo(addressString)
    }

    @Test
    fun should_display_address_and_additional_address() {
        // Given
        val store = mock<Store>()
        val address = mock<Store.Address>()
        val addressString = "34 Rue du chemin pourpre"
        val additionalAddressString = "La taverne péremptoire"
        given(store.address).willAnswer { address }
        given(address.address).willAnswer { addressString }
        given(address.additionalAddress).willAnswer { additionalAddressString }
        // When
        val postCodeCity = store.fullAddress
        // Then
        Truth.assertThat(postCodeCity).isEqualTo("$addressString $additionalAddressString")
    }

    @Test
    fun should_display_full_store_name() {
        // Given
        val store = mock<Store>()
        val address = mock<Store.Address>()
        val modelLablel = "Express"
        val tradeNameLabel = "Intermarché"
        val townLabel = "Paris"
        given(store.address).willAnswer { address }
        given(store.modelLabel).willAnswer { modelLablel }
        given(store.tradeNameLabel).willAnswer { tradeNameLabel }
        given(address.townLabel).willAnswer { townLabel }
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
        val timeSlots = mutableListOf(Store.TimeSlot("08:00", "12:45"), Store.TimeSlot("14:00", "19:45"))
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
        val timeSlots = mutableListOf(Store.TimeSlot("08:00", "12:45"))
        //when
        val timeSlotFormatted = store.getTimeSlotsMsg(timeSlots)
        //then
        Truth.assertThat(timeSlotFormatted).isEqualTo(expectedFormat)
    }

    @Test
    fun should_display_closed_msg() {
        //given
        val closingTime = Calendar.getInstance().apply { time = dateFormatter.parse("Tuesday 20:00 22/08/2017") }
        val now = Calendar.getInstance().apply { time = dateFormatter.parse("Tuesday 20:27 22/08/2017") }
        val closedMessage = "Fermé"
        val openMessage = "Ouvert jusqu'à"
        val store = mock<Store>()
        given(store.openTill).willAnswer { closingTime.timeInMillis }
        //when
        val message = store.getOpeningHoursMsg(now.timeInMillis, closedMessage, openMessage)
        //then
        Truth.assertThat(message).isEqualTo(closedMessage)
    }

    @Test
    fun should_display_closed_msg_when_no_closing_time_found() {
        //given
        val now = Calendar.getInstance().apply { time = dateFormatter.parse("Tuesday 20:27 22/08/2017") }
        val closedMessage = "Fermé"
        val openMessage = "Ouvert jusqu'à"
        val store = mock<Store>()
        given(store.openTill).willAnswer { null }
        //when
        val message = store.getOpeningHoursMsg(now.timeInMillis, closedMessage, openMessage)
        //then
        Truth.assertThat(message).isEqualTo(closedMessage)
    }

    @Test
    fun should_display_open_msg() {
        //given
        val closingTime = Calendar.getInstance().apply { time = dateFormatter.parse("Tuesday 20:00 22/08/2017") }
        val now = Calendar.getInstance().apply { time = dateFormatter.parse("Tuesday 19:59 22/08/2017") }
        val closedMessage = "Fermé"
        val openMessage = "Ouvert jusqu'à"
        val expectedMsg = "$openMessage 20:00"
        val store = mock<Store>()
        given(store.openTill).willAnswer { closingTime.timeInMillis }
        //when
        val message = store.getOpeningHoursMsg(now.timeInMillis, closedMessage, openMessage)
        //then
        Truth.assertThat(message).isEqualTo(expectedMsg)
    }

}
