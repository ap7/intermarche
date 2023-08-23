package com.intermarche.moninter.data.cart

import android.content.SharedPreferences
import com.google.common.truth.Truth.assertThat
import com.google.gson.Gson
import com.intermarche.moninter.data.network.product.Data
import com.intermarche.moninter.domain.product.BenefitType.AMOUNT
import com.intermarche.moninter.domain.product.BenefitType.PERCENTAGE
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.GoodDealBenefit
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.utils.buildGson
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.ZonedDateTime

@RunWith(MockitoJUnitRunner::class)
class ProductToDatabaseEntityConverterTest {
    @Mock
    lateinit var mockPrefs: SharedPreferences

    private val gson: Gson = buildGson()

    private val data = Data().domain
    private lateinit var converter: ProductToDatabaseEntityConverter

    @Before
    fun setup() {
        FeatureFlippingLocal.init(mockPrefs)
        converter = ProductToDatabaseEntityConverter(gson)
    }

    @Test
    fun should_get_what_was_converted_when_unconvert() {
        // Given
        val product = data.puProduct
        val json = converter.toJson(product)

        // When
        val productFromJson = converter.fromJson(json)

        // Then
        assertThat(productFromJson).isEqualTo(product)
    }

    @Test
    fun should_succeed_when_data_is_pvi() {
        // Given
        val product = data.pviProduct
        val json = converter.toJson(product)

        // When
        val productFromJson = converter.fromJson(json)

        // Then
        assertThat(productFromJson).isEqualTo(product)
    }

    @Test
    fun should_succeed_when_data_has_benefits_of_all_kinds_legacy() {
        // Given
        FeatureFlippingLocal.isTesting = true
        val expirationDate = ZonedDateTime.now().withNano(0)
            .withFixedOffsetZone() // To prevent mismatches due to nanoseconds or ZONE ID
        val product = data.puProduct.copy(
            benefits = listOf(
                CurrentlyBenefit(maxAllowedCount = 1, expirationDate = expirationDate),
                CurrentlyBenefit(maxAllowedCount = null, expirationDate = expirationDate),
                LoyaltyCardBenefit(
                    maxAllowedCount = 1,
                    expirationDate = expirationDate,
                    type = AMOUNT,
                    value = 1.0,
                    amount = 5.0,
                ),
                LoyaltyCardBenefit(
                    maxAllowedCount = null,
                    expirationDate = expirationDate,
                    type = AMOUNT,
                    value = 1.0,
                    amount = 5.0,
                ),
                BundleDiscount(
                    type = BundleDiscount.Type.UNIT,
                    value = 5.0,
                    amount = 7.0,
                    bundleSize = 3,
                    maxAllowedCount = 1,
                    expirationDate = expirationDate,
                ),
                BundleDiscount(
                    type = BundleDiscount.Type.UNIT,
                    value = 5.0,
                    amount = 7.0,
                    bundleSize = 3,
                    maxAllowedCount = null,
                    expirationDate = expirationDate,
                ),
                ImmediateReduction(
                    type = PERCENTAGE,
                    value = 3.0,
                    amount = 11.0,
                    maxAllowedCount = 19,
                    expirationDate = expirationDate,
                ),
                ImmediateReduction(
                    type = PERCENTAGE,
                    value = 3.0,
                    amount = 11.0,
                    maxAllowedCount = null,
                    expirationDate = expirationDate,
                ),
            ),
        )
        val json = converter.toJson(product)

        // When
        val productFromJson = converter.fromJson(json)

        // Then
        assertThat(productFromJson).isEqualTo(product)
    }

    @Test
    fun should_succeed_when_data_has_benefits_of_all_kinds() {
        // Given
        FeatureFlippingLocal.isTesting = true
        val expirationDate = ZonedDateTime.now().withNano(0)
            .withFixedOffsetZone() // To prevent mismatches due to nanoseconds or ZONE ID
        val product = data.puProduct.copy(
            benefits = listOf(
                CurrentlyBenefit(maxAllowedCount = 1, expirationDate = expirationDate),
                GoodDealBenefit(maxAllowedCount = null, expirationDate = expirationDate),
                LoyaltyCardBenefit(
                    maxAllowedCount = 1,
                    expirationDate = expirationDate,
                    type = AMOUNT,
                    value = 1.0,
                    amount = 5.0,
                ),
                LoyaltyCardBenefit(
                    maxAllowedCount = null,
                    expirationDate = expirationDate,
                    type = AMOUNT,
                    value = 1.0,
                    amount = 5.0,
                ),
                BundleDiscount(
                    type = BundleDiscount.Type.UNIT,
                    value = 5.0,
                    amount = 7.0,
                    bundleSize = 3,
                    maxAllowedCount = 1,
                    expirationDate = expirationDate,
                ),
                BundleDiscount(
                    type = BundleDiscount.Type.UNIT,
                    value = 5.0,
                    amount = 7.0,
                    bundleSize = 3,
                    maxAllowedCount = null,
                    expirationDate = expirationDate,
                ),
                ImmediateReduction(
                    type = PERCENTAGE,
                    value = 3.0,
                    amount = 11.0,
                    maxAllowedCount = 19,
                    expirationDate = expirationDate,
                ),
                ImmediateReduction(
                    type = PERCENTAGE,
                    value = 3.0,
                    amount = 11.0,
                    maxAllowedCount = null,
                    expirationDate = expirationDate,
                ),
            ),
        )
        val json = converter.toJson(product)

        // When
        val productFromJson = converter.fromJson(json)

        // Then
        assertThat(productFromJson).isEqualTo(product)
    }
}
