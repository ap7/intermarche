package com.intermarche.moninter.data.network.product

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.utils.given
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class BenefitMappingTest {

    private lateinit var data: Data
    @Mock private lateinit var mockPreferences: SharedPreferences
    @Before
    fun before() {
        data = Data()
        LocalFeatureFlipping.init(mockPreferences)
    }

    @Test
    fun should_map_immediate_reduction_with_amount() {
        Truth.assertThat(data.json.amountImmediateReduction.toBenefit()).isEqualTo(data.domain.amountImmediateReduction)
    }

    @Test
    fun should_map_immediate_reduction_with_percentage() {
        Truth.assertThat(data.json.percentageImmediateReduction.toBenefit()).isEqualTo(data.domain.percentageImmediateReduction)
    }

    @Test(expected = Exception::class)
    fun should_throw_exception_when_mapping_immediate_reduction_with_unknown_type() {
        data.json.unkownTypeBenefit.toBenefit()
    }

    @Test
    fun should_map_loyalty_card_benefit_with_amount() {
        Truth.assertThat(data.json.amountLoyaltyBenefit.toBenefit()).isEqualTo(data.domain.amountLoyaltyCardBenefit)
    }

    @Test
    fun should_map_loyalty_card_benefit_with_percentage() {
        Truth.assertThat(data.json.percentageLoyaltyBenefit.toBenefit()).isEqualTo(data.domain.percentageLoyaltyCardBenefit)
    }

    @Test
    fun should_map_bundle_discount_with_percentage() {
        Truth.assertThat(data.json.percentageBundleDiscount.toBenefit()).isEqualTo(data.domain.percentageBundleDiscount)
    }

    @Test
    fun should_map_bundle_discount_with_amount() {
        Truth.assertThat(data.json.amountBundleDiscount.toBenefit()).isEqualTo(data.domain.amountBundleDiscount)
    }

    @Test
    fun should_map_bundle_discount_with_unit() {
        Truth.assertThat(data.json.unitBundleDiscount.toBenefit()).isEqualTo(data.domain.unitBundleDiscount)
    }

    @Test
    fun should_map_prospectus_benefit() {
        LocalFeatureFlipping.isTesting=true
        given(mockPreferences.getBoolean(FeatureFlippingIds.CURRENTLY_BENEFIT_FEATURE_ID, false)).willAnswer { true }
        Truth.assertThat(data.json.prospectusBenefit.toBenefit()).isEqualTo(data.domain.currentlyBenefit)
        given(mockPreferences.getBoolean(FeatureFlippingIds.CURRENTLY_BENEFIT_FEATURE_ID, false)).willAnswer { false }

        Truth.assertThat(data.json.prospectusBenefit.toBenefit()).isEqualTo(data.domain.prospectusBenefit)
    }

    @Test
    fun should_map_good_deal_benefit() {
        LocalFeatureFlipping.isTesting=true
        given(mockPreferences.getBoolean(FeatureFlippingIds.GOOD_DEAL_FEATURE_ID, false)).willAnswer { true }
        Truth.assertThat(data.json.goodDealBenefit.toBenefit()).isEqualTo(data.domain.goodDealBenefit)
    }

    @Test(expected = Exception::class)
    fun should_throw_exception_when_mapping_benefit_with_unknown_category() {
        data.json.unkownCategoryBenefit.toBenefit()
    }
}