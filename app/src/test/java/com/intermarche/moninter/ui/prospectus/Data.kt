package com.intermarche.moninter.ui.prospectus

import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.ProspectusBenefit
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus.ProspectusPage
import com.intermarche.moninter.domain.store.prospectus.ProspectusFilters
import com.intermarche.moninter.domain.store.prospectus.ProspectusProduct
import com.intermarche.moninter.domain.store.prospectus.ProspectusProducts
import com.intermarche.moninter.domain.store.prospectus.ProspectusUniverse
import com.intermarche.moninter.ui.product.Data
import org.threeten.bp.ZonedDateTime

class Data {
    val domain by lazy { Data.Domain() }

    class Domain {
        val prospectus by lazy {
            Prospectus((1..100).map { ProspectusPage(pageImageUrl = "page$it.jpg", position = it,zooms = emptyList()) })
        }

        val prospectusProducts = ProspectusProducts(
                products = listOf(
                        ProspectusProduct(1, "idProduit", "label", "brand", null, 10.0, 2, "Universe", "Description",null, "origin", "conditioning", "thumbnailUrl", "zoomImageUrl", "mentions" ,ProspectusBenefit(null, ZonedDateTime.now().plusYears(1)))
                ),
                filters = ProspectusFilters(
                        brands = listOf("brand"),
                        universes = listOf(ProspectusUniverse(2, "Universe"))
                )
        )

        fun prospectusProduct(
                id: Long,
                ean13: String? = "ean13_$id",
                label: String? = "label_$id",
                brand: String? = "brand_$id",
                price: Double? = 10.0,
                universeId: Int = 1,
                universe: String = "universe_$universeId",
                description: String = "Description_$id",
                origin: String? = "origin_$id",
                conditioning: String? = "conditioning_$id",
                thumbnailUrl: String? = "thumbnail_$id",
                zoomImageUrl: String? = "zoom_$id",
                mentions: String? = "mentions_$id",
                prospectusBenefit: Benefit? = null
        ) = ProspectusProduct(id, ean13, label, brand, null, price, universeId, universe, description,"", origin, conditioning, thumbnailUrl, zoomImageUrl, mentions, prospectusBenefit)
    }
}

fun List<ProspectusProduct>.toProducts() = ProspectusProducts(this, ProspectusFilters(
        brands = this.mapNotNull { it.brand }.distinct(),
        universes = this.map { ProspectusUniverse(it.universeId?:0, it.universe ?: "") }.distinct()
))
