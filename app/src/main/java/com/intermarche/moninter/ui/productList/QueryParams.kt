package com.intermarche.moninter.ui.productList

import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.defaultCatalogType
import com.intermarche.moninter.domain.product.Sort
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.ShopCategory
import timber.log.Timber

sealed class QueryParams(
    open var page: Int = 1,
    open var filters: List<Query.Filter> = emptyList(),
    open var sort: Sort = Sort.DEFAULT,
) {
    abstract val isValid: Boolean
    abstract fun toQuery(onlyItmProducts: Boolean): Query
}

data class QueryParamsProducts(
    override var page: Int = 1,
    override var filters: List<Query.Filter> = emptyList(),
    override var sort: Sort = Sort.DEFAULT,
    var categoryId: Int? = null,
) : QueryParams(page, filters, sort) {

    override val isValid: Boolean = categoryId != null
    override fun toQuery(onlyItmProducts: Boolean): Query {
        Timber.e("onlyItmProducts parmas $onlyItmProducts")
        return Query(
            categoryId = categoryId,
            pageIndex = page,
            sortCriteria = sort.criteria,
            sortOrder = sort.order,
            filters = filters,
            catalogType = if (!onlyItmProducts) defaultCatalogType else listOf(CatalogType.PDV),
        )
    }
}

data class QueryParamsShop(
    override var page: Int = 1,
    override var filters: List<Query.Filter> = emptyList(),
    override var sort: Sort = Sort.DEFAULT,
    var shopId: String? = null,
    var categoryId: String? = null,
) : QueryParams(page, filters, sort) {

    override val isValid: Boolean = shopId != null && categoryId != null
    override fun toQuery(onlyItmProducts: Boolean): Query {
        return Query(
            shopCategory = ShopCategory(shopId!!, categoryId!!),
            pageIndex = page,
            filters = filters,
            sortCriteria = sort.criteria,
            sortOrder = sort.order,
        )
    }
}

data class QueryParamsSearch(
    override var page: Int = 1,
    override var filters: List<Query.Filter> = emptyList(),
    override var sort: Sort = Sort.DEFAULT,
    var searchText: String = "",
    var totalPages: Int = 1,
) : QueryParams(page, filters, sort) {

    override val isValid: Boolean = searchText.isNotEmpty() && page <= totalPages

    override fun toQuery(onlyItmProducts: Boolean): Query {
        return Query(
            text = searchText,
            pageIndex = page,
            sortCriteria = sort.criteria,
            sortOrder = sort.order,
            filters = filters,
            totalPages = totalPages,
            catalogType = if (!onlyItmProducts) defaultCatalogType else listOf(CatalogType.PDV),
        )
    }
}

data class InValidQueryParams(override val isValid: Boolean = false) : QueryParams() {
    override fun toQuery(onlyItmProducts: Boolean) = Query()
}
