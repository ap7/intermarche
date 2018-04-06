package com.intermarche.moninter.domain

import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ObservableShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartModel
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.cart.asObservable
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import io.reactivex.observers.TestObserver
import org.junit.Before
import org.junit.Test

class ObservableShoppingCartTest {


    private lateinit var shoppingCart: ObservableShoppingCart

    private val puProduct = Product(ean13 = "3571492480009",
                                    brand = "labeyrie",
                                    label = "Saumon fumé BIO",
                                    conditioning = "La barquette de 4 tranches ",
                                    volume = 130,
                                    initialPrice = 7.43,
                                    firstQuantityIncrement = 1,
                                    quantityIncrement = 1,
                                    maxQuantityIncrementCount = 99,
                                    stock = 500,
                                    type = PU,
                                    priceUnitLabel = "€/Kilo",
                                    unitRatio = 1000,
                                    imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                                    privateData = "private data",
                                    benefits = emptyList(),
                                    universeId = 12)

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
