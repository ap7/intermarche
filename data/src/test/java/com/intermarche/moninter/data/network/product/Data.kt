package com.intermarche.moninter.data.network.product

import com.intermarche.moninter.domain.product.Product

class Data {

    val domain by lazy { Domain() }
    val json by lazy { Json() }

    class Json {
        val product = ProductJson(ean13 = "3571492480009",
                                  productId = "3571492480009",
                                  itm8 = "3571492480009",
                                  weightVolume = 130,
                                  brand = "labeyrie",
                                  label = "Saumon fumé BIO",
                                  packaging = "La barquette de 4 tranches ",
                                  priceOrigin = null,
                                  price = 7.43,
                                  unitSalesPriceType = ProductJson.UnitSalesPriceTypeJson("P", "€/Kilo"),
                                  minAmount = 1,
                                  maxAmount = 99,
                                  stock = 500,
                                  unitRatio = 1000,
                                  type = ProductJson.ProductTypeJson("PUP", "Pièce avec poids"),
                                  measureUnit = "g",
                                  pviIncrement = 1,
                                  imageUrls = listOf("http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg"),
                                  privateData = "private data")
    }

    class Domain {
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
                              measureUnitCalculated = Product.MeasureUnitCalculated(label = "€/Kilo",
                                                                                    ratio = 1000,
                                                                                    price = 57.15),
                              type = Product.ProductType.PUP,
                              imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                              privateData = "private data",
                              stockFlag = false)
    }
}
