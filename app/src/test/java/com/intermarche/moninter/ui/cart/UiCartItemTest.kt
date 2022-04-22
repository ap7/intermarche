package com.intermarche.moninter.ui.cart

import android.os.Build
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StrikethroughSpan
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.BenefitType
import com.intermarche.moninter.domain.product.Discount
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.wording.WordingRepository
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.wording.WordingServiceImp
import com.intermarche.moninter.ui.product.Data as ProductData
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import java.util.Currency
import java.util.Locale
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.threeten.bp.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class UiCartItemTest {

    private val productData = ProductData()
    private val resources = AndroidResources(RuntimeEnvironment.application)

    private val shoppingCartItem = Item(
        productData.domain.product,
        5,
        productData.domain.product.isSubstitutable,
        true,
        comment = ""
    )

    private val currency = Currency.getInstance("EUR")

    @Test
    fun should_dont_get_the_intial_price_when_no_discount() {
        // given
        val item = shoppingCartItem.copy(
            product = productData.domain.product.copy(
                strikethroughPrice = null,
                benefits = emptyList()
            )
        )
        // Then
        Truth.assertThat(
            item.toUiCartItem(
                Locale.getDefault(),
                currency = currency,
                resources,
                true
            ).totalInitialPrice
        ).isNull()

        // given
        val item2 = shoppingCartItem.copy(
            product = productData.domain.product.copy(
                strikethroughPrice = 1.0,
                benefits = emptyList()
            )
        )
        Truth.assertThat(
            item2.toUiCartItem(
                Locale.getDefault(),
                currency = currency,
                resources,
                true
            ).totalInitialPrice
        ).isNull()
    }

    @Test
    fun should_get_the_intial_price_when_there_is_discount() {
        val wordingRepository = mock<WordingRepository>()
        WordingServiceImp.wordingRepository = wordingRepository
        given(wordingRepository.getStringByName(any())).willReturn("")
        val item = shoppingCartItem.copy(
            quantityIncrementCount = 1,
            product = productData.domain.product.copy(
                strikethroughPrice = null,
                benefits = listOf(
                    ImmediateReduction(
                        type = BenefitType.AMOUNT,
                        value = 1.0,
                        maxAllowedCount = 100,
                        amount = 1.0,
                        startDate = ZonedDateTime.now().minusDays(1),
                        expirationDate = ZonedDateTime.now().plusYears(1),
                        flashSale = null
                    )
                )
            )
        )
        Truth.assertThat(
            item.toUiCartItem(
                Locale.FRANCE,
                currency = currency,
                resources,
                true
            ).totalInitialPrice.toString()
        ).isEqualTo("7,43 €")
    }

    @Test
    fun should_initial_price_follow_product_quantity() {
        val wordingRepository = mock<WordingRepository>()
        WordingServiceImp.wordingRepository = wordingRepository
        given(wordingRepository.getStringByName(any())).willReturn("")
        val item2 = shoppingCartItem.copy(
            quantityIncrementCount = 5,
            product = productData.domain.product.copy(
                strikethroughPrice = 5.4,
                benefits = listOf(
                    ImmediateReduction(
                        type = BenefitType.AMOUNT,
                        value = 1.0,
                        maxAllowedCount = 100,
                        amount = 1.0,
                        startDate = ZonedDateTime.now().minusDays(1),
                        expirationDate = ZonedDateTime.now().plusYears(1),
                        flashSale = null
                    )
                )
            )
        )
        Truth.assertThat(
            item2.toUiCartItem(
                Locale.FRANCE,
                currency = currency,
                resources,
                true
            ).totalInitialPrice.toString()
        ).isEqualTo("37,15 €")
    }

    @Test
    fun should_format_price() {
        // given
        val item = shoppingCartItem.copy()
        // when
        val decoratePrice = item.decoratePrice(resources, Locale.FRANCE, currency)
        // then
        Truth.assertThat(decoratePrice.toString()).isEqualTo("37,15 €")
    }

    @Test
    fun should_apply_size_span_to_integer_portion_of_price() {
        // given
        val item = shoppingCartItem.copy(product = productData.domain.product)
        val decimalSeparatorIndex = 2
        // when
        val decoratePrice = item.decoratePrice(resources, Locale.FRANCE, currency)
        // then
        val styleSpan =
            decoratePrice.getSpans(0, decimalSeparatorIndex - 1, RelativeSizeSpan::class.java)
        Truth.assertThat((styleSpan[0].sizeChange)).isEqualTo(1f)
    }

    @Test
    fun should_not_apply_size_span_to_fraction_portion_of_price() {
        // given
        val item = shoppingCartItem.copy(product = shoppingCartItem.product)
        val decimalSeparatorIndex = 2
        // when
        val decoratePrice = item.decoratePrice(resources, Locale.FRANCE, currency)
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
        val item =
            shoppingCartItem.copy(product = shoppingCartItem.product.copy(benefits = listOf(mock())))
        // when
        val decoratePrice = item.decoratePrice(resources, Locale.FRANCE, currency)
        // then
        val styleSpan =
            decoratePrice.getSpans(0, decoratePrice.length, ForegroundColorSpan::class.java)
        Truth.assertThat((styleSpan[0].foregroundColor))
            .isEqualTo(resources.getColor(R.color.red500))
    }

    @Test
    fun should_not_apply_color_span_to_price_when_no_benefits() {
        // given
        val item =
            shoppingCartItem.copy(product = shoppingCartItem.product.copy(benefits = emptyList()))
        // when
        val decoratePrice = item.decoratePrice(resources, Locale.FRANCE, currency)
        // then
        val styleSpan =
            decoratePrice.getSpans(0, decoratePrice.length, ForegroundColorSpan::class.java)
        Truth.assertThat((styleSpan.size)).isEqualTo(0)
    }

    @Test
    fun should_compute_initial_price_if_discount_present() {
        // given
        val discount = mock<Discount>()
        given(discount.isDiscount).willAnswer { true }
        given(discount.unitAmount).willAnswer { 2.0 }
        val item = shoppingCartItem.copy(
            product = shoppingCartItem.product.copy(
                benefits = listOf(discount),
                initialPrice = 37.00
            ),
            quantityIncrementCount = 2
        )
        val expected = "74,00 €"
        // when
        val totalPriceBeforeDiscount = item.decoratePriceBeforeDiscount(Locale.FRANCE, currency)
        // then
        Truth.assertThat(totalPriceBeforeDiscount.toString()).isEqualTo(expected)
    }

    @Test
    fun should_apply_strikethrough_to_initial_price_if_discount_present() {
        // given
        val discount = mock<Discount>()
        given(discount.isDiscount).willAnswer { true }
        given(discount.unitAmount).willAnswer { 2.0 }
        val item =
            shoppingCartItem.copy(product = shoppingCartItem.product.copy(benefits = listOf(discount)))
        // when
        val decorateTotalPrice = item.decoratePriceBeforeDiscount(Locale.FRANCE, currency)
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
        val item =
            shoppingCartItem.copy(product = shoppingCartItem.product.copy(benefits = emptyList()))
        // when
        val decorateTotalPrice = item.decoratePriceBeforeDiscount(Locale.FRANCE, currency)
        // then
        Truth.assertThat(decorateTotalPrice).isNull()
    }
}
