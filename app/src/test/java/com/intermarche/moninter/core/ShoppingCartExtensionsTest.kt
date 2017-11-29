package com.intermarche.moninter.core

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import org.junit.Before
import org.junit.Test

class ShoppingCartExtensionsTest {

    private lateinit var shoppingCart: ShoppingCart

    @Before
    fun before() {
        shoppingCart = MemoryShoppingCart(listOf())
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
        Truth.assertThat(shoppingCart["3571492480009"]!!.quantity).isEqualTo(3)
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
        Truth.assertThat(shoppingCart["3571492480009"]!!.quantity).isEqualTo(8)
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

private val product = Product(ean13 = "3571492480009",
                              volume = 130,
                              brand = "labeyrie",
                              label = "Saumon fumé BIO",
                              conditioning = "La barquette de 4 tranches ",
                              priceOrigin = null,
                              price = 1.0,
                              minQuantity = 1,
                              maxQuantity = 99,
                              stock = 500,
                              quantityInterval = 1,
                              measureUnit = "g",
                              measureUnitCalculated = Product.MeasureUnitCalculated(label = "€/Kilo",
                                                                                    ratio = 1000,
                                                                                    price = 57.15),
                              type = Product.ProductType.PU,
                              imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                              stockFlag = false)
