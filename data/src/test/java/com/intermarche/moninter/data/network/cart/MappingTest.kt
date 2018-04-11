package com.intermarche.moninter.data.network.cart

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.product.Product
import org.junit.Test
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime

class MappingTest {

    @Test
    fun should_convert_shopping_cart_item_to_json() {
        Truth.assertThat(cartItem.toJson()).isEqualTo(expectedItem)
    }

    @Test
    fun should_convert_items_to_json() {
        // Given
        val items = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(lastSynchronizedDateTime = dateTime,
                                                                                 items = listOf(cartItem),
                                                                                 totalLoyaltyCardBenefit = 1.01,
                                                                                 totalDiscount = 2.02)
        val expected = LastSynchronizedShoppingCartJson(expectedDateTime, listOf(expectedItem))
        // Then
        Truth.assertThat(items.toJson(ZoneId.of("+01:00"))).isEqualTo(expected)
    }

    @Test
    fun should_convert_date_to_json() {
        Truth.assertThat(dateTime.toJson(ZoneId.of("+01:00"))).isEqualTo(expectedDateTime)
    }

    @Test
    fun should_map_valorization_success() {
        // Given
        val response = ShoppingCartSynchronizeResponseJson.ShoppingCartJson(
                lastSynchronizedDate = "2017-08-31T15:00:53+01:00",
                products = emptyList(),
                valorization = ShoppingCartSynchronizeResponseJson.ShoppingCartJson.ValorizationJson(totalDiscount = 2.02,
                                                                                                     totalDiscountStatus = "SUCCESS",
                                                                                                     totalLoyaltyCardBenefit = 1.01,
                                                                                                     totalLoyaltyCardBenefitStatus = "SUCCESS")
        )
        val expected = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(lastSynchronizedDateTime = ZonedDateTime.of(2017, 8, 31, 15, 0, 53, 0, ZoneId.of("+01:00")).toLocalDateTime(),
                                                                                    items = emptyList(),
                                                                                    totalLoyaltyCardBenefit = 1.01,
                                                                                    totalDiscount = 2.02)
        // When
        val synchronizedItems = response.toSynchronizedItems()
        // Then
        Truth.assertThat(synchronizedItems).isEqualTo(expected)
    }

    @Test
    fun should_map_valorization_fail() {
        // Given
        val response = ShoppingCartSynchronizeResponseJson.ShoppingCartJson(
                lastSynchronizedDate = "2017-08-31T15:00:53+01:00",
                products = emptyList(),
                valorization = ShoppingCartSynchronizeResponseJson.ShoppingCartJson.ValorizationJson(totalDiscount = 2.02,
                                                                                                     totalDiscountStatus = "FAIL",
                                                                                                     totalLoyaltyCardBenefit = 1.01,
                                                                                                     totalLoyaltyCardBenefitStatus = "FAIL")
        )
        val expected = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(lastSynchronizedDateTime = ZonedDateTime.of(2017, 8, 31, 15, 0, 53, 0, ZoneId.of("+01:00")).toLocalDateTime(),
                                                                                    items = emptyList(),
                                                                                    totalLoyaltyCardBenefit = null,
                                                                                    totalDiscount = null)
        // When
        val synchronizedItems = response.toSynchronizedItems()
        // Then
        Truth.assertThat(synchronizedItems).isEqualTo(expected)
    }
}

private val product = Product(ean13 = "3571492480009",
                              brand = "labeyrie",
                              label = "Saumon fumé BIO",
                              conditioning = "La barquette de 4 tranches ",
                              volume = 130,
                              initialPrice = 7.43,
                              firstQuantityIncrement = 1,
                              quantityIncrement = 1,
                              maxQuantityIncrementCount = 99,
                              stock = 500,
                              type = Product.ProductType.PUP,
                              priceUnitLabel = "€/Kilo",
                              unitRatio = 1000,
                              imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                              privateData = "private data",
                              benefits = emptyList(),
                              universeId = 12)
private val cartItem = ShoppingCart.Item.create(product, 12)
private val expectedItem = LastSynchronizedShoppingCartJson.ItemJson(
        LastSynchronizedShoppingCartJson.ItemJson.ProductJson("3571492480009", "private data"),
        12
)
private val dateTime = LocalDateTime.of(2017, 3, 17, 8, 42, 23, 0)
private val expectedDateTime = "2017-03-17T08:42:23+01:00"