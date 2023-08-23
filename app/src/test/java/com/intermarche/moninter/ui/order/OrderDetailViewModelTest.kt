package com.intermarche.moninter.ui.order

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.order.ItmOrdersUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.order.itm.OrderDetailViewModel
import com.intermarche.moninter.ui.order.local.LocalStorageDelegate
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
import org.junit.Before
import org.junit.Test

class OrderDetailViewModelTest {

    private lateinit var viewModel: OrderDetailViewModel
    private val itmOrdersUseCase: ItmOrdersUseCase = mock()
    private val localStorageDelegate: LocalStorageDelegate = mock()
    private lateinit var userStoresManager: UserStoresManager
    private lateinit var quantityUpdateUseCase: QuantityUpdateUseCase
    private val orderWithNoAvailableProducts = Data().domain.orders[0]
    private val orderWithAvailableProducts = Data().domain.orders[1]

    @Before
    fun before() {
        userStoresManager = mock()
        quantityUpdateUseCase = mock()
        viewModel = OrderDetailViewModel(
            itmOrdersUseCase,
            userStoresManager,
            quantityUpdateUseCase,
            localStorageDelegate,
        )
    }

    @Test
    fun should_succeed_to_cancel_order() {
        // given
        given(itmOrdersUseCase.cancelOrder(any())).willReturn(Completable.complete())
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
        given(itmOrdersUseCase.cancelOrder(any())).willReturn(
            Completable.error(
                Throwable(),
            ),
        )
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
