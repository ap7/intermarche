package com.intermarche.moninter.data.network.store

import com.google.common.truth.Truth
import com.intermarche.moninter.data.network.store.StoreDetailsJson.ScheduleJson
import com.intermarche.moninter.data.network.store.StoreDetailsJson.StoreDetailsServiceJson
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.domain.store.Store.OpeningDay
import com.intermarche.moninter.domain.store.Store.TimeSlot
import org.junit.Before
import org.junit.Test
import org.threeten.bp.DayOfWeek.FRIDAY
import org.threeten.bp.DayOfWeek.MONDAY
import org.threeten.bp.DayOfWeek.SATURDAY
import org.threeten.bp.DayOfWeek.SUNDAY
import org.threeten.bp.DayOfWeek.THURSDAY
import org.threeten.bp.DayOfWeek.TUESDAY
import org.threeten.bp.DayOfWeek.WEDNESDAY
import org.threeten.bp.LocalTime

class MappingTest {
    private lateinit var data: Data

    @Before
    fun before() {
        data = Data()
    }

    @Test
    fun should_map_storejson_to_store() {
        val storeJson = data.json.storeJson
        val store = storeJson.toStore()
        Truth.assertThat(store).isEqualTo(data.domain.store)
    }

    @Test
    fun should_format_store_name_from_store_json_when_multiple_words() {
        val storeJson = data.json.storeJson.copy(tradeNameLabel = "INTERMARCHE HYPER")
        val expected = "Intermarche"
        val store = storeJson.toStore()
        Truth.assertThat(store.tradeNameLabel).isEqualTo(expected)
    }

    @Test
    fun should_format_store_model_from_store_json_when_multiple_words() {
        val storeJson = data.json.storeJson.copy(modelLabel = "CONTACT BOUCHERIE")
        val expected = "Contact"
        val store = storeJson.toStore()
        Truth.assertThat(store.modelLabel).isEqualTo(expected)
    }

    @Test
    fun should_format_store_name_from_store_json_when_single_word() {
        val storeJson = data.json.storeJson.copy(tradeNameLabel = "INTERMARCHE")
        val expected = "Intermarche"
        val store = storeJson.toStore()
        Truth.assertThat(store.tradeNameLabel).isEqualTo(expected)
    }

    @Test
    fun should_format_store_model_from_store_json_when_single_word() {
        val storeJson = data.json.storeJson.copy(modelLabel = "CONTACT")
        val expected = "Contact"
        val store = storeJson.toStore()
        Truth.assertThat(store.modelLabel).isEqualTo(expected)
    }

    @Test
    fun should_parse_opening_hours_when_multiple_time_slots() {
        val storeJson = data.json.multipleSlotsPerDayStoreJson
        val store = storeJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(listOf(OpeningDay(MONDAY, mutableListOf(timeSlot("08:00", "12:45"), timeSlot("14:00", "19:45"))),
                                                             OpeningDay(TUESDAY, mutableListOf(timeSlot("08:00", "12:45"), timeSlot("14:00", "19:45"))),
                                                             OpeningDay(WEDNESDAY, mutableListOf(timeSlot("09:00", "20:00"))),
                                                             OpeningDay(THURSDAY, mutableListOf(timeSlot("08:00", "12:45"), timeSlot("14:00", "19:45"))),
                                                             OpeningDay(FRIDAY, mutableListOf(timeSlot("08:00", "12:45"), timeSlot("14:00", "19:45"))),
                                                             OpeningDay(SATURDAY, mutableListOf(timeSlot("08:00", "12:45"), timeSlot("14:00", "19:45"))),
                                                             OpeningDay(SUNDAY, mutableListOf(timeSlot("08:00", "12:45")))))
    }

