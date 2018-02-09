package com.intermarche.moninter.ui.home

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.`when`
import java.util.Locale
import com.intermarche.moninter.ui.product.Data as productData
import com.intermarche.moninter.ui.store.Data as storeData

class HomeViewModelTest {

    private lateinit var shoppingCart: ShoppingCart
    private lateinit var viewModel: HomeViewModel
    private lateinit var userPreferences: LocalPreferences
    private lateinit var prospectusRepository: ProspectusRepository
    private lateinit var productData: productData
    private lateinit var storeData: storeData


    @Before
    fun before() {
        ItmSchedulers.initForTests()
        productData = productData()
        storeData = storeData()
        shoppingCart = MemoryShoppingCart(listOf())
        userPreferences = mock()
        prospectusRepository = mock()
        viewModel = HomeViewModel(shoppingCart, Locale.FRANCE, userPreferences, prospectusRepository, mock())
    }

    @Test
    fun should_observe_shopping_cart_change_when_add_product() {
        // Given
        val product = productData.domain.product
        val store = storeData.domain.store
        given(userPreferences.getDriveStore()).willReturn(store.copy(eCommerceServices = listOf(mock())))
        val observer = viewModel.observeShoppingCart().test()
        // When
        shoppingCart.add(product)
        shoppingCart.add(product)
        // Then
        observer.assertValueCount(3)
                .assertValueAt(1) { infos -> infos is ToolbarShoppingCartSummary.Model.FilledCart }
                .assertValueAt(2) { infos -> infos is ToolbarShoppingCartSummary.Model.FilledCart }
    }

    @Test
    fun should_observe_shopping_cart_change_when_remove_product() {
        // Given
        val product = productData.domain.product
        val store = storeData.domain.store
        given(userPreferences.getDriveStore()).willReturn(store.copy(eCommerceServices = listOf(mock())))
        val observer = viewModel.observeShoppingCart().test()
        // When
        shoppingCart.add(product)
        shoppingCart.delete(product)
        // Then
        observer.assertValueCount(3)
                .assertValueAt(1) { infos -> infos is ToolbarShoppingCartSummary.Model.FilledCart }
                .assertValueAt(2) { infos -> infos is ToolbarShoppingCartSummary.Model.EmptyCart }
    }

    @Test
    fun should_observe_prospectuses_with_error() {
        // Given
        val store = storeData.domain.store
        given(userPreferences.getDriveStore()).willReturn(store)
        given(prospectusRepository.getProspectuses(any())).willReturn(Single.create { emitter -> emitter.onError(mock()) })
        // Then
        viewModel.observeProspectuses()
                .test()
                .assertNoErrors()
                .assertNotComplete()
                .assertValueCount(2)
                .assertValueAt(0) { value -> value.loading == true }
                .assertValueAt(1) { value -> value.error == true }
    }

    @Test
    fun should_observe_prospectuses() {
        // Given
        val store = storeData.domain.store
        given(userPreferences.getDriveStore()).willReturn(store)
        given(prospectusRepository.getProspectuses(any())).willReturn(Single.create { emitter -> emitter.onSuccess(listOf()) })
        // Then
        viewModel.observeProspectuses()
                .test()
                .assertComplete()
                .assertNoErrors()
                .assertValueCount(2)
                .assertValueAt(0) { value -> value.loading == true }
                .assertValueAt(1) { value -> value.success == true }
    }

    @Test
    fun should_retry_prospectuses() {
        // Given
        `when`(prospectusRepository.getProspectuses(any()))
                .thenReturn(Single.create { emitter -> emitter.onError(Exception()) })
                .thenReturn(Single.create { emitter -> emitter.onSuccess(listOf()) })
        given(userPreferences.getDriveStore()).willReturn(storeData.domain.store)
        val observable = viewModel.observeProspectuses().test()
        // When
        viewModel.retry()
        // Then
        observable.assertNoErrors()
                .assertValueCount(4)
                .assertValueAt(0) { value -> value.loading == true }
                .assertValueAt(1) { value -> value.error == true }
                .assertValueAt(2) { value -> value.loading == true }
                .assertValueAt(3) { value -> value.success == true }

    }

    @Test
    fun should_observe_true_when_store_is_ecommerce() {
        // Given
        val store = storeData.domain.store
        given(userPreferences.getDriveStore()).willReturn(store.copy(eCommerceServices = listOf(mock())))
        // Then
        viewModel.observeSearchAvailability()
                .test()
                .assertValueCount(1)
                .assertValue(true)
    }

    @Test
    fun should_observe_false_when_store_is_not_ecommerce() {
        // Given
        val store = storeData.domain.store
        given(userPreferences.getDriveStore()).willReturn(store.copy(eCommerceServices = emptyList()))
        // Then
        viewModel.observeSearchAvailability()
                .test()
                .assertValueCount(1)
                .assertValue(false)
    }
}

