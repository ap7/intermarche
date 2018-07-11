package com.intermarche.moninter.ui.shared.logic

import com.intermarche.moninter.core.update
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test
import com.intermarche.moninter.ui.product.Data as productData
import com.intermarche.moninter.ui.store.Data as storeData

class ToolbarShoppingCartObservableTest {

    private lateinit var shoppingCart: ShoppingCart
    private lateinit var productData: productData
    private lateinit var storeData: storeData
    private lateinit var storesManager: UserStoresManager


    @Before
    fun before() {
        storesManager = mock()
        shoppingCart = MemoryShoppingCart(emptyList())
        productData = productData()
        storeData = storeData()
    }

    @Test
    fun should_emit_empty_cart_model() {
        // Given
        val store = storeData.domain.store
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store.copy(eCommerceServices = listOf(mock())))))
        // Then
        observeShoppingCartForToolbar(storesManager, shoppingCart).test()
                .assertNotComplete()
                .assertNoErrors()
                .assertValueCount(1)
                .assertValueAt(0) { it is ToolbarShoppingCartSummary.Model.EmptyCart }
    }

    @Test
    fun should_emit_filled_cart_model() {
        // Given
        val product = productData.domain.product
        val store = storeData.domain.store
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store.copy(eCommerceServices = listOf(mock())))))
        shoppingCart.add(product)
        shoppingCart.update(product, 12)
        // Then
        observeShoppingCartForToolbar(storesManager, shoppingCart).test()
                .assertNotComplete()
                .assertNoErrors()
                .assertValueAt(0) { it is ToolbarShoppingCartSummary.Model.FilledCart && it.productCount == 1 }
    }

    @Test
    fun should_emit_unavailable_cart_model() {
        // Given
        val store = storeData.domain.store
        val subject = BehaviorSubject.create<StoreStatus>()
        given(storesManager.observeStoreStatus()).willReturn(subject)
        subject.onNext(StorePresent(store.copy(eCommerceServices = emptyList())))
        // Then
        observeShoppingCartForToolbar(storesManager, shoppingCart).test()
                .assertNotComplete()
                .assertNoErrors()
                .assertValueCount(1)
                .assertValueAt(0) { it == ToolbarShoppingCartSummary.Model.UnavailableCart }
    }

    @Test
    fun should_emit_unavailable_cart_model_when_store_not_found() {
        val subject = BehaviorSubject.create<StoreStatus>()
        given(storesManager.observeStoreStatus()).willReturn(subject)
        subject.onNext(UserShouldChoose)
        observeShoppingCartForToolbar(storesManager, shoppingCart).test()
                .assertNotComplete()
                .assertNoErrors()
                .assertValueCount(1)
                .assertValueAt(0) { it == ToolbarShoppingCartSummary.Model.UnavailableCart }
    }

    @Test
    fun should_not_complete() {
        // Given
        val product = productData.domain.product
        val store = storeData.domain.store
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store.copy(eCommerceServices = listOf(mock())))))
        shoppingCart.add(product.copy(ean13 = "1"))
        val observer = observeShoppingCartForToolbar(storesManager, shoppingCart).test()
        // When
        shoppingCart.add(product.copy(ean13 = "2"))
        shoppingCart.update(product.copy(ean13 = "1"), 12)
        shoppingCart.delete(product.copy(ean13 = "2"))
        shoppingCart.delete(product.copy(ean13 = "1"))
        // Then
        observer.assertValueCount(5)
                .assertValueAt(0) { it is ToolbarShoppingCartSummary.Model.FilledCart && it.productCount == 1 }
                .assertValueAt(1) { it is ToolbarShoppingCartSummary.Model.FilledCart && it.productCount == 2 }
                .assertValueAt(2) { it is ToolbarShoppingCartSummary.Model.FilledCart && it.productCount == 2 }
                .assertValueAt(3) { it is ToolbarShoppingCartSummary.Model.FilledCart && it.productCount == 1 }
                .assertValueAt(4) { it is ToolbarShoppingCartSummary.Model.EmptyCart }
                .assertNotComplete()
                .assertNoErrors()
    }
}
