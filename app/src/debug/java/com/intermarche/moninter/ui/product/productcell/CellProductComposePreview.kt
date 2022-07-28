package com.intermarche.moninter.ui.product.productcell

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Divider
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.BenefitType
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.details.FlashSale
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import com.intermarche.moninter.domain.product.details.TYPE_FLASH_SALE
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme

val cellProductFixtureEmpty = CellProductUiState(
    renderingMode = CellProductCartRendering.NONE,
    idProduit = "",
    imageUrl = null,
    isAvailable = false,
    category = null,
    volumeLabel = null,
    scoreInnit = null,
    scoreColor = null,
    brand = null,
    label = "",
    conditioning = null,
    productOrigin = "",
    pictoUrl1 = null,
    pictoUrl2 = null,
    benefit = null,
    isMarketPlace = false,
    hasAlternatives = false,
    quantityLabel = "",
    shoppingListAllowed = false,
    quantity = 0,
    price = null,
    customOffer = false,
    francoScoreUrl = null,
    marketPlaceDelivery = null,
    marketPlaceSeller = null,
    collector = null,
    unitsPerWeight = null,
)

fun CellProductUiState.fixtureBasic() = copy(
    imageUrl = "https://driveimg1.intermarche.com/fr/Content/images/boitmal/produit/zoom/4012579E5B6D43A5471FDD156DA15200.jpg", // PlaceHolder 256x256
    shoppingListAllowed = true,
    isAvailable = true
)

fun CellProductUiState.fixtureQuantityPU() = copy(
    label = "$label, Quantité 2 (PU)",
    quantityLabel = "2",
    quantity = 0
)

// TODO : Quantity PVI.

// - trad (origine, catégorie, picker) (décliner plusieurs poids)
fun CellProductUiState.fixtureTrad() = copy(
    label = "$label, produit Trad",
    // conditioning = "en vrac - à partir de 120g environ (soit 1 tomate)",
    productOrigin = "FRANCE",
    category = "1",
    unitsPerWeight = "1 banane(s)",
//    price = ProductPriceModel(
//        hasBenefit = false,
//        price = "0,60 €",
//        strikeThroughPrice = null,
//        pricePerUnit = "4,99 €/Kg"
//    )
)

fun CellProductUiState.fixturePU(quantity: Int = 0) = copy(
    label = "$label, Prix Unitaire",
    conditioning = "la boite de 480 g net égoutté",
    quantity = 0,
    quantityLabel = "$quantity",
    price = ProductPriceModel(
        hasBenefit = false,
        price = "1,08 €",
        strikeThroughPrice = null,
        pricePerUnit = "2,25 €/Kg"
    )
)

fun CellProductUiState.fixturePVI() = copy(
    label = "$label, Prix Variable Intervales",
    conditioning = "en vrac - à partir de 120g environ (soit 1 tomate)",
    price = ProductPriceModel(
        hasBenefit = false,
        price = "0,60 €",
        strikeThroughPrice = null,
        pricePerUnit = "4,99 €/Kg"
    )
)

fun CellProductUiState.fixturePUP() = copy(
    label = "$label, Prix Unitaire Poids",
    conditioning = "la barquette de 500g environ",
    price = ProductPriceModel(
        hasBenefit = false,
        price = "3,02 €",
        strikeThroughPrice = null,
        pricePerUnit = "6,04 €/Kg"
    )
)

fun CellProductUiState.fixturePUV() = copy(
    label = "$label, Prix Unitaire Volume",
    conditioning = "la brique de 75cl",
    volumeLabel = "75cl",
    price = ProductPriceModel(
        hasBenefit = false,
        price = "2,00 €",
        strikeThroughPrice = null,
        pricePerUnit = "2,67 €/L"
    )
)

fun CellProductUiState.fixturePPV() = copy(
    label = "$label, Prix Poids Variable",
    conditioning = "à la coupe, à partir de 600g environ ",
    price = ProductPriceModel(
        hasBenefit = false,
        price = "14,97 €",
        strikeThroughPrice = null,
        pricePerUnit = "24,95 €/Kg"
    )
)

