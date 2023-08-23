package com.intermarche.moninter.domain.retailmedia

import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.NutritionFacts
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.details.ProductInfo
import com.intermarche.moninter.domain.product.details.ProductInformations
import com.intermarche.moninter.domain.product.details.ProductNutriscore
import com.intermarche.moninter.domain.product.details.ProductNutrition

class Data {
    val expectedDisplay by lazy {
        RetailMediaAd(
            template = TemplateRetailMediaFormat.DISPLAY,
            borderColor = "#f1f1f1",
            callToAction = CallToActionRetailMedia(
                backgroundColor = "#f1f2f1",
                backgroundHoverColor = "#f2f3f5",
                text = "CTA",
                textColor = "#f4f3f5",
                redirectionUrl = "redirectionUrl",
                shopId = "3010",
                textHoverColor = "#f6f3f5",
            ),
            productsRetailMedia = emptyList(),
            brandImageUrl = null,
            bannerImageUrl = "image",
            clickTrackers = emptyList(),
            title = "test",
            auctionId = "123",
            impressionTrackers = emptyList(),
        )
    }
    val expectedDiptyqueV2 by lazy {
        RetailMediaAd(
            template = TemplateRetailMediaFormat.DIPTYQUEV2,
            borderColor = "#f1f1f1",
            callToAction = CallToActionRetailMedia(
                backgroundColor = "#f1f2f1",
                backgroundHoverColor = "#f2f3f5",
                text = "CTA",
                textColor = "#f4f3f5",
                redirectionUrl = "redirectionUrl",
                shopId = "3010",
                textHoverColor = "#f6f3f5",
            ),
            productsRetailMedia = listOf(
                ProductRetailMedia(
                    productIds = listOf("1", "2", "3"),
                    callToAction = null,
                ),
                ProductRetailMedia(
                    productIds = listOf("5", "6", "7"),
                    callToAction = null,
                ),
            ),
            impressionTrackers = emptyList(),
            auctionId = "123",
            title = "test",
            clickTrackers = emptyList(),
            brandImageUrl = "brand",
            bannerImageUrl = "banner",
        )
    }

    val expectedDiptyque by lazy {
        RetailMediaAd(
            template = TemplateRetailMediaFormat.DIPTIQUEV1,
            borderColor = "#f1f1f1",
            callToAction = CallToActionRetailMedia(
                backgroundColor = "#f1f2f1",
                backgroundHoverColor = "#f2f3f5",
                text = "CTA",
                textColor = "#f4f3f5",
                redirectionUrl = "redirectionUrl",
                shopId = "3010",
                textHoverColor = "#f6f3f5",
            ),
            productsRetailMedia = listOf(
                ProductRetailMedia(
                    productIds = listOf("1", "2", "3"),
                    callToAction = null,
                ),
                ProductRetailMedia(
                    productIds = listOf("5", "6", "7"),
                    callToAction = null,
                ),
            ),
            impressionTrackers = emptyList(),
            auctionId = "123",
            title = "test",
            clickTrackers = emptyList(),
            brandImageUrl = "brand",
            bannerImageUrl = "banner",
        )
    }
    val excetQuadriptique by lazy {
        expectedDiptyque.copy(template = TemplateRetailMediaFormat.QUADRIPTIQUE)
    }
    val product = Product(
        idProduit = "1",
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
        isCumbersome = false,
        imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
        privateData = "private data",
        benefits = emptyList(),
        universeId = 12,
        pictograms = emptyList(),
        familyId = 1,
        shelveId = 35,
        isAvailableInStore = true,
        collector = null,
        imageUrls = emptyList(),
        idProduitNtf = "",
    )
    val productDetails = ProductDetails(
        ProductInfo(
            ingredients = "Du lait, des oeufs, du boeuf",
            packaging = "Cellophane",
            producer = "M. Michu",
            allergens = listOf("oeufs", "lait"),
            legal = "Attention, peut contenir des traces de cornes.",
            notice = "Ouvrir la barquette. Manger.",
            advantages = "C'est bon le boeuf.",
        ),
        NutritionFacts(
            energyKCal = 12,
            carbohydrates = "12g",
            fat = "12g",
            fibers = "12g",
            polyols = "12g",
            salt = "12g",
            protein = "12g",
            energyKJ = 34,
            starch = "12g",
            sugar = "12g",
        ),
        product = product,
        nutriscore = ProductNutriscore(id = "1", label = "E", details = null),
        informations = ProductInformations("ProductInformations", "", emptyList()),
        nutrition = ProductNutrition(
            label = "ProductNutrition",
            pictoUrl = "",
            sections = emptyList(),
        ),
        origin = null,
        ecoparticipationDeee = 3.9,
        productBrandImage = "brandImageUrl",
        idTypeStockage = "3",
        customProductScoreInnit = null,
        standardProductScoreInnit = null,
        productHeterogeneous = emptyList(),
    )
}
