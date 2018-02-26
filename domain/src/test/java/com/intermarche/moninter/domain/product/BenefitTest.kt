package com.intermarche.moninter.domain.product

import com.google.common.truth.Truth
import kotlinx.android.parcel.Parcelize
import org.junit.Before
import org.junit.Test

class BenefitTest {

    lateinit var data: Data

    @Before
    fun before() {
        data = Data()
    }

    @Test
    fun should_product_with_immediate_reduction_get_discount() {
        // Given
        val product = data.product.copy(benefits = data.discountList1)
        // Then
        Truth.assertThat(product.discount).isNotNull()
    }

    @Test
    fun should_product_with_only_benefits_get_no_discount() {
        // Given
        val product = data.product.copy(benefits = listOf(TestBenefit()))
        // Then
        Truth.assertThat(product.discount).isNull()
    }

    @Test
    fun should_product_with_no_benefits_get_no_discount() {
        // Given
        val product = data.product.copy(benefits = emptyList())
        // Then
        Truth.assertThat(product.discount).isNull()
    }

    @Test
    fun should_product_with_no_benefits_get_no_benefit() {
        // Given
        val product = data.product.copy(benefits = emptyList())
        // Then
        Truth.assertThat(product.benefit).isNull()
    }

    @Test
    fun should_product_with_immediate_reduction_get_benefit() {
        // Given
        val product = data.product.copy(benefits = data.discountList1)
        // Then
        Truth.assertThat(product.benefit).isNotNull()
    }

    @Test
    fun should_product_with_loyalty_card_benefit_get_benefit() {
        // Given
        val product = data.product.copy(benefits = data.benefitList1)
        // Then
        Truth.assertThat(product.benefit).isNotNull()
    }

    @Test
    fun should_product_with_benefit_have_a_price_equal_to_initial_price() {
        // Given
        val product = data.product.copy(initialPrice = 10.0,
                                        benefits = listOf(data.amountLoyaltyCardBenefit))
        // Then
        Truth.assertThat(product.price).isEqualTo(product.initialPrice)
    }

    @Test
    fun should_product_with_no_benefit_have_a_price_equal_to_initial_price() {
        // Given
        val product = data.product.copy(initialPrice = 10.0,
                                        benefits = listOf())
        // Then
        Truth.assertThat(product.price).isEqualTo(product.initialPrice)
    }

    @Test
    fun should_product_with_reduction_have_a_price_equal_to_initial_price_minus_discount() {

        // Given
        val discount = 2.0
        val product = data.product.copy(initialPrice = 10.0,
                                        benefits = listOf(data.amountImmediateReduction.copy(amount = discount)))
        // Then
        Truth.assertThat(product.price).isEqualTo(product.initialPrice - discount)
    }
}

@Parcelize
class TestBenefit : Benefit
