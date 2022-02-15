package com.intermarche.moninter.core

import android.content.SharedPreferences
import android.graphics.Typeface
import android.os.Build
import android.text.Spannable
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StrikethroughSpan
import android.text.style.StyleSpan
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.product.Discount
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.SimilarOffer
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.product.Data as ProductData
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import java.util.Currency
import java.util.Locale
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ProductExtensionsTest {

    private val resources = AndroidResources(RuntimeEnvironment.application)

    private val productData = ProductData()

    private val defaultProduct = productData.domain.product

    private val currency = Currency.getInstance("EUR")
    private val mockPreferences = mock<SharedPreferences>()

    @Before
    fun setup() {
        FeatureFlippingLocal.init(mockPreferences)
    }

    @Test
    fun should_format_product_description() {
        // given
        val product = defaultProduct.copy(brand = "labeyrie", label = "Saumon fumé BIO")
        // when
        val decorateLabel = product.decorateLabel
        // then
        Truth.assertThat(decorateLabel.toString()).isEqualTo("labeyrie - Saumon fumé BIO")
    }

    @Test
    fun should_apply_bold_to_brand_product_description() {
        // given
        val product = defaultProduct.copy(brand = "labeyrie", label = "Saumon fumé BIO")
        val brandLastCharIndex = "labeyrie -".length
        // when
        val decorateLabel = product.decorateLabel
        // then
        val styleSpan =
            (decorateLabel as Spannable).getSpans(0, brandLastCharIndex, StyleSpan::class.java)
        Truth.assertThat((styleSpan[0].style)).isEqualTo(Typeface.BOLD)
        Truth.assertThat((styleSpan.size)).isEqualTo(1)
    }

    @Test
    fun should_not_apply_bold_to_label_in_product_description() {
        // given
        val product = defaultProduct.copy(brand = "labeyrie", label = "Saumon fumé BIO")
        val labelFirstCharIndex = "labeyrie - ".length
        // when
        val decorateLabel = product.decorateLabel
        // then
        val styleSpan = (decorateLabel as Spannable).getSpans(
            labelFirstCharIndex,
            decorateLabel.length,
            StyleSpan::class.java
        )
        Truth.assertThat((styleSpan.size)).isEqualTo(0)
    }

    @Test
    fun should_not_apply_bold_to_label_in_product_description_when_no_brand() {
        // given
        val product = defaultProduct.copy(brand = null, label = "Saumon fumé BIO")
        // when
        val decorateLabel = product.decorateLabel
        // then
        Truth.assertThat(decorateLabel is Spannable).isFalse()
    }

    @Test
    fun should_format_price() {
        // given
        val product = defaultProduct.copy(initialPrice = 35.29)
        // when
        val decoratePrice = product.decoratePrice(resources, Locale.FRANCE)
        // then
        Truth.assertThat(decoratePrice.toString()).isEqualTo("35,29 €")
    }

    @Test
    fun should_apply_size_span_to_integer_portion_of_price() {
        // given
        val product = defaultProduct.copy(initialPrice = 35.29)
        val decimalSeparatorIndex = 2
        // when
        val decoratePrice = product.decoratePrice(resources, Locale.FRANCE)
        // then
        val styleSpan =
            decoratePrice.getSpans(0, decimalSeparatorIndex - 1, RelativeSizeSpan::class.java)
        Truth.assertThat((styleSpan[0].sizeChange)).isEqualTo(1f)
    }

    @Test
    fun should_not_apply_size_span_to_fraction_portion_of_price() {
        // given
        val product = defaultProduct.copy(initialPrice = 35.29)
        val decimalSeparatorIndex = 2
        // when
        val decoratePrice = product.decoratePrice(resources, Locale.FRANCE)
        // then
        val styleSpan = decoratePrice.getSpans(
            decimalSeparatorIndex,
            decoratePrice.length,
            RelativeSizeSpan::class.java
        )
        Truth.assertThat((styleSpan.size)).isEqualTo(0)
    }

    @Test
    fun should_apply_color_span_to_price_when_it_is_discount() {
        // given
        val product = defaultProduct.copy(initialPrice = 35.29, benefits = listOf(mock()))
        // when
        val decoratePrice = product.decoratePrice(resources, Locale.FRANCE)
        // then
        val styleSpan =
            decoratePrice.getSpans(0, decoratePrice.length, ForegroundColorSpan::class.java)
        Truth.assertThat((styleSpan[0].foregroundColor))
            .isEqualTo(resources.getColor(R.color.red500))
    }

    @Test
    fun should_not_apply_color_span_to_price_when_no_benefits() {
        // given
        val product = defaultProduct.copy(initialPrice = 35.29, benefits = emptyList())
        // when
        val decoratePrice = product.decoratePrice(resources, Locale.FRANCE, currency)
        // then
        val styleSpan =
            decoratePrice.getSpans(0, decoratePrice.length, ForegroundColorSpan::class.java)
        Truth.assertThat((styleSpan.size)).isEqualTo(0)
    }

    @Test
    fun should_format_price_label_with_unit_label() {
        // given
        val product = defaultProduct.copy(pricePerUnit = 35.29, priceUnitLabel = "€/Kilo")
        val expected = "35,29 €/Kilo"
        // when
        val priceLabel = product.toPricePerUnitLabel(Locale.FRANCE)
        // then
        Truth.assertThat(priceLabel).isEqualTo(expected)
    }

    @Test
    fun should_format_price_label_with_unit_label_take_similar_offer() {
        // given
        val offer = SimilarOffer(
            bestOffer = false,
            stock = 13,
            amount = 1.3,
            price = 1.4,
            benefits = emptyList(),
            seller = null,
            offerId = "12"
        )
        val product = defaultProduct.copy(
            pricePerUnit = 35.29,
            priceUnitLabel = "€/Kilo",
            marketPlace = productData.domain.marketPlace.copy(
                offers = listOf(offer)
            )
        )
        val expected = "1,40 €/Kilo"
        // when
        val priceLabel = product.toPricePerUnitLabel(Locale.FRANCE, offer)
        // then
        Truth.assertThat(priceLabel).isEqualTo(expected)
    }

    @Test
    fun should_volume_label_be_null_when_volume_0() {
        // given
        val product = defaultProduct.copy(volume = 0, type = Product.ProductType.PUP)
        // when
        val volumeLabel = product.toVolumeLabel(Locale.FRANCE)
        // then
        Truth.assertThat(volumeLabel).isNull()
    }

    @Test
    fun should_volume_label_be_null_when_pu_type() {
        // given
        val product = defaultProduct.copy(volume = 500, type = Product.ProductType.PU)
        // when
        val volumeLabel = product.toVolumeLabel(Locale.FRANCE)
        // then
        Truth.assertThat(volumeLabel).isNull()
    }

    @Test
    fun should_format_volume_label_pup_when_less_than_1000() {
        // given
        val product = defaultProduct.copy(volume = 500, type = Product.ProductType.PUP)
        val expected = "500g"
        // when
        val volumeLabel = product.toVolumeLabel(Locale.FRANCE)
        // then
        Truth.assertThat(volumeLabel).isEqualTo(expected)
    }

    @Test
    fun should_format_volume_label_pup_when_greater_than_1000() {
        // given
        val product = defaultProduct.copy(volume = 1500, type = Product.ProductType.PUP)
        val expected = "1,5kg"
        // when
        val volumeLabel = product.toVolumeLabel(Locale.FRANCE)
        // then
        Truth.assertThat(volumeLabel).isEqualTo(expected)
    }

    @Test
    fun should_format_volume_label_pvi_when_less_than_1000() {
        // given
        val product = defaultProduct.copy(volume = 500, type = Product.ProductType.PVI)
        val expected = "500g"
        // when
        val volumeLabel = product.toVolumeLabel(Locale.FRANCE)
        // then
        Truth.assertThat(volumeLabel).isEqualTo(expected)
    }

    @Test
    fun should_format_volume_label_pvi_when_greater_than_1000() {
        // given
        val product = defaultProduct.copy(volume = 1500, type = Product.ProductType.PVI)
        val expected = "1,5kg"
        // when
        val volumeLabel = product.toVolumeLabel(Locale.FRANCE)
        // then
        Truth.assertThat(volumeLabel).isEqualTo(expected)
    }

    @Test
    fun should_format_volume_label_ppv_when_less_than_1000() {
        // given
        val product = defaultProduct.copy(volume = 500, type = Product.ProductType.PPV)
        val expected = "500g"
        // when
        val volumeLabel = product.toVolumeLabel(Locale.FRANCE)
        // then
        Truth.assertThat(volumeLabel).isEqualTo(expected)
    }

    @Test
    fun should_format_volume_label_ppv_when_greater_than_1000() {
        // given
        val product = defaultProduct.copy(volume = 1500, type = Product.ProductType.PPV)
        val expected = "1,5kg"
        // when
        val volumeLabel = product.toVolumeLabel(Locale.FRANCE)
        // then
        Truth.assertThat(volumeLabel).isEqualTo(expected)
    }

    @Test
    fun should_format_volume_label_puv_when_less_than_1000() {
        // given
        val product = defaultProduct.copy(volume = 500, type = Product.ProductType.PUV)
        val expected = "500ml"
        // when
        val volumeLabel = product.toVolumeLabel(Locale.FRANCE)
        // then
        Truth.assertThat(volumeLabel).isEqualTo(expected)
    }

    @Test
    fun should_format_volume_label_puv_when_greater_than_1000() {
        // given
        val product = defaultProduct.copy(volume = 1500, type = Product.ProductType.PUV)
        val expected = "1,5l"
        // when
        val volumeLabel = product.toVolumeLabel(Locale.FRANCE)
        // then
        Truth.assertThat(volumeLabel).isEqualTo(expected)
    }

    @Test
    fun should_compute_initial_price_if_discount_present() {
        // given
        val discount = mock<Discount>()
        given(discount.isDiscount).willAnswer { true }
        given(discount.unitAmount).willAnswer { 2.0 }
        val product = defaultProduct.copy(initialPrice = 37.00, benefits = listOf(discount))
        val expected = "74,00 €"
        // when
        val totalPriceBeforeDiscount =
            product.decoratePriceBeforeDiscount(Locale.FRANCE, currency, 2)
        // then
        Truth.assertThat(totalPriceBeforeDiscount.toString()).isEqualTo(expected)
    }

    @Test
    fun should_compute_initial_price_if_discount_not_present_but_has_strikethrough_price() {
        // given
        val product = defaultProduct.copy(
            initialPrice = 37.00,
            benefits = emptyList(),
            strikethroughPrice = 38.00
        )
        val expected = "38,00 €"
        // when
        val totalPriceBeforeDiscount =
            product.decoratePriceBeforeDiscount(Locale.FRANCE, currency, 1)
        // then
        Truth.assertThat(totalPriceBeforeDiscount.toString()).isEqualTo(expected)
    }

    @Test
    fun should_compute_initial_price_if_discount_present_and_product_pvi() {
        // IF pvi has discount the initial price is regular price without discount.
        // given
        val discount = mock<Discount>()
        given(discount.isDiscount).willAnswer { true }
        given(discount.unitAmount).willAnswer { 1.0 }
        val product = defaultProduct.copy(
            firstQuantityIncrement = 600, // First Increment ( 1 Quantity = 600g)
            quantityIncrement = 150, // Increment Then (2 quantity = 750g, 4 quantity = 1050g)
            pricePerUnit = 3.29, // Price for 1 KG
            benefits = listOf(discount),
            volume = 600,
            type = Product.ProductType.PVI
        )
        val expected = "3,45 €" // for 4 quantity = 1050g price = 3.45
        // when
        val totalPriceBeforeDiscount =
            product.decoratePriceBeforeDiscount(Locale.FRANCE, currency, 4)
        // then
        Truth.assertThat(totalPriceBeforeDiscount.toString()).isEqualTo(expected)
    }

    @Test
    fun should_apply_strikethrough_to_initial_price_if_discount_present() {
        // given
        val discount = mock<Discount>()
        given(discount.isDiscount).willAnswer { true }
        given(discount.unitAmount).willAnswer { 2.0 }
        val product = defaultProduct.copy(initialPrice = 35.29, benefits = listOf(discount))
        // when
        val decorateTotalPrice = product.decoratePriceBeforeDiscount(Locale.FRANCE, currency, 23)
        // then
        val styleSpan = decorateTotalPrice!!.getSpans(
            0,
            decorateTotalPrice.length,
            StrikethroughSpan::class.java
        )
        Truth.assertThat(styleSpan[0] is StrikethroughSpan).isTrue()
    }

    @Test
    fun should_return_null_for_total_price_before_discount_when_none() {
        // given
        val product = defaultProduct.copy(initialPrice = 35.29, benefits = emptyList())
        // when
        val decorateTotalPrice = product.decoratePriceBeforeDiscount(Locale.FRANCE, currency, 23)
        // then
        Truth.assertThat(decorateTotalPrice).isNull()
    }

    @Test
    fun should_get_measure_unit_for_pu() {
        // when
        val product = defaultProduct.copy(type = Product.ProductType.PU)
        // then
        Truth.assertThat(product.measureUnit).isNull()
    }

    @Test
    fun should_get_measure_unit_for_pvi() {
        // when
        val product = defaultProduct.copy(type = Product.ProductType.PVI)
        // then
        Truth.assertThat(product.measureUnit).isEqualTo("g")
    }

    @Test
    fun should_get_measure_unit_for_pup() {
        // when
        val product = defaultProduct.copy(type = Product.ProductType.PVI)
        // then
        Truth.assertThat(product.measureUnit).isEqualTo("g")
    }

    @Test
    fun should_get_measure_unit_for_ppv() {
        // when
        val product = defaultProduct.copy(type = Product.ProductType.PVI)
        // then
        Truth.assertThat(product.measureUnit).isEqualTo("g")
    }

    @Test
    fun should_get_measure_unit_for_puv() {
        // when
        val product = defaultProduct.copy(type = Product.ProductType.PUV)
        // then
        Truth.assertThat(product.measureUnit).isEqualTo("ml")
    }
}
