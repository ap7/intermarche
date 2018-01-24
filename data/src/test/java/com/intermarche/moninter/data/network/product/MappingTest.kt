package com.intermarche.moninter.data.network.product

import com.google.common.truth.Truth
import com.intermarche.moninter.data.network.product.ProductJson.ProductTypeJson
import com.intermarche.moninter.data.network.product.ProductJson.UnitSalesPriceTypeJson
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.MeasureUnitCalculated
import com.intermarche.moninter.domain.product.Product.ProductType.PUP
import org.junit.Test

class MappingTest {

    @Test
    fun should_map_productjson_to_product() {
        Truth.assertThat(json.toProduct()).isEqualTo(product)
    }
}

private val json = ProductJson(ean13 = "3571492480009",
                               productId = "3571492480009",
                               itm8 = "3571492480009",
                               weightVolume = 130,
                               brand = "labeyrie",
                               label = "Saumon fumé BIO",
                               packaging = "La barquette de 4 tranches ",
                               priceOrigin = null,
                               price = 7.43,
                               unitSalesPriceType = UnitSalesPriceTypeJson("P", "€/Kilo"),
                               minAmount = 1,
                               maxAmount = 99,
                               stock = 500,
                               unitRatio = 1000,
                               type = ProductTypeJson("PUP", "Pièce avec poids"),
                               measureUnit = "g",
                               pviIncrement = 1,
                               imageUrls = listOf("http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg"),
                               privateData = "private data")

private val product = Product(ean13 = "3571492480009",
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
                               type = PUP,
                               imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                               privateData = "private data",
                               stockFlag = false)
