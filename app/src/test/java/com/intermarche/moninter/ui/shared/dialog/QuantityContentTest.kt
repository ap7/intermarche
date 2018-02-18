package com.intermarche.moninter.ui.shared.dialog

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.ui.shared.dialog.QuantityContent.Item
import org.junit.Before
import org.junit.Test
import java.util.Locale

class QuantityContentTest {

    private val locale = Locale.FRANCE
    lateinit var product: Product

    @Before
    fun before() {
        product = Data().domain.product
    }

    @Test
    fun should_insert_zero_as_first_quantity_element() {
        val list = QuantityContent.getItems(product, null)
        Truth.assertThat(list.size).isEqualTo(100)
        Truth.assertThat(list[0].units).isEqualTo(0)
        Truth.assertThat(list[0]).isSameAs(Item.DeleteItem)
        Truth.assertThat(list[list.size - 1].units).isEqualTo(99)
        Truth.assertThat(list[list.size - 1].label).isEqualTo("99")
    }

    @Test
    fun should_compute_quantity_items_for_pu_product_when_availability_msg_null() {
        val list = QuantityContent.getItems(product, null)
        Truth.assertThat(list.size).isEqualTo(100)
        Truth.assertThat(list[0].units).isEqualTo(0)
        Truth.assertThat(list[0]).isSameAs(Item.DeleteItem)
        Truth.assertThat(list[list.size - 1].units).isEqualTo(99)
        Truth.assertThat(list[list.size - 1].label).isEqualTo("99")
    }

    @Test
    fun should_compute_quantitty_items_for_pvi() {
        val productPvi = product.copy(volume = 130,
                                      initialPrice = 7.43,
                                      minQuantity = 500,
                                      maxQuantity = 5000,
                                      stock = 9,
                                      quantityInterval = 500,
                                      priceUnitLabel = "€/Kilo",
                                      unitRatio = 1000,
                                      type = PVI)
        val list = QuantityContent.getItems(productPvi, null, locale)
        Truth.assertThat(list.size).isEqualTo(10)
        Truth.assertThat(list[0]).isSameAs(Item.DeleteItem)
        Truth.assertThat(list[0].units).isEqualTo(0)
        Truth.assertThat(list[1].label).isEqualTo("500g")
        Truth.assertThat(list[1].units).isEqualTo(1)
        Truth.assertThat(list[list.size - 1].label).isEqualTo("4,5kg")
        Truth.assertThat(list[list.size - 1].units).isEqualTo(9)
    }

    @Test
    fun should_display_stock_availability_msg_in_last_element() {
        val product = product.copy(stock = 12)
        val footerMsg = "Plus que 12 restants"
        val list = QuantityContent.getItems(product, footerMsg, locale)
        Truth.assertThat(list.size).isEqualTo(14)
        Truth.assertThat(list.last().label).isEqualTo(footerMsg)
        Truth.assertThat(list[list.size - 2].units).isEqualTo(12)
    }

    @Test
    fun should_not_display_stock_availability_msg_in_last_element_when_stock_under_10() {
        val productPvi = product.copy(volume = 130,
                                      minQuantity = 500,
                                      maxQuantity = 5000,
                                      stock = 9,
                                      quantityInterval = 500,
                                      unitRatio = 1000,
                                      type = PVI)
        val footerMsg = "Plus que 9 restants"
        val list = QuantityContent.getItems(productPvi, footerMsg, locale)
        Truth.assertThat(list.size).isEqualTo(10)
        Truth.assertThat(list.last().label).isEqualTo("4,5kg")
        Truth.assertThat(list.last().units).isEqualTo(9)
    }
}