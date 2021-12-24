package com.intermarche.moninter.ui.order

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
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
    private lateinit var userStoresManager: UserStoresManager
    private lateinit var shoppingCart: ShoppingCart
    private lateinit var userProfile: UserProfile
    private val orderWithNoAvailableProducts = Data().domain.orders[0]
    private val orderWithAvailableProducts = Data().domain.orders[1]

    @Before
    fun before() {
        userProfile = fullMock()
        ordersPlacedRepository = mock()
        userStoresManager = mock()
        shoppingCart = mock()
        viewModel = OrderDetailViewModel(
            userProfile,
            ordersPlacedRepository,
            userStoresManager,
            shoppingCart,
            mock(),
            tagContext = mock()
        )
    }

    @Test
    fun should_succeed_to_cancel_order() {
        // given
        given(ordersPlacedRepository.cancelOrder(any(), any())).willReturn(Completable.complete())
        given(userProfile.getAuthProfile()!!.accountId).willReturn("accountId")
        // when
        viewModel.cancelOrder("orderNumber")
            .test()
            // then
            .assertNoErrors()
            .assertComplete()
    }

    @Test
    fun should_fail_to_cancel_order() {
        // given
        given(ordersPlacedRepository.cancelOrder(any(), any())).willReturn(
            Completable.error(
                Throwable()
            )
        )
        given(userProfile.getAuthProfile()!!.accountId).willReturn("accountId")
        // when
        viewModel.cancelOrder("orderNumber")
            .test()
            // then
            .assertError(Throwable::class.java)
            .assertNotComplete()
    }

    @Test
    fun should_show_fullscreen_barcode_when_in_landscape() {
        // given
        val isLandscape = true
        // then
        Truth.assertThat(viewModel.shouldShowFullScreenBarcodeOnCreate(isLandscape)).isTrue()
    }

    @Test
    fun should_not_show_fullscreen_barcode_when_in_portrait() {
        // given
        val isLandscape = false
        // then
        Truth.assertThat(viewModel.shouldShowFullScreenBarcodeOnCreate(isLandscape)).isFalse()
    }

    @Test
    fun should_not_try_to_show_fullscreen_barcode_when_already_in_landscape() {
        // given
        val isLandscape = true
        viewModel.shouldShowFullScreenBarcodeOnCreate(isLandscape)
        // then
        Truth.assertThat(viewModel.shouldShowFullScreenBarcodeOnCreate(isLandscape)).isFalse()
    }

    @Test
    fun should_return_no_available_products() {
        // When
        viewModel.getAvailableProductsNumber(orderWithNoAvailableProducts)
            // Then
            .test()
            .assertNotComplete()
            .assertValueCount(1)
            .assertValueAt(0) {
                it == 0
            }
    }

    @Test
    fun should_return_one_available_product() {
        // When
        viewModel.getAvailableProductsNumber(orderWithAvailableProducts)
            // Then
            .test()
            .assertNotComplete()
            .assertValueCount(1)
            .assertValueAt(0) {
                it == 1
            }
    }

    @Test
    fun should_return_total_price() {
        // When
        viewModel.getAvailableProductsTotalPrice(orderWithAvailableProducts)
            // Then
            .test()
            .assertNotComplete()
            .assertValueCount(1)
            .assertValueAt(0) {
                it == 37.15
            }
    }

    @Test
    fun should_return_zero_for_total_price() {
        // When
        viewModel.getAvailableProductsTotalPrice(orderWithNoAvailableProducts)
            // Then
            .test()
            .assertNotComplete()
            .assertValueCount(1)
            .assertValueAt(0) {
                it == 0.0
            }
    }
}
