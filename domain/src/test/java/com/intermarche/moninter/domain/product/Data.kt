package com.intermarche.moninter.domain.product

import org.threeten.bp.ZonedDateTime

class Data {

    val amountImmediateReduction = ImmediateReduction(BenefitType.AMOUNT, 2.5, 2.5, 3, ZonedDateTime.now())
    val percentageImmediateReduction = ImmediateReduction(BenefitType.PERCENTAGE, 60.0, 1.0, 3, ZonedDateTime.now())
    val discountList1 = listOf(amountImmediateReduction)
    val discountList2 = listOf(listOf(percentageImmediateReduction))
    val amountLoyaltyCardBenefit = LoyaltyCardBenefit(BenefitType.AMOUNT, 2.5, 2.5, 3, ZonedDateTime.now())
    val percentageLoyaltyCardBenefit = LoyaltyCardBenefit(BenefitType.PERCENTAGE, 60.0, 1.0, 3, ZonedDateTime.now())
    val percentageBundleDiscount = BundleDiscount(BundleDiscount.Type.PERCENTAGE, 30.0, 2.5, 3, 3, ZonedDateTime.now())
    val amountBundleDiscount = BundleDiscount(BundleDiscount.Type.AMOUNT, 2.5, 2.5, 3, 3, ZonedDateTime.now())
    val unitBundleDiscount = BundleDiscount(BundleDiscount.Type.UNIT, 1.0, 2.5, 3, 3, ZonedDateTime.now())
    val benefitList1 = listOf(amountLoyaltyCardBenefit)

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