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
    val prospectusBenefit = ProspectusBenefit(4, ZonedDateTime.now())
    val benefitList1 = listOf(amountLoyaltyCardBenefit)

    val qualityPictogram = Product.Pictogram(10946, 6, "Qualité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/13525.png", 1, "100% Lait Français")
    val notQualityPictogram = Product.Pictogram(11377, 26, "Capacité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/14038.png", 1, "")


    val puProduct = Product(idProduit = "3571492480009",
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
                            isSubstitutable = true,
                            type = Product.ProductType.PU,
                            priceUnitLabel = "€/Kilo",
                            imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                            privateData = "private data",
                            isCumbersome = false,
                            benefits = listOf(amountImmediateReduction),
                            universeId = 12,
                            shelveId = 15,
                            familyId = 18,
                            pictograms = listOf(qualityPictogram, notQualityPictogram),
                            isAvailableInStore = true,
                            collector = null,
                            imageUrls = emptyList(),
                            idProduitNtf = "",
                            isPresentAlcoholProduct = false)

    val pviProduct = Product(idProduit = "3571492480010",
                             brand = null,
                             label = "Pomme tentation",
                             conditioning = "La portion à la demande à partir de 500g",
                             volume = 500,
                             initialPrice = 3.99,
                             pricePerUnit = 3.99,
                             firstQuantityIncrement = 500,
                             quantityIncrement = 200,
                             maxQuantityIncrementCount = 5000,
                             stock = 50000,
                             isSubstitutable = false,
                             type = Product.ProductType.PVI,
                             priceUnitLabel = "€/Kilo",
                             imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480010.jpg",
                             privateData = "private data",
                             isCumbersome = false,
                             benefits = emptyList(),
                             universeId = 12,
                             shelveId = 15,
                             familyId = 18,
                             isAvailableInStore = true,
                             pictograms = listOf(qualityPictogram, notQualityPictogram),
                             collector = null,
                             imageUrls = emptyList(),
                             idProduitNtf = "",
                             isPresentAlcoholProduct = false)
}
