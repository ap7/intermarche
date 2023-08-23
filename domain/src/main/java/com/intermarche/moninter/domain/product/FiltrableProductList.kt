package com.intermarche.moninter.domain.product

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.utils.RequestState
import io.reactivex.Completable
import io.reactivex.Observable
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class ProductsFilters(
    val filters: List<Query.Filter>,
    val totalProductCount: Int,
) : Parcelable

@Keep
enum class Sort(val value: Int, val criteria: Query.SortCriteria, val order: Query.SortOrder) {
    DEFAULT(0, Query.SortCriteria.RELEVANCE, Query.SortOrder.DESCENDING),
    PRICE_ASCENDING(1, Query.SortCriteria.PRICE, Query.SortOrder.ASCENDING),
    PRICE_DESCENDING(2, Query.SortCriteria.PRICE, Query.SortOrder.DESCENDING),
    PRICE_PER_KILO_ASCENDING(3, Query.SortCriteria.PRICE_PER_KILO, Query.SortOrder.ASCENDING),
    PRICE_PER_KILO_DESCENDING(4, Query.SortCriteria.PRICE_PER_KILO, Query.SortOrder.DESCENDING),
}

interface FiltrableProductListUseCase {
    val filtersState: Observable<RequestState<ProductsFilters>>
    var filters: List<Query.Filter>
    var currentSort: Sort

    val isSortable: Boolean
    val userSelectedFilters: MutableList<Query.Filter>
    fun getCurrentSelectedFilters(): List<Query.Filter> = userSelectedFilters.filter {
        it.state in arrayOf(Query.FilterState.SELECTED, Query.FilterState.ENABLED)
    }

    var forceUpdate: Boolean

    fun updateFilters(): Completable
    fun setSort(sort: Sort)
    fun clearFilterAndSort(): Completable
    fun retry(): Completable {
        return updateFilters()
    }

    fun updateFiltersWithResponse(availableFilters: List<Query.Filter>): List<Query.Filter> {
        userSelectedFilters.forEach { userSelectedFilter ->
            if (availableFilters.find { userSelectedFilter == it } == null) {
                userSelectedFilter.state = Query.FilterState.DISABLED
            }
        }
        return filters.map { filter ->
            val newFilter = availableFilters.find { filter == it }
            filter.copy(
                state = if (newFilter == null) {
                    Query.FilterState.DISABLED
                } else {
                    if (filter in userSelectedFilters) {
                        Query.FilterState.SELECTED
                    } else {
                        Query.FilterState.ENABLED
                    }
                },
                productCount = newFilter?.productCount,
            )
        }
    }

    fun toggleFilter(filter: Query.Filter): Completable {
        if (filter.state != Query.FilterState.SELECTED && filter !in userSelectedFilters) {
            userSelectedFilters.add(filter)
        } else {
            userSelectedFilters.remove(filter)
        }
        filters.find { it == filter }?.let {
            it.state = when (it.state) {
                Query.FilterState.ENABLED -> Query.FilterState.SELECTED
                Query.FilterState.SELECTED -> Query.FilterState.ENABLED
                else -> it.state
            }
        }
        return updateFilters()
    }

    fun resetFilterAndSort(): Completable {
        filters.forEach { it.state = Query.FilterState.ENABLED }
        currentSort = Sort.DEFAULT
        userSelectedFilters.clear()
        return clearFilterAndSort()
    }

    fun toggleOnlyItmProductsOptin(onlyItmProducts: Boolean)
}
