package com.intermarche.moninter.data.network.cart

import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson
import com.intermarche.moninter.data.network.product.Data
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.toJavaArrayList
import org.junit.Assert.assertEquals
import org.junit.Test
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import com.intermarche.moninter.data.network.cart.Data as CartData

class MappingTest {

    private val product = Data().domain.puProduct
    private val cartItem = ShoppingCart.Item(product, 12, product.isSubstitutable,
                                             true)
    private val expectedItem = LastSynchronizedShoppingCartJson.ItemJson(
            LastSynchronizedShoppingCartJson.ItemJson.ProductJson("3571492480009", emptyList(), "private data"),
            12,
            acceptsSubstitution = true,
            comment = ""

    )
    private val dateTime = ZonedDateTime.of(2017,
                                            3,
                                            17,
                                            8,
                                            42,
                                            23,
                                            0,
                                            ZONE_ID_PARIS)

    private val expectedDateTimeStr = "2017-03-17T08:42:23+01:00"

    @Test
    fun should_convert_shopping_cart_item_to_json() {
        Truth.assertThat(cartItem.toJson()).isEqualTo(expectedItem)
    }

    @Test
    fun should_convert_items_to_json() {
        // Given
        val items = FilledSynchronizedItems(lastSynchronizedDateTime = dateTime,
                                            items = listOf(cartItem).toJavaArrayList(),
                                            totalLoyaltyCardBenefit = 1.01,
                                            totalDiscount = 2.02,
                                            acceptsSubstitution = true,
                                            amount = 7.43,
                                            animations = emptyList(),
                                            collectors = emptyList(),
                                            conflict = mock())
        val expected = LastSynchronizedShoppingCartJson(dateTime, listOf(expectedItem))
        // Then
        Truth.assertThat(items.toJson()).isEqualTo(expected)
    }

    @Test
    fun should_convert_date_to_json() {
        Truth.assertThat(dateTime.toJson()).isEqualTo(expectedDateTimeStr)
    }

    @Test
    fun should_map_valorization_success() {
        // Given
        val response = ShoppingCartJson(
                lastSynchronizedDate = "2017-08-31T15:00:53+01:00".toDate(),
                products = emptyList(),
                valorization = ShoppingCartJson.ValorizationJson(totalDiscount = 2.02,
                                                                 totalDiscountStatus = "SUCCESS",
                                                                 totalLoyaltyCardBenefit = 1.01,
                                                                 totalLoyaltyCardBenefitStatus = "SUCCESS",
                                                                 collectors = emptyList()),
                acceptsSubstitution = true,
                totalPrice = 7.43,
                animations = emptyList(),
                metaData = null,
                detailPaniers = null)
        val expected = FilledSynchronizedItems(lastSynchronizedDateTime = ZonedDateTime.of(2017,
                                                                                           8,
                                                                                           31,
                                                                                           15,
                                                                                           0,
                                                                                           53,
                                                                                           0,
                                                                                           ZoneId.of("+01:00")),
                                               items = ArrayList(),
                                               totalLoyaltyCardBenefit = 1.01,
                                               totalDiscount = 2.02,
                                               acceptsSubstitution = true,
                                               amount = 7.43,
                                               animations = emptyList(),
                                               conflict = CheckoutConflicts(ArrayList(), ArrayList(), ArrayList()))
        // When
        val synchronizedItems = response.toSynchronizedItems()
        // Then
        Truth.assertThat(synchronizedItems).isEqualTo(expected)
    }


    @Test
    fun should_map_json_price_when_it_exists_inside_response() {
        // Given
        val response = ShoppingCartJson(
                lastSynchronizedDate = "2017-08-31T15:00:53+01:00".toDate(),
                products = listOf(
                        CartData.Json().responseCartItem1.copy(price = 12.5)
                ),
                valorization = null,
                acceptsSubstitution = true,
                totalPrice = 7.43,
                animations = emptyList(),
                metaData = null,
                detailPaniers = null)

        // When
        val synchronizedItems = response.toSynchronizedItems()

        // Then
        assertThat(synchronizedItems).isInstanceOf(FilledSynchronizedItems::class.java)
        assertThat((synchronizedItems).items[0].price).isEqualTo(12.5)
    }

    @Test
    fun should_map_default_computation_when_product_price_does_not_exist_inside_response() {
        // Given
        val response = ShoppingCartJson(
                lastSynchronizedDate = "2017-08-31T15:00:53+01:00".toDate(),
                products = listOf(
                        CartData.Json().responseCartItem1.let {
                            it.copy(price = null, product = it.product.copy(price = 3.6), quantity = 2)
                        }
                ),
                valorization = null,
                acceptsSubstitution = true,
                totalPrice = 7.19,
                animations = emptyList(),
                metaData = null,
                detailPaniers = null)

        // When
        val synchronizedItems = response.toSynchronizedItems()

        // Then
        assertThat(synchronizedItems).isInstanceOf(FilledSynchronizedItems::class.java)
        assertThat((synchronizedItems).items[0].price).isEqualTo(7.2)
    }

    @Test
    fun should_map_valorization_fail() {
        // Given
        val response = ShoppingCartJson(
                lastSynchronizedDate = "2017-08-31T15:00:53+01:00".toDate(),
                products = emptyList(),
                valorization = ShoppingCartJson.ValorizationJson(totalDiscount = 2.02,
                                                                 totalDiscountStatus = "FAIL",
                                                                 totalLoyaltyCardBenefit = 1.01,
                                                                 totalLoyaltyCardBenefitStatus = "FAIL"
                                                                 , collectors = emptyList()),
                acceptsSubstitution = true,
                totalPrice = 7.43,
                animations = null,
                metaData = null,
                detailPaniers = null)
        val expected = FilledSynchronizedItems(lastSynchronizedDateTime = ZonedDateTime.of(2017,
                                                                                           8,
                                                                                           31,
                                                                                           15,
                                                                                           0,
                                                                                           53,
                                                                                           0,
                                                                                           ZoneId.of("+01:00")),
                                               items = ArrayList(),
                                               totalLoyaltyCardBenefit = null,
                                               totalDiscount = null,
                                               acceptsSubstitution = true,
                                               amount = 7.43,
                                               animations = null,
                                               conflict = CheckoutConflicts(ArrayList(), ArrayList(), ArrayList()))
        // When
        val synchronizedItems = response.toSynchronizedItems()
        // Then
        assertEquals(expected, synchronizedItems)
    }
}