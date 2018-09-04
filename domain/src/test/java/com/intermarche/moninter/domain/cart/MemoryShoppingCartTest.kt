package com.intermarche.moninter.domain.cart

import com.google.common.truth.Expect
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.product.Data
import com.intermarche.moninter.utils.fullMock
import io.reactivex.observers.TestObserver
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MemoryShoppingCartTest {

    @Rule
    @JvmField
    val expect: Expect = Expect.create()
    private val data = Data()

    private lateinit var shoppingCart: ShoppingCart
    private val puProduct = data.puProduct.copy(benefits = emptyList())

    private val pviProduct = data.pviProduct.copy(benefits = emptyList())

    @Before
    fun before() {
        shoppingCart = MemoryShoppingCart(listOf())
    }

    @Test
    fun should_add_product() {
        Truth.assertThat(shoppingCart).isEmpty()
        val item = shoppingCart.add(puProduct)

        expect.that(shoppingCart).containsExactly(item)
        expect.that(item).isEqualTo(ShoppingCart.Item.create(product = puProduct,
                                                             units = 1,
                                                             acceptsSubstitution = puProduct.isSubstitutable))
    }

    @Test
    fun should_update_item_when_add_twice_same_product() {
        shoppingCart.add(puProduct)
        val item = shoppingCart.add(puProduct)

        expect.that(shoppingCart).containsNoDuplicates()
        expect.that(item).isEqualTo(ShoppingCart.Item.create(product = puProduct,
                                                             units = 2,
                                                             acceptsSubstitution = puProduct.isSubstitutable))
    }

    @Test
    fun should_update_item_when_decrease_product_quantity() {
        (1..3).forEach { shoppingCart.add(puProduct) }

        val item = shoppingCart.addOrUpdate(puProduct, 2)

        expect.that(shoppingCart).isNotEmpty()
        expect.that(item).isEqualTo(ShoppingCart.Item.create(product = puProduct,
                                                             units = 2,
                                                             acceptsSubstitution = puProduct.isSubstitutable))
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
    fun should_increase_total_count_when_add_pvi_product_that_does_not_exist() {
        shoppingCart.add(pviProduct)
        Truth.assertThat(shoppingCart.countTotal).isEqualTo(1)
    }

    @Test
    fun should_decrease_total_count_when_remove_pvi_product_that_does_not_exist_anymore() {
        shoppingCart.add(pviProduct)
        shoppingCart.delete(pviProduct)

        Truth.assertThat(shoppingCart.countTotal).isEqualTo(0)
    }

    @Test
    fun should_not_decrease_total_count_when_remove_pvi_product_that_still_exists() {
        shoppingCart.add(pviProduct)
        shoppingCart.add(pviProduct)
        shoppingCart.addOrUpdate(pviProduct, 1)

        Truth.assertThat(shoppingCart.countTotal).isEqualTo(1)
    }

    @Test
    fun should_not_increase_total_count_when_add_pvi_product_that_already_exists() {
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
        Truth.assertThat(shoppingCart[puProduct.ean13]).isEqualTo(item)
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
    fun should_update_price_when_remove_pvi_product() {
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
    fun should_products_are_equal_when_ean_are_equal() {
        // Given
        val firstProduct = puProduct
        val secondProduct = puProduct.copy(ean13 = "3571492480009",
                                           stock = 34)
        // When
        val areEqual = firstProduct.isEqualTo(secondProduct)
        // Then
        expect.that(areEqual).isTrue()
    }

    @Test
    fun should_product_are_not_equal_when_ean13_are_different() {
        // Given
        val firstProduct = puProduct
        val secondProduct = puProduct.copy(ean13 = "fancy ean13")
        // When
        val areEqual = firstProduct.isEqualTo(secondProduct)
        // Then
        expect.that(areEqual).isFalse()
    }

    @Test
    fun should_item_is_equal_be_true() {
        val isEqual = ShoppingCart.Item.create(product = puProduct.copy(initialPrice = 2.0),
                                               units = 5,
                                               acceptsSubstitution = puProduct.isSubstitutable)
                .isEqualTo(ShoppingCart.Item.create(product = puProduct.copy(initialPrice = 2.0),
                                                    units = 5,
                                                    acceptsSubstitution = puProduct.isSubstitutable))
        expect.that(isEqual).isTrue()
    }

    @Test
    fun should_item_is_equal_be_false_when_price_is_different() {
        val isEqual = ShoppingCart.Item.create(product = puProduct.copy(initialPrice = 2.0),
                                               units = 5,
                                               acceptsSubstitution = puProduct.isSubstitutable)
                .isEqualTo(ShoppingCart.Item.create(product = puProduct.copy(initialPrice = 4.0),
                                                    units = 5,
                                                    acceptsSubstitution = puProduct.isSubstitutable))
        expect.that(isEqual).isFalse()
    }

    @Test
    fun should_item_is_equal_be_false_when_quantity_is_different() {
        val isEqual = ShoppingCart.Item.create(product = puProduct.copy(initialPrice = 2.0),
                                               units = 5,
                                               acceptsSubstitution = puProduct.isSubstitutable)
                .isEqualTo(ShoppingCart.Item.create(product = puProduct.copy(initialPrice = 2.0),
                                                    units = 6,
                                                    acceptsSubstitution = puProduct.isSubstitutable))
        expect.that(isEqual).isFalse()
    }

    @Test
    fun should_items_be_equal_when_empty() {
        val isEqual = listOf<ShoppingCart.Item>()
                .isEqualTo(listOf())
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

    @Test
    fun should_delete_items_from_cart() {
        //given
        (1..10).forEach { shoppingCart.add(pviProduct) }
        //when
        shoppingCart.delete(listOf(pviProduct), true)
        //then
        Truth.assertThat(shoppingCart.totalPrice).isEqualTo(0.0)
        Truth.assertThat(shoppingCart.countTotal).isEqualTo(0)
        Truth.assertThat(shoppingCart.count()).isEqualTo(0)
    }

    @Test
    fun should_exclude_store_unavailable_products_from_items() {
        //given
        val product1 = data.puProduct.copy(ean13 = "product1", isAvailableInStore = true)
        val product2 = data.puProduct.copy(ean13 = "product2", isAvailableInStore = false)
        val product3 = data.puProduct.copy(ean13 = "product3", isAvailableInStore = true)

        val item1 = ShoppingCart.Item.create(product1, 2, true)
        val item2 = ShoppingCart.Item.create(product2, 2, true)
        val item3 = ShoppingCart.Item.create(product3, 1, true)

        val expected = listOf(item1, item3)
        //when
        shoppingCart.setItems(listOf(item1, item2, item3))
        //then
        Truth.assertThat(shoppingCart.getItems()).containsExactlyElementsIn(expected)
    }

    @Test
    fun should_substitution_status_be_true_if_all_items_accept_substitution() {
        //given
        val product1 = data.puProduct.copy(ean13 = "product1")
        val product2 = data.puProduct.copy(ean13 = "product2")
        val product3 = data.puProduct.copy(ean13 = "product3")

        val item1 = ShoppingCart.Item.create(product1, 2, true)
        val item2 = ShoppingCart.Item.create(product2, 2, true)
        val item3 = ShoppingCart.Item.create(product3, 1, true)

        //when
        shoppingCart.setItems(listOf(item1, item2, item3))
        //then
        Truth.assertThat(shoppingCart.getItems().isSubstituteAll).isTrue()
    }

    @Test
    fun should_substitution_status_be_false_if_one_substitutable_product_refuses_substitution() {
        //given
        val product1 = data.puProduct.copy(ean13 = "product1", isSubstitutable = true)
        val product2 = data.puProduct.copy(ean13 = "product2", isSubstitutable = true)
        val product3 = data.puProduct.copy(ean13 = "product3", isSubstitutable = true)

        val item1 = ShoppingCart.Item.create(product1, 2, true)
        val item2 = ShoppingCart.Item.create(product2, 2, false)
        val item3 = ShoppingCart.Item.create(product3, 1, true)

        //when
        shoppingCart.setItems(listOf(item1, item2, item3))
        //then
        Truth.assertThat(shoppingCart.getItems().isSubstituteAll).isFalse()
    }

    @Test
    fun should_not_consider_non_substitutable_products_in_substitution() {
        //given
        val product1 = data.puProduct.copy(ean13 = "product1", isSubstitutable = false)
        val product2 = data.puProduct.copy(ean13 = "product2", isSubstitutable = true)
        val product3 = data.puProduct.copy(ean13 = "product3", isSubstitutable = true)

        val item1 = ShoppingCart.Item.create(product1, 2, false)
        val item2 = ShoppingCart.Item.create(product2, 2, true)
        val item3 = ShoppingCart.Item.create(product3, 1, true)

        //when
        shoppingCart.setItems(listOf(item1, item2, item3))
        //then
        Truth.assertThat(shoppingCart.getItems().isSubstituteAll).isTrue()
    }

    @Test
    fun should_substitution_status_be_false_if_no_substitutable_products() {
        //given
        val product1 = data.puProduct.copy(ean13 = "product1", isSubstitutable = false)
        val product2 = data.puProduct.copy(ean13 = "product2", isSubstitutable = false)
        val product3 = data.puProduct.copy(ean13 = "product3", isSubstitutable = false)

        val item1 = ShoppingCart.Item.create(product1, 2, false)
        val item2 = ShoppingCart.Item.create(product2, 2, true)
        val item3 = ShoppingCart.Item.create(product3, 1, true)

        //when
        shoppingCart.setItems(listOf(item1, item2, item3))
        //then
        Truth.assertThat(shoppingCart.getItems().isSubstituteAll).isFalse()
    }

    @Test
    fun should_extract_substitutable_items_and_exclude_non_substitutable() {
        //given
        val product1 = data.puProduct.copy(ean13 = "product1", isSubstitutable = false)
        val product2 = data.puProduct.copy(ean13 = "product2", isSubstitutable = true)
        val product3 = data.puProduct.copy(ean13 = "product3", isSubstitutable = true)
        val product4 = data.puProduct.copy(ean13 = "product4", isSubstitutable = false)

        val item1 = ShoppingCart.Item.create(product1, 2, true)
        val item2 = ShoppingCart.Item.create(product2, 2, true)
        val item3 = ShoppingCart.Item.create(product3, 1, true)
        val item4 = ShoppingCart.Item.create(product4, 1, true)

        val expected = listOf(item2, item3)

        //when
        shoppingCart.setItems(listOf(item1, item2, item3, item4))
        //then
        Truth.assertThat(shoppingCart.getItems().substitutables).containsExactlyElementsIn(expected)
    }

    @Test
    fun should_adding_a_substitutable_product_set_it_to_accept_substitution_by_default() {
        //when
        shoppingCart.add(puProduct.copy(ean13 = "ean13 1", isSubstitutable = true))

        //then
        val cartItem = shoppingCart.get(ean13 = "ean13 1")
        Truth.assertThat(cartItem).isNotNull()
        Truth.assertThat(cartItem!!.acceptsSubstitution).isTrue()
    }

    @Test
    fun should_adding_a_non_substitutable_product_set_it_to_refuse_substitution() {
        //when
        shoppingCart.add(puProduct.copy(ean13 = "ean13 1", isSubstitutable = false))

        //then
        val cartItem = shoppingCart.get(ean13 = "ean13 1")
        Truth.assertThat(cartItem).isNotNull()
        Truth.assertThat(cartItem!!.acceptsSubstitution).isFalse()
    }

    @Test
    fun should_updating_a_substitutable_product_not_affect_its_substitution_state() {
        //given
        val substitutableProduct = puProduct.copy(ean13 = "ean13 1", isSubstitutable = true)
        shoppingCart.add(substitutableProduct)

        //when
        val cartItem = shoppingCart.addOrUpdate(substitutableProduct, 2)
        //then
        Truth.assertThat(cartItem.acceptsSubstitution).isTrue()
    }

    @Test
    fun should_updating_a_non_substitutable_product_not_affect_its_substitution_state() {
        //given
        val nonSubstitutableProduct = puProduct.copy(ean13 = "ean13 1", isSubstitutable = false)
        shoppingCart.add(nonSubstitutableProduct)
        //when
        val cartItem = shoppingCart.addOrUpdate(nonSubstitutableProduct, 2)
        //then
        Truth.assertThat(cartItem.acceptsSubstitution).isFalse()
    }
}