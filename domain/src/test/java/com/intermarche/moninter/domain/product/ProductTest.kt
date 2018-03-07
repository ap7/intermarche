package com.intermarche.moninter.domain.product

import com.google.common.truth.Truth
import org.junit.Before
import org.junit.Test

class ProductTest {

    lateinit var data: Data

    @Before
    fun before() {
        data = Data()
    }

    @Test
    fun should_compute_price_for_pu() {
        // Given
        val product = data.product.copy(initialPrice = 10.0,
                                        type = Product.ProductType.PU,
                                        benefits = emptyList())
        // When
        val price = product.computePrice(quantity = 3)
        // When
        Truth.assertThat(price).isEqualTo(30.0)
    }

    @Test
    fun should_compute_price_for_pvi() {
        // Given
        val product = data.product.copy(initialPrice = 10.0,
                                        unitRatio = 1000,
                                        volume = 1000,
                                        type = Product.ProductType.PVI,
                                        firstQuantityIncrement = 500,
                                        maxQuantityIncrementCount = 5000,
                                        quantityIncrement = 250,
                                        benefits = emptyList())
        // When
        val price = product.computePrice(quantity = 11)
        // Then
        Truth.assertThat(price).isEqualTo(30.0)
    }

    @Test
    fun should_compute_price_for_pu_if_discount() {
        // Given
        val product = data.product.copy(initialPrice = 10.0,
                                        type = Product.ProductType.PU,
                                        benefits = listOf(data.amountImmediateReduction))
        // When
        val price = product.computePrice(quantity = 3)
        // When
        Truth.assertThat(price).isEqualTo(22.5)
    }

/*    @Test
    fun should_compute_price_if_discount_present() {
        //given
        val discount = mock<Discount>()
        given(discount.isDiscount).willAnswer { true }
        given(discount.unitAmount).willAnswer { 2.0 }
        val product = orderProductItem.copy(product = productData.domain.product.copy(benefits = listOf(discount), initialPrice = 37.00),
                                            quantity = 2)
        val expected = "74,00 €"
        //when
        val totalPriceBeforeDiscount = product.decoratePriceBeforeDiscount(Locale.FRANCE, currency)
        //then
        Truth.assertThat(totalPriceBeforeDiscount.toString()).isEqualTo(expected)
    }*/

    @Test
    fun should_price_be_0_when_quantity_is_0() {
        Truth.assertThat(data.product.computePrice(quantity = 0)).isEqualTo(0.0)
    }
}