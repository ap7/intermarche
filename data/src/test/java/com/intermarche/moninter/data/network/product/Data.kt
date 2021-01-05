package com.intermarche.moninter.data.network.product

import com.intermarche.moninter.data.network.product.CatalogProduct.PDV
import com.intermarche.moninter.domain.product.BenefitType
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.Delivery
import com.intermarche.moninter.domain.product.GoodDealBenefit
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.product.Mode
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.ProductType.PUP
import com.intermarche.moninter.domain.product.ProductMarketPlace
import com.intermarche.moninter.domain.product.ProspectusBenefit
import com.intermarche.moninter.domain.product.Ratings
import com.intermarche.moninter.domain.product.SimilarOffer
import com.intermarche.moninter.domain.product.Vendeur
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime

class Data {

    val domain by lazy { Domain() }
    val json by lazy { Json() }

    val productPrice = PRODUCT_PRICE

    class Json {
        val expirationDate = "2018-12-03T10:15:30+01:00"
        val unkownCategoryBenefit = ProductJson.BenefitJson("unknown", "DEVISE", 2.50, 1.0, expirationDate, null, 3)
        val unkownTypeBenefit = ProductJson.BenefitJson("RI", "unknown", 2.5, 1.0, expirationDate, null, 3)
        val amountImmediateReduction = ProductJson.BenefitJson("RI", "DEVISE", null, 1.0, expirationDate, null, 3)
        val percentageImmediateReduction = ProductJson.BenefitJson("RI", "PCT", 60.0, 1.0, expirationDate, null, 3)
        val amountLoyaltyBenefit = ProductJson.BenefitJson("AC", "DEVISE", null, 1.0, expirationDate, null, 3)
        val percentageLoyaltyBenefit = ProductJson.BenefitJson("AC", "PCT", 60.0, 1.0, expirationDate, null, 3)
        val percentageBundleDiscount = ProductJson.BenefitJson("LV", "PCT", 60.0, 1.0, expirationDate, 3, 12)
        val amountBundleDiscount = ProductJson.BenefitJson("LV", "DEVISE", 1.0, 1.0, expirationDate, 3, 12)
        val unitBundleDiscount = ProductJson.BenefitJson("LV", "UNITE", 1.0, 2.5, expirationDate, 3, 12)
        val prospectusBenefit = ProductJson.BenefitJson("PROSPECTUS", "", 0.0, 0.0, expirationDate, null, 4)
        val goodDealBenefit = ProductJson.BenefitJson("BON_PLAN", "", 0.0, 0.0, expirationDate, null, 4)

        val qualityPictogram = ProductJson.PictogramJson(10946, 6, "Qualité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/13525.png", 1, "100% Lait Français")
        val pictogram = ProductJson.PictogramJson(11377, 26, "Capacité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/14038.png", 1, "")

        val product = ProductJson(ean13 = "3571492480009",
                                  productId = "3571492480009",
                                  itemId = "1516",
                                  weightVolume = 130,
                                  brand = "labeyrie",
                                  label = "Saumon fumé BIO",
                                  packaging = "La barquette de 4 tranches ",
                                  price = PRODUCT_PRICE,
                                  pricePerUnit = PRODUCT_PRICE,
                                  strikethroughPrice = PRODUCT_PRICE_WITHOUT_DISCOUNT,
                                  unitSalesPriceType = ProductJson.UnitSalesPriceTypeJson("P", "€/Kilo"),
                                  minWeight = 1,
                                  maxAmount = 99,
                                  stock = 500,
                                  isSubstitutable = true,
                                  type = ProductJson.ProductTypeJson("PUP", "Pièce avec poids"),
                                  pviIncrement = 1,
                                  imageUrls = listOf("http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg"),
                                  privateData = "private data",
                                  isDrive24Compatible = true,
                                  benefits = listOf(amountImmediateReduction),
                                  universeId = 12,
                                  pictograms = listOf(qualityPictogram, pictogram),
                                  shelveId = 15,
                                  familyId = 18,
                                  isAvailableInStore = true,
                                  isCollectorPartners = false,
                                  marketPlace = null,
                                  collectorPoint = 0,
                                  catalog = PDV,
                                  productIdNtf = "")
    }

