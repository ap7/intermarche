package com.intermarche.moninter.core.product

import com.intermarche.moninter.core.product.Sort.DEFAULT
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.Filter
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilter
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.shared.views.product.filter.toUiModel

/**
 * For now, consider that the unique identifier of a filter is its id.
 */
private val Filter.uniqueIdentifier: String
    get() = this.id

fun List<UiFilterGroup>.applySelections(selectedFilters: List<Filter>): List<UiFilterGroup> = map { uiFilterGroup ->
    uiFilterGroup.copy(filters = uiFilterGroup.computeGroupWithSelection(selectedFilters.filter { it.type == uiFilterGroup.type }))
}

private fun UiFilterGroup.computeGroupWithSelection(selectedFilters: List<Filter>): List<UiFilter> {
    if (selectedFilters.isEmpty()) return this.filters

    val addedFilters = mutableListOf<UiFilter>()

    selectedFilters.forEach { selectedFilter ->
        // For each pre-selected filter, select the matching uiFilter or create a new one (and add it to addedFilters)
        val matchingFilter = filters.find { it.filter.uniqueIdentifier == selectedFilter.uniqueIdentifier }
                ?: selectedFilter.copy(productCount = 0).toUiModel().also { addedFilters.add(it) }

        matchingFilter.run {
            isSelected = true
            filter.lastUpdateTimeStamp = selectedFilter.lastUpdateTimeStamp
        }
    }

    return this.filters + addedFilters
}

fun List<UiFilterGroup>.toSelectedFilters() = flatMap { it.filters }.filter { it.isSelected }.map { it.filter }.sortedByDescending { it.lastUpdateTimeStamp }

sealed class ProductListResultBase(open val availableFilters: List<Filter>,
                                   open val totalProductCount: Int)

data class ProductListResult(val products: List<CellProductModel>,
                             val filters: List<UiFilterGroup>,
                             override val availableFilters: List<Filter>,
                             override val totalProductCount: Int,
                             val lastPageIndex: Int,
                             val totPageCount: Int,
                             val recalculatedTotalItemCount: Int = totalProductCount,
                             val containsAlcohol: Boolean) : ProductListResultBase(availableFilters = availableFilters, totalProductCount = totalProductCount)

fun ProductList.addPage(newPage: ProductList,
                        exceptionReporter: ExceptionReporter?): ProductList {
    val (_, previousPageIndex, totalPageCount, previousProducts, _) = this
    val (_, newPageIndex, _, newProducts, _) = newPage

    return when {
        newPageIndex == 1 -> newPage
        (newPageIndex == previousPageIndex + 1) && (newPageIndex <= totalPageCount) -> newPage.copy(products = previousProducts + newProducts)
        else -> {
            exceptionReporter?.reportError("Paging problem, requested $newPageIndex when previous page was $previousPageIndex.")
            if (this == ProductList.EMPTY_PRODUCT_LIST) newPage else this
        }
    }
}

enum class Sort(val value: Int, val criteria: Query.SortCriteria, val order: Query.SortOrder) {
    DEFAULT(0, Query.SortCriteria.RELEVANCE, Query.SortOrder.DESCENDING),
    PRICE_ASCENDING(1, Query.SortCriteria.PRICE, Query.SortOrder.ASCENDING),
    PRICE_DESCENDING(2, Query.SortCriteria.PRICE, Query.SortOrder.DESCENDING),
    PRICE_PER_KILO_ASCENDING(3, Query.SortCriteria.PRICE_PER_KILO, Query.SortOrder.ASCENDING),
    PRICE_PER_KILO_DESCENDING(4, Query.SortCriteria.PRICE_PER_KILO, Query.SortOrder.DESCENDING)
}

fun Query.toSort() = when {
    sortCriteria == Query.SortCriteria.RELEVANCE && sortOrder == Query.SortOrder.ASCENDING -> DEFAULT
    sortCriteria == Query.SortCriteria.PRICE && sortOrder == Query.SortOrder.ASCENDING -> Sort.PRICE_ASCENDING
    sortCriteria == Query.SortCriteria.PRICE && sortOrder == Query.SortOrder.DESCENDING -> Sort.PRICE_DESCENDING
    sortCriteria == Query.SortCriteria.PRICE_PER_KILO && sortOrder == Query.SortOrder.ASCENDING -> Sort.PRICE_PER_KILO_ASCENDING
    sortCriteria == Query.SortCriteria.PRICE_PER_KILO && sortOrder == Query.SortOrder.DESCENDING -> Sort.PRICE_PER_KILO_DESCENDING
    else -> throw IllegalArgumentException("Unknown sort sortCriteria=$sortCriteria sortOrder=$sortOrder")
}
