package com.intermarche.moninter.ui.product

import com.intermarche.moninter.domain.product.Product

class Data {

    val domain by lazy { Data.Domain() }

    class Domain {

        val product = Product(ean13 = "3571492480009",
                              brand = "labeyrie",
                              label = "Saumon fumé BIO",
                              conditioning = "La barquette de 4 tranches ",
                              volume = 130,
                              initialPrice = 7.43,
                              pricePerUnit = 7.43,
                              firstQuantityIncrement = 1,
                              quantityIncrement = 1,
                              maxQuantityIncrementCount = 99,
                              stock = 500,
                              type = Product.ProductType.PU,
                              priceUnitLabel = "€/Kilo",
                              isCumbersome = false,
                              imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                              privateData = "private data",
                              benefits = emptyList(),
                              universeId = 12)
    }

}

