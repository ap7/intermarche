package com.intermarche.moninter.ui.product.families

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.product.Data as productData
import com.intermarche.moninter.ui.store.Data as storeData
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.then
import io.reactivex.Observable
import io.reactivex.subjects.PublishSubject
import java.util.Locale
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers
import org.mockito.Mockito.isNull
import org.mockito.Mockito.verify

class ProductFamiliesViewModelTest {

    private lateinit var locale: Locale
    private lateinit var shoppingCart: ShoppingCart
    private lateinit var repository: ProductCategoryRepository
    private lateinit var viewModel: ProductFamiliesViewModel
    private lateinit var productData: productData
    private lateinit var storeData: storeData
    private lateinit var localPreferences: LocalPreferences
    private lateinit var storesManager: UserStoresManager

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
            userSession = mock(),
            tagContext = mock(),
            mock(),
            onlinePreferences = mock()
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
    fun should_get_shopping_cart_item() {
        // Given
        val product = productData.domain.product.copy(itemId = "3571492480009")
        given(shoppingCart[eq(product.getIdProduct()), isNull()]).willReturn(Item(product, 2, true, true))

        // When
        val cartItem = viewModel.getShoppingCartItem("3571492480009", null)

        // Then
        assertThat(cartItem).isNotNull()
        assertThat(cartItem!!.quantityIncrementCount).isEqualTo(2)
    }

    @Test
    fun should_get_shopping_cart_item_mkp() {
        // Given
        val product = productData.domain.product.copy(itemId = "3571492480009")
        given(shoppingCart[eq(product.getIdProduct()), eq("091313")]).willReturn(Item(product, 2, true, true, offerId = "091313"))

        // When
        val cartItem = viewModel.getShoppingCartItem("3571492480009", "091313")

        // Then
        assertThat(cartItem).isNotNull()
        assertThat(cartItem!!.quantityIncrementCount).isEqualTo(2)
    }

    @Test
    fun should_add_or_update_shopping_cart_item() {
        // Given
        val product = productData.domain.product

        // When
        viewModel.updateItemQuantity(product, 2)

        // Then
        verify(shoppingCart).addProductIntoCart(
            eq(product),
            eq(2),
            eq(true),
            ArgumentMatchers.isNull(),
            ArgumentMatchers.isNull()
        )
    }

    @Test
    fun should_add_or_update_shopping_cart_item_mkp() {
        // Given
        val product = productData.domain.product.copy(marketPlace = productData.domain.marketPlace)

        // When
        viewModel.updateItemQuantity(product, 2, offerId = productData.domain.marketPlace.offerId)

        // Then
        verify(shoppingCart).addProductIntoCart(
            eq(product),
            eq(2),
            eq(true),
            ArgumentMatchers.isNull(),
            eq(productData.domain.offerId)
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
                    store.copy(eCommerceServices = listOf(mock()))
                )
            )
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
                    store.copy(eCommerceServices = emptyList())
                )
            )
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
