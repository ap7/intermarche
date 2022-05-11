package com.intermarche.moninter.domain.product

import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.product.BenefitType.PERCENTAGE
import com.intermarche.moninter.domain.product.Product.Collector
import com.intermarche.moninter.domain.product.Product.ProductType.PUP
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import org.threeten.bp.ZonedDateTime

class ProductRulesTest {

    lateinit var data: Data

    @Before
    fun before() {
        data = Data()
    }

    companion object {
        const val STOCK = 7
    }

    @Test
    fun should_not_be_available_when_stock_is_zero_and_managed() {
        // Given
        val product = mock<Product>()
        given(product.isAvailableInStore).willAnswer { true }
        given(product.stock).willAnswer { 0 }
        // When
        val isAvailable = product.isAvailable
        // Then
        Truth.assertThat(isAvailable).isFalse()
    }

    @Test
    @SuppressWarnings("MaxLineLength")
    fun `should not be available when stock product is superior to zero & max quantity is equal to zero`() {
        // Given
        val product = mock<Product>()
        given(product.isAvailableInStore).willAnswer { true }
        given(product.stock).willAnswer { STOCK }
        given(product.maxQuantityIncrementCount).willAnswer { 0 }

        // Then
        assertThat(product.isAvailable).isFalse()
    }

    @Test
    @SuppressWarnings("MaxLineLength")
    fun `should be available when stock product is superior to zero & max quantity is superior to zero`() {
        // Given
        val product = data.puProduct.copy(
            stock = STOCK,
            isAvailableInStore = true,
            initialPrice = 7.77,
            maxQuantityIncrementCount = 2,
            benefits = emptyList()
        )

        // Then
        assertThat(product.isAvailable).isTrue()
    }

    @Test
    fun should_not_be_available_when_product_is_not_in_pdv_catalog() {
        // Given
        val product = mock<Product>()
        given(product.isAvailableInStore).willAnswer { false }
        given(product.stock).willAnswer { 10 }
        // When
        val isAvailable = product.isAvailable
        // Then
        Truth.assertThat(isAvailable).isFalse()
    }

    @Test
    fun should_be_available_when_stock_is_positive_and_managed() {
        // Given
        val product = data.puProduct.copy(stock = 2, isAvailableInStore = true)
        // When
        val isAvailable = product.isAvailable
        // Then
        Truth.assertThat(isAvailable).isTrue()
    }

    @Test
    fun should_not_be_available_when_product_have_not_price() {
        // Given
        val product = data.puProduct.copy(
            stock = 2,
            isAvailableInStore = true,
            initialPrice = 0.0,
            benefits = emptyList()
        )
        // When
        val isAvailable = product.isAvailable
        // Then
        assertThat(isAvailable).isFalse()
    }

    @Test
    fun should_compute_discount_equal_0_if_no_discounts() {
        // Given
        val expected = 0.0
        val product = data.puProduct.copy(benefits = emptyList())
        // When
        val discount = product.computeDiscount(3)
        // Then
        Truth.assertThat(discount).isEqualTo(expected)
    }

    @Test
    fun should_compute_discount_equal_compute_discount_from_discount() {
        // Given
        val expected = 18.0
        val product =
            data.puProduct.copy(benefits = listOf(data.percentageImmediateReduction.copy(amount = 6.0)))
        // When
        val discount = product.computeDiscount(3)
        // Then
        Truth.assertThat(discount).isEqualTo(expected)
    }

    @Test
    fun should_compute_price_with_discount() {
        // Given
        val expected = 42.0
        val product = data.puProduct.copy(
            initialPrice = 20.0,
            benefits = listOf(data.percentageImmediateReduction.copy(amount = 6.0))
        )
        // When
        val price = product.computePrice(3)
        // Then
        Truth.assertThat(price).isEqualTo(expected)
    }

    @Test
    fun should_compute_correct_price_when_product_has_percentage_advantage() {
        // Given
        val product = Product(
            idProduit = "3220035220007",
            type = PUP,
            privateData = "{\"nfProductId\":28703}",
            firstQuantityIncrement = 1,
            imageUrl = "https://driveimg1.intermarche.com/fr/Ressources/images/produit/zoom/FB28FD39570923E3816018881A475DAE.jpg",
            label = "Cassonade",
            brand = "Saint Louis",
            collector = Collector(
                "NoëXXL",
                "https://driveimg1.intermarche.com/fr/Ressources/images/publication/16916.png",
                1
            ),
            conditioning = "la brique de 750 g",
            familyId = 4682,
            isAvailableInStore = true,
            isCumbersome = false,
            isSubstitutable = false,
            pictograms = emptyList(),
            maxQuantityIncrementCount = 99,
            priceUnitLabel = "€/kg",
            quantityIncrement = 1,
            universeId = 2874,
            shelveId = 4677,
            stock = 99999,
            volume = 750,
            initialPrice = 1.5400,
            pricePerUnit = 1.0300,
            benefits = listOf(
                ImmediateReduction(
                    type = PERCENTAGE,
                    value = 50.0,
                    amount = 0.7700,
                    expirationDate = ZonedDateTime.now().plusDays(1),
                    maxAllowedCount = 99
                ),
                CurrentlyBenefit(
                    maxAllowedCount = null,
                    expirationDate = ZonedDateTime.now().plusDays(1)
                )
            ),
            imageUrls = emptyList(), idProduitNtf = ""
        )

        // When
        val price = product.price
        val initialPrice = product.initialPrice

        // Then
        assertThat(price).isEqualTo(0.77)
        assertThat(initialPrice).isEqualTo(1.54)
    }

    @Test
    fun should_hasUnitDiscount_be_true_when_we_have_strikethroughPrice() {
        val product =
            data.puProduct.copy(
                benefits = emptyList(),
                initialPrice = 10.0,
                strikethroughPrice = 11.0
            )
        assertThat(product.hasUnitDiscount).isTrue()
    }

    @Test
    fun should_hasUnitDiscount_be_true_when_we_dont_have_strikethroughPrice_and_benefits_zero() {
        val product3 =
            data.puProduct.copy(
                benefits = listOf(
                    ImmediateReduction(
                        type = BenefitType.AMOUNT,
                        value = null,
                        amount = 0.0,
                        expirationDate = ZonedDateTime.now().plusDays(1),
                        maxAllowedCount = 99
                    )
                ),
                initialPrice = 10.0
            )
        assertThat(product3.hasUnitDiscount).isFalse()
    }

    @Test
    fun should_hasUnitDiscount_be_false_when_we_dont_have_strikethroughPrice_and_no_benefits() {
        val product2 =
            data.puProduct.copy(
                benefits = emptyList(),
                initialPrice = 10.0,
                strikethroughPrice = null
            )
        assertThat(product2.hasUnitDiscount).isFalse()
    }

    @Test
    fun should_product_not_be_recommendable_when_it_s_mkp() {
        val product = data.puProduct.copy(isMarketPlace = true)
        assertThat(product.isRecommendable()).isFalse()
    }

    @Test
    fun should_product_be_recommendable_when_it_s_mkp() {
        val product = data.puProduct.copy(isMarketPlace = false)
        assertThat(product.isRecommendable()).isTrue()
    }
}
