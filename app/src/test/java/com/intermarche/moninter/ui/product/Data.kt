package com.intermarche.moninter.ui.product

import com.intermarche.moninter.domain.product.Product

class Data {

    val domain by lazy { Data.Domain() }

    class Domain {

        val product = Product(ean13 = "3571492480009",
                              volume = 130,
                              brand = "labeyrie",
                              label = "Saumon fumé BIO",
                              conditioning = "La barquette de 4 tranches ",
                              initialPrice = 7.43,
                              minQuantity = 1,
                              maxQuantity = 99,
                              stock = 500,
                              quantityInterval = 1,
                              priceUnitLabel = "€/Kilo",
                              unitRatio = 1000,
                              type = Product.ProductType.PU,
                              imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                              privateData = "private data",
                              benefits = emptyList())
    }

}

