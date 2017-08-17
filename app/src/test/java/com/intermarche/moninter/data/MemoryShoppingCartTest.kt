package com.intermarche.moninter.data

import com.google.common.truth.Expect
import com.google.common.truth.Truth
import com.intermarche.moninter.data.Product.MeasureUnit
import com.intermarche.moninter.data.Product.MeasureUnitCalculated
import com.intermarche.moninter.data.Product.ProductType.PU
import com.intermarche.moninter.data.Product.ProductType.PUP
import com.intermarche.moninter.data.ShoppingCart.Item
import io.reactivex.observers.TestObserver
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MemoryShoppingCartTest {

    @Rule @JvmField val expect = Expect.create()

    private lateinit var shoppingCart: ShoppingCart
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
                                    measureUnit = MeasureUnit("g","Gramme"),
                                    measureUnitCalculated = MeasureUnitCalculated(label = "€/Kilo", ratio = 1000, price = 57.15),
                                    type = PU,
                                    imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg")

    private val pupProduct = Product(ean13 = "3571492480010",
                                     priceOrigin = null,
                                     price = 3.99,
                                     brand = null,
                                     type = PUP,
                                     stock = 50000,
                                     conditioning = "La portion à la demande à partir de 500g",
                                     imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480010.jpg",
                                     label = "Pomme tentation",
                                     maxQuantity = 5000,
                                     minQuantity = 500,
                                     quantityInterval = 200,
                                     measureUnit = MeasureUnit("g","Gramme"),
                                     measureUnitCalculated = MeasureUnitCalculated(label = "€/Kilo", ratio = 1000, price = 7.98),
                                     volume = null)

    @Before
    fun before() {
        shoppingCart = MemoryShoppingCart()
    }

    @Test
    fun should_add_product() {
        Truth.assertThat(shoppingCart).isEmpty()
        val item = shoppingCart.add(puProduct)

        expect.that(shoppingCart).containsExactly(item)
        expect.that(item).isEqualTo(ShoppingCart.Item(quantity = 1,
                                                      product = puProduct,
                                                      price = puProduct.price,
                                                      units = 1))
    }

    @Test
    fun should_update_item_when_add_twice_same_product() {
        shoppingCart.add(puProduct)
        val item = shoppingCart.add(puProduct)

        expect.that(shoppingCart).containsNoDuplicates()
        expect.that(item).isEqualTo(ShoppingCart.Item(quantity = 2,
                                                      product = puProduct,
                                                      price = 2 * puProduct.price,
                                                      units = 2))
    }

    @Test
    fun should_update_item_when_decrease_product_quantity() {
        (1..3).forEach { shoppingCart.add(puProduct) }

        val item = shoppingCart.remove(puProduct.ean13)

        expect.that(shoppingCart).isNotEmpty()
        expect.that(item).isEqualTo(ShoppingCart.Item(quantity = 2,
                                                      product = puProduct,
                                                      price = 2 * puProduct.price,
                                                      units = 2))
    }

    @Test
    fun should_remove_item_from_cart_when_quantity_is_0() {
        shoppingCart.add(puProduct)
        shoppingCart.remove(puProduct.ean13)

        expect.that(shoppingCart).isEmpty()
    }

    @Test
    fun should_return_null_when_remove_item_that_does_not_exist() {
        val item = shoppingCart.remove("fake_ean13")
        Truth.assertThat(item).isNull()
    }

    @Test
    fun should_increase_total_count_when_add_pu_product() {
        val expectedTotalCount = 10
        (1..expectedTotalCount).forEach { shoppingCart.add(puProduct) }

        Truth.assertThat(shoppingCart.countTotal).isEqualTo(expectedTotalCount)
    }

    @Test
    fun should_decrease_total_count_when_remove_pu_product() {
        val expectedTotalCount = 10
        (1..expectedTotalCount).forEach { shoppingCart.add(puProduct) }

        shoppingCart.remove(puProduct.ean13)
        Truth.assertThat(shoppingCart.countTotal).isEqualTo(expectedTotalCount - 1)
    }

    @Test
    fun should_increase_total_count_when_add_pup_product_that_does_not_exist() {
        shoppingCart.add(pupProduct)
        Truth.assertThat(shoppingCart.countTotal).isEqualTo(1)
    }

    @Test
    fun should_decrease_total_count_when_remove_pup_product_that_does_not_exist_anymore() {
        shoppingCart.add(pupProduct)
        shoppingCart.remove(pupProduct.ean13)

        Truth.assertThat(shoppingCart.countTotal).isEqualTo(0)
    }

    @Test
    fun should_not_decrease_total_count_when_remove_pup_product_that_still_exists() {
        shoppingCart.add(pupProduct)
        shoppingCart.add(pupProduct)
        shoppingCart.remove(pupProduct.ean13)

        Truth.assertThat(shoppingCart.countTotal).isEqualTo(1)
    }

    @Test
    fun should_not_increase_total_count_when_add_pup_product_that_already_exists() {
        (1..3).forEach { shoppingCart.add(pupProduct) }
        Truth.assertThat(shoppingCart.countTotal).isEqualTo(1)
    }

    @Test
    fun should_not_contains_duplicate() {
        (1..3).forEach { shoppingCart.add(puProduct) }
        (1..3).forEach { shoppingCart.add(pupProduct) }

        Truth.assertThat(shoppingCart).containsNoDuplicates()
    }

    @Test
    fun should_retrieve_item_by_ean() {
        val item = shoppingCart.add(puProduct)
        Truth.assertThat(shoppingCart.get(puProduct.ean13)).isEqualTo(item)
    }

    @Test
    fun should_contains_product() {
        shoppingCart.add(puProduct)
        Truth.assertThat(shoppingCart.contains(puProduct.ean13)).isTrue()
    }

    @Test
    fun should_not_contains_product() {
        shoppingCart.add(puProduct)
        shoppingCart.add(pupProduct)
        Truth.assertThat(shoppingCart.contains("fake_ean13")).isFalse()
    }

    @Test
    fun should_update_price_when_add_pu_products() {
        (1..10).forEach { shoppingCart.add(puProduct) }
        Truth.assertThat(shoppingCart.totalPrice).isEqualTo(74.3)
    }

    @Test
    fun should_update_price_when_add_pup_products() {
        (1..10).forEach { shoppingCart.add(pupProduct) }
        Truth.assertThat(shoppingCart.totalPrice).isEqualTo(18.35)
    }

    @Test
    fun should_update_price_when_remove_pu_product() {
        (1..10).forEach { shoppingCart.add(puProduct) }
        shoppingCart.remove(puProduct.ean13)
        Truth.assertThat(shoppingCart.totalPrice).isEqualTo(66.87)
    }

    @Test
    fun should_update_price_when_remove_pup_product() {
        (1..10).forEach { shoppingCart.add(pupProduct) }
        shoppingCart.remove(pupProduct.ean13)
        Truth.assertThat(shoppingCart.totalPrice).isEqualTo(16.76)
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
        shoppingCart.remove(puProduct.ean13)
        observer.assertValueCount(2)
        observer.assertValueAt(1) { (price, count, items) ->
            price == shoppingCart.totalPrice
                    && count == shoppingCart.countTotal
                    && items.toList() == shoppingCart.toList()
        }
        observer.assertNotComplete()
    }

    @Test
    fun should_price_be_zero_when_add_and_remove_multiple_products() {
        val p1 = puProduct.copy(ean13 = "0")
        val p2 = puProduct.copy(ean13 = "1")
        val p3 = pupProduct.copy(ean13 = "2")
        (1..3).forEach {
            shoppingCart.add(p1)
            shoppingCart.add(p2)
            shoppingCart.add(p3)
        }

        (1..3).forEach {
            shoppingCart.remove(p1.ean13)
            shoppingCart.remove(p2.ean13)
            shoppingCart.remove(p3.ean13)
        }

        Truth.assertThat(shoppingCart.totalPrice).isZero()
    }
}