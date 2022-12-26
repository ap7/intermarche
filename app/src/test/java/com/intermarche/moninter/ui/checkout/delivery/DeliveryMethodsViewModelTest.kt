package com.intermarche.moninter.ui.checkout.delivery

import android.content.SharedPreferences
import android.os.Build
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.checkout.RemoveItemsForDeliveryUseCase
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryType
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

    private fun buildDeliveryMethod(accessMode: Store.AccessMode = Store.AccessMode.DRIVE) =
        DeliveryMethod(
            accessMode = accessMode,
            deliveryType = DeliveryType.DRIVELIGHT,
            serviceStatus = null,
            volumeFees = 0.0,
            locationFees = 0.0,
            minAmount = 0.0,
            maxVolume = null,
            firstDeliveryMsg = null,
            smallCartThreshold = 0,
            bigCartThreshold = 0,
            smallCartNormalPricing = 0.0,
            normalCartNormalPricing = 0.0,
            bigCartNormalPricing = 0.0,
            smallCartIncreasedPricing = 0.0,
            normalCartIncreasedPricing = 0.0,
            bigCartIncreasedPricing = 0.0,
            smallCartPromoPricing = 0.0,
            normalCartPromoPricing = 0.0,
            bigCartPromoPricing = 0.0,
            hasLocationExtraCost = false,
            locationExtraCostAmount = 0.0,
            floorType = 0,
            hasVolumeExtraCost = false,
            volumeExtraCostAmount = 0.0,
            volumeExtraCost = 0,
            daysList = listOf(),
            paymentsList = listOf(),
            hasMobileParking = false,
            isMovingForThePlanet = false
        )

    @Test
    fun should_create_tab_for_deliveries() {
        // given
        given(chooseDeliveryUseCase.sortedDeliveryMethods).willReturn(
            listOf(
                buildDeliveryMethod(Store.AccessMode.DRIVE),
                buildDeliveryMethod(Store.AccessMode.SHIPPING)
            )
        )
        viewModel = DeliveryMethodsViewModel(
            chooseDeliveryUseCase,
            removeItemsForDeliveryUseCase,
            totalCommandUseCase,
            parentViewModel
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
                buildDeliveryMethod(Store.AccessMode.DRIVE),
                buildDeliveryMethod(Store.AccessMode.SHIPPING)
            )
        )

        // when
        viewModel = DeliveryMethodsViewModel(
            chooseDeliveryUseCase,
            removeItemsForDeliveryUseCase,
            totalCommandUseCase,
            parentViewModel
        )

        // then
        assertEquals(1, viewModel.getSelectedPageIndex())
    }
}
