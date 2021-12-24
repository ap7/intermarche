package com.intermarche.moninter.ui.prospectus

import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus.ProspectusPage
import com.intermarche.moninter.domain.store.prospectus.ProspectusProduct
import com.intermarche.moninter.domain.store.prospectus.ProspectusProducts
import com.intermarche.moninter.ui.product.Data
import org.threeten.bp.ZonedDateTime

class Data {
    val domain by lazy { Data.Domain() }

    class Domain {
        val prospectus by lazy {
            Prospectus(
                (1..100).map {
                    ProspectusPage(
                        pageImageUrl = "page$it.jpg",
                        position = it,
                        zooms = emptyList()
                    )
                }
            )
        }

        val brandFilter = Query.Filter("1", Query.Filter.Type.BRAND, "nom11", 2)
        val universeFilter = Query.Filter("2", Query.Filter.Type.UNIVERSE, "Bio", 3)

        val prospectusProducts = ProspectusProducts(
            products = listOf(
                ProspectusProduct(
                    2,
                    ean13 = "idProduit",
                    label = "label",
                    brand = "brand",
                    itemId = null,
                    oldPrice = 10.0,
                    price = 2.0,
                    universe = "Universe",
                    description = "Description",
                    origin = "origin",
                    conditioning = "conditioning",
                    thumbnailUrl = "thumbnailUrl",
                    zoomImageUrl = "zoomImageUrl",
                    mentions = "mentions",
                    firstQuantityIncrement = 0,
                    maxQuantityIncrementCount = 10,
                    stock = 99,
                    advantage = CurrentlyBenefit(null, ZonedDateTime.now().plusYears(1)),
                    type = PU,
                    fullDescription = "fullDescription",
                    pricePerUnitLabel = "Kg",
                    universeId = 2,
                    quantityIncrement = 0
                )
            ),
            filters = listOf(
                brandFilter.copy(name = "brand"),
                universeFilter.copy(id = "2", name = "Universe")
            )
        )

        fun prospectusProduct(
            id: Long,
            ean13: String? = "ean13_$id",
            label: String = "label_$id",
            brand: String? = "brand_$id",
            price: Double? = 10.0,
            oldPrice: Double? = null,
            universeId: Int = 1,
            universe: String = "universe_$universeId",
            description: String = "Description_$id",
            origin: String? = "origin_$id",
            conditioning: String? = "conditioning_$id",
            thumbnailUrl: String? = "thumbnail_$id",
            zoomImageUrl: String? = "zoom_$id",
            mentions: String? = "mentions_$id",
            prospectusBenefit: Benefit? = null
        ) = ProspectusProduct(
            id,
            ean13,
            label = label,
            brand = brand,
            itemId = null,
            price = price,
            universeId = universeId,
            universe = universe,
            description = description,
            fullDescription = "",
            origin = origin,
            conditioning = conditioning,
            thumbnailUrl = thumbnailUrl,
            zoomImageUrl = zoomImageUrl,
            mentions = mentions,
            advantage = prospectusBenefit,
            maxQuantityIncrementCount = 100,
            firstQuantityIncrement = 0,
            pricePerUnitLabel = "Kg",
            type = PU,
            quantityIncrement = 0,
            oldPrice = oldPrice
        )
    }
}
