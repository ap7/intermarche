package com.intermarche.moninter.ui.store.details

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.gasstation.GasPricesForStation
import com.intermarche.moninter.domain.gasstation.GasStationDetailAddress
import com.intermarche.moninter.domain.gasstation.GasStationDetails
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import org.threeten.bp.LocalTime
import org.threeten.bp.Month
import org.threeten.bp.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class StoreDetailMapperTest {
    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var context: Context

    @Mock
    private lateinit var now: Now

    private val store: Store = Store(
        "storeId",
        "storeCode",
        "",
        "",
        null,
        Store.Address(
            "",
            "",
            LatLon(0.0, 0.0),
            "",
            "",
            "",
        ),
        emptyList(),
        emptyList(),
        emptyList(),
        null,
        distance = 1,
        gasStation = Store.GasStation(true),
    )

    private val gasStation: GasStationDetails = GasStationDetails(
        "",
        GasStationDetailAddress(
            "",
            "1",
            "2",
            "3",
            0.0,
            0.0,
        ),
        emptyList(),
        emptyList(),
        emptyList(),
    )

    @Mock
    private lateinit var sharedPreferences: SharedPreferences

    private val localDate = LocalDate.of(2022, Month.NOVEMBER, 17)
    private val localDateTime = LocalDateTime.of(2022, Month.NOVEMBER, 17, 11, 30, 0)
    private val localTime = LocalTime.of(11, 30, 0)
    private val zonedDateTime = ZonedDateTime.of(2022, 11, 17, 12, 0, 1, 1, ZONE_ID_PARIS)

    private val dateSlotIn = Store.DateSlot(localDate.minusDays(1), localDate.plusDays(1))
    private val dateSlotOut = Store.DateSlot(localDate.plusDays(3), localDate.plusDays(4))

    private val timeSlotIn = Store.TimeSlot(localTime.minusHours(3), localTime.plusHours(3))
    private val timeSlotOut = Store.TimeSlot(localTime.plusHours(3), localTime.plusHours(6))

    private val exceptionalOpeningToday = Store.ExceptionalDate(
        Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_OPENING,
        dateSlotIn,
        listOf(timeSlotIn),
        false,
    )

    private val exceptionalCloseToday = Store.ExceptionalDate(
        Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_CLOSING,
        dateSlotIn,
        listOf(timeSlotIn),
        false,
    )

    private val exceptionalOpeningTomorrow = Store.ExceptionalDate(
        Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_OPENING,
        dateSlotOut,
        listOf(timeSlotIn),
        false,
    )

    private val exceptionalCloseTomorrow = Store.ExceptionalDate(
        Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_CLOSING,
        dateSlotIn,
        listOf(timeSlotOut),
        false,
    )

    private val gasStationPrices: GasPricesForStation = GasPricesForStation(
        zonedDateTime.toInstant(),
        emptyList(),
    )

    private lateinit var mapper: StoreDetailUiMapper

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        given(now.localDate()).willReturn(localDate)
        given(now.localDateTime()).willReturn(localDateTime)
        given(now.zonedDateTime()).willReturn(zonedDateTime)
        given(context.getString(any<Int>())).willReturn("")
        given(context.getString(any<Int>(), any<String>())).willReturn("")
        given(context.getString(any<Int>(), any<String>(), any<String>())).willReturn("")
        FeatureFlippingLocal.init(sharedPreferences)
        mapper = StoreDetailUiMapperImpl(context = context)
    }

    @Test
    fun test_has_gas_station_activated() {
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getGasStationStoreId()),
                any(),
            ),
        ).willReturn(true)
        val storeMap = mapper.map(store, gasStation, gasStationPrices, now)
        assertTrue(storeMap.gasStationDetailsUi.hasGasStation)
    }

    @Test
    fun test_has_gas_station_deactivated() {
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getGasStationStoreId()),
                any(),
            ),
        ).willReturn(true)
        val storeMap = mapper.map(store.copy(gasStation = null), gasStation, gasStationPrices, now)
        assertFalse(storeMap.gasStationDetailsUi.hasGasStation)
    }

    @Test
    fun test_has_24_gas_station() {
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getGasStationStoreId()),
                any(),
            ),
        ).willReturn(true)
        val storeMap = mapper.map(
            store.copy(gasStation = Store.GasStation(true)),
            gasStation,
            gasStationPrices,
            now,
        )
        assertTrue(storeMap.gasStationDetailsUi.is24)
    }

    @Test
    fun test_has_not_24_gas_station() {
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getGasStationStoreId()),
                any(),
            ),
        ).willReturn(true)
        val storeMap = mapper.map(
            store.copy(gasStation = Store.GasStation(false)),
            gasStation,
            gasStationPrices,
            now,
        )
        assertFalse(storeMap.gasStationDetailsUi.is24)
    }

    @Test
    fun test_has_opened_24_gas_station() {
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getGasStationStoreId()),
                any(),
            ),
        ).willReturn(true)
        val storeMap = mapper.map(
            store.copy(gasStation = Store.GasStation(true)),
            gasStation,
            gasStationPrices,
            now,
        )
        assertTrue(storeMap.gasStationDetailsUi.isOpen)
    }

    @Test
    fun test_has_closed_24_gas_station() {
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getGasStationStoreId()),
                any(),
            ),
        ).willReturn(true)
        val storeMap = mapper.map(
            store.copy(gasStation = Store.GasStation(true)),
            gasStation.copy(exceptionalDates = listOf(exceptionalCloseToday)),
            gasStationPrices,
            now,
        )
        assertFalse(storeMap.gasStationDetailsUi.isOpen)
    }

    @Test
    fun test_has_opened_exceptional_gas_station() {
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getGasStationStoreId()),
                any(),
            ),
        ).willReturn(true)
        val storeMap = mapper.map(
            store.copy(gasStation = Store.GasStation(false)),
            gasStation.copy(exceptionalDates = listOf(exceptionalOpeningToday)),
            gasStationPrices,
            now,
        )
        assertTrue(storeMap.gasStationDetailsUi.isOpen)
    }

    @Test
    fun test_has_opened_exceptional_tomorrow_gas_station() {
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getGasStationStoreId()),
                any(),
            ),
        ).willReturn(true)
        val storeMap = mapper.map(
            store.copy(gasStation = Store.GasStation(false)),
            gasStation.copy(exceptionalDates = listOf(exceptionalOpeningTomorrow)),
            gasStationPrices,
            now,
        )
        assertFalse(storeMap.gasStationDetailsUi.isOpen)
    }

    @Test
    fun test_has_opened_regular_gas_station() {
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getGasStationStoreId()),
                any(),
            ),
        ).willReturn(true)
        val storeMap = mapper.map(
            store.copy(gasStation = Store.GasStation(false)),
            gasStation.copy(
                openingDays = listOf(
                    Store.OpeningDay(
                        now.localDate().dayOfWeek,
                        listOf(timeSlotIn),
                    ),
                ),
            ),
            gasStationPrices,
            now,
        )
        assertTrue(storeMap.gasStationDetailsUi.isOpen)
    }

    @Test
    fun test_has_close_exceptional_gas_station() {
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getGasStationStoreId()),
                any(),
            ),
        ).willReturn(true)
        val storeMap = mapper.map(
            store.copy(gasStation = Store.GasStation(false)),
            gasStation.copy(
                openingDays = listOf(
                    Store.OpeningDay(
                        now.localDate().dayOfWeek,
                        listOf(timeSlotIn),
                    ),
                ),
                exceptionalDates = listOf(exceptionalCloseToday),
            ),
            gasStationPrices,
            now,
        )
        assertFalse(storeMap.gasStationDetailsUi.isOpen)
    }

    @Test
    fun test_has_no_close_exceptional_gas_station() {
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getGasStationStoreId()),
                any(),
            ),
        ).willReturn(true)
        val storeMap = mapper.map(
            store.copy(gasStation = Store.GasStation(false)),
            gasStation.copy(
                openingDays = listOf(
                    Store.OpeningDay(
                        now.localDate().dayOfWeek,
                        listOf(timeSlotIn),
                    ),
                ),
                exceptionalDates = listOf(exceptionalCloseTomorrow),
            ),
            gasStationPrices,
            now,
        )
        assertTrue(storeMap.gasStationDetailsUi.isOpen)
    }

    @Test
    fun test_has_close_regular_gas_station() {
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getGasStationStoreId()),
                any(),
            ),
        ).willReturn(true)
        val storeMap = mapper.map(
            store.copy(gasStation = Store.GasStation(false)),
            gasStation.copy(
                openingDays = listOf(),
            ),
            gasStationPrices,
            now,
        )
        assertFalse(storeMap.gasStationDetailsUi.isOpen)
    }

    @Test
    fun test_get_gas_station_readable_address() {
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getGasStationStoreId()),
                any(),
            ),
        ).willReturn(true)
        val storeMap = mapper.map(
            store.copy(gasStation = Store.GasStation(true)),
            gasStation.copy(),
            gasStationPrices,
            now,
        )
        assertEquals(storeMap.gasStationDetailsUi.address, "1\n2 3")
    }
}
