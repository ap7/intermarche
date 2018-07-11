package com.intermarche.moninter.ui.product.universes

import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.product.category.GetUniversesUseCase
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.PublishSubject
import org.junit.Before
import org.junit.Test
import com.intermarche.moninter.ui.product.Data as productData
import com.intermarche.moninter.ui.store.Data as storeData

class ProductUniversesViewModelTest {

    private lateinit var useCase: GetUniversesUseCase
    private lateinit var storesManager: UserStoresManager
    private lateinit var shoppingCart: ShoppingCart
    private lateinit var viewModel: ProductUniversesViewModel
    private lateinit var productData: productData
    private lateinit var storeData: storeData

    @Before
    fun before() {
        productData = productData()
        storeData = storeData()
        useCase = mock()
        storesManager = mock()
        shoppingCart = MemoryShoppingCart(listOf())
        viewModel = ProductUniversesViewModel(useCase, storesManager, shoppingCart)
    }

    @Test
    fun should_observe_shopping_cart() {
        // Given
        val product = productData.domain.product
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(storeData.domain.store.copy(eCommerceServices = listOf(mock())))))
        val observer = viewModel.observeShoppingCart().test()
        // When
        shoppingCart.add(product)
        // Then
        observer.assertNotComplete()
                .assertValueCount(2)
                .assertNoErrors()
    }

    @Test
    fun should_observe_universes() {
        // Given
        val observable = PublishSubject.create<Pair<HomeShop?, List<ProductCategory>>>()
        given(useCase.execute()).willReturn(observable)
        given(storesManager.getStoreOrError()).willReturn(Single.just(storeData.domain.store.copy(eCommerceServices = listOf(mock()))))
        val observer = viewModel.observeCategories().test()
        // When
        observable.onNext(Pair(null, listOf(category)))
        // Then
        observer.assertNoErrors()
                .assertNotComplete()
                .assertValueCount(1)
    }

    @Test
    fun should_observe_true_when_store_is_ecommerce() {
        // Given
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(storeData.domain.store.copy(eCommerceServices = listOf(mock())))))
        // When
        val observer = viewModel.observeSearchAvailability().test()
        // Then
        observer.assertValueCount(1)
                .assertValue(true)
    }

    @Test
    fun should_observe_false_when_store_is_not_ecommerce() {
        // Given
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(storeData.domain.store.copy(eCommerceServices = emptyList()))))
        // When
        val observer = viewModel.observeSearchAvailability().test()
        // Then
        observer.assertValueCount(1)
                .assertValue(false)
    }
}

private val category = ProductCategory(2, "name", "url", 2, false)
