package com.intermarche.moninter.data.network.store

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.cache.noCache
import com.intermarche.moninter.data.network.store.StoreJson.CalendarJson
import com.intermarche.moninter.data.network.store.StoreJson.ConfigurationStoreJson
import com.intermarche.moninter.data.network.store.StoreJson.OpeningJson
import com.intermarche.moninter.data.network.store.delivery.toDomain
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE24
import com.intermarche.moninter.domain.store.Store.AccessMode.PICKUP
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.Store.OpeningDay
import com.intermarche.moninter.domain.store.Store.TimeSlot
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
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
import com.intermarche.moninter.data.network.checkout.Data as DeliveryMethodsData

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
    fun should_map_storeOnlineServicesJson_to_domain_store() {
        val storeJson = data.json.storeJson.copy(onlineServices = null)
        val store = storeJson.toStore()
        Truth.assertThat(store).isEqualTo(data.domain.store.copy(storeOnlineServices = emptyList()))

        val store2Json =
            data.json.storeJson.copy(
                onlineServices = listOf(
                    StoreJson.StoreServiceJson(
                        description = "description",
                        label = "label",
                        pictoUrl = "pictoUrl",
                        redirectionUrl = "redirectionUrl",
                    ),
                ),
            )
        val store2 = store2Json.toStore()
        Truth.assertThat(store2)
            .isEqualTo(
                data.domain.store.copy(
                    storeOnlineServices = listOf(
                        Store.StoreService(
                            description = "description",
                            label = "label",
                            pictoUrl = "pictoUrl",
                            redirectionUrl = "redirectionUrl",
                        ),
                    ),
                ),
            )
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
    fun should_have_null_when_store_news_empty() {
        val storeJson = data.json.storeJson.copy(
            eCommerce = data.json.driveAnd24ECommerce.copy(
                configurationStoreJson = data.json.emptyNewsJson,
            ),
        )
        val store = storeJson.toStore()
        Truth.assertThat(store.getStoreNews()).isNull()
    }

    @Test
    fun should_have_null_when_store_news_out_date() {
        val storeJson = data.json.storeJson.copy(
            eCommerce = data.json.driveAnd24ECommerce.copy(
                configurationStoreJson = ConfigurationStoreJson(
                    listOf(data.json.newsJsonOutDate, data.json.newsJsonDisabled),
                ),
            ),
        )
        val store = storeJson.toStore()
        Truth.assertThat(store.getStoreNews()).isNull()
    }

    @Test
    fun should_have_the_prio_message_when_store_have_mix_messages() {
        val storeJson = data.json.storeJson.copy(
            eCommerce = data.json.driveAnd24ECommerce.copy(
                configurationStoreJson = ConfigurationStoreJson(
                    listOf(data.json.newsJson1, data.json.newsJson2, data.json.newsJsonPriority),
                ),
            ),
        )
        val store = storeJson.toStore()
        Truth.assertThat(store.getStoreNews()).isEqualTo("test message priority")
    }

    @Test
    fun should_have_first_message_when_store_have_many_messages() {
        val storeJson = data.json.storeJson.copy(
            eCommerce = data.json.driveAnd24ECommerce.copy(
                configurationStoreJson = ConfigurationStoreJson(
                    listOf(data.json.newsJson1, data.json.newsJson2),
                ),
            ),
        )
        val store = storeJson.toStore()
        Truth.assertThat(store.getStoreNews()).isEqualTo("test message 1")
    }

    @Test
    fun should_be_delivering_coord_when_attribute_is_missing() {
        val storeJson = data.json.storeJson.copy(
            deliversCoordinates = null,
        )
        val store = storeJson.toStore()
        assertThat(store.deliversCoordinates).isEqualTo(true)
    }

    @Test
    fun should_be_delivering_coord_when_attribute_is_true() {
        val storeJson = data.json.storeJson.copy(
            deliversCoordinates = true,
        )
        val store = storeJson.toStore()
        assertThat(store.deliversCoordinates).isEqualTo(true)
    }

    @Test
    fun should_not_be_delivering_coord_when_attribute_is_false() {
        val storeJson = data.json.storeJson.copy(
            deliversCoordinates = false,
        )
        val store = storeJson.toStore()
        assertThat(store.deliversCoordinates).isEqualTo(false)
    }

    @Test
    fun should_parse_opening_hours_when_multiple_time_slots() {
        val storeJson = data.json.multipleSlotsPerDayStoreJson
        val store = storeJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(
            listOf(
                OpeningDay(
                    MONDAY,
                    mutableListOf(timeSlot("08:00", "12:45"), timeSlot("14:00", "19:45")),
                ),
                OpeningDay(
                    TUESDAY,
                    mutableListOf(timeSlot("08:00", "12:45"), timeSlot("14:00", "19:45")),
                ),
                OpeningDay(WEDNESDAY, mutableListOf(timeSlot("09:00", "20:00"))),
                OpeningDay(
                    THURSDAY,
                    mutableListOf(timeSlot("08:00", "12:45"), timeSlot("14:00", "19:45")),
                ),
                OpeningDay(
                    FRIDAY,
                    mutableListOf(timeSlot("08:00", "12:45"), timeSlot("14:00", "19:45")),
                ),
                OpeningDay(
                    SATURDAY,
                    mutableListOf(timeSlot("08:00", "12:45"), timeSlot("14:00", "19:45")),
                ),
                OpeningDay(SUNDAY, mutableListOf(timeSlot("08:00", "12:45"))),
            ),
        )
    }

    @Test
    fun should_parse_opening_hours_when_same_day_time_slots_split() {
        val storeJson = data.json.sameDayMultipleSlotEntriesStoreJson
        val store = storeJson.toStore()
        Truth.assertThat(store.openingDays).isEqualTo(
            listOf(
                OpeningDay(
                    MONDAY,
                    mutableListOf(timeSlot("08:00", "12:45"), timeSlot("14:00", "19:45")),
                ),
                OpeningDay(
                    TUESDAY,
                    mutableListOf(timeSlot("08:00", "12:45"), timeSlot("14:00", "19:45")),
                ),
                OpeningDay(WEDNESDAY, mutableListOf(timeSlot("09:00", "20:00"))),
                OpeningDay(
                    THURSDAY,
                    mutableListOf(timeSlot("08:00", "12:45"), timeSlot("14:00", "19:45")),
                ),
                OpeningDay(
                    FRIDAY,
                    mutableListOf(timeSlot("08:00", "12:45"), timeSlot("14:00", "19:45")),
                ),
                OpeningDay(
                    SATURDAY,
                    mutableListOf(timeSlot("08:00", "12:45"), timeSlot("14:00", "19:45")),
                ),
                OpeningDay(SUNDAY, mutableListOf(timeSlot("08:00", "12:45"))),
            ),
        )
    }

    @Test
    fun should_not_fail_when_time_format_changed() {
        val strangelyFormatted = CalendarJson(
            openings = listOf(
                OpeningJson(daysRepresentation = "1111111", startHour = "01h00", endHour = "23h00"),
            ),
            exceptionalDates = null,
        )

        val openingDays = strangelyFormatted.toOpeningDays()

        assertThat(openingDays).hasSize(7)
        val slots: List<TimeSlot> = openingDays.flatMap { it.slots }.distinct()
        assertThat(slots).hasSize(1)
        val slot = slots[0]
        assertThat(slot.from).isEqualTo(LocalTime.of(1, 0))
        assertThat(slot.to).isEqualTo(LocalTime.of(23, 0))
    }

    @Test
    fun should_not_fail_when_start_hour_is_null() {
        val nullDate = CalendarJson(
            openings = listOf(
                OpeningJson(daysRepresentation = "1111111", startHour = null, endHour = "23h00"),
                OpeningJson(daysRepresentation = "0000001", startHour = "14h00", endHour = "23h00"),
            ),
            exceptionalDates = null,
        )

        val openingDays = nullDate.toOpeningDays()
        val daysClosed = openingDays.filter { it.slots.isEmpty() }
        val daysOpened = openingDays.filter { it.slots.isNotEmpty() }
        assertThat(daysOpened).hasSize(1)
        assertThat(daysClosed).hasSize(6)
    }

    @Test
    fun should_not_fail_when_end_hour_is_null() {
        val nullDate = CalendarJson(
            openings = listOf(
                OpeningJson(daysRepresentation = "1111111", startHour = "14h00", endHour = null),
                OpeningJson(daysRepresentation = "0000001", startHour = "14h00", endHour = "23h00"),
            ),
            exceptionalDates = null,
        )

        val openingDays = nullDate.toOpeningDays()

        val daysClosed = openingDays.filter { it.slots.isEmpty() }
        val daysOpened = openingDays.filter { it.slots.isNotEmpty() }
        assertThat(daysOpened).hasSize(1)
        assertThat(daysClosed).hasSize(6)
    }

    @Test
    fun should_map_deliveryModes_correctly() {
        // Given
        val valuesFromSwagger = listOf(
            "CONSIGNE",
            "DRIVE",
            "DRIVE_PIETON",
            "A_DOMICILE",
            "DRIVE_LIGHT",
            "DRIVE_SOLO",
            "?????",
        )
        /* And unknown will be evicted */
        val expectedMappings =
            listOf(DRIVE24, DRIVE, PICKUP, SHIPPING, DRIVE, DRIVE)

        // When
        val transformed = valuesFromSwagger.toEcommerceServices().map { it.accessMode }

        // Then
        assertThat(transformed).isEqualTo(expectedMappings)
    }

    @Test
    fun should_observe_time_slots() {
        // given
        val storeApi = mock<StoreApi>()
        val mockPreferences = mock<SharedPreferences>()
        val repository = NetworkStoreRepository(
            storeApi,
            noCache(),
            mock(),
        )
        val responseCheckout = DeliveryMethodsData().json.responseCheckout
        FeatureFlippingLocal.init(sharedPreferences = mockPreferences)
        FeatureFlippingLocal.isTesting = true
        given(mockPreferences.getBoolean("lad", false)).willAnswer { false }
        given(storeApi.storeTimeSlots(any())).willReturn(
            Single.just(
                responseCheckout,
            ),
        )

        // when
        val observer = repository.storeTimeSlots("storeId").test()

        // then
        observer.assertComplete()
            .assertNoErrors()
            .assertValueCount(1)
    }

    private fun timeSlot(from: String, to: String): TimeSlot {
        return TimeSlot(LocalTime.parse(from), LocalTime.parse(to))
    }

    @Test
    fun should_map_address_delivery_eligibility() {
        // Given
        val json = data.json.deliveryEligibilityJson
        // When
        val expected = json.addresses.first().toDomain()
        // Then
        assertThat(expected).isEqualTo(data.domain.cityEligibility)
    }
}
