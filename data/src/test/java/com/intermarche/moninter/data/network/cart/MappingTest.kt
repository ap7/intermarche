package com.intermarche.moninter.data.network.cart

import com.google.common.truth.Truth
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson
import com.intermarche.moninter.data.network.product.Data
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems
import org.junit.Test
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime

class MappingTest {

    private val product = Data().domain.puProduct
    private val cartItem = ShoppingCart.Item.create(product, 12, product.isSubstitutable)
    private val expectedItem = LastSynchronizedShoppingCartJson.ItemJson(
            LastSynchronizedShoppingCartJson.ItemJson.ProductJson("3571492480009", "private data"),
            12,
            true
    )
    private val dateTime = LocalDateTime.of(2017,
                                            3,
                                            17,
                                            8,
                                            42,
                                            23,
                                            0)
    private val expectedDateTime = "2017-03-17T08:42:23+01:00"
    @Test
    fun should_convert_shopping_cart_item_to_json() {
        Truth.assertThat(cartItem.toJson()).isEqualTo(expectedItem)
    }

    @Test
    fun should_convert_items_to_json() {
        // Given
        val items = FilledSynchronizedItems(lastSynchronizedDateTime = dateTime,
                                            items = listOf(cartItem),
                                            totalLoyaltyCardBenefit = 1.01,
                                            totalDiscount = 2.02,
                                            acceptsSubstitution = true)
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
        val response = ShoppingCartJson(
                lastSynchronizedDate = "2017-08-31T15:00:53+01:00",
                products = emptyList(),
                valorization = ShoppingCartJson.ValorizationJson(totalDiscount = 2.02,
                                                                 totalDiscountStatus = "SUCCESS",
                                                                 totalLoyaltyCardBenefit = 1.01,
                                                                 totalLoyaltyCardBenefitStatus = "SUCCESS"),
                acceptsSubstitution = true)
        val expected = FilledSynchronizedItems(lastSynchronizedDateTime = ZonedDateTime.of(2017,
                                                                                           8,
                                                                                           31,
                                                                                           15,
                                                                                           0,
                                                                                           53,
                                                                                           0,
                                                                                           ZoneId.of("+01:00")).toLocalDateTime(),
                                               items = emptyList(),
                                               totalLoyaltyCardBenefit = 1.01,
                                               totalDiscount = 2.02,
                                               acceptsSubstitution = true)
        // When
        val synchronizedItems = response.toSynchronizedItems()
        // Then
        Truth.assertThat(synchronizedItems).isEqualTo(expected)
    }

    @Test
    fun should_map_valorization_fail() {
        // Given
        val response = ShoppingCartJson(
                lastSynchronizedDate = "2017-08-31T15:00:53+01:00",
                products = emptyList(),
                valorization = ShoppingCartJson.ValorizationJson(totalDiscount = 2.02,
                                                                 totalDiscountStatus = "FAIL",
                                                                 totalLoyaltyCardBenefit = 1.01,
                                                                 totalLoyaltyCardBenefitStatus = "FAIL"),
                acceptsSubstitution = true)
        val expected = FilledSynchronizedItems(lastSynchronizedDateTime = ZonedDateTime.of(2017,
                                                                                           8,
                                                                                           31,
                                                                                           15,
                                                                                           0,
                                                                                           53,
                                                                                           0,
                                                                                           ZoneId.of("+01:00")).toLocalDateTime(),
                                               items = emptyList(),
                                               totalLoyaltyCardBenefit = null,
                                               totalDiscount = null,
                                               acceptsSubstitution = true)
        // When
        val synchronizedItems = response.toSynchronizedItems()
        // Then
        Truth.assertThat(synchronizedItems).isEqualTo(expected)
    }
}