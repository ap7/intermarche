package com.intermarche.moninter.ui.store.delivery

import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations
import com.intermarche.moninter.ui.store.Data as StoreData

class TimeSlotsViewModelTest {

    private lateinit var viewModel: TimeSlotsViewModel
    private lateinit var storeData: StoreData

    @Mock private lateinit var storeRepository: StoreRepository
    @Mock private lateinit var storesManager: UserStoresManager

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        storeData = StoreData()
        viewModel = TimeSlotsViewModel(storeRepository, storesManager)
    }

    @Test
    fun should_observe_time_slots() {
        //given
        given(storesManager.getStoreOrError()).willReturn(Single.just(storeData.domain.store))
        val deliveryMethods = mock<DeliveryMethods>()
        given(storeRepository.storeTimeSlots(any())).willReturn(Single.just(deliveryMethods))

        //when
        val observer = viewModel.observeTimeSlots().test()

        //then
        observer.assertComplete()
                .assertNoErrors()
                .assertValueCount(1)
                .assertValueAt(0) { it == deliveryMethods }
    }


    @Test
    fun should_observe_time_slots_when_store_id_provided() {
        //given
        val deliveryMethods = mock<DeliveryMethods>()
        given(storeRepository.storeTimeSlots(any())).willReturn(Single.just(deliveryMethods))
        val storeId = "someStoreId"

        //when
        val observer = viewModel.observeTimeSlots(storeId).test()

        //then
        verify(storesManager, never()).getStoreOrError()
        observer.assertComplete()
                .assertNoErrors()
                .assertValueCount(1)
                .assertValueAt(0) { it == deliveryMethods }
    }
}