fun CellProductUiState.fixturePriceMax() = copy(
    label = "$label, Prix Max",
    conditioning = "à la coupe, à partir de 600g environ ",
    price = ProductPriceModel(
        hasBenefit = true,
        price = "88 888,88 €",
        strikeThroughPrice = "99 999,99 €",
        pricePerUnit = "99 999,99 €/Kg"
    )
)

// - Score Innit produit à l'unité
fun CellProductUiState.fixtureScoreInnit() = copy(
    label = "$label, Score Innit",
    scoreInnit = ProductScoreInnit(
        score = 23f,
        keyRating = "bad",
        scoreLevel = ScoreLevel(
            color = "#CC0000",
            labelHeader = null,
            labelDescription = null,
            key = null,
            min = null,
            max = null
        )
    )
)

// - Score Innit produit à éviter
// -X% sur le 2eme (LotVirtuel PourCenTage)
fun CellProductUiState.fixtureLvPct() = copy(
    label = "$label, -X% sur le 2eme (LotVirtuel PourCenTage)",
    benefit = BundleDiscount(
        type = BundleDiscount.Type.PERCENTAGE,
        value = 25.0,
        amount = 0.23,
        bundleSize = 2,
        maxAllowedCount = 99,
        expirationDate = null, // 2050 ....
        flashSale = null,
        startDate = null // 2016 ...
    ),
    price = price?.copy(hasBenefit = true)
)

// -X€ sur le 2eme
fun CellProductUiState.fixtureLvDevise() = copy(
    label = "$label, -X€ sur le 2eme (LotVirtuel Devise)",
    benefit = BundleDiscount(
        type = BundleDiscount.Type.AMOUNT,
        value = 1.0,
        amount = 0.15,
        bundleSize = 3,
        maxAllowedCount = 99,
        expirationDate = null, // 2050 ....
        flashSale = null,
        startDate = null // 2016 ...
    ),
    price = price?.copy(hasBenefit = true)
)

// - lot 2+1 LotVirtuelsUnite
fun CellProductUiState.fixtureLvUnite() = copy(
    label = "$label, lot 2+1 LotVirtuelsUnite",
    benefit = BundleDiscount(
        type = BundleDiscount.Type.AMOUNT,
        value = null,
        amount = 0.5,
        bundleSize = 3,
        maxAllowedCount = 99,
        expirationDate = null, // 2050 ....
        flashSale = null,
        startDate = null // 2016 ...
    ),
    price = price?.copy(hasBenefit = true)
)

// - RI € RemiseImmediate
fun CellProductUiState.fixtureRiDevise() = copy(
    label = "$label, RI € (Remise Immediate Devise)",
    benefit = ImmediateReduction(
        type = BenefitType.AMOUNT,
        value = null,
        amount = 0.66,
        maxAllowedCount = 99,
        expirationDate = null, // 2050 ....
    ),
    price = ProductPriceModel(
        hasBenefit = false,
        price = "0,83 €",
        strikeThroughPrice = "1,49 €",
        pricePerUnit = "0,83 €/Pièce"
    )
)

// - RI % Remise Immediate PourCenTage
fun CellProductUiState.fixtureRiPct() = copy(
    label = "$label, RI % (Remise Immediate PourCentage)",
    benefit = ImmediateReduction(
        type = BenefitType.PERCENTAGE,
        value = 35.0,
        amount = 0.25,
        maxAllowedCount = 99,
        expirationDate = null, // 2050 ....
    ),
    price = ProductPriceModel(
        hasBenefit = false,
        price = "0,45 €",
        strikeThroughPrice = "0,70 €",
        pricePerUnit = "0,23 €/Kg"
    )
)

