package com.intermarche.moninter.ui.shared.logic

import com.intermarche.moninter.core.update
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import com.intermarche.moninter.ui.product.Data as productData
import com.intermarche.moninter.ui.store.Data as storeData

class ToolbarShoppingCartObservable {

    private lateinit var localPreferences: LocalPreferences
    private lateinit var shoppingCart: ShoppingCart
    private lateinit var productData: productData
    private lateinit var storeData: storeData


    @Before
    fun before() {
        localPreferences = mock()
        shoppingCart = MemoryShoppingCart(emptyList())
        productData = productData()
        storeData = storeData()
    }

    @Test
    fun should_emit_empty_cart_model() {
        // Given
        val store = storeData.domain.store
        given(localPreferences.getDriveStore()).willReturn(store.copy(eCommerceServices = listOf(mock())))
        // Then
        observeShoppingCartForToolbar(localPreferences, shoppingCart).test()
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
        given(localPreferences.getDriveStore()).willReturn(store.copy(eCommerceServices = listOf(mock())))
        shoppingCart.add(product)
        shoppingCart.update(product, 12)
        // Then
        observeShoppingCartForToolbar(localPreferences, shoppingCart).test()
                .assertNotComplete()
                .assertNoErrors()
                .assertValueAt(0) { it is ToolbarShoppingCartSummary.Model.FilledCart && it.productCount == 1 }
    }

    @Test
    fun should_emit_unavailable_cart_model() {
        // Given
        val store = storeData.domain.store
        given(localPreferences.getDriveStore()).willReturn(store.copy(eCommerceServices = emptyList()))
        // Then
        observeShoppingCartForToolbar(localPreferences, shoppingCart).test()
                .assertNotComplete()
                .assertNoErrors()
                .assertValueCount(1)
                .assertValueAt(0) { it is ToolbarShoppingCartSummary.Model.UnavailableCart }
    }

    @Test
    fun should_emit_unavailable_cart_model_when_store_not_found() {
        observeShoppingCartForToolbar(localPreferences, shoppingCart).test()
                .assertNotComplete()
                .assertNoErrors()
                .assertValueCount(1)
                .assertValueAt(0) { it is ToolbarShoppingCartSummary.Model.UnavailableCart }
    }

    @Test
    fun should_not_complete() {
        // Given
        val product = productData.domain.product
        val store = storeData.domain.store
        given(localPreferences.getDriveStore()).willReturn(store.copy(eCommerceServices = listOf(mock())))
        shoppingCart.add(product.copy(ean13 = "1"))
        val observer = observeShoppingCartForToolbar(localPreferences, shoppingCart).test()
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
