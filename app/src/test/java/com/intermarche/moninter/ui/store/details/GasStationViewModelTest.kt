package com.intermarche.moninter.ui.store.details

import android.content.SharedPreferences
import android.os.Build
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.NoDataAvailableException
import com.intermarche.moninter.domain.gasstation.GasPricesForStation
import com.intermarche.moninter.domain.gasstation.GasStationUseCase
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.store.Data
import com.intermarche.moninter.ui.store.details.legacy.GasPriceViewModel
import com.intermarche.moninter.ui.store.details.legacy.GasStationViewModel
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.threeten.bp.Instant

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P], qualifiers = "fr-rFR")
class GasStationViewModelTest {
    @Mock
    private lateinit var gasStationUseCase: GasStationUseCase

    @Mock
    private lateinit var store: Store

    @Mock
    private lateinit var sharedPreferences: SharedPreferences

    lateinit var viewModel: GasStationViewModel
    private val backgroundDisptacher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        MockitoAnnotations.initMocks(this)
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(sharedPreferences)

        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getGasStationStoreId()),
                any(),
            ),
        ).willReturn(true)
    }

    @Test
    fun should_show_section_when_gas_station_present() = runTest(backgroundDisptacher) {
        // Given
        given(gasStationUseCase.isPresent(any())).willReturn(true)
        given(gasStationUseCase.getPrices(any()))
            .willReturn(Result.success(GasPricesForStation(Instant.now(), emptyList())))

        // When
        viewModel = GasStationViewModel(store, gasStationUseCase, backgroundDisptacher)

        // Then
        assertTrue(viewModel.isShown.get())
    }

    @Test
    fun should_hide_section_when_gas_station_not_present() {
        // Given
        given(gasStationUseCase.isPresent(any())).willReturn(false)

        // When
        viewModel = GasStationViewModel(store, gasStationUseCase)

        // Then
        assertFalse(viewModel.isShown.get())
    }

    @Test
    fun should_show_247_when_required() = runTest(backgroundDisptacher) {
        // Given
        given(gasStationUseCase.isPresent(any())).willReturn(true)
        given(gasStationUseCase.getHours(any())).willReturn(true)
        given(gasStationUseCase.getPrices(any())).willReturn(
            Result.success(
                GasPricesForStation(
                    Instant.now(),
                    emptyList(),
                ),
            ),
        )

        // When
        viewModel = GasStationViewModel(store, gasStationUseCase, backgroundDisptacher)

        // Then
        assertTrue(viewModel.isOpen247.get())
    }

    @Test
    fun should_hide_hours_when_not_247() = runTest(backgroundDisptacher) {
        // Given
        given(gasStationUseCase.isPresent(any())).willReturn(true)
        given(gasStationUseCase.getHours(any())).willReturn(false)
        given(gasStationUseCase.getPrices(any())).willReturn(
            Result.success(
                GasPricesForStation(
                    Instant.now(),
                    emptyList(),
                ),
            ),
        )

        // When
        viewModel = GasStationViewModel(store, gasStationUseCase, backgroundDisptacher)

        // Then
        assertFalse(viewModel.isOpen247.get())
    }

    @Test
    fun should_display_gas_prices() = runTest(backgroundDisptacher) {
        // Given
        given(gasStationUseCase.isPresent(any())).willReturn(true)
        given(gasStationUseCase.getHours(any())).willReturn(false)
        given(gasStationUseCase.getPrices(any())).willReturn(
            Result.success(Data().gasPrices),
        )

        // When
        viewModel = GasStationViewModel(store, gasStationUseCase, backgroundDisptacher)

        // Then
        assertEquals(4, viewModel.gasPrices.size)
        assertEquals(R.color.gas_SP95_E10, (viewModel.gasPrices[0] as GasPriceViewModel).colorRes)
    }

    @Test
    fun should_display_placeholder_on_errors() = runTest(backgroundDisptacher) {
        // Given
        given(gasStationUseCase.isPresent(any())).willReturn(true)
        given(gasStationUseCase.getHours(any())).willReturn(false)
        given(gasStationUseCase.getPrices(any())).willReturn(
            Result.failure(NoDataAvailableException()),
        )

        // When
        viewModel = GasStationViewModel(store, gasStationUseCase, backgroundDisptacher)

        // Then
        assertEquals(1, viewModel.gasPrices.size)
        assertTrue(viewModel.gasPrices[0] is EmptyStateViewModel)
    }

    @Test
    fun should_display_last_update_date() = runTest(backgroundDisptacher) {
        // Given
        given(gasStationUseCase.isPresent(any())).willReturn(true)
        given(gasStationUseCase.getHours(any())).willReturn(false)
        given(gasStationUseCase.getPrices(any())).willReturn(Result.success(Data().gasPrices))

        // When
        viewModel =
            GasStationViewModel(store, gasStationUseCase, backgroundDisptacher)

        // Then
        assertEquals("05/09/2020", viewModel.updateDate.get())
        assertEquals(4, viewModel.gasPrices.size)
        assertEquals(R.color.gas_SP95_E10, (viewModel.gasPrices[0] as GasPriceViewModel).colorRes)
    }
}
