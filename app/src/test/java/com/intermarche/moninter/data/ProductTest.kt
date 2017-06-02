package com.intermarche.moninter.data

import com.google.common.truth.Truth
import com.intermarche.moninter.data.Product.MeasureUnit
import com.intermarche.moninter.data.Product.ProductType.PUP
import org.junit.Test

class ProductTest {

    @Test
    fun should_compute_price_for_pu() {
        TODO()
    }

    @Test
    fun should_compute_price_for_pup() {
        val product = Product(ean13 = "3571492480010",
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
                              measureUnit = MeasureUnit(label = "€/Kilo", ratio = 1000, price = 7.98),
                              volume = null)

        Truth.assertThat(product.computePrice(quantity = 700)).isEqualTo(5.59)
    }

    @Test(expected = IllegalArgumentException::class)
    fun should_throw_exception_when_wrong_arguments_for_pup() {
        val product = Product(ean13 = "3571492480010",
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
                              measureUnit = MeasureUnit(label = "€/Kilo", ratio = 1000, price = 7.98),
                              volume = null)

        product.computePrice(600)
    }

    @Test
    fun should_price_be_0_when_quantity_is_0() {
        val product = Product(ean13 = "3571492480010",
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
                              measureUnit = MeasureUnit(label = "€/Kilo", ratio = 1000, price = 7.98),
                              volume = null)

        Truth.assertThat(product.computePrice(quantity = 0)).isEqualTo(0.0)
    }

    @Test
    fun should_map_productjson_to_product(){
        TODO()
    }
}