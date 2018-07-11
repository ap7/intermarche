package com.intermarche.moninter.ui.store.shop

import com.google.common.truth.Truth
import com.intermarche.moninter.core.update
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.store.shop.GetShopUseCase
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import java.util.Locale
import com.intermarche.moninter.ui.product.Data as productData
import com.intermarche.moninter.ui.store.Data as storeData

class ShopViewModelTest {

    private lateinit var locale: Locale
    private lateinit var shoppingCart: ShoppingCart
    private lateinit var useCase: GetShopUseCase
    private lateinit var viewModel: ShopViewModel
    private lateinit var productData: productData
    private lateinit var storeData: storeData
    private lateinit var localPreferences: LocalPreferences
    private lateinit var storesManager: UserStoresManager

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        productData = productData()
        storeData = storeData()
        useCase = mock()
        locale = Locale.FRANCE
        shoppingCart = MemoryShoppingCart(listOf())
        localPreferences = mock()
        storesManager = mock()
        viewModel = ShopViewModel(useCase, shoppingCart, storesManager)
    }

    @Test
    fun should_observe_shopping_cart() {
        // Given
        val product = productData.domain.product
        val store = storeData.domain.store
        shoppingCart.add(product)
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store.copy(eCommerceServices = listOf(mock())))))
        val observer = viewModel.observeShoppingCart().test()
        // When
        shoppingCart.add(product)
        // Then
        observer.assertValueCount(2)
                .assertNoErrors()
                .assertNotComplete()
    }

    @Test
    fun should_observe_shop() {
        // Given
        given(useCase.execute(any(), any())).willReturn(Single.create(mock()))
        // When
        val observer = viewModel.observeShop("shopId", "imageUrl").test()
        // Then
        observer.assertNoErrors()
                .assertNotComplete()
                .assertValueCount(1)
    }

    @Test
    fun should_get_shopping_cart_item() {
        // Given
        val product = productData.domain.product
        shoppingCart.update(product, 2)
        // When
        val cartItem = viewModel.getShoppingCartItem("3571492480009")
        // Then
        Truth.assertThat(cartItem).isNotNull()
        Truth.assertThat(cartItem!!.product).isEqualTo(product)
    }

    @Test
    fun should_add_or_update_shopping_cart_item() {
        // Given
        val product = productData.domain.product
        viewModel.addOrUpdateShoppingCart(product, 2)
        // When
        val cartItem = shoppingCart["3571492480009"]
        // Then
        Truth.assertThat(cartItem).isNotNull()
        Truth.assertThat(cartItem!!.product).isEqualTo(product)
    }

    @Test
    fun should_observe_true_when_store_is_ecommerce() {
        // Given
        val store = storeData.domain.store
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store.copy(eCommerceServices = listOf(mock())))))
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
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store.copy(eCommerceServices = emptyList()))))
        // Then
        viewModel.observeSearchAvailability()
                .test()
                .assertValueCount(1)
                .assertValue(false)
    }
}


private val category2 = ProductCategory(2, "name", "url", 2, false)
private val category1 = ProductCategory(1, "name", "url", 0, false)
