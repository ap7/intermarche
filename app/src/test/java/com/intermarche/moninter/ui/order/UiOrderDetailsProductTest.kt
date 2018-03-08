package com.intermarche.moninter.ui.order

import android.graphics.Typeface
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
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Currency
import java.util.Locale
import com.intermarche.moninter.ui.product.Data as ProductData

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class UiOrderDetailsProductTest {

    private val data = Data()
    private val productData = ProductData()
    private val resources = AndroidResources(RuntimeEnvironment.application)
    private val currency = Currency.getInstance("EUR")

    private val orderProductItem = data.domain.orderProductItem.copy(product = productData.domain.product)

    @Test
    fun should_format_product_description() {
        //given
        val item = orderProductItem.copy(brand = "labeyrie", label = "Saumon fumé BIO")
        //when
        val decorateLabel = item.decorateLabel
        //then
        Truth.assertThat(decorateLabel.toString()).isEqualTo("labeyrie - Saumon fumé BIO")
    }

    @Test
    fun should_apply_bold_to_brand_product_description() {
        //given
        val item = orderProductItem.copy(brand = "labeyrie", label = "Saumon fumé BIO")
        val brandLastCharIndex = "labeyrie -".length
        //when
        val decorateLabel = item.decorateLabel
        //then
        val styleSpan = (decorateLabel as Spannable).getSpans(0, brandLastCharIndex, StyleSpan::class.java)
        Truth.assertThat((styleSpan[0].style)).isEqualTo(Typeface.BOLD)
        Truth.assertThat((styleSpan.size)).isEqualTo(1)
    }

    @Test
    fun should_not_apply_bold_to_label_in_product_description() {
        //given
        val item = orderProductItem.copy(brand = "labeyrie", label = "Saumon fumé BIO")
        val labelFirstCharIndex = "labeyrie - ".length
        //when
        val decorateLabel = item.decorateLabel
        //then
        val styleSpan = (decorateLabel as Spannable).getSpans(labelFirstCharIndex, decorateLabel.length, StyleSpan::class.java)
        Truth.assertThat((styleSpan.size)).isEqualTo(0)
    }

    @Test
    fun should_not_apply_bold_to_label_in_product_description_when_no_brand() {
        //given
        val item = orderProductItem.copy(brand = null, label = "Saumon fumé BIO")
        //when
        val decorateLabel = item.decorateLabel
        //then
        Truth.assertThat(decorateLabel is Spannable).isFalse()
    }

    @Test
    fun should_format_quantity_label_for_pu() {
        //given
        val item = orderProductItem.copy(product = productData.domain.product.copy(type = Product.ProductType.PU),
                                         quantityIncrementCount = 5)
        //then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_label_for_puv() {
        //given
        val item = orderProductItem.copy(product = productData.domain.product.copy(type = Product.ProductType.PUV),
                                         quantityIncrementCount = 5)
        //then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_label_for_pup() {
        //given
        val item = orderProductItem.copy(product = productData.domain.product.copy(type = Product.ProductType.PUP),
                                         quantityIncrementCount = 5)
        //then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_label_for_ppv() {
        //given
        val item = orderProductItem.copy(product = productData.domain.product.copy(type = Product.ProductType.PPV),
                                         quantityIncrementCount = 5)
        //then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_label_pvi_when_quantity_greater_than_ratio() {
        //given
        val item = orderProductItem.copy(product = productData.domain.product.copy(type = Product.ProductType.PVI,
                                                                                   firstQuantityIncrement = 500,
                                                                                   quantityIncrement = 250,
                                                                                   unitRatio = 1000),
                                         quantityIncrementCount = 5)
        //then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("1,5kg")
    }

    @Test
    fun should_format_quantity_label_pvi_when_quantity_less_than_ratio() {
        //given
        val item = orderProductItem.copy(product = productData.domain.product.copy(type = Product.ProductType.PVI,
                                                                                   firstQuantityIncrement = 500,
                                                                                   quantityIncrement = 250,
                                                                                   unitRatio = 1000),
                                         quantityIncrementCount = 1)
        //then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("500g")
    }

    @Test
    fun should_format_quantity_label_pvi_when_quantity_equals_ratio() {
        //given
        val item = orderProductItem.copy(product = productData.domain.product.copy(type = Product.ProductType.PVI,
                                                                                   firstQuantityIncrement = 500,
                                                                                   quantityIncrement = 250,
                                                                                   unitRatio = 1000),
                                         quantityIncrementCount = 3)
        //then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("1kg")
    }

    @Test
    fun should_not_format_quantity_when_product_is_null() {
        //given
        val item = orderProductItem.copy(product = null, quantityIncrementCount = 45)
        //then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("45")
    }

    @Test
    fun should_format_price() {
        //given
        val item = orderProductItem.copy(product = productData.domain.product.copy(initialPrice = 35.30, benefits = emptyList()),
                                         quantityIncrementCount = 2)
        //when
        val decoratePrice = item.decorateTotalPrice(resources, Locale.FRANCE, currency)
        //then
        Truth.assertThat(decoratePrice.toString()).isEqualTo("70,60 €")
    }

    @Test
    fun should_apply_size_span_to_integer_portion_of_price() {
        //given
        val item = orderProductItem.copy(product = productData.domain.product.copy(initialPrice = 35.30))
        val decimalSeparatorIndex = 2
        //when
        val decoratePrice = item.decorateTotalPrice(resources, Locale.FRANCE, currency)
        //then
        val styleSpan = decoratePrice.getSpans(0, decimalSeparatorIndex - 1, RelativeSizeSpan::class.java)
        Truth.assertThat((styleSpan[0].sizeChange)).isEqualTo(1.55f)
    }

    @Test
    fun should_not_apply_size_span_to_fraction_portion_of_price() {
        //given
        val item = orderProductItem.copy(product = productData.domain.product.copy(initialPrice = 35.30),
                                         quantityIncrementCount = 1)
        val decimalSeparatorIndex = 2
        //when
        val decoratePrice = item.decorateTotalPrice(resources, Locale.FRANCE, currency)
        //then
        val styleSpan = decoratePrice.getSpans(decimalSeparatorIndex, decoratePrice.length, RelativeSizeSpan::class.java)
        Truth.assertThat((styleSpan.size)).isEqualTo(0)
    }

    @Test
    fun should_apply_color_span_to_price_when_it_is_discount() {
        //given
        val item = orderProductItem.copy(product = productData.domain.product.copy(benefits = listOf(mock())))
        //when
        val decoratePrice = item.decorateTotalPrice(resources, Locale.FRANCE, currency)
        //then
        val styleSpan = decoratePrice.getSpans(0, decoratePrice.length, ForegroundColorSpan::class.java)
        Truth.assertThat((styleSpan[0].foregroundColor)).isEqualTo(resources.getColor(R.color.intermarche_red))
    }

    @Test
    fun should_not_apply_color_span_to_price_when_no_benefits() {
        //given
        val item = orderProductItem.copy(product = productData.domain.product.copy(benefits = emptyList()))
        //when
        val decoratePrice = item.decorateTotalPrice(resources, Locale.FRANCE, currency)
        //then
        val styleSpan = decoratePrice.getSpans(0, decoratePrice.length, ForegroundColorSpan::class.java)
        Truth.assertThat((styleSpan.size)).isEqualTo(0)
    }

    @Test
    fun should_not_apply_color_span_to_price_when_no_product_is_null() {
        //given
        val item = orderProductItem.copy(product = null)
        //when
        val decoratePrice = item.decorateTotalPrice(resources, Locale.FRANCE, currency)
        //then
        val styleSpan = decoratePrice.getSpans(0, decoratePrice.length, ForegroundColorSpan::class.java)
        Truth.assertThat((styleSpan.size)).isEqualTo(0)
    }

    @Test
    fun should_compute_initial_price_if_discount_present() {
        //given
        val discount = mock<Discount>()
        given(discount.isDiscount).willAnswer { true }
        given(discount.unitAmount).willAnswer { 2.0 }
        val item = orderProductItem.copy(product = productData.domain.product.copy(benefits = listOf(discount), initialPrice = 37.00),
                                         quantityIncrementCount = 2)
        val expected = "74,00 €"
        //when
        val totalPriceBeforeDiscount = item.decoratePriceBeforeDiscount(Locale.FRANCE, currency)
        //then
        Truth.assertThat(totalPriceBeforeDiscount.toString()).isEqualTo(expected)
    }

    @Test
    fun should_apply_strikethrough_to_initial_price_if_discount_present() {
        //given
        val discount = mock<Discount>()
        given(discount.isDiscount).willAnswer { true }
        given(discount.unitAmount).willAnswer { 2.0 }
        val item = orderProductItem.copy(product = productData.domain.product.copy(benefits = listOf(discount)))
        //when
        val decorateTotalPrice = item.decoratePriceBeforeDiscount(Locale.FRANCE, currency)
        //then
        val styleSpan = decorateTotalPrice!!.getSpans(0, decorateTotalPrice.length, StrikethroughSpan::class.java)
        Truth.assertThat((styleSpan[0] is StrikethroughSpan)).isTrue()
    }

    @Test
    fun should_return_null_for_total_price_before_discount_when_none() {
        //given
        val item = orderProductItem.copy(product = productData.domain.product.copy(benefits = emptyList()))
        //when
        val decorateTotalPrice = item.decoratePriceBeforeDiscount(Locale.FRANCE, currency)
        //then
        Truth.assertThat(decorateTotalPrice).isNull()
    }

    @Test
    fun should_return_null_for_total_price_before_discount_when_product_null() {
        //given
        val item = orderProductItem.copy(product = null)
        //when
        val decorateTotalPrice = item.decoratePriceBeforeDiscount(Locale.FRANCE, currency)
        //then
        Truth.assertThat(decorateTotalPrice).isNull()
    }

}