    class Domain {
        val expirationDate = ZonedDateTime.of(2018, 12, 3, 10, 15, 30, 0, ZoneId.of("+01:00"))
        val amountImmediateReduction = ImmediateReduction(BenefitType.AMOUNT, null, 1.0, 3, expirationDate)
        val percentageImmediateReduction = ImmediateReduction(BenefitType.PERCENTAGE, 60.0, 1.0, 3, expirationDate)
        val amountLoyaltyCardBenefit = LoyaltyCardBenefit(BenefitType.AMOUNT, null, 1.0, 3, expirationDate)
        val percentageLoyaltyCardBenefit = LoyaltyCardBenefit(BenefitType.PERCENTAGE, 60.0, 1.0, 3, expirationDate)
        val percentageBundleDiscount = BundleDiscount(BundleDiscount.Type.PERCENTAGE, 60.0, 1.0, 3, 4, expirationDate)
        val amountBundleDiscount = BundleDiscount(BundleDiscount.Type.AMOUNT, 1.0, 1.0, 3, 4, expirationDate)
        val unitBundleDiscount = BundleDiscount(BundleDiscount.Type.UNIT, 1.0, 2.5, 3, 4, expirationDate)
        val prospectusBenefit = ProspectusBenefit(4, expirationDate)
        val currentlyBenefit = CurrentlyBenefit(4, expirationDate)
        val goodDealBenefit = GoodDealBenefit(4, expirationDate)

        val qualityPictogram = Product.Pictogram(10946, 6, "Qualité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/13525.png", 1, "100% Lait Français")
        val pictogram = Product.Pictogram(11377, 26, "Capacité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/14038.png", 1, "")