// - vente flash
// - RI % Remise Immediate PourCenTage
fun CellProductUiState.fixtureFlash() = copy(
    label = "$label, RI % + Vente Flash",
    benefit = ImmediateReduction(
        type = BenefitType.PERCENTAGE,
        value = 35.0,
        amount = 0.25,
        maxAllowedCount = 99,
        expirationDate = null, // 2050 ....
        flashSale = FlashSale(
            startCalendar = null, // now(),
            endCalendar = null, // now().plusYears(200),
            type = TYPE_FLASH_SALE.PLUSIEURS_JOURS
        )
    ),
    // Besoin du stock pour l'affichage flashSale <-- ex : 997
    price = ProductPriceModel(
        hasBenefit = false,
        price = "0,45 €",
        strikeThroughPrice = "0,70 €",
        pricePerUnit = "0,23 €/Kg"
    )
)

// - en ce moment
fun CellProductUiState.fixtureNow() = copy(
    label = "$label, en ce moment",
    benefit = CurrentlyBenefit(
        maxAllowedCount = 99,
        expirationDate = null // 2050 ....
    ),
    price = price?.copy(hasBenefit = true)
)

// - AC %
fun CellProductUiState.fixtureAcPct() = copy(
    label = "$label, AC % (Avantage Client  Pourcentage",
    benefit = LoyaltyCardBenefit(
        type = BenefitType.PERCENTAGE,
        value = 5.0,
        amount = 0.154,
        maxAllowedCount = 99,
        expirationDate = null, // 2050 ....
    ),
    price = price?.copy(hasBenefit = true)
)

// - AC €
fun CellProductUiState.fixtureAcAmount() = copy(
    label = "$label, AC € (Avantage Client Devise",
    benefit = LoyaltyCardBenefit(
        type = BenefitType.AMOUNT,
        value = null,
        amount = 0.5,
        maxAllowedCount = 99,
        expirationDate = null, // 2050 ....
    ),
    price = price?.copy(hasBenefit = true)
)

// TODO : - lot hétérogène

// - vignette
fun CellProductUiState.fixtureCollector() = copy(
    label = "$label, Vignette",
    collector = Product.Collector(
        collectorLabel = "Pyrex",
        collectorIcon = "https://ecorct5-img1.intermarche.com/fr/Ressources/images/publication/27189.png",
        collectorPoint = 3
    )
)

fun CellProductUiState.fixtureFrancoScore() = copy(
    francoScoreUrl = "https://ecorct5-img1.intermarche.com/fr/Ressources/images/Labels-Francoscore/FRANCOSCORE_32.png"
)

fun CellProductUiState.fixtureBio() = copy(
    label = "$label, label Bio",
    pictoUrl1 = "https://ecorct5-img1.intermarche.com/fr/Ressources/images/publication/27189.png"
    // PLaceHolder 100x100
)

fun CellProductUiState.fixtureQuali2() = copy(
    label = "$label, labels bio et producteur d'ici",
    pictoUrl1 = "https://ecorct5-img1.intermarche.com/fr/Ressources/images/publication/27189.png",
    pictoUrl2 = "https://ecorct5-img1.intermarche.com/fr/Ressources/images/publication/27189.png"
    // PLaceHolder 100x100
)

// - produit indispo
fun CellProductUiState.fixtureIndispo() = copy(
    label = "$label, indisponible",
    isAvailable = false
)

// - MKP
fun CellProductUiState.fixtureMkp() = copy(
    label = "$label, Produit Marketplace",
    isMarketPlace = true,
    marketPlaceSeller = "Boutique de test",
    marketPlaceDelivery = "Livraison gratuite à domicile"
)

fun CellProductUiState.fixtureComment() = copy(
    label = "$label, Commentaire",
    hasComment = true
)

// - itm sans promo ni picto qualité sans prix barré
var cellProductFixtureMin = cellProductFixtureEmpty
    .fixtureBasic()
    .fixturePU()

// - cas max réaliste (picto quali x 2, vignettes, promo, Innit, prix max 99 999,99)
val cellProductFixtureMax = cellProductFixtureEmpty
    .fixtureBasic()
    .fixturePUV()
    .fixtureQuali2()
    .fixtureFrancoScore()
    .fixtureFlash()
    .fixtureScoreInnit()
    .fixturePriceMax()
    .fixtureTrad()
    .fixtureComment()
    .fixtureCollector()
    .fixtureRiPct()
