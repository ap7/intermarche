package com.intermarche.moninter.ui.order

import android.content.SharedPreferences
import android.os.Build
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.order.itm.decorateTotalPrice
import com.intermarche.moninter.ui.order.itm.getQuantityLabel
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Currency
import java.util.Locale
import com.intermarche.moninter.ui.product.Data as ProductData

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class UiOrderDetailsProductTest {

    private val data = Data()
    private val productData = ProductData()
    private val resources = AndroidResources(RuntimeEnvironment.application)
    private val currency = Currency.getInstance("EUR")

    private val orderProductItem =
        data.domain.orderProductItem.copy(product = productData.domain.product)

    private val mockPreferences = mock<SharedPreferences>()

    @Before
    fun setup() {
        FeatureFlippingLocal.init(mockPreferences)
    }

    @Test
    fun should_format_product_description() {
        // given
        val item = orderProductItem.copy(label = "Saumon fumé BIO")
        // when
        val decorateLabel = item.label
        // then
        Truth.assertThat(decorateLabel.toString()).isEqualTo("Saumon fumé BIO")
    }

    @Test
    fun should_format_quantity_label_for_pu() {
        // given
        val item = orderProductItem.copy(
            product = productData.domain.product.copy(type = Product.ProductType.PU),
            quantityIncrementCount = 5,
        )
        // then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_label_for_puv() {
        // given
        val item = orderProductItem.copy(
            product = productData.domain.product.copy(type = Product.ProductType.PUV),
            quantityIncrementCount = 5,
        )
        // then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_label_for_pup() {
        // given
        val item = orderProductItem.copy(
            product = productData.domain.product.copy(type = Product.ProductType.PUP),
            quantityIncrementCount = 5,
        )
        // then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_label_for_ppv() {
        // given
        val item = orderProductItem.copy(
            product = productData.domain.product.copy(type = Product.ProductType.PPV),
            quantityIncrementCount = 5,
        )
        // then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_label_pvi_when_quantity_greater_than_ratio() {
        // given
        val item = orderProductItem.copy(
            type = Product.ProductType.PVI,
            firstQuantityIncrement = 500,
            quantityIncrement = 250,
            quantityIncrementCount = 5,
        )
        // then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("1,5 kg")
    }

    @Test
    fun should_format_quantity_label_pvi_when_quantity_less_than_ratio() {
        // given
        val item = orderProductItem.copy(
            type = Product.ProductType.PVI,
            firstQuantityIncrement = 500,
            quantityIncrement = 250,
            quantityIncrementCount = 1,
        )
        // then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("500 g")
    }

    @Test
    fun should_format_quantity_label_pvi_when_quantity_equals_ratio() {
        // given
        val item = orderProductItem.copy(
            type = Product.ProductType.PVI,
            firstQuantityIncrement = 500,
            quantityIncrement = 250,
            quantityIncrementCount = 3,
        )
        // then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("1 kg")
    }

    @Test
    fun should_not_format_quantity_when_product_is_null() {
        // given
        val item = orderProductItem.copy(product = null, quantityIncrementCount = 45)
        // then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("45")
    }

    @Test
    fun should_format_price() {
        // given
        val item = orderProductItem.copy(amountPaid = 216.15)
        // when
        val decoratePrice = item.decorateTotalPrice(resources, Locale.FRANCE, currency)
        // then
        Truth.assertThat(decoratePrice.toString()).isEqualTo("216,15 €")
    }

    @Test
    fun should_apply_size_span_to_integer_portion_of_price() {
        // given
        val item =
            orderProductItem.copy(product = productData.domain.product.copy(initialPrice = 35.30))
        val decimalSeparatorIndex = 2
        // when
        val decoratePrice = item.decorateTotalPrice(resources, Locale.FRANCE, currency)
        // then
        val styleSpan =
            decoratePrice.getSpans(0, decimalSeparatorIndex - 1, RelativeSizeSpan::class.java)
        Truth.assertThat((styleSpan[0].sizeChange)).isEqualTo(1f)
    }

    @Test
    fun should_not_apply_size_span_to_fraction_portion_of_price() {
        // given
        val item = orderProductItem.copy(amountPaid = 35.30)
        val decimalSeparatorIndex = 2
        // when
        val decoratePrice = item.decorateTotalPrice(resources, Locale.FRANCE, currency)
        // then
        val styleSpan = decoratePrice.getSpans(
            decimalSeparatorIndex,
            decoratePrice.length,
            RelativeSizeSpan::class.java,
        )
        Truth.assertThat((styleSpan.size)).isEqualTo(0)
    }

    @Test
    fun should_not_apply_color_span_to_price_when_no_benefits() {
        // given
        val item =
            orderProductItem.copy(product = productData.domain.product.copy(benefits = emptyList()))
        // when
        val decoratePrice = item.decorateTotalPrice(resources, Locale.FRANCE, currency)
        // then
        val styleSpan =
            decoratePrice.getSpans(0, decoratePrice.length, ForegroundColorSpan::class.java)
        Truth.assertThat((styleSpan.size)).isEqualTo(0)
    }

    @Test
    fun should_not_apply_color_span_to_price_when_no_product_is_null() {
        // given
        val item = orderProductItem.copy(product = null)
        // when
        val decoratePrice = item.decorateTotalPrice(resources, Locale.FRANCE, currency)
        // then
        val styleSpan =
            decoratePrice.getSpans(0, decoratePrice.length, ForegroundColorSpan::class.java)
        Truth.assertThat((styleSpan.size)).isEqualTo(0)
    }
}
