package com.intermarche.moninter.ui.shared.views.benefit

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.product.BenefitType
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.wording.WordingServiceImp
import com.intermarche.moninter.ui.BENEFIT_IMMEDIATE_REDUCTION_TEXT
import com.intermarche.moninter.ui.BENEFIT_LOYALTY_CARD_TEXT
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Currency
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class MappingTest {

    private lateinit var resources: AndroidResources
    private lateinit var locale: Locale
    private lateinit var currency: Currency
    private lateinit var data: Data

    @Before
    fun before() {
        resources = AndroidResources(RuntimeEnvironment.application)
        WordingServiceImp.wordingRepository = mock()
        given(WordingServiceImp.wordingRepository.getStringByName(BENEFIT_IMMEDIATE_REDUCTION_TEXT)).willReturn("DE REMISE\nIMMÉDIATE")
        given(WordingServiceImp.wordingRepository.getStringByName(BENEFIT_LOYALTY_CARD_TEXT)).willReturn("EN AVANTAGE CARTE")
        locale = Locale.FRANCE
        currency = Currency.getInstance("EUR")
        data = Data()
    }

    @Test
    fun should_percentage_immediate_reduction_mapped_for_ui() {
        // Given
        val reduction = data.domain.immediateReduction.copy(type = BenefitType.PERCENTAGE,
                                                            value = 60.0)
        val expectedLeftText = "60%"
        val expectedRightText = "DE REMISE\nIMMÉDIATE"
        // When
        val uiBenefit = reduction.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_int_amount_immediate_reduction_mapped_for_ui() {
        // Given
        val reduction = data.domain.immediateReduction.copy(type = BenefitType.AMOUNT,
                                                            value = 2.0)
        val expectedLeftText = "2 €"
        val expectedRightText = "DE REMISE\nIMMÉDIATE"
        // When
        val uiBenefit = reduction.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_double_amount_immediate_reduction_mapped_for_ui() {
        // Given
        val reduction = data.domain.immediateReduction.copy(type = BenefitType.AMOUNT,
                                                            value = 2.3)
        val expectedLeftText = "2,30 €"
        val expectedRightText = "DE REMISE\nIMMÉDIATE"
        // When
        val uiBenefit = reduction.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_percentage_loyalty_card_benefit_mapped_for_ui() {
        // Given
        val benefit = data.domain.loyaltyCardBenefit.copy(type = BenefitType.PERCENTAGE,
                                                          value = 60.0,
                                                          amount = 2.0)
        val expectedLeftText = "60%"
        val expectedRightText = "EN AVANTAGE CARTE"
        // When
        val uiBenefit = benefit.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_int_amount_loyalty_card_benefit_mapped_for_ui() {
        // Given
        val benefit = data.domain.loyaltyCardBenefit.copy(type = BenefitType.AMOUNT,
                                                          value = 2.0,
                                                          amount = 2.0)
        val expectedLeftText = "2 €"
        val expectedRightText = "EN AVANTAGE CARTE"
        // When
        val uiBenefit = benefit.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_double_amount_loyalty_card_benefit_mapped_for_ui() {
        // Given
        val benefit = data.domain.loyaltyCardBenefit.copy(type = BenefitType.AMOUNT,
                                                          value = 2.3,
                                                          amount = 2.3)
        val expectedLeftText = "2,30 €"
        val expectedRightText = "EN AVANTAGE CARTE"
        // When
        val uiBenefit = benefit.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_less_than_2_euros_loyalty_card_benefit_mapped_for_ui() {
        // Given
        val benefit = data.domain.loyaltyCardBenefit.copy(type = BenefitType.AMOUNT,
                                                          value = 1.2,
                                                          amount = 1.2)
        val expectedLeftText = "1,20 €"
        val expectedRightText = "EN AVANTAGE CARTE"
        // When
        val uiBenefit = benefit.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_percentage_bundle_discount_mapped_for_ui() {
        // Given
        val benefit = data.domain.bundleDiscount.copy(type = BundleDiscount.Type.PERCENTAGE,
                                                      value = 60.0,
                                                      bundleSize = 3)
        val expectedLeftText = "-60%"
        val expectedRightText = "SUR LE\n3ÈME"
        // When
        val uiBenefit = benefit.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_amount_bundle_discount_mapped_for_ui() {
        // Given
        val benefit = data.domain.bundleDiscount.copy(type = BundleDiscount.Type.AMOUNT,
                                                      value = 2.3,
                                                      bundleSize = 3)
        val expectedLeftText = "-2,30 €"
        val expectedRightText = "SUR LE\n3ÈME"
        // When
        val uiBenefit = benefit.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_unit_bundle_discount_with_one_free_mapped_for_ui() {
        // Given
        val benefit = data.domain.bundleDiscount.copy(type = BundleDiscount.Type.UNIT,
                                                      value = 1.0,
                                                      bundleSize = 5)
        val expectedLeftText = "4+1"
        val expectedRightText = "OFFERT"
        // When
        val uiBenefit = benefit.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_unit_bundle_discount_with_many_free_mapped_for_ui() {
        // Given
        val benefit = data.domain.bundleDiscount.copy(type = BundleDiscount.Type.UNIT,
                                                      value = 2.0,
                                                      bundleSize = 5)
        val expectedLeftText = "3+2"
        val expectedRightText = "OFFERTS"
        // When
        val uiBenefit = benefit.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_propectus_benefit_mapped_for_ui() {
        // Given
        val benefit = data.domain.prospectusBenefit
        val expectedLeftText = "VU"
        val expectedRightText = "EN\nPROSPECTUS"
        // When
        val uiBenefit = benefit.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString()).isEqualTo(expectedRightText)
    }
}
