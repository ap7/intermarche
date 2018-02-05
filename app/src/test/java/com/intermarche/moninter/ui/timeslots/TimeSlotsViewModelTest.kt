package com.intermarche.moninter.ui.timeslots

import com.intermarche.moninter.data.network.store.StoreApi
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mock
import org.mockito.MockitoAnnotations

class TimeSlotsViewModelTest {

    private lateinit var viewModel: TimeSlotsViewModel
    private lateinit var data: Data

    @Mock lateinit var storeApi: StoreApi
    @Mock lateinit var userProfile: UserProfile

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        data = Data()
        viewModel = TimeSlotsViewModel(storeApi, userProfile)
    }

    @Test
    fun should_observe_time_slots() {
        //given
        given(storeApi.storeTimeSlots(any())).willReturn(Single.just(data.json.responseCheckout))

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
