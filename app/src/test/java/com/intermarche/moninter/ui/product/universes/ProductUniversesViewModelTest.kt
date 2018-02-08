package com.intermarche.moninter.ui.product.universes

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import io.reactivex.Completable
import io.reactivex.subjects.PublishSubject
import org.junit.Before
import org.junit.Test
import java.util.Locale
import com.intermarche.moninter.ui.product.Data as productData
import com.intermarche.moninter.ui.store.Data as storeData

class ProductUniversesViewModelTest {

    private lateinit var repository: ProductCategoryRepository
    private lateinit var localPreferences: LocalPreferences
    private lateinit var shoppingCart: ShoppingCart
    private lateinit var locale: Locale
    private lateinit var viewModel: ProductUniversesViewModel
    private lateinit var productData: productData
    private lateinit var storeData: storeData

    @Before
    fun before() {
        productData = productData()
        storeData = storeData()
        repository = mock()
        localPreferences = mock()
        locale = Locale.FRANCE
        shoppingCart = MemoryShoppingCart(listOf())
        viewModel = ProductUniversesViewModel(repository, localPreferences, shoppingCart, locale)
    }

    @Test
    fun should_observe_shopping_cart() {
        // Given
        val product = productData.domain.product
        val store = storeData.domain.store
        given(localPreferences.getDriveStore()).willReturn(store.copy(eCommerceServices = listOf(mock())))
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
        val observable = PublishSubject.create<List<ProductCategory>>()
        given(repository.observeUniverses()).willReturn(observable)
        val observer = viewModel.observeCategories().test()
        // When
        observable.onNext(listOf(category))
        // Then
        observer.assertNoErrors()
                .assertNotComplete()
                .assertValueCount(1)
        then(repository).should(never()).refresh(any())
    }

    @Test
    fun should_return_no_universes_when_no_store() {
        // Given
        val observable = PublishSubject.create<List<ProductCategory>>()
        given(repository.observeUniverses()).willReturn(observable)
        given(localPreferences.getDriveStore()).willReturn(null)
        val observer = viewModel.observeCategories().test()
        // When
        observable.onNext(listOf())
        // Then
        observer.assertNoErrors()
                .assertNotComplete()
                .assertValueCount(1)
                .assertValue(listOf())
        then(repository).should(never()).refresh(any())
    }

    @Test
    fun should_refresh_catalog_when_no_universes() {
        // Given
        val store = storeData.domain.store
        val observable = PublishSubject.create<List<ProductCategory>>()
        given(repository.observeUniverses()).willReturn(observable)
        given(repository.refresh(any())).willReturn(Completable.complete())
        given(localPreferences.getDriveStore()).willReturn(store)
        val observer = viewModel.observeCategories().test()
        // When
        observable.onNext(listOf())
        observable.onNext(listOf(category))
        // Then
        observer.assertNoErrors()
                .assertNotComplete()
                .assertValueCount(1)
                .assertValue { it.size == 1 }
        then(repository).should(once()).refresh(any())
    }

    @Test
    fun should_return_empty_list_when_refresh_fails() {
        // Given
        val store = storeData.domain.store
        val observable = PublishSubject.create<List<ProductCategory>>()
        given(repository.observeUniverses()).willReturn(observable)
        given(repository.refresh(any())).willReturn(Completable.error(Exception()))
        given(localPreferences.getDriveStore()).willReturn(store)
        val observer = viewModel.observeCategories().test()
        // When
        observable.onNext(listOf())
        // Then
        observer.assertNoErrors()
                .assertNotComplete()
                .assertValueCount(1)
                .assertValue(listOf())
        then(repository).should(once()).refresh(any())
    }

    @Test
    fun should_observe_true_when_store_is_ecommerce() {
        // Given
        val store = storeData.domain.store
        given(localPreferences.getDriveStore()).willReturn(store.copy(eCommerceServices = listOf(mock())))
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
        given(localPreferences.getDriveStore()).willReturn(store.copy(eCommerceServices = emptyList()))
        // Then
        viewModel.observeSearchAvailability()
                .test()
                .assertValueCount(1)
                .assertValue(false)
    }
}

private val category = ProductCategory(2, "name", "url", 2, false)
