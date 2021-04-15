package com.intermarche.moninter.ui.home.view

import android.graphics.Color
import android.os.Build
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.NoDataAvailableException
import com.intermarche.moninter.domain.dynamicui.DYNAMIC_UI_GAS_PRICES_ID
import com.intermarche.moninter.domain.dynamicui.DYNAMIC_UI_TYPE
import com.intermarche.moninter.domain.dynamicui.DynamicUiItem
import com.intermarche.moninter.domain.dynamicui.DynamicUiItem.Position
import com.intermarche.moninter.domain.dynamicui.GetDynamicUiUseCase
import com.intermarche.moninter.domain.gasstation.GasPrice
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.E10
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.GAZOLE
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.SP95
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.SP98
import com.intermarche.moninter.domain.gasstation.GasStationUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.store.Data
import com.intermarche.moninter.ui.store.details.GasPriceViewModel
import com.intermarche.moninter.utils.Optional
import io.reactivex.Single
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
import org.mockito.junit.MockitoJUnitRunner
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])class HomeGasPricesViewModelTest {
    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock private lateinit var  gasStationUseCase: GasStationUseCase
    @Mock private lateinit var getDynamicUiUseCase: GetDynamicUiUseCase

    lateinit var viewModel: HomeGasPricesViewModel

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        given(gasStationUseCase.getHours()).willReturn(false)
    }

    @Test
    fun should_have_default_style() {
        // Given
        given(getDynamicUiUseCase.getCategoryDynamicUi(
                DYNAMIC_UI_GAS_PRICES_ID, DYNAMIC_UI_TYPE.HOME)).willReturn(Single.just(Optional(null)))

        // When
        viewModel = HomeGasPricesViewModel(gasStationUseCase, getDynamicUiUseCase)

        // Then
        assertFalse(viewModel.isBold.get())
        assertEquals("center", viewModel.textAlignment.get())
        assertEquals(13, viewModel.textSize.get())
        assertEquals(Color.parseColor("#FFFFFF"), viewModel.textColor.get())

        assertTrue(viewModel.imageUrl.get().isNullOrBlank())

    }

    @Test
    fun should_apply_dynamicui() {
        // Given
        given(getDynamicUiUseCase.getCategoryDynamicUi(
                DYNAMIC_UI_GAS_PRICES_ID, DYNAMIC_UI_TYPE.HOME)).willReturn(Single.just(Optional(
                DynamicUiItem(
                    id = DYNAMIC_UI_GAS_PRICES_ID,
                    textColor = Color.parseColor("#000000"),
                    isBold = true,
                    textAlignment = "left",
                    fontSize = 18,
                    textPosition = null,
                    backgroundImage = "BIO.jpg"
                ))))

        // When
        viewModel = HomeGasPricesViewModel(gasStationUseCase, getDynamicUiUseCase)

        // Then
        assertTrue(viewModel.isBold.get())
        assertEquals("left", viewModel.textAlignment.get())
        assertEquals(18, viewModel.textSize.get())
        assertEquals(Color.parseColor("#000000"), viewModel.textColor.get())

        assertEquals("https://cdn.intermarche.com/mobileAppAssets/BIO.jpg", viewModel.imageUrl.get())

    }

    @Test
    fun should_display_remote_prices() {
        // Given
        given(getDynamicUiUseCase.getCategoryDynamicUi(
                DYNAMIC_UI_GAS_PRICES_ID, DYNAMIC_UI_TYPE.HOME)).willReturn(Single.just(Optional(null)))

        given(gasStationUseCase.getPrices()).willReturn(Single.just(Data().gasPrices))

        // When
        viewModel = HomeGasPricesViewModel(gasStationUseCase, getDynamicUiUseCase)
        viewModel.onResume()

        // Then
        assertTrue(viewModel.isShown.get())
        assertEquals(4, viewModel.gasPrices.size)
        assertEquals(R.color.gas_SP95_E10, (viewModel.gasPrices[0] as GasPriceViewModel).colorRes)
    }

    @Test
    fun should_hide_empty_prices() {
        // Given
        given(getDynamicUiUseCase.getCategoryDynamicUi(
                DYNAMIC_UI_GAS_PRICES_ID, DYNAMIC_UI_TYPE.HOME)).willReturn(Single.just(Optional(null)))

        given(gasStationUseCase.getPrices()).willReturn(Single.error(NoDataAvailableException()))

        // When
        viewModel = HomeGasPricesViewModel(gasStationUseCase, getDynamicUiUseCase)

        viewModel.onResume()

        // Then
        assertFalse(viewModel.isShown.get())

    }

    @Test
    fun should_show_open247() {
        // Given
        given(getDynamicUiUseCase.getCategoryDynamicUi(
                DYNAMIC_UI_GAS_PRICES_ID, DYNAMIC_UI_TYPE.HOME)).willReturn(Single.just(Optional(null)))

        given(gasStationUseCase.getPrices()).willReturn(Single.just(Data().gasPrices))
        given(gasStationUseCase.getHours()).willReturn(true)

        // When
        viewModel = HomeGasPricesViewModel(gasStationUseCase, getDynamicUiUseCase)

        viewModel.onResume()

        // Then
        assertTrue(viewModel.isOpen247.get())
    }
}
