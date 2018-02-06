package com.intermarche.moninter.ui.store.delivery

import com.intermarche.moninter.data.network.store.StoreApi
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations

class TimeSlotsViewModelTest {

    private lateinit var viewModel: TimeSlotsViewModel
    private lateinit var data: Data

    @Mock
    lateinit var storeApi: StoreApi
    @Mock
    lateinit var userProfile: UserProfile

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        data = Data()
        viewModel = TimeSlotsViewModel(storeApi, userProfile)
    }

    @Test
    fun should_observe_time_slots() {
        //given
        given(userProfile.getDriveStore()).willReturn(store)
        given(storeApi.storeTimeSlots(store.id)).willReturn(Single.just(data.json.responseCheckout))

        //when
        val observer = viewModel.observeTimeSlots().test()

        //then
        observer.assertComplete()
        Assert.assertEquals(false, viewModel.isSingleMode)
        Assert.assertNotNull(viewModel.drive24DeliveryMethod)
        Assert.assertNotNull(viewModel.shippingDeliveryMethod)
        Assert.assertNull(viewModel.driveDeliveryMethod)
        Assert.assertNull(viewModel.pickupDeliveryMethod)
    }
}

private val storeAddress = Store.Address("", null, LatLon(1.0, 1.0), null, "", null)
private val store = Store("storeId", "", "", null, storeAddress, null, null, null, null)
