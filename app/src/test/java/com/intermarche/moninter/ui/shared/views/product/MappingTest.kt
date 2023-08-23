package com.intermarche.moninter.ui.shared.views.product

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.product.BenefitType
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.wording.WordingRepository
import com.intermarche.moninter.tools.wording.WordingService
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class MappingTest {

    private lateinit var locale: Locale

    @Before
    fun before() {
        locale = Locale.FRANCE
        val wordingRepository = mock<WordingRepository>()
        WordingService.init(wordingRepository)
        given(wordingRepository.getStringByName("benefit_immediate_reduction_percentage_description")).willReturn(
            "Soit %1\$s de remise immédiate jusqu'au %2\$s. Le prix affiché tient compte de la réduction.",
        )
        given(wordingRepository.getStringByName("benefit_immediate_reduction_amount_description")).willReturn(
            "Pour l'achat de ce produit jusqu'au %1\$s. Le prix affiché tient compte de la réduction.",
        )
        given(wordingRepository.getStringByName("benefit_loyalty_card_description")).willReturn(
            "Soit %1\$s en avantage carte pour une commande récupérée avant le %2\$s.",
        )
        given(wordingRepository.getStringByName("benefit_bundle_discount_percentage_description")).willReturn(
            "Soit %1\$s de remise pour l'achat de %2\$d produits jusqu'au %3\$s.",
        )
        given(wordingRepository.getStringByName("benefit_bundle_discount_amount_description")).willReturn(
            "Pour l'achat de %1\$d produits jusqu'au %2\$s.",
        )
        given(wordingRepository.getStringByName("benefit_bundle_discount_unit_description")).willReturn(
            "Soit %1\$s de remise pour l'achat de %2\$d produits jusqu'au %3\$s.",
        )
        given(wordingRepository.getStringByName("currently_benefit_description")).willReturn(
            "Offre valable jusqu'au %s.",
        )
    }

    @Test
    fun should_map_immediate_reduction_with_percentage_to_description() {
        // Given
        val discount = ImmediateReduction(
            BenefitType.PERCENTAGE,
            50.0,
            2.0,
            3,
            ZonedDateTime.of(2017, 5, 12, 8, 7, 37, 0, ZoneId.of("+01:00")),
        )
        val expected =
            "Soit 2,00 € de remise immédiate jusqu'au 12/05/2017. Le prix affiché tient compte de la réduction."
        // When
        val description = discount.toDescription(locale)
        // Then
        Truth.assertThat(description).isEqualTo(expected)
    }

    @Test
    fun should_map_immediate_reduction_with_amount_to_description() {
        // Given
        val discount = ImmediateReduction(
            BenefitType.AMOUNT,
            2.0,
            2.0,
            3,
            ZonedDateTime.of(2017, 5, 12, 8, 7, 37, 0, ZoneId.of("+01:00")),
        )
        val expected =
            "Pour l'achat de ce produit jusqu'au 12/05/2017. Le prix affiché tient compte de la réduction."
        // When
        val description = discount.toDescription(locale)
        // Then
        Truth.assertThat(description).isEqualTo(expected)
    }

    @Test
    fun should_map_loyalty_card_benefit_with_percentage_to_description() {
        // Given
        val discount = LoyaltyCardBenefit(
            BenefitType.PERCENTAGE,
            50.0,
            2.20,
            3,
            ZonedDateTime.of(2017, 5, 12, 8, 7, 37, 0, ZoneId.of("+01:00")),
        )
        val expected =
            "Soit 2,20 € en avantage carte pour une commande récupérée avant le 12/05/2017."
        // When
        val description = discount.toDescription(locale)
        // Then
        Truth.assertThat(description).isEqualTo(expected)
    }

    @Test
    fun should_map_loyalty_card_benefit_with_amount_to_description() {
        // Given
        val discount = LoyaltyCardBenefit(
            BenefitType.AMOUNT,
            2.0,
            2.20,
            3,
            ZonedDateTime.of(2017, 5, 12, 8, 7, 37, 0, ZoneId.of("+01:00")),
        )
        val expected =
            "Soit 2,20 € en avantage carte pour une commande récupérée avant le 12/05/2017."
        // When
        val description = discount.toDescription(locale)
        // Then
        Truth.assertThat(description).isEqualTo(expected)
    }

    @Test
    fun should_map_bundle_discount_with_percentage_to_description() {
        // Given
        val discount = BundleDiscount(
            BundleDiscount.Type.PERCENTAGE,
            50.0,
            2.20,
            3,
            3,
            ZonedDateTime.of(2017, 5, 12, 8, 7, 37, 0, ZoneId.of("+01:00")),
        )
        val expected = "Soit 2,20 € de remise pour l'achat de 3 produits jusqu'au 12/05/2017."
        // When
        val description = discount.toDescription(locale)
        // Then
        Truth.assertThat(description).isEqualTo(expected)
    }

    @Test
    fun should_map_bundle_discount_with_amount_to_description() {
        // Given
        val discount = BundleDiscount(
            BundleDiscount.Type.AMOUNT,
            2.20,
            2.20,
            3,
            3,
            ZonedDateTime.of(2017, 5, 12, 8, 7, 37, 0, ZoneId.of("+01:00")),
        )
        val expected = "Pour l'achat de 3 produits jusqu'au 12/05/2017."
        // When
        val description = discount.toDescription(locale)
        // Then
        Truth.assertThat(description).isEqualTo(expected)
    }

    @Test
    fun should_map_bundle_discount_with_unit_to_description() {
        // Given
        val discount = BundleDiscount(
            BundleDiscount.Type.UNIT,
            1.00,
            2.20,
            3,
            3,
            ZonedDateTime.of(2017, 5, 12, 8, 7, 37, 0, ZoneId.of("+01:00")),
        )
        val expected = "Soit 2,20 € de remise pour l'achat de 3 produits jusqu'au 12/05/2017."
        // When
        val description = discount.toDescription(locale)
        // Then
        Truth.assertThat(description).isEqualTo(expected)
    }

    @Test
    fun should_map_prospectus_benefit_to_description() {
        // Given
        val discount =
            CurrentlyBenefit(4, ZonedDateTime.of(2017, 5, 12, 8, 7, 37, 0, ZoneId.of("+01:00")))
        val expected = "Offre valable jusqu'au 12/05/2017."
        // When
        val description = discount.toDescription(locale)
        // Then
        Truth.assertThat(description).isEqualTo(expected)
    }

    @Test
    fun should_orgin_be_uppercase() {
        val orgine = "France"
        Truth.assertThat(orgine.formatOrigin()).isEqualTo("FRANCE")
    }
}
