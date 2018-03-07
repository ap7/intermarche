package com.intermarche.moninter.data.network.product

import com.google.common.truth.Truth
import org.junit.Before
import org.junit.Test

class BenefitMappingTest {

    private lateinit var data: Data

    @Before
    fun before() {
        data = Data()
    }

    @Test
    fun should_map_immediate_reduction_with_amount() {
        Truth.assertThat(data.json.amountImmediateReduction.toBenefit(data.productPrice)).isEqualTo(data.domain.amountImmediateReduction)
    }

    @Test
    fun should_map_immediate_reduction_with_percentage() {
        Truth.assertThat(data.json.percentageImmediateReduction.toBenefit(data.productPrice)).isEqualTo(data.domain.percentageImmediateReduction)
    }

    @Test(expected = Exception::class)
    fun should_throw_exception_when_mapping_immediate_reduction_with_unknown_type() {
        data.json.unkownTypeBenefit.toBenefit(data.productPrice)
    }

    @Test
    fun should_map_loyalty_card_benefit_with_amount() {
        Truth.assertThat(data.json.amountLoyaltyBenefit.toBenefit(data.productPrice)).isEqualTo(data.domain.amountLoyaltyCardBenefit)
    }

    @Test
    fun should_map_loyalty_card_benefit_with_percentage() {
        Truth.assertThat(data.json.percentageLoyaltyBenefit.toBenefit(data.productPrice)).isEqualTo(data.domain.percentageLoyaltyCardBenefit)
    }

    @Test
    fun should_map_bundle_discount_with_percentage() {
        Truth.assertThat(data.json.percentageBundleDiscount.toBenefit(data.productPrice)).isEqualTo(data.domain.percentageBundleDiscount)
    }

    @Test
    fun should_map_bundle_discount_with_amount() {
        Truth.assertThat(data.json.amountBundleDiscount.toBenefit(data.productPrice)).isEqualTo(data.domain.amountBundleDiscount)
    }

    @Test
    fun should_map_bundle_discount_with_unit() {
        Truth.assertThat(data.json.unitBundleDiscount.toBenefit(data.productPrice)).isEqualTo(data.domain.unitBundleDiscount)
    }

    @Test
    fun should_map_prospectus_benefit() {
        Truth.assertThat(data.json.prospectusBenefit.toBenefit(data.productPrice)).isEqualTo(data.domain.prospectusBenefit)
    }

    @Test(expected = Exception::class)
    fun should_throw_exception_when_mapping_benefit_with_unknown_category() {
        data.json.unkownCategoryBenefit.toBenefit(data.productPrice)
    }
}