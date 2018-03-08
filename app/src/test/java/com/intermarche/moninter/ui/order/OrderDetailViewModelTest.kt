package com.intermarche.moninter.ui.order

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.fullMock
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
import org.junit.Before
import org.junit.Test

class OrderDetailViewModelTest {

    private lateinit var viewModel: OrderDetailViewModel
    private lateinit var ordersPlacedRepository: OrdersPlacedRepository
    private lateinit var userProfile: UserProfile

    @Before
    fun before() {
        userProfile = fullMock()
        ordersPlacedRepository = mock()
        viewModel = OrderDetailViewModel(userProfile, ordersPlacedRepository)
    }


    @Test
    fun should_succeed_to_cancel_order() {
        //given
        given(ordersPlacedRepository.cancelOrder(any(), any())).willReturn(Completable.complete())
        given(userProfile.getAuthProfile()!!.accountId).willReturn("accountId")
        //when
        viewModel.cancelOrder("orderNumber")
                .test()
                //then
                .assertNoErrors()
                .assertComplete()
    }

    @Test
    fun should_fail_to_cancel_order() {
        //given
        given(ordersPlacedRepository.cancelOrder(any(), any())).willReturn(Completable.error(Throwable()))
        given(userProfile.getAuthProfile()!!.accountId).willReturn("accountId")
        //when
        viewModel.cancelOrder("orderNumber")
                .test()
                //then
                .assertError(Throwable::class.java)
                .assertNotComplete()
    }
}