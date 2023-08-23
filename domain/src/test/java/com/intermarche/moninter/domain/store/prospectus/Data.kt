package com.intermarche.moninter.domain.store.prospectus

import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.FilterType
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.utils.toZonedDateTime

object Data {
    val prospectusPage = Prospectus.ProspectusPage(
        pageImageUrl = "page0.jpg",
        position = 0,
    )

    val prospectus = Prospectus(
        pages = listOf(
            prospectusPage,
            prospectusPage.copy(position = 1),
        ),
        prospectusProducts = null,
        hasFilter = false,
    )

    val prospectusProduct = ProspectusProduct(
        id = 1,
        label = "Saumon Labeyrie",
        brand = "Labeyrie",
        price = 12.5,
        oldPrice = 13.5,
        universeId = 53,
        universe = "Saumon fumé",
        fullDescription = "C'est du bon saumon fumé\nTrès fumé",
        description = "C'est du bon saumon fumé",
        origin = "Suède - Norvège",
        ean13 = "516574987321876",
        conditioning = "Avec plein de déchets plastique",
        thumbnailUrl = "http://thumb.url",
        zoomImageUrl = "http://zoom.url",
        advantage = CurrentlyBenefit(
            4,
            startDate = null,
            expirationDate = "2020-12-03T10:15:30+01:00".toZonedDateTime(),
        ),
        mentions = "*Dans les magasins équipés d’un rayon traiteur traditionnel." +
            " (3)Espèces et origines des Saint- Jacques : Zygochlamys (Argentine, USA)," +
            " Chlamys opercularis (Royaume-Uni).",
        type = Product.ProductType.PU,
        pricePerUnitLabel = "Kg",
        firstQuantityIncrement = 1,
        maxQuantityIncrementCount = 10,
        quantityIncrement = 1,
    )

    private val searchData = com.intermarche.moninter.domain.product.search.Data()

    val prospectusProducts = ProspectusProducts(
        products = listOf(
            prospectusProduct,
            prospectusProduct.copy(id = 2),
        ),
        filters = listOf(
            searchData.filter11.copy(
                type = FilterType.BRAND,
                state = Query.FilterState.ENABLED,
            ),
            searchData.filter11.copy(
                type = FilterType.UNIVERSE,
                state = Query.FilterState.ENABLED,
            ),
        ),
    )
}
