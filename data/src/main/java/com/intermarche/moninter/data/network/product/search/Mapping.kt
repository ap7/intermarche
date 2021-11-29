package com.intermarche.moninter.data.network.product.search

import com.intermarche.moninter.data.network.cart.Catalogue.MKP
import com.intermarche.moninter.data.network.cart.Catalogue.PDV
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.data.network.product.toProducts
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.*
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal

internal fun Query.toJson(isList: Boolean = false) = ProductSearchRequestJson(keyword = if (isList) null else text,
                                                                              filters = filters.map { it.toJson() },
                                                                              sortCriteria = sortCriteria.toJson(),
                                                                              sortOrder = sortOrder.toJson(),
                                                                              page = pageIndex,
                                                                              pageSize = pageSize,
                                                                              category = if (isList) null else categoryId,
                                                                              catalog = if (isList) null else if (FeatureFlippingConfig.isMkpV2Enabled() || FeatureFlippingConfig.isMarketplaceEnabled()) listOf(PDV.value, MKP.value) else listOf(PDV.value))

internal fun Query.SortOrder.toJson(): String = when (this) {
    Query.SortOrder.ASCENDING -> "CROISSANT"
    Query.SortOrder.DESCENDING -> "DECROISSANT"
}

internal fun Query.SortCriteria.toJson(): String = when (this) {
    Query.SortCriteria.FAVOURITES -> "FAVORIS"
    Query.SortCriteria.RELEVANCE -> "PERTINENCE"
    Query.SortCriteria.PRICE -> "PRIX"
    Query.SortCriteria.PRICE_PER_KILO -> "PRIXKG"
    Query.SortCriteria.BRAND -> "MARQUE"
}

internal fun Query.Filter.Type.toJson(): Int = when (this) {
    BRAND -> 1
    CRITERIA -> 2
    PROMO -> 3
    CATEGORY -> 4
    UNIVERSE -> 5
}

internal fun Int.toFilterType(): Query.Filter.Type = when (this) {
    1 -> BRAND
    2 -> CRITERIA
    3 -> PROMO
    4 -> CATEGORY
    5 -> UNIVERSE
    else -> throw IllegalArgumentException("Unknown value $this")
}

internal fun Query.Filter.toJson() = ProductSearchFilterJson(id.toIntOrNull()
                                                                     ?: 0, type.toJson(), name, productCount
                                                                     ?: 0)

internal fun ProductsSearchResponseJson.toProductList(scoreLevelList: List<ScoreLevel> = emptyList()) = ProductList(metadata.totalProductCount,
                                                                                                                    metadata.currentPage,
                                                                                                                    metadata.totalPages,
                                                                                                                    products.toProducts(scoreLevels = scoreLevelList),
                                                                                                                    filters.map { it.toFilter() },
                                                                                                                    metadata.resultsPerPage,
                                                                                                                    isPresentAlcoholProduct,
                                                                                                                    luckyCartSearchCategoryId = metadata.categories?.filter { it.categoryId != null && it.productCount != null }?.maxByOrNull { it.productCount!! }?.categoryId)

internal fun ProductSearchFilterJson.toFilter() = Query.Filter(id.toString(), type.toFilterType(), name, productCount)
