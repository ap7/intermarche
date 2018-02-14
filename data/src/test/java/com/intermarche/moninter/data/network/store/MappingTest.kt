package com.intermarche.moninter.data.network.store

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.store.Store.AccessMode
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
    fun should_map_multiple_words_name_storejson_to_store() {
        val storeJson = data.json.storeJson.copy(tradeNameLabel = "INTERMARCHE HYPER", modelLabel = "CONTACT BOUCHERIE")
        val store = storeJson.toStore()
        Truth.assertThat(store).isEqualTo(data.domain.store)
    }

    @Test
    fun should_parse_opening_hours_when_multiple_time_slots() {
        val storeJson = data.json.multipleSlotsPerDayStoreJson
        val store = storeJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(listOf(OpeningDay(MONDAY, mutableListOf(TimeSlot("08:00", "12:45"), TimeSlot("14:00", "19:45"))),
                                                             OpeningDay(TUESDAY, mutableListOf(TimeSlot("08:00", "12:45"), TimeSlot("14:00", "19:45"))),
                                                             OpeningDay(WEDNESDAY, mutableListOf(TimeSlot("09:00", "20:00"))),
                                                             OpeningDay(THURSDAY, mutableListOf(TimeSlot("08:00", "12:45"), TimeSlot("14:00", "19:45"))),
                                                             OpeningDay(FRIDAY, mutableListOf(TimeSlot("08:00", "12:45"), TimeSlot("14:00", "19:45"))),
                                                             OpeningDay(SATURDAY, mutableListOf(TimeSlot("08:00", "12:45"), TimeSlot("14:00", "19:45"))),
                                                             OpeningDay(SUNDAY, mutableListOf(TimeSlot("08:00", "12:45")))))
    }

    @Test
    fun should_parse_opening_hours_when_same_day_time_slots_split() {
        val storeJson = data.json.sameDayMultipleSlotEntriesStoreJson
        val store = storeJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(listOf(OpeningDay(MONDAY, mutableListOf(TimeSlot("08:00", "12:45"), TimeSlot("14:00", "19:45"))),
                                                             OpeningDay(TUESDAY, mutableListOf(TimeSlot("08:00", "12:45"), TimeSlot("14:00", "19:45"))),
                                                             OpeningDay(WEDNESDAY, mutableListOf(TimeSlot("09:00", "20:00"))),
                                                             OpeningDay(THURSDAY, mutableListOf(TimeSlot("08:00", "12:45"), TimeSlot("14:00", "19:45"))),
                                                             OpeningDay(FRIDAY, mutableListOf(TimeSlot("08:00", "12:45"), TimeSlot("14:00", "19:45"))),
                                                             OpeningDay(SATURDAY, mutableListOf(TimeSlot("08:00", "12:45"), TimeSlot("14:00", "19:45"))),
                                                             OpeningDay(SUNDAY, mutableListOf(TimeSlot("08:00", "12:45")))))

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
}

private fun TimeSlot(from: String, to: String): TimeSlot {
    return TimeSlot(LocalTime.parse(from), LocalTime.parse(to))
}