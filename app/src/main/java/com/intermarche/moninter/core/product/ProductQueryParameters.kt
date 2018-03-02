package com.intermarche.moninter.core.product

import com.intermarche.moninter.core.product.Sort.DEFAULT
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.Filter
import com.intermarche.moninter.domain.store.Store

/**
 * Simple holder for query parameters.
 */
data class ProductQueryParameters(val store: Store,
                                  val page: Int = 1,
                                  val filters: List<Filter> = emptyList(),
                                  val sort: Sort = DEFAULT,
                                  val searchText: String = "")

enum class Sort(val value: Int, val criteria: Query.SortCriteria, val order: Query.SortOrder) {
    DEFAULT(0, Query.SortCriteria.RELEVANCE, Query.SortOrder.ASCENDING),
    PRICE_ASCENDING(1, Query.SortCriteria.PRICE, Query.SortOrder.ASCENDING),
    PRICE_DESCENDING(2, Query.SortCriteria.PRICE, Query.SortOrder.DESCENDING),
    PRICE_PER_KILO_ASCENDING(3, Query.SortCriteria.PRICE_PER_KILO, Query.SortOrder.ASCENDING),
    PRICE_PER_KILO_DESCENDING(4, Query.SortCriteria.PRICE_PER_KILO, Query.SortOrder.DESCENDING)
}