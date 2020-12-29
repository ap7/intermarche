package com.intermarche.moninter.domain.product

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.product.details.FlashSale
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.mock
import kotlinx.android.parcel.Parcelize
import org.junit.Before
import org.junit.Test
import org.threeten.bp.ZonedDateTime

class BenefitTest {

    private lateinit var data: Data
    private val mockPreferences = mock<SharedPreferences>()

    @Before
    fun before() {
        data = Data()
        FeatureFlippingLocal.init(mockPreferences)
    }

    @Test
    fun should_product_with_immediate_reduction_get_discount() {
        // Given
        val product = data.puProduct.copy(benefits = data.discountList1)
        // Then
        Truth.assertThat(product.discount).isNotNull()
        Truth.assertThat(product.hasDiscount).isTrue()
        Truth.assertThat(product.hasBenefit).isTrue()
    }

    @Test
    fun should_product_with_only_benefits_get_no_discount() {
        // Given
        val product = data.puProduct.copy(benefits = listOf(TestBenefit()))
        // Then
        Truth.assertThat(product.discount).isNull()
        Truth.assertThat(product.hasDiscount).isFalse()
        Truth.assertThat(product.hasBenefit).isTrue()
    }

    @Test
    fun should_product_with_no_benefits_get_no_discount() {
        // Given
        val product = data.puProduct.copy(benefits = emptyList())
        // Then
        Truth.assertThat(product.discount).isNull()
        Truth.assertThat(product.hasDiscount).isFalse()
        Truth.assertThat(product.hasBenefit).isFalse()
    }

    @Test
    fun should_product_with_no_benefits_get_no_benefit() {
        // Given
        val product = data.puProduct.copy(benefits = emptyList())
        // Then
        Truth.assertThat(product.benefit).isNull()
        Truth.assertThat(product.hasDiscount).isFalse()
        Truth.assertThat(product.hasBenefit).isFalse()
    }

    @Test
    fun should_product_with_immediate_reduction_get_benefit() {
        // Given
        val product = data.puProduct.copy(benefits = data.discountList1)
        // Then
        Truth.assertThat(product.benefit).isNotNull()
    }

    @Test
    fun should_product_with_loyalty_card_benefit_get_benefit() {
        // Given
        val product = data.puProduct.copy(benefits = data.benefitList1)
        // Then
        Truth.assertThat(product.benefit).isNotNull()
    }

    @Test
    fun should_product_with_benefit_have_a_price_equal_to_initial_price() {
        // Given
        val product = data.puProduct.copy(initialPrice = 10.0,
                                          benefits = listOf(data.amountLoyaltyCardBenefit))
        // Then
        Truth.assertThat(product.price).isEqualTo(product.initialPrice)
    }

    @Test
    fun should_product_with_no_benefit_have_a_price_equal_to_initial_price() {
        // Given
        val product = data.puProduct.copy(initialPrice = 10.0,
                                          benefits = listOf())
        // Then
        Truth.assertThat(product.price).isEqualTo(product.initialPrice)
    }

    @Test
    fun should_product_with_reduction_have_a_price_equal_to_initial_price_minus_discount() {
        // Given
        val discount = 2.0
        val product = data.puProduct.copy(initialPrice = 10.0,
                                          benefits = listOf(data.amountImmediateReduction.copy(amount = discount)))
        // Then
        Truth.assertThat(product.price).isEqualTo(product.initialPrice - discount)
    }

    @Test
    fun should_product_with_bundle_discount_get_discount() {
        // Given
        val product = data.puProduct.copy(benefits = listOf(data.amountBundleDiscount))
        // Then
        Truth.assertThat(product.discount).isNotNull()
    }

    @Test
    fun should_product_with_bundle_discount_have_a_price_equal_to_initial_price() {
        // Given
        val discount = 2.0
        val product = data.puProduct.copy(initialPrice = 10.0,
                                          benefits = listOf(data.amountBundleDiscount.copy(amount = discount)))
        // Then
        Truth.assertThat(product.price).isEqualTo(product.initialPrice)
    }

    @Test
    fun should_product_with_bundle_discount_have_no_unit_discount() {
        // Given
        val product = data.puProduct.copy(benefits = listOf(data.amountBundleDiscount))
        // Then
        Truth.assertThat(product.hasUnitDiscount).isFalse()
    }

    @Test
    fun should_product_with_immediate_reduction_have_unit_discount() {
        // Given
        val product = data.puProduct.copy(benefits = listOf(data.amountImmediateReduction))
        // Then
        Truth.assertThat(product.hasUnitDiscount).isTrue()
    }

