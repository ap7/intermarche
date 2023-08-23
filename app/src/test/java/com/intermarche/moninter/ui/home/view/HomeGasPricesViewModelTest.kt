package com.intermarche.moninter.ui.home.view

import android.content.Context
import android.graphics.Color
import android.os.Build
import android.view.View
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.NoDataAvailableException
import com.intermarche.moninter.domain.dynamicui.DYNAMIC_UI_GAS_PRICES_ID
import com.intermarche.moninter.domain.dynamicui.DynamicUiItem
import com.intermarche.moninter.domain.dynamicui.DynamicUiType
import com.intermarche.moninter.domain.dynamicui.GetDynamicUiUseCase
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.E85
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.GAZOLE
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.SP95
import com.intermarche.moninter.domain.gasstation.GasStationUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.store.Data
import com.intermarche.moninter.ui.store.details.legacy.GasItemViewModel
import com.intermarche.moninter.ui.store.details.legacy.GasPriceViewModel
import com.intermarche.moninter.ui.store.details.legacy.GasTypeViewModel
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.eq
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Ignore
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class HomeGasPricesViewModelTest {
    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var gasStationUseCase: GasStationUseCase
    private val backgroundDisptacher = UnconfinedTestDispatcher()

    @Mock
    private lateinit var getDynamicUiUseCase: GetDynamicUiUseCase

    lateinit var viewModel: HomeGasPricesViewModel

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.openMocks(this)
        given(gasStationUseCase.getHours()).willReturn(false)
    }

    @Test
    @Ignore("Not working in CI Fix me")
    fun should_have_default_style() {
        runTest(backgroundDisptacher) {
            // Given
            given(
                getDynamicUiUseCase.getCategoryDynamicUi(
                    DYNAMIC_UI_GAS_PRICES_ID,
                    DynamicUiType.HOME,
                ),
            ).willReturn(Single.just(Optional(null)))

            // When
            viewModel = HomeGasPricesViewModel(
                gasStationUseCase,
                getDynamicUiUseCase,
                backgroundDispatcher = backgroundDisptacher,
            )

            // Then
            assertFalse(viewModel.isBold.get())
            assertEquals("center", viewModel.textAlignment.get())
            assertEquals(12, viewModel.textSize.get())
            assertEquals(Color.parseColor("#FFFFFF"), viewModel.textColor.get())

            assertTrue(viewModel.imageUrl.get().isNullOrBlank())
        }
    }

    @Test
    @Ignore("Not working in CI Fix me")
    fun should_apply_dynamicui() {
        runTest(backgroundDisptacher) {
            // Given
            given(
                getDynamicUiUseCase.getCategoryDynamicUi(
                    DYNAMIC_UI_GAS_PRICES_ID,
                    DynamicUiType.HOME,
                ),
            ).willReturn(
                Single.just(
                    Optional(
                        DynamicUiItem(
                            id = DYNAMIC_UI_GAS_PRICES_ID,
                            textColor = Color.parseColor("#000000"),
                            isBold = true,
                            textAlignment = "left",
                            fontSize = 18,
                            textPosition = null,
                            backgroundImage = "BIO.jpg",
                            gridImage = null,
                        ),
                    ),
                ),
            )

            // When
            viewModel = HomeGasPricesViewModel(
                gasStationUseCase,
                getDynamicUiUseCase,
                backgroundDispatcher = backgroundDisptacher,
            )

            // Then
            assertTrue(viewModel.isBold.get())
            assertEquals("left", viewModel.textAlignment.get())
            assertEquals(18, viewModel.textSize.get())
            assertEquals(Color.parseColor("#000000"), viewModel.textColor.get())
            Truth.assertThat(
                viewModel.imageUrl.get(),
            ).isEqualTo(
                if (BuildConfig.FLAVOR == "fr") {
                    "${BuildConfig.CDN_URL}mobileAppAssets/BIO.jpg"
                } else {
                    "${BuildConfig.CDN_URL}BIO.jpg"
                },
            )
        }
    }

    @Test
    fun should_display_remote_prices() = runTest(backgroundDisptacher) {
        // Given
        given(
            getDynamicUiUseCase.getCategoryDynamicUi(
                DYNAMIC_UI_GAS_PRICES_ID,
                DynamicUiType.HOME,
            ),
        ).willReturn(Single.just(Optional(null)))

        given(gasStationUseCase.getSortedPrices()).willReturn(Result.success(Data().gasPrices))

        // When
        viewModel = HomeGasPricesViewModel(
            gasStationUseCase, getDynamicUiUseCase,
            backgroundDispatcher = backgroundDisptacher,
        )
        viewModel.refresh()

        // Then
        assertTrue(viewModel.isShown.get())
        assertEquals(4, viewModel.gasPrices.size)
        assertEquals(R.color.gas_SP95_E10, (viewModel.gasPrices[0] as GasPriceViewModel).colorRes)
    }

    @Test
    fun should_hide_empty_prices() = runTest(backgroundDisptacher) {
        // Given
        given(
            getDynamicUiUseCase.getCategoryDynamicUi(
                DYNAMIC_UI_GAS_PRICES_ID,
                DynamicUiType.HOME,
            ),
        ).willReturn(Single.just(Optional(null)))

        given(gasStationUseCase.getSortedPrices()).willReturn(
            Result.failure(
                NoDataAvailableException(),
            ),
        )

        // When
        viewModel = HomeGasPricesViewModel(
            gasStationUseCase, getDynamicUiUseCase,
            backgroundDispatcher = backgroundDisptacher,
        )

        viewModel.refresh()

        // Then
        assertFalse(viewModel.isShown.get())
    }

    @Test
    fun should_show_open247() = runTest(backgroundDisptacher) {
        // Given
        given(
            getDynamicUiUseCase.getCategoryDynamicUi(
                DYNAMIC_UI_GAS_PRICES_ID,
                DynamicUiType.HOME,
            ),
        ).willReturn(Single.just(Optional(null)))

        given(gasStationUseCase.getSortedPrices()).willReturn(Result.success(Data().gasPrices))
        given(gasStationUseCase.getHours()).willReturn(true)

        // When
        viewModel = HomeGasPricesViewModel(
            gasStationUseCase, getDynamicUiUseCase,
            backgroundDispatcher = backgroundDisptacher,
        )

        viewModel.refresh()

        // Then
        assertTrue(viewModel.isOpen247.get())
    }

    @Test
    fun should_show_all_gas_type_in_edit_mode() {
        // Given
        given(
            getDynamicUiUseCase.getCategoryDynamicUi(
                DYNAMIC_UI_GAS_PRICES_ID,
                DynamicUiType.HOME,
            ),
        ).willReturn(Single.just(Optional(null)))
        //   given(gasStationUseCase.getSortedPrices()).willReturn(Single.just(Data().gasPrices))
        val order = listOf(GAZOLE, SP95, E85)
        given(gasStationUseCase.getPersonalizedOrder()).willReturn(order)
        val view: View = mock(View::class.java)
        given(view.context).willReturn(ApplicationProvider.getApplicationContext<Context>())

        // When
        viewModel = HomeGasPricesViewModel(
            gasStationUseCase,
            getDynamicUiUseCase,
            backgroundDispatcher = backgroundDisptacher,
        )
//        viewModel.onResume()
        viewModel.onClickEditOrder(view)

        // Then
        assertTrue(viewModel.isDragNDropActive.get())
        assertEquals(viewModel.itemsAnimation.get(), R.anim.wobble)
        assertEquals(viewModel.editOrderRes.get(), R.drawable.ic_check_checked)

        assertEquals(order, viewModel.gasPrices.mapNotNull { (it as? GasItemViewModel)?.type })
    }

    @Test
    fun should_save_gas_order_on_quit_edit() = runTest(backgroundDisptacher) {
        // Given
        given(
            getDynamicUiUseCase.getCategoryDynamicUi(
                DYNAMIC_UI_GAS_PRICES_ID,
                DynamicUiType.HOME,
            ),
        ).willReturn(Single.just(Optional(null)))
        given(gasStationUseCase.getSortedPrices()).willReturn(Result.success(Data().gasPrices))
        given(gasStationUseCase.getHours()).willReturn(true)

        viewModel = HomeGasPricesViewModel(
            gasStationUseCase, getDynamicUiUseCase,
            backgroundDispatcher = backgroundDisptacher,
        )
        val order = listOf(GAZOLE, SP95, E85)
        val context = ApplicationProvider.getApplicationContext<Context>()
        viewModel.gasPrices.addAll(order.map { GasTypeViewModel(it, context) })
        viewModel.isDragNDropActive.set(true)

        val view: View = mock(View::class.java)
        given(view.context).willReturn(context)

        // When
//        viewModel.onResume()
        viewModel.onClickEditOrder(view)

        // Then
        verify(gasStationUseCase).savePersonalizedOrder(eq(order))

        assertFalse(viewModel.isDragNDropActive.get())
        assertEquals(viewModel.itemsAnimation.get(), 0)
        assertEquals(viewModel.editOrderRes.get(), R.drawable.ic_edit)

        assertEquals(R.color.gas_SP95_E10, (viewModel.gasPrices[0] as GasPriceViewModel).colorRes)
    }
}
