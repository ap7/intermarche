package com.intermarche.moninter.ui.shared.views.benefit

import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.product.ImmediateReduction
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
        val reduction = ImmediateReduction(type = ImmediateReduction.Type.PERCENTAGE,
                                           value = 60.0,
                                           initialPrice = 10.0,
                                           discount = 6.0,
                                           expirationDate = ZonedDateTime.now())
        val expectedLeftText = "60%"
        val expectedRightText = "de remise\nimmédiate"
        // When
        val uiBenefit = reduction.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit!!.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString().toLowerCase()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_int_amount_immediate_reduction_mapped_for_ui() {
        // Given
        val reduction = ImmediateReduction(type = ImmediateReduction.Type.AMOUNT,
                                           value = 2.0,
                                           initialPrice = 10.0,
                                           discount = 2.0,
                                           expirationDate = ZonedDateTime.now())
        val expectedLeftText = "2 €"
        val expectedRightText = "de remise\nimmédiate"
        // When
        val uiBenefit = reduction.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit!!.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString().toLowerCase()).isEqualTo(expectedRightText)
    }

    @Test
    fun should_double_amount_immediate_reduction_mapped_for_ui() {
        // Given
        val reduction = ImmediateReduction(type = ImmediateReduction.Type.AMOUNT,
                                           value = 2.3,
                                           initialPrice = 10.0,
                                           discount = 2.3,
                                           expirationDate = ZonedDateTime.now())
        val expectedLeftText = "2,30 €"
        val expectedRightText = "de remise\nimmédiate"
        // When
        val uiBenefit = reduction.toUiBenefit(resources, locale, currency)
        // Then
        Truth.assertThat(uiBenefit!!.leftText.toString()).isEqualTo(expectedLeftText)
        Truth.assertThat(uiBenefit.rightText.toString().toLowerCase()).isEqualTo(expectedRightText)
    }
}
