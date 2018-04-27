package com.intermarche.moninter.domain

import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ObservableShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartModel
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.cart.asObservable
import com.intermarche.moninter.domain.product.Data
import io.reactivex.observers.TestObserver
import org.junit.Before
import org.junit.Test

class ObservableShoppingCartTest {


    private lateinit var shoppingCart: ObservableShoppingCart

    private val data = Data()

    private val puProduct = data.puProduct

    @Before
    fun before() {
        shoppingCart = ObservableShoppingCart(MemoryShoppingCart(listOf()))
    }

    @Test
    fun should_observe_emit_first_initial_value() {
        val observer = TestObserver<ShoppingCartModel>()
        shoppingCart.asObservable().subscribe(observer)
        observer.assertValue { (price, count, items) ->
            price == shoppingCart.totalPrice
                    && count == shoppingCart.countTotal
                    && items.toList() == shoppingCart.toList()
        }
        observer.assertNotComplete()
    }

    @Test
    fun should_observe_shopping_cart_update_when_add_product() {
        val observer = TestObserver<ShoppingCartModel>()
        shoppingCart.observe().subscribe(observer)
        shoppingCart.add(puProduct)
        observer.assertValueCount(2)
        observer.assertValueAt(1) { (price, count, items) ->
            price == shoppingCart.totalPrice
                    && count == shoppingCart.countTotal
                    && items.toList() == shoppingCart.toList()
        }
        observer.assertNotComplete()
    }

    @Test
    fun should_observe_shopping_cart_update_when_remove_product() {
        val observer = TestObserver<ShoppingCartModel>()
        shoppingCart.add(puProduct)
        shoppingCart.add(puProduct)
        shoppingCart.observe().subscribe(observer)
        shoppingCart.addOrUpdate(puProduct, 1)
        observer.assertValueCount(2)
        observer.assertValueAt(1) { (price, count, items) ->
            price == shoppingCart.totalPrice
                    && count == shoppingCart.countTotal
                    && items.toList() == shoppingCart.toList()
        }
        observer.assertNotComplete()
    }
}
