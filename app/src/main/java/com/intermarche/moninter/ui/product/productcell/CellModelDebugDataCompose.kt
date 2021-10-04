package com.intermarche.moninter.ui.compose

import android.graphics.Color
import com.intermarche.moninter.domain.AddToCartRules
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.utils.android.toSpannable

val previewProduct1 = Product(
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
        privateData = "private data",
        benefits = arrayListOf(),
        universeId = 12,
        pictograms = arrayListOf(
                Product.Pictogram(
                        15465,
                        6,
                        "Qualité",
                        "https://driveimg1.intermarche.com/fr/Ressources/images/publication/19457.jpg",
                        1,
                        ""
                )
        ),
        imageUrl = null,
        familyId = 1,
        shelveId = 35,
        isAvailableInStore = true,
        collector = null,
        imageUrls = emptyList(),
        idProduitNtf = "",
        category = "CAT 2",
        isMarketPlace = false,
        hasAlternatives = true,
        addToCartRules = AddToCartRules(true, true, true, true, true),
        standardProductScoreInnit = ProductScoreInnit(
                23f,
                "bad",
                ScoreLevel("#FFBD24", null, null, null, null, null)
        )
)

val previewCell1 = CellProductModel(
        previewProduct1,
        0,
        "2",
        "Description",
        "15$",
        "52$",
        "21$/kg",
        UiBenefit(
                Color.parseColor("#1F9849"),
                "10€".toSpannable(),
                "en avantage carte".toSpannable(),
                1
        ),
        null,
        null,
        arrayListOf(),
        "",
        null,
        null,
        null
)

val previewProduct2 = Product(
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
        privateData = "private data",
        benefits = emptyList(),
        universeId = 12,
        pictograms = arrayListOf(
                Product.Pictogram(
                        15465,
                        6,
                        "Qualité",
                        "https://driveimg1.intermarche.com/fr/Ressources/images/publication/19457.jpg",
                        1,
                        ""
                )
        ),
        imageUrl = null,
        familyId = 1,
        shelveId = 35,
        isAvailableInStore = false,
        collector = null,
        imageUrls = emptyList(),
        idProduitNtf = "",
        category = "CAT 2",
        isMarketPlace = false,
        addToCartRules = AddToCartRules(true, true, true, true, true),
        standardProductScoreInnit = ProductScoreInnit(
                23f,
                "bad",
                ScoreLevel("#FFBD24", null, null, null, null, null)
        )
)

val previewCell2 = CellProductModel(
        previewProduct2,
        0,
        "",
        "Description",
        "45$",
        null,
        null,
        null,
        null,
        null,
        arrayListOf(),
        "",
        null,
        null,
        null
)


val previewProduct3 = Product(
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
        type = Product.ProductType.PPV,
        priceUnitLabel = "€/Kilo",
        isCumbersome = false,
        privateData = "private data",
        benefits = emptyList(),
        universeId = 12,
        pictograms = arrayListOf(
                Product.Pictogram(
                        15465,
                        6,
                        "Qualité",
                        "https://driveimg1.intermarche.com/fr/Ressources/images/publication/19457.jpg",
                        1,
                        ""
                )
        ),
        imageUrl = null,
        familyId = 1,
        shelveId = 35,
        isAvailableInStore = true,
        collector = null,
        imageUrls = emptyList(),
        idProduitNtf = "",
        category = "CAT 2",
        isMarketPlace = false,
        addToCartRules = AddToCartRules(true, true, true, true, true),
        standardProductScoreInnit = null
)

val previewCell3 = CellProductModel(
        previewProduct3,
        0,
        "2",
        "Description",
        "15$",
        "52$",
        "21$/kg",
        UiBenefit(
                Color.parseColor("#7a0d9b"),
                "2 + 1".toSpannable(),
                "gratuit".toSpannable(),
                1
        ),
        null,
        null,
        arrayListOf(),
        "Origine France",
        null,
        null,
        null
)

val previewProduct4 = Product(
        idProduit = "3571492480009",
        brand = "labeyrie",
        label = "Saumon fumé BIO",
        conditioning = "La barquette de 4 tranches ",
        volume = 660,
        initialPrice = 7.43,
        pricePerUnit = 7.43,
        firstQuantityIncrement = 1,
        quantityIncrement = 1,
        maxQuantityIncrementCount = 99,
        stock = 500,
        isSubstitutable = true,
        type = Product.ProductType.PUV,
        priceUnitLabel = "€/Kilo",
        isCumbersome = false,
        privateData = "private data",
        benefits = emptyList(),
        universeId = 12,
        pictograms = arrayListOf(),
        imageUrl = null,
        familyId = 1,
        shelveId = 35,
        isAvailableInStore = true,
        collector = null,
        imageUrls = emptyList(),
        idProduitNtf = "",
        category = null,
        isMarketPlace = false,
        addToCartRules = AddToCartRules(true, true, true, true, true),
        standardProductScoreInnit = ProductScoreInnit(
                -1f,
                "bad",
                ScoreLevel("#FFBD24", null, null, null, null, null)
        )
)

val previewCell4 = CellProductModel(
        previewProduct4,
        1,
        "1",
        "Description",
        "45$",
        null,
        null,
        UiBenefit(
                Color.parseColor("#e30613"),
                "5€".toSpannable(),
                "de réduction immédiate".toSpannable(),
                1
        ),
        null,
        null,
        arrayListOf(),
        "",
        null,
        null,
        null
)

val previewCell5 = CellProductModel(
        previewProduct1,
        1,
        "1",
        "Description",
        "12$",
        null,
        null,
      null,
        null,
        null,
        arrayListOf(),
        "",
        null,
        null,
        null
)

val listPreviewCells = arrayListOf(previewCell1, previewCell2, previewCell3, previewCell4, previewCell5)

val listenerCell: (actions: CellProductActions, cellProductModel: CellProductModel?) -> Unit = { action, cell -> }
