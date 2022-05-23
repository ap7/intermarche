package com.intermarche.moninter.ui.product

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import java.util.Locale
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class ProductLegalMentionTest {
    @Mock
    private lateinit var androidResources: AndroidResources

    @Mock
    private lateinit var mockPreferences: SharedPreferences

    @Before
    fun setup() {
        FeatureFlippingLocal.init(mockPreferences)
    }

    @Test
    fun should_origin_be_upper_casr() {
        // GIVEN
        val product = Data().domain.product.copy(productOrigin = "afrique du sud")
        // when
        val cellModel = product.toCellModel(
            item = null,
            resources = androidResources,
            locale = Locale.getDefault()
        )
        Truth.assertThat(cellModel.productOrigin).isEqualTo("AFRIQUE DU SUD")
    }

    @Test
    fun should_origin_be_empty_when_is_() {
        // GIVEN
        val product = Data().domain.product.copy(productOrigin = "-")
        // when
        val cellModel = product.toCellModel(
            item = null,
            resources = androidResources,
            locale = Locale.getDefault()
        )
        Truth.assertThat(cellModel.productOrigin.isBlank()).isTrue()
    }
}
