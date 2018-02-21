package com.intermarche.moninter.domain.product

import org.threeten.bp.ZonedDateTime

class Data {

    val amountImmediateReduction = ImmediateReduction(ImmediateReduction.Type.AMOUNT, 2.5, 6.0, 2.5, ZonedDateTime.now())
    val percentageImmediateReduction = ImmediateReduction(ImmediateReduction.Type.PERCENTAGE, 60.0, 8.0, 1.0, ZonedDateTime.now())
    val benefitList1 = listOf(amountImmediateReduction)
    val benefitList2 = listOf(listOf(percentageImmediateReduction))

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
                          benefits = listOf(amountImmediateReduction),
                          privateData = "private data")
}