    @Test
    fun should_parse_opening_hours_when_same_day_time_slots_split() {
        val storeJson = data.json.sameDayMultipleSlotEntriesStoreJson
        val store = storeJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(listOf(OpeningDay(MONDAY, mutableListOf(timeSlot("08:00", "12:45"), timeSlot("14:00", "19:45"))),
                                                             OpeningDay(TUESDAY, mutableListOf(timeSlot("08:00", "12:45"), timeSlot("14:00", "19:45"))),
                                                             OpeningDay(WEDNESDAY, mutableListOf(timeSlot("09:00", "20:00"))),
                                                             OpeningDay(THURSDAY, mutableListOf(timeSlot("08:00", "12:45"), timeSlot("14:00", "19:45"))),
                                                             OpeningDay(FRIDAY, mutableListOf(timeSlot("08:00", "12:45"), timeSlot("14:00", "19:45"))),
                                                             OpeningDay(SATURDAY, mutableListOf(timeSlot("08:00", "12:45"), timeSlot("14:00", "19:45"))),
                                                             OpeningDay(SUNDAY, mutableListOf(timeSlot("08:00", "12:45")))))

    }

    @Test
    fun should_map_store_drive_access_mode() {
        Truth.assertThat("D".toAccessMode()).isEqualTo(AccessMode.DRIVE)
    }

    @Test
    fun should_map_store_pickup_access_mode() {
        Truth.assertThat("DP".toAccessMode()).isEqualTo(AccessMode.PICKUP)
    }

    @Test
    fun should_map_store_drive24_access_mode() {
        Truth.assertThat("D24".toAccessMode()).isEqualTo(AccessMode.DRIVE24)
    }

    @Test
    fun should_map_store_shipping_access_mode() {
        Truth.assertThat("LAD".toAccessMode()).isEqualTo(AccessMode.SHIPPING)
    }

    @Test
    fun should_map_exotic_store_access_mode_to_null() {
        Truth.assertThat("Perceval".toAccessMode()).isNull()
    }

    @Test
    fun should_map_null_store_access_mode_to_null() {
        val nullAccessModeJson: String? = null
        Truth.assertThat(nullAccessModeJson.toAccessMode()).isNull()
    }

    @Test
    fun should_map_services_from_detailsJson_when_services_is_present() {
        // Given
        val servicesJson = listOf(StoreDetailsServiceJson("fid", "fidelite", "description"))
        val deliveryMethods = listOf("DRIVE", "A_DOMICILE")
        val storeDetailsJson = data.json.storeDetailsJson.copy(services = servicesJson, activeDeliveryMethods = deliveryMethods)

        // When
        val store = storeDetailsJson.toStore()

        // Then
        Truth.assertThat(store.eCommerceServices).contains(ECommerceService(Store.AccessMode.DRIVE))
        Truth.assertThat(store.eCommerceServices).contains(ECommerceService(Store.AccessMode.SHIPPING))

        Truth.assertThat(store.services).contains(Store.Service("fid", "fidelite"))
    }

    @Test
    fun should_map_empty_lists_from_detailsJson_when_services_is_absent_from_ws() {
        // Given
        val servicesJson = null // Possible outcome from webservices
        val deliveryMethods = null
        val storeDetailsJson = data.json.storeDetailsJson.copy(services = servicesJson, activeDeliveryMethods = deliveryMethods)

        // When
        val store = storeDetailsJson.toStore()

        // Then
        Truth.assertThat(store.eCommerceServices).isEmpty()
        Truth.assertThat(store.services).isEmpty()
    }

    @Test
    fun should_format_store_name_from_store_details_json_when_multiple_words() {
        val storeDetailsJson = data.json.storeDetailsJson.copy(enseigne = "INTERMARCHE HYPER")
        val expected = "Intermarche"
        val store = storeDetailsJson.toStore()
        Truth.assertThat(store.tradeNameLabel).isEqualTo(expected)
    }

    @Test
    fun should_format_store_model_from_store_details_json_multiple_words() {
        val storeDetailsJson = data.json.storeDetailsJson.copy(vocation = "CONTACT BOUCHERIE")
        val expected = "Contact"
        val store = storeDetailsJson.toStore()
        Truth.assertThat(store.modelLabel).isEqualTo(expected)
    }

