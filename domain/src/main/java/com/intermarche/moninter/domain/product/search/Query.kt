package com.intermarche.moninter.domain.product.search

import android.os.Parcelable
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.defaultCatalogType
import kotlinx.parcelize.Parcelize

const val DEFAULT_PAGE_SIZE = 20

data class Query(
    val text: String? = null,
    val categoryId: Int? = null,
    val shopCategory: ShopCategory? = null,
    val pageIndex: Int = 0,
    val pageSize: Int = DEFAULT_PAGE_SIZE,
    val sortCriteria: SortCriteria = SortCriteria.RELEVANCE,
    val sortOrder: SortOrder = SortOrder.DESCENDING,
    val filters: List<Filter> = listOf(),
    val totalPages: Int = 1,
    val catalogType: List<CatalogType> = defaultCatalogType
) {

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

    enum class FilterState(val order: Int) {
        ENABLED(1), DISABLED(2), SELECTED(0)
    }

    @Parcelize
    data class Filter(
        val id: String,
        val type: Type,
        val name: String,
        val productCount: Int?,
        var state: FilterState = FilterState.ENABLED,
        var lastUpdateTimeStamp: Long = 0
    ) : Parcelable {

        enum class Type(val value: String, val tagName: String) {
            BRAND("brand", "marques"),
            CRITERIA("criteria", "criteres"),
            PROMO("promo", "promos"),
            CATEGORY("category", "categories"),
            UNIVERSE("universe", "univers")
        }

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (javaClass != other?.javaClass) return false

            other as Filter

            if (id != other.id) return false
            if (type != other.type) return false
            if (name != other.name) return false

            return true
        }

        override fun hashCode(): Int {
            var result = id.hashCode()
            result = 31 * result + type.hashCode()
            result = 31 * result + name.hashCode()
            result = 31 * result + (productCount ?: 0)
            result = 31 * result + state.hashCode()
            result = 31 * result + lastUpdateTimeStamp.hashCode()
            return result
        }
    }

    data class ShopCategory(
        val shopId: String,
        val categoryId: String
    )
}

fun List<Query.Filter>.removeFilter(filter: Query.Filter) = filterNot { it.id == filter.id }
