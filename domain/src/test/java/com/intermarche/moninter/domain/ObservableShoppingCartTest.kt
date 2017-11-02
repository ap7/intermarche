package com.intermarche.moninter.domain

import com.intermarche.moninter.domain.product.Product.MeasureUnitCalculated
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ObservableShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import io.reactivex.observers.TestObserver
import org.junit.Before
import org.junit.Test

class ObservableShoppingCartTest {


    private lateinit var shoppingCart: ObservableShoppingCart

    private val puProduct = Product(ean13 = "3571492480009",
                                                                            volume = 130,
                                                                            brand = "labeyrie",
                                                                            label = "Saumon fumé BIO",
                                                                            conditioning = "La barquette de 4 tranches ",
                                                                            price = 7.43,
                                                                            priceOrigin = null,
                                                                            minQuantity = 1,
                                                                            maxQuantity = 99,
                                                                            stock = 500,
                                                                            quantityInterval = 1,
                                                                            measureUnit = "g",
                                                                            measureUnitCalculated = MeasureUnitCalculated(label = "€/Kilo", ratio = 1000, price = 57.15),
                                                                            type = PU,
                                                                            imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                                                                            stockFlag = false)

    @Before
    fun before() {
        shoppingCart = ObservableShoppingCart(MemoryShoppingCart(listOf()))
    }

    @Test
    fun should_observe_emit_first_initial_value() {
        val observer = TestObserver<Triple<Double, Int, Collection<Item>>>()
        shoppingCart.observe().subscribe(observer)
        observer.assertValue { (price, count, items) ->
            price == shoppingCart.totalPrice
                    && count == shoppingCart.countTotal
                    && items.toList() == shoppingCart.toList()
        }
        observer.assertNotComplete()
    }

    @Test
    fun should_observe_shopping_cart_update_when_add_product() {
        val observer = TestObserver<Triple<Double, Int, Collection<Item>>>()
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
        val observer = TestObserver<Triple<Double, Int, Collection<Item>>>()
        shoppingCart.add(puProduct)
        shoppingCart.add(puProduct)
        shoppingCart.observe().subscribe(observer)
        shoppingCart.update(puProduct.ean13, 1)
        observer.assertValueCount(2)
        observer.assertValueAt(1) { (price, count, items) ->
            price == shoppingCart.totalPrice
                    && count == shoppingCart.countTotal
                    && items.toList() == shoppingCart.toList()
        }
        observer.assertNotComplete()
    }
}