    @Test
    fun should_format_store_name_from_store_details_json_when_single_word() {
        val storeDetailsJson = data.json.storeDetailsJson.copy(enseigne = "INTERMARCHE")
        val expected = "Intermarche"
        val store = storeDetailsJson.toStore()
        Truth.assertThat(store.tradeNameLabel).isEqualTo(expected)
    }

    @Test
    fun should_format_store_model_from_store_details_json_when_single_word() {
        val storeDetailsJson = data.json.storeDetailsJson.copy(vocation = "CONTACT")
        val expected = "Contact"
        val store = storeDetailsJson.toStore()
        Truth.assertThat(store.modelLabel).isEqualTo(expected)
    }

    @Test
    fun should_map_schedules_when_morning_and_afternoon() {
        val storeDetailsJson = data.json.storeDetailsJson

        val expected = openingDays.toMutableList().apply {
            set(0, OpeningDay(MONDAY, listOf(timeSlot("09:00", "12:00"), timeSlot("14:00", "19:45"))))
            set(1, OpeningDay(TUESDAY, listOf(timeSlot("09:00", "12:00"), timeSlot("14:00", "19:45"))))
            set(2, OpeningDay(WEDNESDAY, listOf(timeSlot("09:00", "12:00"), timeSlot("14:00", "19:45"))))
        }
        val store = storeDetailsJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(expected)
    }

    @Test
    fun should_map_one_slot_day() {
        val storeDetailsJson = data.json.storeDetailsJson.copy(schedules = mapOf("lundi" to ScheduleJson("09h00",
                                                                                                         "",
                                                                                                         "",
                                                                                                         "19h45")))
        val expected = openingDays.toMutableList().apply { set(0, OpeningDay(MONDAY, listOf(timeSlot("09:00", "19:45")))) }
        val store = storeDetailsJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(expected)
    }

    @Test
    fun should_map_morning_when_afternoon_empty() {
        val storeDetailsJson = data.json.storeDetailsJson.copy(schedules = mapOf("lundi" to ScheduleJson("09h00",
                                                                                                         "12h00",
                                                                                                         "",
                                                                                                         "")))
        val expected = openingDays.toMutableList().apply { set(0, OpeningDay(MONDAY, listOf(timeSlot("09:00", "12:00")))) }
        val store = storeDetailsJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(expected)
    }

    @Test
    fun should_map_afternoon_when_morning_empty() {
        val storeDetailsJson = data.json.storeDetailsJson.copy(schedules = mapOf("lundi" to ScheduleJson("",
                                                                                                         "",
                                                                                                         "14h00",
                                                                                                         "19h45")))
        val expected = openingDays.toMutableList().apply { set(0, OpeningDay(MONDAY, listOf(timeSlot("14:00", "19:45")))) }
        val store = storeDetailsJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(expected)
    }

    @Test
    fun should_map_schedules_to_one_slot_day_even_when_afternoon_start_present() {
        val storeDetailsJson = data.json.storeDetailsJson.copy(schedules = mapOf("lundi" to ScheduleJson("09h00",
                                                                                                         "",
                                                                                                         "14h00",
                                                                                                         "19h45")))
        val expected = openingDays.toMutableList().apply { set(0, OpeningDay(MONDAY, listOf(timeSlot("09:00", "19:45")))) }
        val store = storeDetailsJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(expected)
    }


    @Test
    fun should_map_schedules_to_morning_even_afternoon_start_present() {
        val storeDetailsJson = data.json.storeDetailsJson.copy(schedules = mapOf("lundi" to ScheduleJson("09h00",
                                                                                                         "12h00",
                                                                                                         "14h00",
                                                                                                         "")))
        val expected = openingDays.toMutableList().apply { set(0, OpeningDay(MONDAY, listOf(timeSlot("09:00", "12:00")))) }
        val store = storeDetailsJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(expected)
    }

    @Test
    fun should_map_schedules_to_empty_list_when_empty_slots() {
        val storeDetailsJson = data.json.storeDetailsJson.copy(schedules = mapOf("lundi" to ScheduleJson("",
                                                                                                         "",
                                                                                                         "",
                                                                                                         "")))
        val expected = openingDays
        val store = storeDetailsJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(expected)
    }

