package com.intermarche.moninter.ui.shared.views.benefit

import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.product.BenefitType
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.system.AndroidResources
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.threeten.bp.ZonedDateTime
import java.util.Currency
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class MappingTest {

    private lateinit var resources: AndroidResources
    private lateinit var locale: Locale
    private lateinit var currency: Currency

    @Before
    fun before() {
        resources = AndroidResources(RuntimeEnvironment.application)
        locale = Locale.FRANCE
        currency = Currency.getInstance("EUR")
    }

    @Test
    fun should_percentage_immediate_reduction_mapped_for_ui() {
        // Given
        val reduction = ImmediateReduction(type = BenefitType.PERCENTAGE,
                                           value = 60.0,
                                           amount = 6.0,
                                           expirationDate = ZonedDateTime.now(),
                                           maxAllowedCount = 3)
        val expectedLeftText = "60%"
        val expectedRightText = "de remise\nimmédiate"
        // When
        val uiBenefit = reduction.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString().toLowerCase()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_int_amount_immediate_reduction_mapped_for_ui() {
        // Given
        val reduction = ImmediateReduction(type = BenefitType.AMOUNT,
                                           value = 2.0,
                                           amount = 2.0,
                                           expirationDate = ZonedDateTime.now(),
                                           maxAllowedCount = 3)
        val expectedLeftText = "2 €"
        val expectedRightText = "de remise\nimmédiate"
        // When
        val uiBenefit = reduction.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString().toLowerCase()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_double_amount_immediate_reduction_mapped_for_ui() {
        // Given
        val reduction = ImmediateReduction(type = BenefitType.AMOUNT,
                                           value = 2.3,
                                           amount = 2.3,
                                           expirationDate = ZonedDateTime.now(),
                                           maxAllowedCount = 3)
        val expectedLeftText = "2,30 €"
        val expectedRightText = "de remise\nimmédiate"
        // When
        val uiBenefit = reduction.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString().toLowerCase()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_percentage_loyalty_card_benefit_mapped_for_ui() {
        // Given
        val benefit = LoyaltyCardBenefit(type = BenefitType.PERCENTAGE,
                                         value = 60.0,
                                         amount = 6.0,
                                         expirationDate = ZonedDateTime.now(),
                                         maxAllowedCount = 3)
        val expectedLeftText = "60%"
        val expectedRightText = "cumulés sur\nvotre carte"
        // When
        val uiBenefit = benefit.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString().toLowerCase()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_int_amount_loyalty_card_benefit_mapped_for_ui() {
        // Given
        val benefit = LoyaltyCardBenefit(type = BenefitType.AMOUNT,
                                         value = 2.0,
                                         amount = 2.0,
                                         expirationDate = ZonedDateTime.now(),
                                         maxAllowedCount = 3)
        val expectedLeftText = "2 €"
        val expectedRightText = "cumulés sur\nvotre carte"
        // When
        val uiBenefit = benefit.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString().toLowerCase()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_double_amount_loyalty_card_benefit_mapped_for_ui() {
        // Given
        val benefit = LoyaltyCardBenefit(type = BenefitType.AMOUNT,
                                         value = 2.3,
                                         amount = 2.3,
                                         expirationDate = ZonedDateTime.now(),
                                         maxAllowedCount = 3)
        val expectedLeftText = "2,30 €"
        val expectedRightText = "cumulés sur\nvotre carte"
        // When
        val uiBenefit = benefit.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString().toLowerCase()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_less_than_2_euros_loyalty_card_benefit_mapped_for_ui() {
        // Given
        val benefit = LoyaltyCardBenefit(type = BenefitType.AMOUNT,
                                         value = 1.2,
                                         amount = 1.2,
                                         expirationDate = ZonedDateTime.now(),
                                         maxAllowedCount = 3)
        val expectedLeftText = "1,20 €"
        val expectedRightText = "cumulé sur\nvotre carte"
        // When
        val uiBenefit = benefit.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString().toLowerCase()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_percentage_bundle_discount_mapped_for_ui() {
        // Given
        val benefit = BundleDiscount(type = BundleDiscount.Type.PERCENTAGE,
                                     value = 60.0,
                                     amount = 6.0,
                                     bundleSize = 3,
                                     expirationDate = ZonedDateTime.now(),
                                     maxAllowedCount = 3)
        val expectedLeftText = "-60%"
        val expectedRightText = "sur le\n3ème"
        // When
        val uiBenefit = benefit.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString().toLowerCase()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_amount_bundle_discount_mapped_for_ui() {
        // Given
        val benefit = BundleDiscount(type = BundleDiscount.Type.AMOUNT,
                                     value = 2.3,
                                     amount = 2.3,
                                     bundleSize = 3,
                                     expirationDate = ZonedDateTime.now(),
                                     maxAllowedCount = 3)
        val expectedLeftText = "-2,30 €"
        val expectedRightText = "sur le\n3ème"
        // When
        val uiBenefit = benefit.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString().toLowerCase()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_unit_bundle_discount_with_one_free_mapped_for_ui() {
        // Given
        val benefit = BundleDiscount(type = BundleDiscount.Type.UNIT,
                                     value = 1.0,
                                     amount = 2.3,
                                     bundleSize = 5,
                                     expirationDate = ZonedDateTime.now(),
                                     maxAllowedCount = 3)
        val expectedLeftText = "4+1"
        val expectedRightText = "gratuit"
        // When
        val uiBenefit = benefit.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString().toLowerCase()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_unit_bundle_discount_with_many_free_mapped_for_ui() {
        // Given
        val benefit = BundleDiscount(type = BundleDiscount.Type.UNIT,
                                     value = 2.0,
                                     amount = 2.3,
                                     bundleSize = 5,
                                     expirationDate = ZonedDateTime.now(),
                                     maxAllowedCount = 3)
        val expectedLeftText = "3+2"
        val expectedRightText = "gratuits"
        // When
        val uiBenefit = benefit.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString().toLowerCase()).isEqualTo(expectedRightText)
    }
}
