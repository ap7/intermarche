package com.intermarche.moninter.data.network.store.prospectus

import com.intermarche.moninter.data.network.product.toBenefit
import com.intermarche.moninter.data.network.product.toType
import com.intermarche.moninter.data.network.store.prospectus.ProspectusResponseJson.ProspectusJson
import com.intermarche.moninter.data.network.store.prospectus.ProspectusResponseJson.ProspectusJson.ProspectusDoublePageJson.ProspectusPageJson
import com.intermarche.moninter.data.network.store.prospectus.ProspectusResponseJson.ProspectusJson.ProspectusDoublePageJson.ProspectusPageJson.ProspectusZoomJson
import com.intermarche.moninter.data.network.toDomain
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus.ProspectusPage
import com.intermarche.moninter.domain.store.prospectus.Prospectus.ProspectusPage.Zoom
import com.intermarche.moninter.domain.store.prospectus.ProspectusFilters
import com.intermarche.moninter.domain.store.prospectus.ProspectusProduct
import com.intermarche.moninter.domain.store.prospectus.ProspectusProducts
import com.intermarche.moninter.domain.store.prospectus.ProspectusUniverse
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.utils.nullIfEmpty
import com.intermarche.moninter.utils.toZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

internal fun HomeProspectusResponseJson.HomeProspectusJson.toHomeProspectus(isNewApiEnabled: Boolean) = HomeProspectus(name = name,
                                                                                                                       thumbnailUrl = thumbnailUrl,
                                                                                                                       validityStartDate = validityStartDate.toDate(isNewApiEnabled),
                                                                                                                       validityEndDate = validityEndDate.toDate(isNewApiEnabled),
                                                                                                                       catalogUrl = catalogUrl,
                                                                                                                       catalogId = catalogId)

private fun String.toDate(isNewApiEnabled: Boolean) = if (isNewApiEnabled) toZonedDateTime() else toZonedDateTime(DATE_FORMATTER)
private val DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmssZ")


internal fun ProspectusJson.toProspectus() = Prospectus(pages.flatMap { it.doublepage }
                                                                .distinctBy { it.prospectusPageUrl }
                                                                .mapIndexed { index: Int, prospectusPageJson: ProspectusPageJson -> ProspectusPage(prospectusPageJson.prospectusPageUrl, index, prospectusPageJson.zooms.map { it.toZoom() }) })

internal fun ProspectusZoomJson.toZoom() = Zoom(x, y, height, width, mainImageUrl?:"", srcMiddleUrl?:"", id, info, mecaResult, productEAN = productEan, weightIncrement = weightIncrement, maxCartQuantity = maxCartQuantity, stock = stock, minimumWeight = minimumWeight, order = order, addToCartRules = addToCartRulesJson?.toDomain(), price = price, unitPrice = unitPrice, itemId = itemId.toString())


internal fun ProspectusProductListResponseJson.toProspectusProducts(): ProspectusProducts {
    val products = this.products.map { it.toProspectusProduct() }

    val filterList = mutableListOf<Query.Filter>()
    filterList.addAll(this.marks.mapIndexed { index, name ->
        Query.Filter(id = "brand-${name}", type = Query.Filter.Type.BRAND, name = name,productCount = null,
                Query.FilterState.ENABLED)
    })

    filterList.addAll(this.universes.mapIndexed{ index, prospectusUniverseJson ->
        Query.Filter(
            id = "${prospectusUniverseJson.id ?: 0}",
            Query.Filter.Type.UNIVERSE,
            name = prospectusUniverseJson.name ?: "",
            productCount = null,
            state = Query.FilterState.ENABLED)
    })

   return ProspectusProducts(products, filterList)
}


private fun ProspectusProductJson.toProspectusProduct(): ProspectusProduct {
    val productType = type?.toType()
    val quantityIncrement = pviIncrement ?: 0
    return ProspectusProduct(
            id = metadata?.technicalId ?: productId ?: System.currentTimeMillis(),
            ean13 = ean13,
            itemId = itemId?.toString(),
            price = price ?: priceLegacy?.toDoubleSafe(),
            mentions = mentions.nullIfEmpty(),
            advantage = benefits?.first()?.toBenefit(if (FeatureFlippingConfig.isProspectusItmEnabled()) DateTimeFormatter.ISO_OFFSET_DATE_TIME else DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmssZ")),
            conditioning = packaging.nullIfEmpty(),
            origin = origin.nullIfEmpty(),
            universeId = universeId,
            universe = universe,
            oldPrice = strikethroughPrice ?: strikethroughPriceLegacy?.toDoubleSafe(),
            brand = brand,
            label = label ?: "",
            type = productType,
            maxQuantityIncrementCount = maxAmount ?: 0,
            quantityIncrement = quantityIncrement,
            firstQuantityIncrement = (minWeight
                    ?: 0).let { if (it == 0 || productType != PVI) quantityIncrement else it },
            fullDescription = makeDescription(description, description2, description3),
            description = description,
            thumbnailUrl = images?.firstOrNull { it.thumb?.isNotBlank() ?: false }?.thumb,
            zoomImageUrl = images?.firstOrNull { it.zoom?.isNotBlank() ?: false }?.zoom,
            addToCartRules = addToCartRules.toDomain(),
            stock = stock,
            legalMention = legalNotice,
            pictograms = pictograms?.mapNotNull { it.middle },
            unitPrice = unitPrice,
            pricePerUnitLabel = unitSalesPriceType?.value
    )
}


private fun makeDescription(desc1: String?, desc2: String?, desc3: String?): String = listOf(desc1, desc2, desc3).filter { !it.isNullOrBlank() }.joinToString("\n")

fun String?.toDoubleSafe(): Double {
    return if (this.isNullOrEmpty()) {
        0.0
    } else {
        return try {
            this.toDouble() ?: 0.0
        } catch (e: Exception) {
            0.0
        }

    }
}
