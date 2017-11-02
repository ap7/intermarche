package com.intermarche.moninter.ui.shared.dialog

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.MeasureUnitCalculated
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
import org.junit.Test
import java.util.Locale

class QuantityContentTest {

    private val locale = Locale.FRANCE

    @Test
    fun should_insert_zero_as_first_quantity_element() {
        val productPu = Product(ean13 = "3571492480009",
                                                                        volume = 130,
                                                                        brand = "labeyrie",
                                                                        label = "Saumon fumé BIO",
                                                                        conditioning = "La barquette de 4 tranches ",
                                                                        priceOrigin = null,
                                                                        price = 7.43,
                                                                        minQuantity = 1,
                                                                        maxQuantity = 99,
                                                                        stock = 500,
                                                                        quantityInterval = 1,
                                                                        measureUnit = "g",
                                                                        measureUnitCalculated = MeasureUnitCalculated(label = "€/Kilo",
                                                                                                                      ratio = 1000,
                                                                                                                      price = 57.15),
                                                                        type = PU,
                                                                        imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                                                                        stockFlag = false)
        val list = QuantityContent.getItems(productPu, null)
        Truth.assertThat(list.size).isEqualTo(100)
        Truth.assertThat(list[0].units).isEqualTo(0)
        Truth.assertThat(list[0].label).isEqualTo("0")
        Truth.assertThat(list[list.size - 1].units).isEqualTo(99)
        Truth.assertThat(list[list.size - 1].label).isEqualTo("99")

    }

    @Test
    fun should_compute_quantity_items_for_pu_product_when_availability_msg_null() {
        val productPu = Product(ean13 = "3571492480009",
                                                                        volume = 130,
                                                                        brand = "labeyrie",
                                                                        label = "Saumon fumé BIO",
                                                                        conditioning = "La barquette de 4 tranches ",
                                                                        priceOrigin = null,
                                                                        price = 7.43,
                                                                        minQuantity = 1,
                                                                        maxQuantity = 99,
                                                                        stock = null,
                                                                        quantityInterval = 1,
                                                                        measureUnit = "g",
                                                                        measureUnitCalculated = MeasureUnitCalculated(label = "€/Kilo",
                                                                                                                      ratio = 1000,
                                                                                                                      price = 57.15),
                                                                        type = PU,
                                                                        imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                                                                        stockFlag = false)
        val list = QuantityContent.getItems(productPu, null)
        Truth.assertThat(list.size).isEqualTo(100)
        Truth.assertThat(list[0].units).isEqualTo(0)
        Truth.assertThat(list[0].label).isEqualTo("0")
        Truth.assertThat(list[list.size - 1].units).isEqualTo(99)
        Truth.assertThat(list[list.size - 1].label).isEqualTo("99")

    }

    @Test
    fun should_compute_quantitty_items_for_pvi() {
        val productPvi = Product(ean13 = "3571492480009",
                                                                         volume = 130,
                                                                         brand = "labeyrie",
                                                                         label = "Saumon fumé BIO",
                                                                         conditioning = "La barquette de 4 tranches ",
                                                                         priceOrigin = null,
                                                                         price = 7.43,
                                                                         minQuantity = 500,
                                                                         maxQuantity = 5000,
                                                                         stock = 9,
                                                                         quantityInterval = 500,
                                                                         measureUnit = "g",
                                                                         measureUnitCalculated = MeasureUnitCalculated(label = "€/Kilo",
                                                                                                                       ratio = 1000,
                                                                                                                       price = 57.15),
                                                                         type = PVI,
                                                                         imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                                                                         stockFlag = false)
        val list = QuantityContent.getItems(productPvi, null, locale)
        Truth.assertThat(list.size).isEqualTo(10)
        Truth.assertThat(list[0].label).isEqualTo("0")
        Truth.assertThat(list[0].units).isEqualTo(0)
        Truth.assertThat(list[1].label).isEqualTo("500g")
        Truth.assertThat(list[1].units).isEqualTo(1)
        Truth.assertThat(list[list.size - 1].label).isEqualTo("4,5kg")
        Truth.assertThat(list[list.size - 1].units).isEqualTo(9)

    }

    @Test
    fun should_display_stock_availability_msg_in_last_element() {
        val productPvi = Product(ean13 = "3571492480009",
                                                                         volume = 130,
                                                                         brand = "labeyrie",
                                                                         label = "Saumon fumé BIO",
                                                                         conditioning = "La barquette de 4 tranches ",
                                                                         priceOrigin = null,
                                                                         price = 7.43,
                                                                         minQuantity = 500,
                                                                         maxQuantity = 10000,
                                                                         stock = 12,
                                                                         quantityInterval = 500,
                                                                         measureUnit = "g",
                                                                         measureUnitCalculated = MeasureUnitCalculated(label = "€/Kilo",
                                                                                                                       ratio = 1000,
                                                                                                                       price = 57.15),
                                                                         type = PVI,
                                                                         imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                                                                         stockFlag = false)
        val footerMsg = "Plus que ${productPvi.stock} restants"
        val list = QuantityContent.getItems(productPvi, footerMsg, locale)
        Truth.assertThat(list.size).isEqualTo(14)
        Truth.assertThat(list[list.size - 1].label).isEqualTo(footerMsg)
        Truth.assertThat(list[list.size - 2].units).isEqualTo(12)

    }

    @Test
    fun should_not_display_stock_availability_msg_in_last_element_when_stock_under_10() {
        val productPvi = Product(ean13 = "3571492480009",
                                                                         volume = 130,
                                                                         brand = "labeyrie",
                                                                         label = "Saumon fumé BIO",
                                                                         conditioning = "La barquette de 4 tranches ",
                                                                         priceOrigin = null,
                                                                         price = 7.43,
                                                                         minQuantity = 500,
                                                                         maxQuantity = 5000,
                                                                         stock = 9,
                                                                         quantityInterval = 500,
                                                                         measureUnit = "g",
                                                                         measureUnitCalculated = MeasureUnitCalculated(label = "€/Kilo",
                                                                                                                       ratio = 1000,
                                                                                                                       price = 57.15),
                                                                         type = PVI,
                                                                         imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                                                                         stockFlag = false)
        val footerMsg = "Plus que ${productPvi.stock} restants"
        val list = QuantityContent.getItems(productPvi, footerMsg, locale)
        Truth.assertThat(list.size).isEqualTo(10)
        Truth.assertThat(list[list.size - 1].label).isEqualTo("4,5kg")
        Truth.assertThat(list[list.size - 1].units).isEqualTo(9)

    }

}