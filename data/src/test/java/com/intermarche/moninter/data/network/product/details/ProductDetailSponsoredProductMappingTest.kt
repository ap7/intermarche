package com.intermarche.moninter.data.network.product.details

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.product.details.SponsoredShop
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.utils.argThat
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers.nullable
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class ProductDetailSponsoredProductMappingTest {
    @Mock
    lateinit var mockExceptionReporter: ExceptionReporter

    @Mock
    lateinit var mockPrefs: SharedPreferences

    @Before
    fun setUp() {
        FeatureFlippingLocal.isTesting = true
        FeatureFlippingLocal.init(mockPrefs)
        ExceptionReporter.defaultReporter = mockExceptionReporter
    }

    @Test
    fun shouldMapSponsoredShopOnProductDetail() {
        // Given
        val productDetailsJson = Data.productDetailsJson.copy(
            sponsoredShop = SponsoredShopJson(label = "Label", shopId = "12345"),
        )
        // When
        val sponsoredShop = productDetailsJson.toDomain(emptyList()).sponsoredShop
        // Then
        val expectedSponsoredShop = SponsoredShop(label = "Label", shopId = "12345")
        Truth.assertThat(sponsoredShop).isEqualTo(expectedSponsoredShop)
    }

    @Test
    fun shouldReportErrorAndMapSponsoredShopToNullOnProductDetail() {
        // Given
        val productDetailsJson = Data.productDetailsJson.copy(
            sponsoredShop = SponsoredShopJson(label = "", shopId = ""),
        )
        // When
        val productDetails = productDetailsJson.toDomain(emptyList())
        // Then
        Truth.assertThat(productDetails.sponsoredShop).isNull()
        verify(mockExceptionReporter).reportException(
            throwable = argThat { it is SponsoredShopMalformedDataException },
            log = nullable(String::class.java),
        )
    }
}
