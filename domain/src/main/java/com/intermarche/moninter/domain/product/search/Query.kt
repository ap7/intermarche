package com.intermarche.moninter.domain.product.search

const val DEFAULT_PAGE_SIZE = 20
data class Query(val text: String? = null,
                 val categoryId: Int? = null,
                 val shopCategory: ShopCategory? = null,
                 val pageIndex: Int = 0,
                 val pageSize: Int = DEFAULT_PAGE_SIZE,
                 val sortCriteria: SortCriteria = SortCriteria.RELEVANCE,
                 val sortOrder: SortOrder = SortOrder.ASCENDING,
                 val filters: List<Filter> = listOf()) {

    enum class SortCriteria(val value: String) {
        FAVOURITES("favourites"),
        RELEVANCE("relevance"),
        PRICE("price"),
        PRICE_PER_KILO("price_per_kilo"),
        BRAND("brand")
    }

    enum class SortOrder(val value: String) {
        ASCENDING("ascending"),
        DESCENDING("descending")
    }

    data class Filter(val id: Int,
                      val type: Type,
                      val name: String,
                      val productCount: Int,
                      var lastUpdateTimeStamp: Long = 0) {

        enum class Type(val value: String) {
            BRAND("brand"),
            CRITERIA("criteria"),
            PROMO("promo"),
            CATEGORY("category")
        }
    }

    data class ShopCategory(val shopId: String,
                            val categoryId: String)
}

fun List<Query.Filter>.removeFilter(filter: Query.Filter) = filterNot { it.id == filter.id }
