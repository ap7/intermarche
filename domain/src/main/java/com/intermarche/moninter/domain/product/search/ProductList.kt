package com.intermarche.moninter.domain.product.search

import androidx.annotation.Keep
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ContributionTile

@Keep
data class ProductList(
    val totalCount: Int,
    val lastPageIndex: Int,
    val totalPageCount: Int,
    val products: List<Product>,
    val filters: List<Query.Filter>,
    val itemsByPage: Int = 0,
    val containsAlcohol: Boolean,
    val redirectionShopId: String? = null,
    val luckyCartSearchCategoryId: String? = null,
    val contributionTiles: List<ContributionTile> = emptyList(),
    val endCapProducts: List<Product> = emptyList(),
) : Iterable<Product> by products {
    val size = products.size

    companion object {
        val EMPTY_PRODUCT_LIST = ProductList(
            totalCount = 0,
            lastPageIndex = 0,
            totalPageCount = 0,
            products = emptyList(),
            filters = emptyList(),
            itemsByPage = 0,
            containsAlcohol = false,
            endCapProducts = emptyList(),
        )
    }
}
