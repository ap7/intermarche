package com.intermarche.moninter.domain.product

import org.threeten.bp.ZonedDateTime

val productFixture = Product(
    idProduit = "3571492480009",
    itemId = "12345",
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
    imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/" +
        "produits/images?image=3571492480009.jpg",
    privateData = "private data",
    isCumbersome = false,
    benefits = emptyList(),
    universeId = 12,
    shelveId = 15,
    familyId = 18,
    pictograms = emptyList(),
    isAvailableInStore = true,
    collector = null,
    imageUrls = emptyList(),
    idProduitNtf = ""
)

fun Product.legacyPuFixture() = productFixture.copy(
    idProduit = "3571492480009",
    itemId = "12345",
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
    imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/" +
        "produits/images?image=3571492480009.jpg",
    privateData = "private data",
    isCumbersome = false,
    benefits = listOf(ImmediateReduction(BenefitType.AMOUNT, 2.5, 2.5, 3, ZonedDateTime.now())),
    universeId = 12,
    shelveId = 15,
    familyId = 18,
    pictograms = listOf(
        Product.Pictogram(
            10946,
            6,
            "Qualité",
            "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/13525.png",
            1,
            "100% Lait Français"
        ),
        Product.Pictogram(
            11377,
            26,
            "Capacité",
            "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/14038.png",
            1,
            ""
        )
    ),
    isAvailableInStore = true,
    collector = null,
    imageUrls = emptyList(),
    idProduitNtf = ""
)

