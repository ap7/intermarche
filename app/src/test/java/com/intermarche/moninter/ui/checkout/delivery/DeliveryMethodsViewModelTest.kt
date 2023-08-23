package com.intermarche.moninter.ui.checkout.delivery

import android.content.SharedPreferences
import android.os.Build
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.checkout.RemoveItemsForDeliveryUseCase
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.domain.checkout.deliveries.deliveryMethodFixture
import com.intermarche.moninter.domain.checkout.deliveries.shippingMethodFixture
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class DeliveryMethodsViewModelTest {

    @Mock
    private lateinit var chooseDeliveryUseCase: ChooseDeliveryUseCase

    @Mock
    private lateinit var removeItemsForDeliveryUseCase: RemoveItemsForDeliveryUseCase

    @Mock
    private lateinit var totalCommandUseCase: TotalCommandUseCase

    @Mock
    private lateinit var parentViewModel: DeliveryMethodsMainViewModel

    @Mock
    private lateinit var mockPrefs: SharedPreferences

    private lateinit var viewModel: DeliveryMethodsViewModel

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        FeatureFlippingLocal.init(mockPrefs)
    }

    @Test
    fun should_create_tab_for_deliveries() {
        // given
        given(chooseDeliveryUseCase.sortedDeliveryMethods).willReturn(
            listOf(
                deliveryMethodFixture,
                shippingMethodFixture,
            ),
        )
        viewModel = DeliveryMethodsViewModel(
            chooseDeliveryUseCase,
            removeItemsForDeliveryUseCase,
            totalCommandUseCase,
            parentViewModel,
        )

        // when
        // then
        assertEquals(Store.AccessMode.DRIVE, viewModel.getDeliveryMethod(0).accessMode)
        assertEquals(Store.AccessMode.SHIPPING, viewModel.getDeliveryMethod(1).accessMode)
        assertEquals(2, viewModel.tabsCount)
        assertTrue(viewModel.isManyTabs)
    }

    @Test
    fun should_select_stored_access_mode() {
        // given
        given(parentViewModel.accessMode).willReturn(Store.AccessMode.SHIPPING)
        given(chooseDeliveryUseCase.sortedDeliveryMethods).willReturn(
            listOf(
                deliveryMethodFixture,
                shippingMethodFixture,
            ),
        )

        // when
        viewModel = DeliveryMethodsViewModel(
            chooseDeliveryUseCase,
            removeItemsForDeliveryUseCase,
            totalCommandUseCase,
            parentViewModel,
        )

        // then
        assertEquals(1, viewModel.getSelectedPageIndex())
    }
}
