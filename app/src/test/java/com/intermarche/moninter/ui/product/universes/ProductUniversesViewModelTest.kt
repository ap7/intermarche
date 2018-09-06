package com.intermarche.moninter.ui.product.universes

import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.product.category.GetUniversesUseCase
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.PublishSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import com.intermarche.moninter.ui.product.Data as productData
import com.intermarche.moninter.ui.store.Data as storeData

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class ProductUniversesViewModelTest {

    private lateinit var useCase: GetUniversesUseCase
    private lateinit var storesManager: UserStoresManager
    private lateinit var shoppingCart: ShoppingCart
    private lateinit var viewModel: ProductUniversesViewModel
    private lateinit var productData: productData
    private lateinit var storeData: storeData

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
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
        val observable = PublishSubject.create<Triple<HomeShop?, List<ProductCategory>,Boolean>>()
        given(useCase.execute(any())).willReturn(observable)
        given(storesManager.getStoreOrError()).willReturn(Single.just(storeData.domain.store.copy(eCommerceServices = listOf(mock()))))
        val observer = viewModel.observeCategories().test()
        // When
       observable.onNext(Triple(null, listOf(category),false))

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