// .fixtureLvDevise()

val cellProductFixtureMkp = cellProductFixtureEmpty
    .fixtureBasic()
    .fixtureMkp()
    .fixturePU()

// - cas max fake (picto quali x 2, vignettes, promo, Innit, prix max 99 999,99, origine, catégorie, MKP)
val cellProductFixtureToMuch = cellProductFixtureMax.fixtureMkp()

private val typicalProducts = listOf(
    cellProductFixtureToMuch,
    cellProductFixtureMax,
    cellProductFixtureMkp,
    cellProductFixtureMin,
)

@Composable
private fun CellProductList(
    renderingMode: CellProductCartRendering,
    models: List<CellProductUiState> = typicalProducts
) {

    MonInterTheme {
        LazyColumn {
            items(
                models.map {
                    it.copy(
                        renderingMode = renderingMode,
                        brand = renderingMode.name
                    )
                }
            ) { model ->
                CellProduct(
                    state = model,
                    listener = { _, _ -> },
                    listActionsOverflow = arrayListOf(Pair(stringResource(id = R.string.delete), {}))
                )
                Divider(color = ItmColors.stroke)
            }
        }
    }
}

//    CART
//      -> AlternativesProductsCompose (main et list) : AlternativesActivityProductList
//      -> CellProductCompose <-- defaut value.
//      -> QuickShopping.CreateFavouritesProductsView --> QuickShoppingActivity
//      -> QuickShopping.CreateLastOrderView --> QuickShoppingActivity
//      -> ScanHistoryCompose --> ScanHistoryActivity
//    ALTERNATIVES,
//    ALTERNATIVES_HISTORY -> BilanConsoProductsByScoreCompose.ProductsByScoreList : BilanConsoProductByScoreActivity
//    HISTORY,
//    CUMBERSOME -> CellProductReadOnly // Cumbersome products popup in DeliveryMode Drive24

@Composable
@Preview
fun PresentShelfCellProduct() {
    CellProductList(CellProductCartRendering.SHELF)
}

@Composable
@Preview
fun PresentCartCellProduct() {

    val fixtures = listOf(
        cellProductFixtureToMuch,
        cellProductFixtureMax,

        cellProductFixtureEmpty
            .fixtureBasic()
            .fixturePU(), // No volume label on image
        // No CAT. label
        cellProductFixtureEmpty
            .fixtureBasic()
            .fixturePUV() // Volume label on image
            .fixtureTrad() // CAT. 1 label
            .fixtureQuali2() // Bio + Producteur ici
            .fixtureCollector()
            // .fixtureLvDevise()
            .fixturePriceMax()
            .fixtureComment(),
        cellProductFixtureEmpty
            .fixtureBasic()
            .fixtureMkp()

    )
    // mkp
    CellProductList(CellProductCartRendering.CART, fixtures)
}

@Composable
@Preview
fun PresentCartUnvailableProduct() {
    val products = typicalProducts.map { it.copy(isAvailable = false) }
    CellProductList(CellProductCartRendering.CART, products)
}

@Composable
@Preview
fun PresentAlternativeHistoryCellProduct() {
    CellProductList(
        CellProductCartRendering.ALTERNATIVES_HISTORY,
        typicalProducts.map { it.fixtureQuantityPU() }
    )
}

@Composable
@Preview
fun PresentCumbersomeCellProduct() {
    CellProductList(
        CellProductCartRendering.CUMBERSOME,
        typicalProducts.map { it.fixtureQuantityPU() }
    )
}

@Composable
@Preview
fun CellProductExceededQuantity() {
    val cellProductFixtureExceededItem = cellProductFixtureEmpty.copy(
        imageUrl = cellProductFixtureMin.imageUrl,
        label = cellProductFixtureMin.label,
        brand = cellProductFixtureMin.brand,
        conditioning = cellProductFixtureMin.conditioning,
        quantityLabel = "0",
        quantity = 0,
        isAvailable = false
    )
    MonInterTheme {
        CellProductForDialogs(cellProductFixtureExceededItem)
    }
}
