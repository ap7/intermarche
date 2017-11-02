package com.intermarche.moninter.domain

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.MeasureUnitCalculated
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.Product.ProductType.PUP
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
import org.junit.Test
import java.util.Locale

class ProductTest {

    private val locale = Locale.FRANCE

    @Test
    fun should_compute_price_for_pu() {
        val product = Product(ean13 = "3571492480009",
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
        Truth.assertThat(product.computePrice(quantity = 3)).isEqualTo(22.29)
    }

    @Test
    fun should_compute_price_for_pvi() {
        val product = Product(ean13 = "3571492480010",
                                                                      priceOrigin = null,
                                                                      price = 3.99,
                                                                      brand = null,
                                                                      type = PVI,
                                                                      stock = 50000,
                                                                      conditioning = "La portion à la demande à partir de 500g",
                                                                      imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480010.jpg",
                                                                      label = "Pomme tentation",
                                                                      maxQuantity = 5000,
                                                                      minQuantity = 500,
                                                                      quantityInterval = 200,
                                                                      measureUnit = "g",
                                                                      measureUnitCalculated = MeasureUnitCalculated(label = "€/Kilo", ratio = 1000, price = 7.98),
                                                                      volume = null,
                                                                      stockFlag = false)

        Truth.assertThat(product.computePrice(quantity = 700)).isEqualTo(5.59)
    }

    @Test(expected = IllegalArgumentException::class)
    fun should_throw_exception_when_wrong_arguments_for_pvi() {
        val product = Product(ean13 = "3571492480010",
                                                                      priceOrigin = null,
                                                                      price = 3.99,
                                                                      brand = null,
                                                                      type = PVI,
                                                                      stock = 50000,
                                                                      conditioning = "La portion à la demande à partir de 500g",
                                                                      imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480010.jpg",
                                                                      label = "Pomme tentation",
                                                                      maxQuantity = 5000,
                                                                      minQuantity = 500,
                                                                      quantityInterval = 200,
                                                                      measureUnit = "g",
                                                                      measureUnitCalculated = MeasureUnitCalculated(label = "€/Kilo", ratio = 1000, price = 7.98),
                                                                      volume = null,
                                                                      stockFlag = false)

        product.computePrice(600)
    }

    @Test
    fun should_price_be_0_when_quantity_is_0() {
        val product = Product(ean13 = "3571492480010",
                                                                      priceOrigin = null,
                                                                      price = 3.99,
                                                                      brand = null,
                                                                      type = PUP,
                                                                      stock = 50000,
                                                                      conditioning = "La portion à la demande à partir de 500g",
                                                                      imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480010.jpg",
                                                                      label = "Pomme tentation",
                                                                      maxQuantity = 5000,
                                                                      minQuantity = 500,
                                                                      quantityInterval = 200,
                                                                      measureUnit = "g",
                                                                      measureUnitCalculated = MeasureUnitCalculated(label = "€/Kilo", ratio = 1000, price = 7.98),
                                                                      volume = null,
                                                                      stockFlag = false)

        Truth.assertThat(product.computePrice(quantity = 0)).isEqualTo(0.0)
    }
}