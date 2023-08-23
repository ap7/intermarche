package com.intermarche.moninter.ui.product.families

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.then
import io.reactivex.Observable
import io.reactivex.subjects.PublishSubject
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers
import org.mockito.Mockito.isNull
import org.mockito.Mockito.verify
import java.util.Locale
import com.intermarche.moninter.ui.product.Data as productData
import com.intermarche.moninter.ui.store.Data as storeData

class ProductFamiliesViewModelTest {

    private lateinit var locale: Locale
    private lateinit var shoppingCart: ShoppingCart
    private lateinit var repository: ProductCategoryRepository
    private lateinit var viewModel: ProductFamiliesViewModel
    private lateinit var productData: productData
    private lateinit var storeData: storeData
    private lateinit var localPreferences: LocalPreferences
    private lateinit var storesManager: UserStoresManager
    private val quantityUpdateUseCase: QuantityUpdateUseCase = mock()

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        productData = productData()
        storeData = storeData()
        repository = mock()
        locale = Locale.FRANCE
        shoppingCart = mock()
        localPreferences = mock()
        storesManager = mock()
        viewModel = ProductFamiliesViewModel(
            repository,
            shoppingCart,
            storesManager,
            tagContext = mock(),
            retailMediaUseCase = mock(),
            onlinePreferences = mock(),
            quantityUpdateUseCase = quantityUpdateUseCase,
            backgroundDispatcher = testDispatcher,
        )
    }

    @Test
    fun should_observe_families() {
        // Given
        val observable = PublishSubject.create<List<ProductCategory>>()
        given(repository.observeCategories(any())).willReturn(observable)
        val observer = viewModel.observeFamilies(category1).test()
        // When
        observable.onNext(listOf(category2))
        // Then
        observer.assertNoErrors()
            .assertNotComplete()
            .assertValueCount(1)
        then(repository).should(never()).refresh(any(), any())
    }

    @Test
    fun should_add_or_update_shopping_cart_item() = runTest(testDispatcher) {
        // Given
        val product = productData.domain.product

        // When
        viewModel.updateItemQuantity(product, 2)

        // Then
        verify(quantityUpdateUseCase).addToCart(
            eq(product),
            eq(2),
            ArgumentMatchers.isNull(),
        )
    }

    @Test
    fun should_add_or_update_shopping_cart_item_mkp() = runTest(testDispatcher) {
        // Given
        val product = productData.domain.product.copy(marketPlace = productData.domain.marketPlace)

        // When
        viewModel.updateItemQuantity(product, 2, offerId = productData.domain.marketPlace.offerId)

        // Then
        verify(quantityUpdateUseCase).addToCart(
            any(),
            eq(2),
            eq(productData.domain.marketPlace.offerId),
        )
    }

    @Test
    fun should_observe_true_when_store_is_ecommerce() {
        // Given
        val store = storeData.domain.store
        val storeStatusPresent = StorePresent(store)
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                storeStatusPresent.copy(
                    store.copy(eCommerceServices = listOf(mock())),
                ),
            ),
        )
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
        val storeStatusPresent = StorePresent(store)
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                storeStatusPresent.copy(
                    store.copy(eCommerceServices = emptyList()),
                ),
            ),
        )
        // Then
        viewModel.observeSearchAvailability()
            .test()
            .assertValueCount(1)
            .assertValue(false)
    }
}

private val category2 = ProductCategory(2, "name", "url", 2, false)
private val category1 = ProductCategory(1, "name", "url", 0, false)
