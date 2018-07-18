package com.intermarche.moninter.core

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.product.Data
import org.junit.Before
import org.junit.Test
import java.util.Locale

class ShoppingCartExtensionsTest {

    private lateinit var shoppingCart: ShoppingCart
    private lateinit var product: Product

    @Before
    fun before() {
        shoppingCart = MemoryShoppingCart(listOf())
        product = Data().domain.product.copy(ean13 = "3571492480009")
    }

    @Test
    fun should_add_product() {
        // Given
        Truth.assertThat(shoppingCart.countUnique).isEqualTo(0)
        // When
        shoppingCart.update(product, 3)
        // Then
        Truth.assertThat(shoppingCart.countUnique).isEqualTo(1)
        Truth.assertThat(shoppingCart["3571492480009"]).isNotNull()
        Truth.assertThat(shoppingCart["3571492480009"]!!.quantityIncrementCount).isEqualTo(3)
    }

    @Test
    fun should_update_product() {
        // Given
        shoppingCart.update(product, 3)
        Truth.assertThat(shoppingCart.countUnique).isEqualTo(1)
        // When
        shoppingCart.update(product, 8)
        // Then
        Truth.assertThat(shoppingCart.countUnique).isEqualTo(1)
        Truth.assertThat(shoppingCart["3571492480009"]).isNotNull()
        Truth.assertThat(shoppingCart["3571492480009"]!!.quantityIncrementCount).isEqualTo(8)
    }

    @Test
    fun should_remove_product() {
        // Given
        shoppingCart.update(product, 3)
        Truth.assertThat(shoppingCart.countUnique).isEqualTo(1)
        // When
        shoppingCart.update(product, 0)
        // Then
        Truth.assertThat(shoppingCart.countUnique).isEqualTo(0)
        Truth.assertThat(shoppingCart["3571492480009"]).isNull()
    }

    @Test
    fun should_format_quantity_for_pu() {
        //given
        val product = product.copy(type = Product.ProductType.PU)
        //then
        Truth.assertThat(product.formatQuantity(5, Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_for_puv() {
        //given
        val product = product.copy(type = Product.ProductType.PUV)
        //then
        Truth.assertThat(product.formatQuantity(5, Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_for_pup() {
        //given
        val product = product.copy(type = Product.ProductType.PUP)
        //then
        Truth.assertThat(product.formatQuantity(5, Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_for_ppv() {
        //given
        val product = product.copy(type = Product.ProductType.PPV)
        //then
        Truth.assertThat(product.formatQuantity(5, Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_for_pvi_when_quantity_greater_than_ratio() {
        //given
        val product = product.copy(type = Product.ProductType.PVI,
                                   firstQuantityIncrement = 500,
                                   quantityIncrement = 250)
        val quantity = 1500
        //then
        Truth.assertThat(product.formatQuantity(quantity, Locale.FRANCE)).isEqualTo("1,5kg")
    }

    @Test
    fun should_format_quantity_for_pvi_when_quantity_less_than_ratio() {
        //given
        val product = product.copy(type = Product.ProductType.PVI,
                                   firstQuantityIncrement = 500,
                                   quantityIncrement = 250)
        val quantity = 500
        //then
        Truth.assertThat(product.formatQuantity(quantity, Locale.FRANCE)).isEqualTo("500g")
    }

    @Test
    fun should_format_quantity_for_pvi_when_quantity_equals_ratio() {
        //given
        val product = product.copy(type = Product.ProductType.PVI,
                                   firstQuantityIncrement = 500,
                                   quantityIncrement = 250)
        val quantity = 1000
        //then
        Truth.assertThat(product.formatQuantity(quantity, Locale.FRANCE)).isEqualTo("1kg")
    }

    @Test
    fun should_format_quantity_label_for_pu() {
        //given
        val item = ShoppingCart.Item.create(product = product.copy(type = Product.ProductType.PU),
                                            units = 5,
                                            acceptsSubstitution = product.isSubstitutable)
        //then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_label_for_puv() {
        //given
        val item = ShoppingCart.Item.create(product.copy(type = Product.ProductType.PUV),
                                            units = 5,
                                            acceptsSubstitution = product.isSubstitutable)
        //then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_label_for_pup() {
        //given
        val item = ShoppingCart.Item.create(product.copy(type = Product.ProductType.PUP),
                                            units = 5,
                                            acceptsSubstitution = product.isSubstitutable)
        //then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_label_for_ppv() {
        //given
        val item = ShoppingCart.Item.create(product.copy(type = Product.ProductType.PPV),
                                            units = 5,
                                            acceptsSubstitution = product.isSubstitutable)
        //then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_label_pvi_when_quantity_greater_than_ratio() {
        //given
        val item = ShoppingCart.Item.create(product.copy(type = Product.ProductType.PVI,
                                                         firstQuantityIncrement = 500,
                                                         quantityIncrement = 250,
                                                         isSubstitutable = false),
                                            units = 5,
                                            acceptsSubstitution = false)
        //then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("1,5kg")
    }

    @Test
    fun should_format_quantity_label_pvi_when_quantity_less_than_ratio() {
        //given
        val item = ShoppingCart.Item.create(product.copy(type = Product.ProductType.PVI,
                                                         firstQuantityIncrement = 500,
                                                         quantityIncrement = 250,
                                                         isSubstitutable = false),
                                            units = 1,
                                            acceptsSubstitution = false)
        //then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("500g")
    }

    @Test
    fun should_format_quantity_label_pvi_when_quantity_equals_ratio() {
        //given
        val item = ShoppingCart.Item.create(product.copy(type = Product.ProductType.PVI,
                                                         firstQuantityIncrement = 500,
                                                         quantityIncrement = 250,
                                                         isSubstitutable = false),
                                            units = 3,
                                            acceptsSubstitution = false)
        //then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("1kg")
    }
}