@Suppress("LongMethod")
fun Product.legacyMkpFixture() = copy(
    idProduit = "00cdc118-887e-4cf3-8320-5fa0cdd34e50",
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
    imageUrl = "https://catalogue-assets-inte.oneplace.neo9-solutions.fr" +
        "/media/image/5d10fff2b13dbc40b6ea0122/4d7194bb9db244849e5652eafee539db",
    imageUrls = listOf(
        "https://catalogue-assets-inte.oneplace.neo9-solutions.fr" +
            "/media/image/5d10fff2b13dbc40b6ea0122/4d7194bb9db244849e5652eafee539db",
        "https://catalogue-assets-inte.oneplace.neo9-solutions.fr" +
            "/media/image/5d10fff2a2b251799bb92279/1c1ec46a4dd4467bb97b530e4bd96f46",
        "https://catalogue-assets-inte.oneplace.neo9-solutions.fr" +
            "/media/image/5d10fff278672db4a63cbd21/d3da70c959c14688860ad604b6451343",
        "https://catalogue-assets-inte.oneplace.neo9-solutions.fr" +
            "/media/image/5d10fff2ea9388bb9134142e/a3931c4bcfdf4dfd8e9e81082b4131fc",
        "https://catalogue-assets-inte.oneplace.neo9-solutions.fr" +
            "/media/image/5d10fff2ea9388aa9c34142f/cd060bff1fa4438c8e5ce635056684d2",
        "https://catalogue-assets-inte.oneplace.neo9-solutions.fr" +
            "/media/image/5d10fff3b13dbc1934ea0123/4ad032fcc3d64034937c37fd02df2dee",
        "https://catalogue-assets-inte.oneplace.neo9-solutions.fr" +
            "/media/image/5d10fff4a2b251170eb9227a/04c582f1c64b4a89bcc90e52da7cd41f"
    ),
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
    marketPlace = ProductMarketPlace(
        delivery = Delivery(
            label = "Livraisons",
            shippingPrice = 0.0,
            shippingMode = "5",
            modes = listOf(
                Mode(
                    isPriceFixed = null,
                    label = "Express",
                    code = "2",
                    freeDeliveryThresholdAmount = null,
                    price = null
                ),
                Mode(
                    isPriceFixed = null,
                    label = "Livraison au pied du domicile",
                    code = "3",
                    freeDeliveryThresholdAmount = null,
                    price = null
                ),
                Mode(
                    isPriceFixed = null,
                    label = "Livraison dans la pièce de votre choix",
                    code = "4",
                    freeDeliveryThresholdAmount = null,
                    price = null
                ),
                Mode(
                    isPriceFixed = null,
                    label = "Standard",
                    code = "5",
                    freeDeliveryThresholdAmount = null,
                    totalDeliveryMinDays = 4,
                    price = null
                ),
                Mode(
                    isPriceFixed = null,
                    label = "En magasin",
                    code = "RETPDV",
                    freeDeliveryThresholdAmount = null,
                    price = null
                )
            ),
            type = null
        ),
        offerId = "91156",
        offers = listOf(
            SimilarOffer(
                bestOffer = false,
                itemId = "91155",
                itemParentId = "00cdc118-887e-4cf3-8320-5fa0cdd34e50",
                delivery = Delivery(
                    label = "Livraisons",
                    shippingPrice = 0.0,
                    shippingMode = "5",
                    modes = listOf(
                        Mode(
                            isPriceFixed = null,
                            label = "Express",
                            code = "2",
                            freeDeliveryThresholdAmount = null,
                            price = null
                        ),
                        Mode(
                            isPriceFixed = null,
                            label = "Livraison au pied du domicile",
                            code = "3",
                            freeDeliveryThresholdAmount = null,
                            price = null
                        ),
                        Mode(
                            isPriceFixed = null,
                            label = "Livraison dans la pièce de votre choix",
                            code = "4",
                            freeDeliveryThresholdAmount = null,
                            price = null
                        ),
                        Mode(
                            isPriceFixed = null,
                            label = "Standard",
                            code = "5",
                            freeDeliveryThresholdAmount = null,
                            price = null
                        ),
                        Mode(
                            isPriceFixed = null,
                            label = "En magasin",
                            code = "RETPDV",
                            freeDeliveryThresholdAmount = null,
                            price = null
                        )
                    ),
                    type = null
                ),
                offerId = "91155",
                unitPrice = 0.0,
                price = 675.0,
                state = "Neuf",
                seller = Seller(
                    id = "2000",
                    name = "Boutique de test",
                    ratings = Ratings(rate = 0.toFloat(), reviewsCount = 0),
                    detailSeller = "https://int-mkt.mousquetaires.com/op/shops/Boutique de test-2000"
                ),
                prixBarre = null,
                quantity = 0,
                stock = 5555,
                benefits = emptyList(),
                ecoparticipationDeee = null
            ),
            SimilarOffer(
                bestOffer = true,
                itemId = "91156",
                itemParentId = "00cdc118-887e-4cf3-8320-5fa0cdd34e50",
                delivery = Delivery(
                    label = "Livraisons",
                    shippingPrice = 0.0,
                    shippingMode = "5",
                    modes = listOf(
                        Mode(
                            isPriceFixed = null,
                            label = "Express",
                            code = "2",
                            freeDeliveryThresholdAmount = null,
                            price = null
                        ),
                        Mode(
                            isPriceFixed = null,
                            label = "Livraison au pied du domicile",
                            code = "3",
                            freeDeliveryThresholdAmount = null,
                            price = null
                        ),
                        Mode(
                            isPriceFixed = null,
                            label = "Livraison dans la pièce de votre choix",
                            code = "4",
                            freeDeliveryThresholdAmount = null,
                            price = null
                        ),
                        Mode(
                            isPriceFixed = null,
                            label = "Standard",
                            code = "5",
                            freeDeliveryThresholdAmount = null,
                            price = null
                        ),
                        Mode(
                            isPriceFixed = null,
                            label = "En magasin",
                            code = "RETPDV",
                            freeDeliveryThresholdAmount = null,
                            price = null
                        )
                    ),
                    type = null
                ),
                offerId = "91156",
                unitPrice = 0.0,
                price = 646.0,
                state = "Neuf",
                seller = Seller(
                    id = "2000",
                    name = "Boutique de test",
                    ratings = Ratings(rate = 0.toFloat(), reviewsCount = 0),
                    detailSeller = "https://int-mkt.mousquetaires.com/op/shops/Boutique de test-2000"
                ),
                prixBarre = null,
                quantity = 0,
                stock = 5555,
                benefits = emptyList(),
                ecoparticipationDeee = null
            )
        ),
        state = "Neuf",
        benefits = emptyList(),
        seller = Seller(
            id = "2000",
            name = "Boutique de test",
            ratings = Ratings(rate = 0.toFloat(), reviewsCount = 0),
            detailSeller = "https://int-mkt.mousquetaires.com/op/shops/Boutique de test-2000"
        )
    ),
    isMarketPlace = true,
    offers = emptyList(),
    typeLot = null,
    lotItemQuantity = null,
    lotId = null,
    productsLotList = emptyList(),
    standardProductScoreInnit = null,
    customProductScoreInnit = null,
    libelleGrammage = null,
    weightUnit = null,
    provider = null,
    isRecommended = false
)
