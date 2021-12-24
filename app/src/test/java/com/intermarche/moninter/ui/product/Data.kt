package com.intermarche.moninter.ui.product

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ProductMarketPlace
import com.intermarche.moninter.domain.product.Ratings
import com.intermarche.moninter.domain.product.Vendeur
import com.intermarche.moninter.domain.product.details.NutritionFacts
import com.intermarche.moninter.domain.product.details.ORIGIN_INFO_KEY
import com.intermarche.moninter.domain.product.details.OriginInfo
import com.intermarche.moninter.domain.product.details.OriginInfosProductType
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.details.ProductInfo
import com.intermarche.moninter.domain.product.details.ProductInformations
import com.intermarche.moninter.domain.product.details.ProductNutriscore
import com.intermarche.moninter.domain.product.details.ProductNutrition

class Data {

    val domain by lazy { Data.Domain() }

    class Domain {

        val product = Product(
            idProduit = "3571492480009",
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
            idProduitNtf = ""
        )
        val offerId = "091313"
        val marketPlace = ProductMarketPlace(
            delivery = null,
            offerId = offerId,
            offers = emptyList(),
            seller = Vendeur(name = "Test", ratings = Ratings(3.5F, 12), detailSeller = ""),
            state = "Neuf",
            benefits = emptyList()
        )

        val productDetails = ProductDetails(
            ProductInfo(
                ingredients = "Du lait, des oeufs, du boeuf",
                origin = OriginInfosProductType(
                    listOf(
                        OriginInfo(ORIGIN_INFO_KEY.ORIGIN, "France"),
                        OriginInfo(ORIGIN_INFO_KEY.CALIBRE, "1/3")
                    )
                ),
                packaging = "Cellophane",
                producer = "M. Michu",
                allergens = listOf("oeufs", "lait"),
                legal = "Attention, peut contenir des traces de cornes.",
                notice = "Ouvrir la barquette. Manger.",
                advantages = "C'est bon le boeuf."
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
                sugar = "12g"
            ),
            product = product,
            nutriscore = ProductNutriscore(id = "1", label = "E", details = null),
            informations = ProductInformations("ProductInformations", "", emptyList()),
            nutrition = ProductNutrition(
                label = "ProductNutrition",
                pictoUrl = "",
                sections = emptyList()
            ),
            origin = null,
            ecoparticipationDeee = 3.9,
            productBrandImage = "brandImageUrl",
            idTypeStockage = "3",
            customProductScoreInnit = null,
            standardProductScoreInnit = null,
            productHeterogeneous = emptyList()
        )

        val itemsWithCumbersome = listOf(
            ShoppingCart.Item(
                product = product.copy(idProduit = "1", isCumbersome = false),
                quantityIncrementCount = 3,
                acceptsSubstitution = product.isSubstitutable,
                isSynced = true
            ),
            ShoppingCart.Item(
                product = product.copy(idProduit = "2", isCumbersome = true),
                quantityIncrementCount = 2,
                acceptsSubstitution = product.isSubstitutable,
                isSynced = true
            ),
            ShoppingCart.Item(
                product = product.copy(idProduit = "3", isCumbersome = false),
                quantityIncrementCount = 4,
                acceptsSubstitution = product.isSubstitutable,
                isSynced = true
            )
        )
        val itemsWithoutCumbersome = listOf(
            ShoppingCart.Item(
                product = product.copy(idProduit = "1", isCumbersome = false),
                quantityIncrementCount = 3,
                acceptsSubstitution = product.isSubstitutable,
                isSynced = true
            ),
            ShoppingCart.Item(
                product = product.copy(idProduit = "2", isCumbersome = false),
                quantityIncrementCount = 2,
                acceptsSubstitution = product.isSubstitutable,
                isSynced = true
            ),
            ShoppingCart.Item(
                product = product.copy(idProduit = "3", isCumbersome = false),
                quantityIncrementCount = 4,
                acceptsSubstitution = product.isSubstitutable,
                isSynced = true
            )
        )
    }
}
