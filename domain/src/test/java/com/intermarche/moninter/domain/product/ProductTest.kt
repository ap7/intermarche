package com.intermarche.moninter.domain.product

import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.product.BenefitType.PERCENTAGE
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
import com.intermarche.moninter.utils.now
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
        val product = data.puProduct.copy(initialPrice = 10.0,
                                          type = Product.ProductType.PU,
                                          benefits = emptyList())
        // When
        val price = product.computePrice(quantity = 3)
        // Then
        Truth.assertThat(price).isEqualTo(30.0)
    }

    @Test
    fun should_compute_price_for_pvi() {
        // Given
        val product = data.puProduct.copy(initialPrice = 10.0,
                                          pricePerUnit = 10.0,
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
        val product = data.puProduct.copy(initialPrice = 10.0,
                                          type = Product.ProductType.PU,
                                          benefits = listOf(data.amountImmediateReduction))
        // When
        val price = product.computePrice(quantity = 3)
        // When
        Truth.assertThat(price).isEqualTo(22.5)
    }

    @Test
    fun should_price_be_0_when_quantity_is_0() {
        Truth.assertThat(data.puProduct.computePrice(quantity = 0)).isEqualTo(0.0)
    }

    @Test
    fun should_compute_correct_price_when_product_is_PVI_with_loyalty_benefit() {
        // Given
        val product = Product(
                idProduit = "any",
                brand = "any",
                label = "any",
                conditioning = "any",
                volume = 600,
                type = PVI,
                privateData = "any",
                isAvailableInStore = true,
                stock = 999999,
                isSubstitutable = false,
                imageUrl = null,
                universeId = 1,
                shelveId = 1,
                familyId = 1,
                quantityIncrement = 150,
                priceUnitLabel = "€/kg",
                pricePerUnit = 3.2900,
                pictograms = emptyList(),
                maxQuantityIncrementCount = 99,
                isCumbersome = false,
                initialPrice = 1.9700,
                collector = null,
                firstQuantityIncrement = 600,
                benefits = listOf(LoyaltyCardBenefit(PERCENTAGE, 5.0, 0.0985, 99, now().plusYears(1))),
                imageUrls = emptyList()
                , idProduitNtf = "",
                isPresentAlcoholProduct = false)

        // When
        val price = product.computePrice(34)

        // Then
        assertThat(price).isEqualTo(18.26)
    }
}
