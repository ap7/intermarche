package com.intermarche.moninter.ui.store.details

import android.content.SharedPreferences
import android.os.Build
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.NoDataAvailableException
import com.intermarche.moninter.domain.gasstation.GasPrice
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.E10
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.SP98
import com.intermarche.moninter.domain.gasstation.GasStationUseCase
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlipping
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.stickers.StickersViewModel
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import io.reactivex.Single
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
import java.util.Calendar
import java.util.Date

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P], qualifiers = "fr-rFR")
class GasStationViewModelTest {
    @Mock private lateinit var gasStationUseCase: GasStationUseCase
    @Mock private lateinit var store: Store
    @Mock private lateinit var sharedPreferences: SharedPreferences

    lateinit var viewModel: GasStationViewModel

    @Before
    fun setup() {
        MockitoAnnotations.initMocks(this)
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(sharedPreferences)

        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getFicheCarburantId()), any())).willReturn(true)
    }

    @Test
    fun should_show_section_when_gas_station_present() {
        // Given
        given(gasStationUseCase.isPresent(any())).willReturn(true)
        given(gasStationUseCase.getPrices(any())).willReturn(Single.just(emptyList()))


        // When
        viewModel = GasStationViewModel(store, gasStationUseCase)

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
    fun should_show_247_when_required() {
        // Given
        given(gasStationUseCase.isPresent(any())).willReturn(true)
        given(gasStationUseCase.getHours(any())).willReturn(true)
        given(gasStationUseCase.getPrices(any())).willReturn(Single.just(emptyList()))

        // When
        viewModel = GasStationViewModel(store, gasStationUseCase)

        // Then
        assertTrue(viewModel.isOpen247.get())
    }

    @Test
    fun should_hide_hours_when_not_247() {
        // Given
        given(gasStationUseCase.isPresent(any())).willReturn(true)
        given(gasStationUseCase.getHours(any())).willReturn(false)
        given(gasStationUseCase.getPrices(any())).willReturn(Single.just(emptyList()))


        // When
        viewModel = GasStationViewModel(store, gasStationUseCase)

        // Then
        assertFalse(viewModel.isOpen247.get())
    }


    @Test
    fun should_display_gas_prices() {
        // Given
        given(gasStationUseCase.isPresent(any())).willReturn(true)
        given(gasStationUseCase.getHours(any())).willReturn(false)
        given(gasStationUseCase.getPrices(any())).willReturn(Single.just(
                listOf(GasPrice(
                        type = E10,
                        name = "E10",
                        price = 1.275,
                        updateDate = Date()),
                       GasPrice(
                        type = SP98,
                        name = "SP98",
                        price = 1.349,
                        updateDate = Date()))
        ))

        // When
        viewModel = GasStationViewModel(store, gasStationUseCase)

        // Then
        assertEquals(2, viewModel.gasPrices.size)
        assertEquals(R.color.gas_SP95_E10, (viewModel.gasPrices[0] as GasPriceViewModel).colorRes)
    }


    @Test
    fun should_display_placeholder_on_errors() {
        // Given
        given(gasStationUseCase.isPresent(any())).willReturn(true)
        given(gasStationUseCase.getHours(any())).willReturn(false)
        given(gasStationUseCase.getPrices(any())).willReturn(
                Single.error<List<GasPrice>>(NoDataAvailableException()))

        // When
        viewModel = GasStationViewModel(store, gasStationUseCase)

        // Then
        assertEquals(1, viewModel.gasPrices.size)
        assertTrue(viewModel.gasPrices[0] is EmptyStateViewModel)
    }

    @Test
    fun should_display_last_update_date() {

        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, 2020);
        cal.set(Calendar.MONTH, 10);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        val date = cal.time

// Given
        given(gasStationUseCase.isPresent(any())).willReturn(true)
        given(gasStationUseCase.getHours(any())).willReturn(false)
        given(gasStationUseCase.getPrices(any())).willReturn(Single.just(
                listOf(GasPrice(
                        type = E10,
                        name = "E10",
                        price = 1.275,
                        updateDate = date),
                       GasPrice(
                               type = SP98,
                               name = "SP98",
                               price = 1.349,
                               updateDate = date))
        ))

        // When
        viewModel = GasStationViewModel(store, gasStationUseCase)

        // Then
        assertEquals("1 novembre 2020", viewModel.updateDate.get())
        assertEquals(2, viewModel.gasPrices.size)
        assertEquals(R.color.gas_SP95_E10, (viewModel.gasPrices[0] as GasPriceViewModel).colorRes)
    }
}
