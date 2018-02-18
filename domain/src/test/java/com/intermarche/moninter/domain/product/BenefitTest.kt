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
    fun should_immediate_reduction_with_amount_calculate_discounted_price() {
        Truth.assertThat(data.amountImmediateReduction.discountedPrice).isEqualTo(3.5)
    }

    @Test
    fun should_immediate_reduction_with_percentage_calculate_discounted_price() {
        Truth.assertThat(data.percentageImmediateReduction.discountedPrice).isEqualTo(7.0)
    }

    @Test
    fun should_product_with_immediate_reduction_get_discount() {
        // Given
        val product = data.product.copy(benefits = data.benefitList1)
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
        val product = data.product.copy(benefits = data.benefitList1)
        // Then
        Truth.assertThat(product.benefit).isNotNull()
    }
}

@Parcelize
class TestBenefit : Benefit