        val mkpProduct = Product(idProduit = "00cdc118-887e-4cf3-8320-5fa0cdd34e50",
                                 idProduitNtf = null,
                                 itemId = "91156",
                                 itemParentId = "00cdc118-887e-4cf3-8320-5fa0cdd34e50",
                                 brand = "Adidas",
                                 label = "Track top femme adidas design 2 move",
                                 conditioning = null,
                                 volume = 0,
                                 initialPrice = 646.0,
                                 pricePerUnit = null,
                                 priceUnitLabel = null,
                                 firstQuantityIncrement = 1,
                                 quantityIncrement = 1,
                                 maxQuantityIncrementCount = 100,
                                 stock = 5555,
                                 isSubstitutable = false,
                                 type = null,
                                 imageUrl = "https://catalogue-assets-inte.oneplace.neo9-solutions.fr/media/image/5d10fff2b13dbc40b6ea0122/4d7194bb9db244849e5652eafee539db",
                                 imageUrls = listOf("https://catalogue-assets-inte.oneplace.neo9-solutions.fr/media/image/5d10fff2b13dbc40b6ea0122/4d7194bb9db244849e5652eafee539db", "https://catalogue-assets-inte.oneplace.neo9-solutions.fr/media/image/5d10fff2a2b251799bb92279/1c1ec46a4dd4467bb97b530e4bd96f46", "https://catalogue-assets-inte.oneplace.neo9-solutions.fr/media/image/5d10fff278672db4a63cbd21/d3da70c959c14688860ad604b6451343", "https://catalogue-assets-inte.oneplace.neo9-solutions.fr/media/image/5d10fff2ea9388bb9134142e/a3931c4bcfdf4dfd8e9e81082b4131fc", "https://catalogue-assets-inte.oneplace.neo9-solutions.fr/media/image/5d10fff2ea9388aa9c34142f/cd060bff1fa4438c8e5ce635056684d2", "https://catalogue-assets-inte.oneplace.neo9-solutions.fr/media/image/5d10fff3b13dbc1934ea0123/4ad032fcc3d64034937c37fd02df2dee", "https://catalogue-assets-inte.oneplace.neo9-solutions.fr/media/image/5d10fff4a2b251170eb9227a/04c582f1c64b4a89bcc90e52da7cd41f"),
                                 privateData = "",
                                 benefits = emptyList(),
                                 isCumbersome = false,
                                 shelveId = null,
                                 familyId = 7982,
                                 pictograms = emptyList(),
                                 productOrigin = null,
                                 universeId = null,
                                 isAvailableInStore = true,
                                 collector = null,
                                 marketPlace = ProductMarketPlace(delivery = Delivery(label = "Livraisons",
                                                                                      shippingPrice = 0.0,
                                                                                      shippingMode = "5",
                                                                                      modes = listOf(Mode(isPriceFixed = null, label = "Express", code = "2", price = null),
                                                                                                     Mode(isPriceFixed = null, label = "Livraison au pied du domicile", code = "3", price = null),
                                                                                                     Mode(isPriceFixed = null, label = "Livraison dans la pièce de votre choix", code = "4", price = null),
                                                                                                     Mode(isPriceFixed = null, label = "Standard", code = "5", price = null),
                                                                                                     Mode(isPriceFixed = null, label = "En magasin", code = "RETPDV", price = null)), type = null),
                                                                  offerId = "91156",
                                                                  offers = listOf(SimilarOffer(bestOffer = false,
                                                                                               itemId = "91155",
                                                                                               itemParentId = "00cdc118-887e-4cf3-8320-5fa0cdd34e50",
                                                                                               delivery = Delivery(label = "Livraisons",
                                                                                                                   shippingPrice = 0.0,
                                                                                                                   shippingMode = "5",
                                                                                                                   modes = listOf(Mode(isPriceFixed = null, label = "Express", code = "2", price = null),
                                                                                                                                  Mode(isPriceFixed = null, label = "Livraison au pied du domicile", code = "3", price = null),
                                                                                                                                  Mode(isPriceFixed = null, label = "Livraison dans la pièce de votre choix", code = "4", price = null),
                                                                                                                                  Mode(isPriceFixed = null, label = "Standard", code = "5", price = null),
                                                                                                                                  Mode(isPriceFixed = null, label = "En magasin", code = "RETPDV", price = null)), type = null),
                                                                                               offerId = "91155",
                                                                                               price = 0.0,
                                                                                               amount = 675.0,
                                                                                               state = "Neuf",
                                                                                               seller = Vendeur(id = "2000",
                                                                                                                name = "Boutique de test",
                                                                                                                ratings = Ratings(rate = 0.toFloat(), reviewsCount = 0),
                                                                                                                detailSeller = "https://int-mkt.mousquetaires.com/op/shops/Boutique de test-2000"),
                                                                                               prixBarre = null, quantity = 0,
                                                                                               stock = 5555,
                                                                                               benefits = emptyList(),
                                                                                               ecoparticipationDeee = null),
                                                                                  SimilarOffer(bestOffer = true,
                                                                                               itemId = "91156",
                                                                                               itemParentId = "00cdc118-887e-4cf3-8320-5fa0cdd34e50",
                                                                                               delivery = Delivery(label = "Livraisons",
                                                                                                                   shippingPrice = 0.0,
                                                                                                                   shippingMode = "5",
                                                                                                                   modes = listOf(Mode(isPriceFixed = null,
                                                                                                                                       label = "Express",
                                                                                                                                       code = "2",
                                                                                                                                       price = null),
                                                                                                                                  Mode(isPriceFixed = null,
                                                                                                                                       label = "Livraison au pied du domicile",
                                                                                                                                       code = "3",
                                                                                                                                       price = null),
                                                                                                                                  Mode(isPriceFixed = null,
                                                                                                                                       label = "Livraison dans la pièce de votre choix",
                                                                                                                                       code = "4",
                                                                                                                                       price = null),
                                                                                                                                  Mode(isPriceFixed = null,
                                                                                                                                       label = "Standard",
                                                                                                                                       code = "5",
                                                                                                                                       price = null),
                                                                                                                                  Mode(isPriceFixed = null,
                                                                                                                                       label = "En magasin",
                                                                                                                                       code = "RETPDV",
                                                                                                                                       price = null)),
                                                                                                                   type = null),
                                                                                               offerId = "91156",
                                                                                               price = 0.0,
                                                                                               amount = 646.0,
                                                                                               state = "Neuf",
                                                                                               seller = Vendeur(id = "2000",
                                                                                                                name = "Boutique de test",
                                                                                                                ratings = Ratings(rate = 0.toFloat(), reviewsCount = 0),
                                                                                                                detailSeller = "https://int-mkt.mousquetaires.com/op/shops/Boutique de test-2000"),
                                                                                               prixBarre = null,
                                                                                               quantity = 0,
                                                                                               stock = 5555,
                                                                                               benefits = emptyList(),
                                                                                               ecoparticipationDeee = null)),
                                                                  state = "Neuf",
                                                                  benefits = emptyList(),
                                                                  seller = Vendeur(id = "2000",
                                                                                   name = "Boutique de test",
                                                                                   ratings = Ratings(rate = 0.toFloat(), reviewsCount = 0),
                                                                                   detailSeller = "https://int-mkt.mousquetaires.com/op/shops/Boutique de test-2000")),
                                 isMarketPlace = true,
                                 offers = emptyList(),
                                 typeLot = null,
                                 lotItemQuantity = null,
                                 lotId = null,
                                 productsLotList = emptyList(),
                                 standardProductScoreInnit = null,
                                 customProductScoreInnit = null,
                                 libelleGrammage = null,
                                 isPresentAlcoholProduct = false,
                                 weightUnit = null,
                                 provider = null,
                                 isRecommended = false)

