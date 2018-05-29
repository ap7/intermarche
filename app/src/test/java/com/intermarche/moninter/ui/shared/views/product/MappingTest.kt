package com.intermarche.moninter.ui.shared.views.product

import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.product.BenefitType
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.product.ProspectusBenefit
import com.intermarche.moninter.system.AndroidResources
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class MappingTest {

    private lateinit var resources: AndroidResources
    private lateinit var locale: Locale

    @Before
    fun before() {
        locale = Locale.FRANCE
        resources = AndroidResources(RuntimeEnvironment.application)
    }

    @Test
    fun should_map_immediate_reduction_with_percentage_to_description() {
        // Given
        val discount = ImmediateReduction(BenefitType.PERCENTAGE, 50.0, 2.0, 3,
                                          ZonedDateTime.of(2017, 5, 12, 8, 7, 37, 0, ZoneId.of("+01:00")))
        val expected = "Soit 2,00 € de remise immédiate jusqu'au 12/05/2017. Le prix affiché tient compte de la réduction."
        // When
        val description = discount.toDescription(locale, resources)
        // Then
        Truth.assertThat(description).isEqualTo(expected)
    }

    @Test
    fun should_map_immediate_reduction_with_amount_to_description() {
        // Given
        val discount = ImmediateReduction(BenefitType.AMOUNT, 2.0, 2.0, 3,
                                          ZonedDateTime.of(2017, 5, 12, 8, 7, 37, 0, ZoneId.of("+01:00")))
        val expected = "Pour l'achat de ce produit jusqu'au 12/05/2017. Le prix affiché tient compte de la réduction."
        // When
        val description = discount.toDescription(locale, resources)
        // Then
        Truth.assertThat(description).isEqualTo(expected)
    }

    @Test
    fun should_map_loyalty_card_benefit_with_percentage_to_description() {
        // Given
        val discount = LoyaltyCardBenefit(BenefitType.PERCENTAGE, 50.0, 2.20, 3,
                                          ZonedDateTime.of(2017, 5, 12, 8, 7, 37, 0, ZoneId.of("+01:00")))
        val expected = "Soit 2,20 € en avantage carte pour une commande récupérée avant le 12/05/2017."
        // When
        val description = discount.toDescription(locale, resources)
        // Then
        Truth.assertThat(description).isEqualTo(expected)
    }

    @Test
    fun should_map_loyalty_card_benefit_with_amount_to_description() {
        // Given
        val discount = LoyaltyCardBenefit(BenefitType.AMOUNT, 2.0, 2.20, 3,
                                          ZonedDateTime.of(2017, 5, 12, 8, 7, 37, 0, ZoneId.of("+01:00")))
        val expected = "Soit 2,20 € en avantage carte pour une commande récupérée avant le 12/05/2017."
        // When
        val description = discount.toDescription(locale, resources)
        // Then
        Truth.assertThat(description).isEqualTo(expected)
    }

    @Test
    fun should_map_bundle_discount_with_percentage_to_description() {
        // Given
        val discount = BundleDiscount(BundleDiscount.Type.PERCENTAGE, 50.0, 2.20, 3,
                                      3, ZonedDateTime.of(2017, 5, 12, 8, 7, 37, 0, ZoneId.of("+01:00")))
        val expected = "Soit 2,20 € de remise pour l'achat de 3 produits jusqu'au 12/05/2017."
        // When
        val description = discount.toDescription(locale, resources)
        // Then
        Truth.assertThat(description).isEqualTo(expected)
    }

    @Test
    fun should_map_bundle_discount_with_amount_to_description() {
        // Given
        val discount = BundleDiscount(BundleDiscount.Type.AMOUNT, 2.20, 2.20, 3, 3,
                                      ZonedDateTime.of(2017, 5, 12, 8, 7, 37, 0, ZoneId.of("+01:00")))
        val expected = "Pour l'achat de 3 produits jusqu'au 12/05/2017."
        // When
        val description = discount.toDescription(locale, resources)
        // Then
        Truth.assertThat(description).isEqualTo(expected)
    }

    @Test
    fun should_map_bundle_discount_with_unit_to_description() {
        // Given
        val discount = BundleDiscount(BundleDiscount.Type.UNIT, 1.00, 2.20, 3, 3,
                                      ZonedDateTime.of(2017, 5, 12, 8, 7, 37, 0, ZoneId.of("+01:00")))
        val expected = "Soit 2,20 € de remise pour l'achat de 3 produits jusqu'au 12/05/2017."
        // When
        val description = discount.toDescription(locale, resources)
        // Then
        Truth.assertThat(description).isEqualTo(expected)
    }

    @Test
    fun should_map_prospectus_benefit_to_description() {
        // Given
        val discount = ProspectusBenefit(4, ZonedDateTime.of(2017, 5, 12, 8, 7, 37, 0, ZoneId.of("+01:00")))
        val expected = "Offre valable jusqu'au 12/05/2017."
        // When
        val description = discount.toDescription(locale, resources)
        // Then
        Truth.assertThat(description).isEqualTo(expected)
    }
}