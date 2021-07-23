package com.intermarche.moninter.ui.shared.dialog

import android.content.res.Resources
import android.os.Build
import android.util.SparseArray
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.ui.shared.views.benefit.Data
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
class BenefitQuantityContentTest {

    private lateinit var locale: Locale
    private lateinit var resources: Resources
    private lateinit var currency: Currency
    private lateinit var data: Data
    private lateinit var emptySparseArray: SparseArray<QuantityContent.Item.Benefit>

    @Before
    fun before() {
        locale = Locale.FRANCE
        resources = RuntimeEnvironment.application.resources
        currency = Currency.getInstance("EUR")
        data = Data()
        emptySparseArray = SparseArray()
    }

    private fun createBenefitLabelList(benefit: Benefit?) = createBenefitLabelList(benefit = benefit,
                                                                                   locale = locale,
                                                                                   resources = resources,
                                                                                   currency = currency)

    @Test
    fun should_have_no_benefit_labels() {
        Truth.assertThat(createBenefitLabelList(null).size()).isEqualTo(0)
        Truth.assertThat(createBenefitLabelList(data.domain.immediateReduction).size()).isEqualTo(0)
        Truth.assertThat(createBenefitLabelList(data.domain.loyaltyCardBenefit).size()).isEqualTo(0)
    }

    @Test
    fun should_have_bundle_discount_labels() {
        // Given
        val expected = SparseArray<QuantityContent.Item.Benefit>()
        expected.put(3, QuantityContent.Item.Benefit("2,50 €\nDE REMISE"))
        expected.put(6, QuantityContent.Item.Benefit("5 €\nDE REMISE"))
        expected.put(9, QuantityContent.Item.Benefit("7,50 €\nDE REMISE"))
        expected.put(12, QuantityContent.Item.Benefit("10 €\nDE REMISE"))
        expected.put(15, QuantityContent.Item.Benefit("12,50 €\nDE REMISE"))
        val benefit = data.domain.bundleDiscount.copy(amount = 2.5,
                                                      bundleSize = 3,
                                                      maxAllowedCount = 5)
        // When
        val list = createBenefitLabelList(benefit)
        // Then
        Truth.assertThat(list.size()).isEqualTo(expected.size())
        (0 until list.size()).forEach { index ->
            Truth.assertThat(list.get(list.keyAt(index)).text.toString()).isEqualTo(expected.get(expected.keyAt(index)).text)
        }
    }

}