    @Test
    fun should_map_schedules_to_empty_list_when_inconsistent_state1() {
        val storeDetailsJson = data.json.storeDetailsJson.copy(schedules = mapOf("lundi" to ScheduleJson("09h00",
                                                                                                         "",
                                                                                                         "",
                                                                                                         "")))
        val expected = openingDays
        val store = storeDetailsJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(expected)
    }

    @Test
    fun should_map_schedules_to_empty_list_when_inconsistent_state2() {
        val storeDetailsJson = data.json.storeDetailsJson.copy(schedules = mapOf("lundi" to ScheduleJson("",
                                                                                                         "10h00",
                                                                                                         "",
                                                                                                         "")))
        val expected = openingDays
        val store = storeDetailsJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(expected)
    }

    @Test
    fun should_map_schedules_to_empty_list_when_inconsistent_state3() {
        val storeDetailsJson = data.json.storeDetailsJson.copy(schedules = mapOf("lundi" to ScheduleJson("",
                                                                                                         "",
                                                                                                         "14h30",
                                                                                                         "")))
        val expected = openingDays
        val store = storeDetailsJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(expected)
    }

    @Test
    fun should_map_schedules_to_empty_list_when_inconsistent_state4() {
        val storeDetailsJson = data.json.storeDetailsJson.copy(schedules = mapOf("lundi" to ScheduleJson("",
                                                                                                         "",
                                                                                                         "",
                                                                                                         "17h30")))
        val expected = openingDays
        val store = storeDetailsJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(expected)
    }

    @Test
    fun should_map_schedules_to_empty_list_when_inconsistent_state5() {
        val storeDetailsJson = data.json.storeDetailsJson.copy(schedules = mapOf("lundi" to ScheduleJson("09h00",
                                                                                                         "",
                                                                                                         "14h30",
                                                                                                         "")))
        val expected = openingDays
        val store = storeDetailsJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(expected)
    }

    @Test
    fun should_map_schedules_to_empty_list_when_inconsistent_state6() {
        val storeDetailsJson = data.json.storeDetailsJson.copy(schedules = mapOf("lundi" to ScheduleJson("",
                                                                                                         "12h00",
                                                                                                         "14h30",
                                                                                                         "17h30")))
        val expected = openingDays
        val store = storeDetailsJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(expected)
    }

    @Test
    fun should_map_schedules_to_empty_list_when_inconsistent_state7() {
        val storeDetailsJson = data.json.storeDetailsJson.copy(schedules = mapOf("lundi" to ScheduleJson("",
                                                                                                         "12h00",
                                                                                                         "14h30",
                                                                                                         "")))
        val expected = openingDays
        val store = storeDetailsJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(expected)
    }

    @Test
    fun should_map_schedules_to_empty_list_when_inconsistent_state8() {
        val storeDetailsJson = data.json.storeDetailsJson.copy(schedules = mapOf("lundi" to ScheduleJson("",
                                                                                                         "12h00",
                                                                                                         "",
                                                                                                         "17h30")))
        val expected = openingDays
        val store = storeDetailsJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(expected)
    }

    @Test
    fun should_map_schedules_to_empty_list_when_inconsistent_state9() {
        val storeDetailsJson = data.json.storeDetailsJson.copy(schedules = mapOf("lundi" to ScheduleJson("09h00",
                                                                                                         "12h00",
                                                                                                         "",
                                                                                                         "19h45")))
        val expected = openingDays
        val store = storeDetailsJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(expected)
    }


    private val openingDays = listOf(OpeningDay(MONDAY, listOf()),
                                     OpeningDay(TUESDAY, listOf()),
                                     OpeningDay(WEDNESDAY, listOf()),
                                     OpeningDay(THURSDAY, listOf()),
                                     OpeningDay(FRIDAY, listOf()),
                                     OpeningDay(SATURDAY, listOf()),
                                     OpeningDay(SUNDAY, listOf()))


    private fun timeSlot(from: String, to: String): TimeSlot {
        return TimeSlot(LocalTime.parse(from), LocalTime.parse(to))
    }
}

