package com.intermarche.moninter.domain

import com.google.common.truth.Expect
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartModel
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.cart.asObservable
import com.intermarche.moninter.domain.cart.isEqualTo
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.MeasureUnitCalculated
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
import com.intermarche.moninter.utils.fullMock
import io.reactivex.observers.TestObserver
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MemoryShoppingCartTest {

    @Rule
    @JvmField
    val expect: Expect = Expect.create()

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
                                    measureUnit = "g",
                                    measureUnitCalculated = MeasureUnitCalculated(label = "€/Kilo", ratio = 1000, price = 57.15),
                                    type = PU,
                                    imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                                    stockFlag = false)

    private val pviProduct = Product(ean13 = "3571492480010",
                                     priceOrigin = null,
                                     price = 3.99,
                                     brand = null,
                                     type = PVI,
                                     stock = 50000,
                                     conditioning = "La portion à la demande à partir de 500g",
                                     imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480010.jpg",
                                     label = "Pomme tentation",
                                     maxQuantity = 5000,
                                     minQuantity = 500,
                                     quantityInterval = 200,
                                     measureUnit = "g",
                                     measureUnitCalculated = MeasureUnitCalculated(label = "€/Kilo", ratio = 1000, price = 7.98),
                                     volume = null,
                                     stockFlag = false)

    @Before
    fun before() {
        shoppingCart = MemoryShoppingCart(listOf())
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

        val item = shoppingCart.addOrUpdate(puProduct, 2)

        expect.that(shoppingCart).isNotEmpty()
        expect.that(item).isEqualTo(ShoppingCart.Item(quantity = 2,
                                                      product = puProduct,
                                                      price = 2 * puProduct.price,
                                                      units = 2))
    }

    @Test
    fun should_remove_item_from_cart_when_quantity_is_0() {
        shoppingCart.add(puProduct)
        shoppingCart.delete(puProduct)

        expect.that(shoppingCart).isEmpty()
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

        shoppingCart.addOrUpdate(puProduct, expectedTotalCount - 1)
        Truth.assertThat(shoppingCart.countTotal).isEqualTo(expectedTotalCount - 1)
    }

    @Test
    fun should_increase_total_count_when_add_pup_product_that_does_not_exist() {
        shoppingCart.add(pviProduct)
        Truth.assertThat(shoppingCart.countTotal).isEqualTo(1)
    }

    @Test
    fun should_decrease_total_count_when_remove_pup_product_that_does_not_exist_anymore() {
        shoppingCart.add(pviProduct)
        shoppingCart.delete(pviProduct)

        Truth.assertThat(shoppingCart.countTotal).isEqualTo(0)
    }

    @Test
    fun should_not_decrease_total_count_when_remove_pup_product_that_still_exists() {
        shoppingCart.add(pviProduct)
        shoppingCart.add(pviProduct)
        shoppingCart.addOrUpdate(pviProduct, 1)

        Truth.assertThat(shoppingCart.countTotal).isEqualTo(1)
    }

    @Test
    fun should_not_increase_total_count_when_add_pup_product_that_already_exists() {
        (1..3).forEach { shoppingCart.add(pviProduct) }
        Truth.assertThat(shoppingCart.countTotal).isEqualTo(1)
    }

    @Test
    fun should_not_contains_duplicate() {
        (1..3).forEach { shoppingCart.add(puProduct) }
        (1..3).forEach { shoppingCart.add(pviProduct) }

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
        shoppingCart.add(pviProduct)
        Truth.assertThat(shoppingCart.contains("fake_ean13")).isFalse()
    }

    @Test
    fun should_update_price_when_add_pu_products() {
        (1..10).forEach { shoppingCart.add(puProduct) }
        Truth.assertThat(shoppingCart.totalPrice).isEqualTo(74.3)
    }

    @Test
    fun should_update_price_when_add_pvi_products() {
        (1..10).forEach { shoppingCart.add(pviProduct) }
        Truth.assertThat(shoppingCart.totalPrice).isEqualTo(18.35)
    }

    @Test
    fun should_update_price_when_remove_pu_product() {
        (1..10).forEach { shoppingCart.add(puProduct) }
        shoppingCart.addOrUpdate(puProduct, 9)
        Truth.assertThat(shoppingCart.totalPrice).isEqualTo(66.87)
    }

    @Test
    fun should_update_price_when_remove_pup_product() {
        (1..10).forEach { shoppingCart.add(pviProduct) }
        shoppingCart.addOrUpdate(pviProduct, 9)
        Truth.assertThat(shoppingCart.totalPrice).isEqualTo(16.76)
    }

    @Test
    fun should_price_be_zero_when_add_and_remove_multiple_products() {
        val p1 = puProduct.copy(ean13 = "0")
        val p2 = puProduct.copy(ean13 = "1")
        val p3 = pviProduct.copy(ean13 = "2")
        (1..3).forEach {
            shoppingCart.add(p1)
            shoppingCart.add(p2)
            shoppingCart.add(p3)
        }

        (1..3).forEach {
            shoppingCart.delete(p1)
            shoppingCart.delete(p2)
            shoppingCart.delete(p3)
        }

        Truth.assertThat(shoppingCart.totalPrice).isZero()
    }

    @Test(expected = IllegalArgumentException::class)
    fun should_throw_illegal_argument_exception_when_update_with_0() {
        shoppingCart.addOrUpdate(puProduct, 0)
    }

    @Test
    fun should_price_be_zero_when_clear() {
        val p1 = puProduct.copy(ean13 = "0")
        val p2 = puProduct.copy(ean13 = "1")
        val p3 = pviProduct.copy(ean13 = "2")
        (1..3).forEach {
            shoppingCart.add(p1)
            shoppingCart.add(p2)
            shoppingCart.add(p3)
        }

        shoppingCart.clear()

        Truth.assertThat(shoppingCart.totalPrice).isZero()
        Truth.assertThat(shoppingCart.countUnique).isEqualTo(0)
    }

    @Test
    fun should_observe_shopping_cart_update_when_remove_product() {
        val observer = TestObserver<ShoppingCartModel>()
        shoppingCart.add(puProduct)
        shoppingCart.add(puProduct)
        shoppingCart.asObservable().subscribe(observer)
        shoppingCart.addOrUpdate(puProduct, 1)
        observer.assertValueCount(2)
        observer.assertValueAt(1) { (price, count, items) ->
            price == shoppingCart.totalPrice
                    && count == shoppingCart.countTotal
                    && items.toList() == shoppingCart.toList()
        }
        observer.assertNotComplete()
    }

    @Test
    fun should_prodcut_is_equal_be_true() {

        val isEqual = puProduct.isEqualTo(Product(ean13 = "3571492480009",
                                                  volume = 130,
                                                  brand = "",
                                                  label = "",
                                                  conditioning = "",
                                                  price = 0.0,
                                                  minQuantity = 0,
                                                  maxQuantity = 0,
                                                  stock = 0,
                                                  quantityInterval = 0,
                                                  measureUnit = "",
                                                  measureUnitCalculated = MeasureUnitCalculated(label = "€/Kilo", ratio = 1000, price = 57.15),
                                                  type = PU,
                                                  imageUrl = "",
                                                  stockFlag = false))
        expect.that(isEqual).isTrue()
    }

    @Test
    fun should_prodcut_is_equal_be_false_when_ean13_is_different() {

        val isEqual = puProduct.isEqualTo(Product(ean13 = "DifferentEan13",
                                                  volume = 130,
                                                  brand = "",
                                                  label = "",
                                                  conditioning = "",
                                                  price = 0.0,
                                                  minQuantity = 0,
                                                  maxQuantity = 0,
                                                  stock = 0,
                                                  quantityInterval = 0,
                                                  measureUnit = "",
                                                  measureUnitCalculated = MeasureUnitCalculated(label = "€/Kilo", ratio = 1000, price = 57.15),
                                                  type = PU,
                                                  imageUrl = "",
                                                  stockFlag = false))
        expect.that(isEqual).isFalse()
    }

    @Test
    fun should_item_is_equal_be_true() {
        val isEqual = ShoppingCart.Item(puProduct, 2, 2.0, 5)
                .isEqualTo(ShoppingCart.Item(puProduct, 2, 2.0, 5))
        expect.that(isEqual).isTrue()
    }

    @Test
    fun should_item_is_equal_be_false_when_price_is_different() {
        val isEqual = ShoppingCart.Item(puProduct, 2, 2.0, 5)
                .isEqualTo(ShoppingCart.Item(puProduct, 2, 4.0, 5))
        expect.that(isEqual).isFalse()
    }

    @Test
    fun should_item_is_equal_be_false_when_quantity_is_different() {
        val isEqual = ShoppingCart.Item(puProduct, 2, 2.0, 5)
                .isEqualTo(ShoppingCart.Item(puProduct, 6, 2.0, 5))
        expect.that(isEqual).isFalse()
    }

    @Test
    fun should_item_is_equal_be_false_when_units_is_different() {
        val isEqual = ShoppingCart.Item(puProduct, 2, 2.0, 5)
                .isEqualTo(ShoppingCart.Item(puProduct, 2, 2.0, 10))
        expect.that(isEqual).isFalse()
    }

    @Test
    fun should_items_be_equal_when_empty() {
        val isEqual = listOf<ShoppingCart.Item>()
                .isEqualTo(listOf<ShoppingCart.Item>())
        expect.that(isEqual).isTrue()
    }

    @Test
    fun should_items_be_equal_when_same() {
        val product1 = fullMock<ShoppingCart.Item>()
        val isEqual = listOf<ShoppingCart.Item>(product1)
                .isEqualTo(listOf<ShoppingCart.Item>(product1))
        expect.that(isEqual).isTrue()
    }

    @Test
    fun should_items_be_equal_when_same_but_not_in_same_order() {
        val product1 = fullMock<ShoppingCart.Item>()
        val product2 = fullMock<ShoppingCart.Item>()
        val product3 = fullMock<ShoppingCart.Item>()
        val isEqual = listOf<ShoppingCart.Item>(product1, product2, product3)
                .isEqualTo(listOf<ShoppingCart.Item>(product3, product2, product1))
        expect.that(isEqual).isTrue()
    }

    @Test
    fun should_items_not_be_equal_when_size_different() {
        val product1 = fullMock<ShoppingCart.Item>()
        val product2 = fullMock<ShoppingCart.Item>()
        val product3 = fullMock<ShoppingCart.Item>()
        val isEqual = listOf<ShoppingCart.Item>(product1, product2, product3)
                .isEqualTo(listOf<ShoppingCart.Item>(product3, product2))
        expect.that(isEqual).isFalse()
    }
}