        val puProduct = Product(idProduit = "3571492480009",
                                itemId = "1516",
                                brand = "labeyrie",
                                label = "Saumon fumé BIO",
                                conditioning = "La barquette de 4 tranches ",
                                volume = 130,
                                initialPrice = PRODUCT_PRICE_WITHOUT_DISCOUNT,
                                pricePerUnit = PRODUCT_PRICE,
                                firstQuantityIncrement = 1,
                                quantityIncrement = 1,
                                maxQuantityIncrementCount = 99,
                                stock = 500,
                                type = PUP,
                                priceUnitLabel = "€/Kilo",
                                imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                                privateData = "private data",
                                isCumbersome = false,
                                benefits = listOf(amountImmediateReduction),
                                benefitsJson = "{\"avantages\":[{\"categorie\":\"RI\",\"type\":\"DEVISE\",\"remise\":1.0,\"dateFin\":\"2018-12-03T10:15:30+01:00\",\"maxDeclenchement\":3}]}",
                                universeId = 12,
                                pictograms = listOf(qualityPictogram, pictogram),
                                shelveId = 15,
                                familyId = 18,
                                isAvailableInStore = true,
                                marketPlace = null,
                                offers = emptyList(),
                                isMarketPlace = false,
                                collector = null,
                                imageUrls = listOf("http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg"),
                                idProduitNtf = "",
                                isPresentAlcoholProduct = false)


        val pviProduct = Product(idProduit = "3571492480010",
                                 brand = null,
                                 label = "Pomme tentation",
                                 conditioning = "La portion à la demande à partir de 500g",
                                 volume = 1,
                                 initialPrice = 3.99,
                                 pricePerUnit = 3.99,
                                 firstQuantityIncrement = 500,
                                 quantityIncrement = 200,
                                 maxQuantityIncrementCount = 5000,
                                 stock = 50000,
                                 type = Product.ProductType.PVI,
                                 priceUnitLabel = "€/Kilo",
                                 imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480010.jpg",
                                 privateData = "private data",
                                 isCumbersome = false,
                                 benefits = emptyList(),
                                 universeId = 12,
                                 shelveId = 15,
                                 familyId = 18,
                                 pictograms = listOf(qualityPictogram, pictogram),
                                 isAvailableInStore = true,
                                 collector = null,
                                 imageUrls = emptyList(),
                                 idProduitNtf = "",
                                 isPresentAlcoholProduct = false)
    }
}

private const val PRODUCT_PRICE = 7.43
private const val PRODUCT_PRICE_WITHOUT_DISCOUNT = 9.93
