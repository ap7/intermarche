package com.intermarche.moninter.ui.shared.dialog

import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.BenefitType
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.ui.shared.dialog.QuantityContent.Item
import kotlinx.android.parcel.Parcelize
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class QuantityContentTest {

    private val locale = Locale.FRANCE
    lateinit var product: Product
    private lateinit var quantityContent: QuantityContent

    @Before
    fun before() {
        product = Data().domain.product
        quantityContent = QuantityContent(RuntimeEnvironment.application)
    }

    @Test
    fun should_insert_zero_as_first_quantity_element() {
        val list = quantityContent.getItems(product)
        Truth.assertThat(list.size).isEqualTo(100)
        Truth.assertThat(list[0].units).isEqualTo(0)
        Truth.assertThat(list[0]).isSameAs(Item.DeleteItem)
        Truth.assertThat(list[list.size - 1].units).isEqualTo(99)
        Truth.assertThat(list[list.size - 1].label).isEqualTo("99")
    }

    @Test
    fun should_compute_quantity_items_for_pu_product_when_availability_msg_null() {
        val list = quantityContent.getItems(product)
        Truth.assertThat(list.size).isEqualTo(100)
        Truth.assertThat(list[0].units).isEqualTo(0)
        Truth.assertThat(list[0]).isSameAs(Item.DeleteItem)
        Truth.assertThat(list[list.size - 1].units).isEqualTo(99)
        Truth.assertThat(list[list.size - 1].label).isEqualTo("99")
    }

    @Test
    fun should_compute_quantity_items_for_pvi() {
        val product = product.copy(firstQuantityIncrement = 500,
                                   maxQuantityIncrementCount = 10,
                                   stock = 999999,
                                   quantityIncrement = 500,
                                   priceUnitLabel = "€/Kilo",
                                   unitRatio = 1000,
                                   type = PVI,
                                   benefits = emptyList())
        val list = quantityContent.getItems(product, locale)
        Truth.assertThat(list.size).isEqualTo(11)
        Truth.assertThat(list[0]).isSameAs(Item.DeleteItem)
        Truth.assertThat(list[0].units).isEqualTo(0)
        Truth.assertThat(list[1].label).isEqualTo("500g")
        Truth.assertThat(list[1].units).isEqualTo(1)
        Truth.assertThat(list.last().label).isEqualTo("5kg")
        Truth.assertThat(list.last().units).isEqualTo(10)
    }

    @Test
    fun should_display_stock_availability_msg_in_last_element() {
        val product = product.copy(stock = 12,
                                   benefits = emptyList())
        val footerMsg = "Plus que 12 disponibles"
        val list = quantityContent.getItems(product, locale)
        Truth.assertThat(list.size).isEqualTo(14)
        Truth.assertThat(list.last().label).isEqualTo(footerMsg)
        Truth.assertThat(list[list.size - 2].units).isEqualTo(12)
    }

    @Test
    fun should_not_display_stock_availability_msg_in_last_element_when_stock_under_10() {
        val product = product.copy(firstQuantityIncrement = 1,
                                   maxQuantityIncrementCount = 5000,
                                   stock = 9,
                                   quantityIncrement = 1,
                                   type = Product.ProductType.PU,
                                   benefits = emptyList())
        val list = quantityContent.getItems(product, locale)
        Truth.assertThat(list.size).isEqualTo(10)
        Truth.assertThat(list.last().units).isEqualTo(9)
    }

    @Test
    fun should_be_stock_limit() {
        // Given
        val expected = QuantityContent.UpperLimitType.STOCK
        val product = product.copy(maxQuantityIncrementCount = 100,
                                   stock = 10,
                                   benefits = listOf(TestBenefit(12)))
        // When
        val upperLimitType = quantityContent.getUpperLimitType(product)
        // Then
        Truth.assertThat(upperLimitType).isEqualTo(expected)
    }

    @Test
    fun should_be_benefit_limit() {
        // Given
        val expected = QuantityContent.UpperLimitType.BENEFIT
        val product = product.copy(maxQuantityIncrementCount = 100,
                                   stock = 20,
                                   benefits = listOf(TestBenefit(12)))
        // When
        val upperLimitType = quantityContent.getUpperLimitType(product)
        // Then
        Truth.assertThat(upperLimitType).isEqualTo(expected)
    }

    @Test
    fun should_be_max_allowed_limit() {
        // Given
        val expected = QuantityContent.UpperLimitType.MAX_ALLOWED
        val product = product.copy(maxQuantityIncrementCount = 100,
                                   stock = 99999,
                                   benefits = emptyList())
        // When
        val upperLimitType = quantityContent.getUpperLimitType(product)
        // Then
        Truth.assertThat(upperLimitType).isEqualTo(expected)
    }

    @Test
    fun should_last_item_be_benefit_message() {
        // Given
        val expected = "Promotion limitée à 3 produits"
        val discount = ImmediateReduction(BenefitType.PERCENTAGE, 50.0, 2.0, 3, ZonedDateTime.of(2017, 5, 12, 8, 7, 37, 0, ZoneId.of("+01:00")))
        val product = product.copy(maxQuantityIncrementCount = 100,
                                   stock = 20,
                                   benefits = listOf(discount))
        // When
        val list = quantityContent.getItems(product, locale)
        // Then
        Truth.assertThat(list.last().label).isEqualTo(expected)
    }
}

@Parcelize
private class TestBenefit(override val maxAllowedProductCount: Int? = null) : Benefit