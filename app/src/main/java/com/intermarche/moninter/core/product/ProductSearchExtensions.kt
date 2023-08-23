package com.intermarche.moninter.core.product

import com.intermarche.moninter.domain.product.Sort
import com.intermarche.moninter.domain.product.Sort.DEFAULT
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.Filter
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.shared.views.product.CellProductModel

/**
 * For now, consider that the unique identifier of a filter is its id.
 */
private val Filter.uniqueIdentifier: String
    get() = this.id

data class ProductListResult(
    val products: List<CellProductModel>,
    val filters: List<Filter>,
    val totalProductCount: Int,
    val lastPageIndex: Int,
    val totPageCount: Int,
    val recalculatedTotalItemCount: Int = totalProductCount,
    val containsAlcohol: Boolean,
    val redirectionShopId: String? = null,
    val redirectionShop: Shop? = null,
)

fun ProductList.addPage(
    newPage: ProductList,
    exceptionReporter: ExceptionReporter?,
): ProductList {
    val (_, previousPageIndex, totalPageCount, previousProducts, _) = this
    val (_, newPageIndex, _, newProducts, _) = newPage

    return when {
        newPage.lastPageIndex == 1 -> newPage
        (newPage.lastPageIndex == this.lastPageIndex + 1) &&
            (newPage.lastPageIndex <= this.totalPageCount) -> newPage.copy(
            products = this.products + newPage.products,
        )
        else -> {
            exceptionReporter?.reportException(
                IndexOutOfBoundsException(
                    "Paging problem, requested $newPageIndex when previous page was $previousPageIndex.",
                ),
            )
            if (this == ProductList.EMPTY_PRODUCT_LIST) newPage else this
        }
    }
}

fun Query.toSort() = when {
    sortCriteria == Query.SortCriteria.RELEVANCE && sortOrder == Query.SortOrder.ASCENDING -> DEFAULT
    sortCriteria == Query.SortCriteria.PRICE && sortOrder == Query.SortOrder.ASCENDING -> Sort.PRICE_ASCENDING
    sortCriteria == Query.SortCriteria.PRICE && sortOrder == Query.SortOrder.DESCENDING -> Sort.PRICE_DESCENDING
    sortCriteria == Query.SortCriteria.PRICE_PER_KILO && sortOrder == Query.SortOrder.ASCENDING -> Sort.PRICE_PER_KILO_ASCENDING
    sortCriteria == Query.SortCriteria.PRICE_PER_KILO && sortOrder == Query.SortOrder.DESCENDING -> Sort.PRICE_PER_KILO_DESCENDING
    else -> throw IllegalArgumentException(
        "Unknown sort sortCriteria=$sortCriteria sortOrder=$sortOrder",
    )
}
