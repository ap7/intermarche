package com.intermarche.moninter.core

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.product.Data
import org.junit.Before
import org.junit.Test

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
}
