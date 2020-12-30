package com.intermarche.moninter.ui.checkout.delivery

import android.content.SharedPreferences
import android.os.Build
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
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
import org.threeten.bp.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class DeliveryMethodsViewModelTest {

    @Mock
    private lateinit var shoppingCart: ShoppingCart

    @Mock
    private lateinit var checkoutViewModel: CheckoutViewModel

    @Mock
    private lateinit var tagManager: TagManager

    @Mock
    private lateinit var tagContext: TagContext

    @Mock
    private lateinit var mockPrefs: SharedPreferences


    private lateinit var viewModel: DeliveryMethodsViewModel

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        FeatureFlippingLocal.init(mockPrefs)

        given(checkoutViewModel.shoppingCart).willReturn(shoppingCart)
        given(checkoutViewModel.totalPayableObservable).willReturn(MutableLiveData(0.0))

    }

    private fun buildDeliveryMethod(accessMode: Store.AccessMode = Store.AccessMode.DRIVE)
        = DeliveryMethod(accessMode = accessMode,
                deliveryType = accessMode.value,
                serviceStatus = null,
                volumeFees = 0.0,
                locationFees = 0.0,
                minAmount = 0.0,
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
                isMovingForThePlanet = false)

    @Test
    fun should_create_tab_for_deliveries() {
        // given
        given(checkoutViewModel.sortedDeliveryMethodList).willReturn(listOf(
                buildDeliveryMethod(Store.AccessMode.SHIPPING),
                buildDeliveryMethod(Store.AccessMode.DRIVE)
        ))
        viewModel = DeliveryMethodsViewModel(checkoutViewModel, tagManager, tagContext)

        //when
        // then
        assertEquals(Store.AccessMode.SHIPPING, viewModel.getDeliveryMethod(0).accessMode)
        assertEquals(Store.AccessMode.DRIVE, viewModel.getDeliveryMethod(1).accessMode)
        assertEquals(2, viewModel.tabsCount)
        assertTrue(viewModel.isManyTabs)
    }


    @Test
    fun should_update_selected_access_mode() {
        // given
        given(checkoutViewModel.sortedDeliveryMethodList).willReturn(listOf(
                buildDeliveryMethod(Store.AccessMode.SHIPPING),
                buildDeliveryMethod(Store.AccessMode.DRIVE)
        ))
        viewModel = DeliveryMethodsViewModel(checkoutViewModel, tagManager, tagContext)

        // when
        viewModel.onPageSelected(0)

        // then
        assertEquals(Store.AccessMode.SHIPPING, viewModel.accessMode)
        assertEquals(0, viewModel.getSelectedPageIndex())
    }
}
