package com.intermarche.moninter.data.network.cart

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.product.Product
import org.junit.Test
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZoneId

class MappingTest {

    @Test
    fun should_convert_shopping_cart_item_to_json() {
        Truth.assertThat(cartItem.toJson()).isEqualTo(expectedItem)
    }

    @Test
    fun should_convert_items_to_json() {
        // Given
        val items = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(dateTime, listOf(cartItem))
        val expected = LastSynchronizedShoppingCartJson(expectedDateTime, listOf(expectedItem))
        // Then
        Truth.assertThat(items.toJson(ZoneId.of("+01:00"))).isEqualTo(expected)
    }

    @Test
    fun should_convert_date_to_json() {
        Truth.assertThat(dateTime.toJson(ZoneId.of("+01:00"))).isEqualTo(expectedDateTime)
    }
}

private val product = Product(ean13 = "3571492480009",
                              volume = 130,
                              brand = "labeyrie",
                              label = "Saumon fumé BIO",
                              conditioning = "La barquette de 4 tranches ",
                              priceOrigin = null,
                              price = 7.43,
                              minQuantity = 1,
                              maxQuantity = 99,
                              stock = 500,
                              quantityInterval = 1,
                              measureUnit = "g",
                              measureUnitCalculated = Product.MeasureUnitCalculated(label = "€/Kilo",
                                                                                    ratio = 1000,
                                                                                    price = 57.15),
                              type = Product.ProductType.PUP,
                              imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                              privateData = "private data",
                              stockFlag = false)
private val cartItem = ShoppingCart.Item.create(product, 12)
private val expectedItem = LastSynchronizedShoppingCartJson.ItemJson(
        LastSynchronizedShoppingCartJson.ItemJson.ProductJson("3571492480009", "private data"),
        12
)
private val dateTime = LocalDateTime.of(2017, 3, 17, 8, 42, 23, 0)
private val expectedDateTime = "2017-03-17T08:42:23+01:00"