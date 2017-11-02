package com.intermarche.moninter.utils

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.MeasureUnitCalculated
import com.intermarche.moninter.domain.product.Product.ProductType.PUP
import com.intermarche.moninter.domain.product.Product.ProductType.PUV
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
import org.junit.Test
import java.util.Locale

class CapacityFormatterTest {

    private val locale = Locale.FRANCE

    @Test
    fun should_compute_capacity_for_pvi() {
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
                                                                      volume = 500,
                                                                      stockFlag = false)


        val capacity = CapacityFormatter.formatCapacity(locale,
                                                        product.volume!!,
                                                        1000,
                                                        if (product.type == PUV) "ml" else "g",
                                                        if (product.type == PUV) "l" else "kg")

        Truth.assertThat(capacity).isEqualTo("500g")
    }

    @Test
    fun should_compute_capacity_for_pup() {
        val product = Product(ean13 = "3571492480009",
                                                                      volume = 1300,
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
                                                                      type = PUP,
                                                                      imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                                                                      stockFlag = false)


        val capacity = CapacityFormatter.formatCapacity(locale,
                                                        product.volume!!,
                                                        1000,
                                                        if (product.type == PUV) "ml" else "g",
                                                        if (product.type == PUV) "l" else "kg")

        Truth.assertThat(capacity).isEqualTo("1,3kg")
    }

    @Test
    fun should_compute_capacity_for_puv() {
        val product = Product(ean13 = "5410188030631",
                                                                      volume = 1500,
                                                                      brand = "Tropicana",
                                                                      label = "Jus d'orange avec pulpe 100% pur fruit pressé",
                                                                      conditioning = "la brique de 1,5 l",
                                                                      priceOrigin = null,
                                                                      price = 3.51,
                                                                      minQuantity = 1,
                                                                      maxQuantity = 99,
                                                                      stock = null,
                                                                      quantityInterval = 1,
                                                                      measureUnit = "g",
                                                                      measureUnitCalculated = MeasureUnitCalculated(label = "€/L",
                                                                                                                    ratio = 1000,
                                                                                                                    price = 57.15),
                                                                      type = PUV,
                                                                      imageUrl = "http://ecorct5-img2.mousquetaires.com/fr/Ressources/images/produit/zoom/515941752A9833F9FE6C31C3EA5C27B1.jpg",
                                                                      stockFlag = false)


        val capacity = CapacityFormatter.formatCapacity(locale,
                                                        product.volume!!,
                                                        1000,
                                                        if (product.type == PUV) "ml" else "g",
                                                        if (product.type == PUV) "l" else "kg")

        Truth.assertThat(capacity).isEqualTo("1,5l")
    }

}