    @Test
    fun should_be_discount() {
        // Given
        val benefits = listOf(data.amountImmediateReduction,
                              data.percentageImmediateReduction,
                              data.amountBundleDiscount,
                              data.percentageBundleDiscount,
                              data.unitBundleDiscount)
        // Then
        benefits.forEach { Truth.assertThat(it.isDiscount).isTrue() }
    }

    @Test
    fun should_not_be_discount() {
        // Given
        val benefits = listOf(data.amountLoyaltyCardBenefit,
                              data.amountLoyaltyCardBenefit,
                              data.prospectusBenefit)
        // Then
        benefits.forEach { Truth.assertThat(it.isDiscount).isFalse() }
    }

    @Test
    fun should_discount_have_unit_discount() {
        // Given
        val discounts = listOf(data.amountImmediateReduction,
                               data.percentageImmediateReduction)
        // Then
        discounts.forEach { Truth.assertThat(it.unitAmount).isNotNull() }
    }

    @Test
    fun should_discount_not_have_unit_discount() {
        // Given
        val discounts = listOf(data.amountBundleDiscount,
                               data.percentageBundleDiscount,
                               data.unitBundleDiscount)
        // Then
        discounts.forEach { Truth.assertThat(it.unitAmount).isNull() }
    }

    @Test
    fun should_immediate_reduction_compute_discount() {
        // Given
        val expected = 72.0
        val discount = data.percentageImmediateReduction.copy(amount = 12.0)
        val productCount = 6
        // When
        val discountAmount = discount.computeDiscount(productCount)
        // Then
        Truth.assertThat(discountAmount).isEqualTo(expected)
    }

    @Test
    fun should_bundle_discount_compute_discount_for_exactly_one_bundle() {
        // Given
        val expected = 12.0
        val discount = data.percentageBundleDiscount.copy(amount = 12.0,
                                                          bundleSize = 3)
        val productCount = 3
        // When
        val discountAmount = discount.computeDiscount(productCount)
        // Then
        Truth.assertThat(discountAmount).isEqualTo(expected)
    }

    @Test
    fun should_bundle_discount_compute_discount_for_more_than_allowed() {
        // Given
        val expected = 36.0
        val discount = data.percentageBundleDiscount.copy(amount = 12.0,
                                                          bundleSize = 3)
        val productCount = 24
        // When
        val discountAmount = discount.computeDiscount(productCount)
        // Then
        Truth.assertThat(discountAmount).isEqualTo(expected)
    }

    @Test
    fun should_bundle_discount_compute_discount_for_a_factor_of_bundle() {
        // Given
        val expected = 12.0
        val discount = data.percentageBundleDiscount.copy(amount = 12.0,
                                                          bundleSize = 3)
        val productCount = 4
        // When
        val discountAmount = discount.computeDiscount(productCount)
        // Then
        Truth.assertThat(discountAmount).isEqualTo(expected)
    }

    @Test
    fun should_immediate_reduction_have_max_allowed_product_count_equal_to_max_allowed_count() {
        // Given
        val expected = 12
        val benefit = data.amountImmediateReduction.copy(maxAllowedCount = 12)
        // When
        val maxAllowedProductCount = benefit.maxAllowedProductCount
        // Then
        Truth.assertThat(maxAllowedProductCount).isEqualTo(expected)
    }

    @Test
    fun should_loyalty_card_benefit_have_max_allowed_product_count_equal_to_max_allowed_count() {
        // Given
        val expected = 12
        val benefit = data.amountLoyaltyCardBenefit.copy(maxAllowedCount = 12)
        // When
        val maxAllowedProductCount = benefit.maxAllowedProductCount
        // Then
        Truth.assertThat(maxAllowedProductCount).isEqualTo(expected)
    }

    @Test
    fun should_bundle_discount_have_max_allowed_product_count_equal_to_max_allowed_count_times_bundle_size() {
        // Given
        val expected = 48
        val benefit = data.amountBundleDiscount.copy(maxAllowedCount = 12,
                                                     bundleSize = 4)
        // When
        val maxAllowedProductCount = benefit.maxAllowedProductCount
        // Then
        Truth.assertThat(maxAllowedProductCount).isEqualTo(expected)
    }
}

@Parcelize
class TestBenefit(override val flashSale: FlashSale? = null, override val expirationDate: ZonedDateTime? = null, override val notOutOfDate: Boolean? = null, override val startDate: ZonedDateTime? = null) : Benefit
