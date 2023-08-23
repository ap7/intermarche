package com.intermarche.moninter.domain.product

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.product.search.FilterType
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.utils.RequestState
import io.reactivex.Completable
import io.reactivex.Observable
import junit.framework.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class FiltrableProductListUseCaseTest {

    lateinit var useCase: FiltrableProductListUseCase
    var updateFiltersCallCount = 0

    @Before
    fun setup() {
        updateFiltersCallCount = 0
        useCase = object : FiltrableProductListUseCase {
            override val userSelectedFilters: MutableList<Query.Filter> = mutableListOf()
            override var forceUpdate: Boolean = false
            override val filtersState: Observable<RequestState<ProductsFilters>>
                get() = TODO("Not yet implemented")
            override var filters: List<Query.Filter> = emptyList()
            override var currentSort: Sort = Sort.DEFAULT
            override val isSortable: Boolean = true

            override fun updateFilters(): Completable {
                updateFiltersCallCount++
                return Completable.complete()
            }

            override fun setSort(sort: Sort) {}
            override fun clearFilterAndSort(): Completable {
                updateFiltersCallCount = 1
                return Completable.complete()
            }

            override fun toggleOnlyItmProductsOptin(onlyItmProducts: Boolean) {
                // Nothing to Do
            }
        }
    }

    @Test
    fun should_update_filters_state_and_productCount() {
        // Given
        val data = com.intermarche.moninter.domain.product.search.Data()
        useCase.filters = listOf(
            data.filter11.copy(
                type = FilterType.CATEGORY, id = "1",
                state = Query.FilterState.ENABLED, productCount = 1,
            ),
            data.filter11.copy(
                type = FilterType.CATEGORY, id = "2",
                state = Query.FilterState.SELECTED, productCount = 2,
            ),
            data.filter11.copy(
                type = FilterType.CATEGORY, id = "3",
                state = Query.FilterState.DISABLED, productCount = null,
            ),
            data.filter11.copy(
                type = FilterType.BRAND, id = "2",
                state = Query.FilterState.SELECTED, productCount = 2,
            ),
        )

        val availableFilters = listOf(
            data.filter11.copy(
                type = FilterType.CATEGORY,
                id = "1",
                state = Query.FilterState.ENABLED,
                productCount = 11,
            ),
            data.filter11.copy(
                type = FilterType.CATEGORY,
                id = "3",
                state = Query.FilterState.ENABLED,
                productCount = 13,
            ),
            data.filter11.copy(
                type = FilterType.BRAND,
                id = "2",
                state = Query.FilterState.ENABLED,
                productCount = 12,
            ),
        )

        // When
        val res = useCase.updateFiltersWithResponse(availableFilters)

        // Then
        assertEquals(
            res,
            listOf(
                data.filter11.copy(
                    type = FilterType.CATEGORY,
                    id = "1",
                    state = Query.FilterState.ENABLED,
                    productCount = 11,
                ),
                data.filter11.copy(
                    type = FilterType.CATEGORY,
                    id = "2",
                    state = Query.FilterState.DISABLED,
                    productCount = null,
                ),
                data.filter11.copy(
                    type = FilterType.CATEGORY,
                    id = "3",
                    state = Query.FilterState.ENABLED,
                    productCount = 13,
                ),
                data.filter11.copy(
                    type = FilterType.BRAND,
                    id = "2",
                    state = Query.FilterState.SELECTED,
                    productCount = 12,
                ),
            ),
        )
    }

    @Test
    fun should_update_filters_state_with_selected() {
        // Given
        val data = com.intermarche.moninter.domain.product.search.Data()

        useCase.filters = listOf(
            data.filter11.copy(
                type = FilterType.CATEGORY, id = "1",
                state = Query.FilterState.ENABLED, productCount = 1,
            ),
            data.filter11.copy(
                type = FilterType.CATEGORY, id = "2",
                state = Query.FilterState.SELECTED, productCount = 2,
            ),
            data.filter11.copy(
                type = FilterType.CATEGORY, id = "3",
                state = Query.FilterState.DISABLED, productCount = null,
            ),
            data.filter11.copy(
                type = FilterType.BRAND, id = "2",
                state = Query.FilterState.SELECTED, productCount = 2,
            ),
        )

        val availableFilters = listOf(
            data.filter11.copy(
                type = FilterType.CATEGORY,
                id = "1",
                state = Query.FilterState.ENABLED,
                productCount = 11,
            ),
            data.filter11.copy(
                type = FilterType.CATEGORY,
                id = "3",
                state = Query.FilterState.ENABLED,
                productCount = 13,
            ),
            data.filter11.copy(
                type = FilterType.BRAND,
                id = "2",
                state = Query.FilterState.ENABLED,
                productCount = 12,
            ),
        )

        // When
        useCase.toggleFilter(filter = useCase.filters[0])
        useCase.toggleFilter(filter = useCase.filters[1])
        val res = useCase.updateFiltersWithResponse(availableFilters)

        // Then
        assertEquals(
            res,
            listOf(
                data.filter11.copy(
                    type = FilterType.CATEGORY,
                    id = "1",
                    state = Query.FilterState.SELECTED,
                    productCount = 11,
                ),
                data.filter11.copy(
                    type = FilterType.CATEGORY,
                    id = "2",
                    state = Query.FilterState.DISABLED,
                    productCount = null,
                ),
                data.filter11.copy(
                    type = FilterType.CATEGORY,
                    id = "3",
                    state = Query.FilterState.ENABLED,
                    productCount = 13,
                ),
                data.filter11.copy(
                    type = FilterType.BRAND,
                    id = "2",
                    state = Query.FilterState.SELECTED,
                    productCount = 12,
                ),
            ),
        )
    }

    @Test
    fun should_upaDate_selected_filter_when_user_toggle_it() {
// Given
        val data = com.intermarche.moninter.domain.product.search.Data()

        val filters = listOf(
            data.filter11.copy(
                type = FilterType.CATEGORY,
                id = "1",
                state = Query.FilterState.ENABLED,
            ),
            data.filter11.copy(
                type = FilterType.CATEGORY,
                id = "2",
                state = Query.FilterState.SELECTED,
            ),
            data.filter11.copy(
                type = FilterType.CATEGORY,
                id = "3",
                state = Query.FilterState.DISABLED,
            ),
            data.filter11.copy(
                type = FilterType.CATEGORY,
                id = "4",
                state = Query.FilterState.SELECTED,
            ),
            data.filter11.copy(
                type = FilterType.BRAND,
                id = "2",
                state = Query.FilterState.SELECTED,
            ),
        )

        useCase.filters = filters
        useCase.toggleFilter(filter = filters[0])
        Truth.assertThat(useCase.userSelectedFilters.toList()).isEqualTo(
            listOf(
                data.filter11.copy(
                    type = FilterType.CATEGORY,
                    id = "1",
                    state = Query.FilterState.SELECTED,
                ),
            ),
        )
        useCase.toggleFilter(filter = filters[0].copy(state = Query.FilterState.SELECTED))
        Truth.assertThat(useCase.userSelectedFilters).isEmpty()
    }

    @Test
    fun should_toggle_filter_state_and_call_updateFilters() {
        // Given
        val data = com.intermarche.moninter.domain.product.search.Data()
        val filter1 = data.filter11.copy(
            type = FilterType.CATEGORY,
            id = "1",
            state = Query.FilterState.ENABLED,
        )
        val filter2 = data.filter11.copy(
            type = FilterType.CATEGORY,
            id = "2",
            state = Query.FilterState.SELECTED,
        )
        useCase.filters = listOf(filter1, filter2)

        // When
        val res = useCase.toggleFilter(filter1).test()

        // Then
        res.assertComplete()
        assertEquals(1, updateFiltersCallCount)
        assertEquals(
            useCase.filters,
            listOf(
                filter1.copy(state = Query.FilterState.SELECTED),
                filter2.copy(state = Query.FilterState.SELECTED),
            ),
        )
    }

    @Test
    fun should_clear_filters_selections_and_call_update() {
        // Given
        val data = com.intermarche.moninter.domain.product.search.Data()
        val filter1 = data.filter11.copy(
            type = FilterType.CATEGORY,
            id = "1",
            state = Query.FilterState.ENABLED,
        )
        val filter2 = data.filter11.copy(
            type = FilterType.CATEGORY,
            id = "2",
            state = Query.FilterState.SELECTED,
        )
        val filter3 = data.filter11.copy(
            type = FilterType.CATEGORY,
            id = "3",
            state = Query.FilterState.DISABLED,
        )

        useCase.filters = listOf(filter1, filter2, filter3)

        // When
        val res = useCase.resetFilterAndSort().test()

        // Then
        res.assertComplete()
        assertEquals(1, updateFiltersCallCount)
        Truth.assertThat(useCase.currentSort).isEqualTo(Sort.DEFAULT)
        assertEquals(
            listOf(
                filter1.copy(state = Query.FilterState.ENABLED),
                filter2.copy(state = Query.FilterState.ENABLED),
                filter3.copy(state = Query.FilterState.ENABLED),
            ),
            useCase.filters,
        )
    }

    @Test
    fun should_clear_selected_filter_when_clear_is_called() {
        // Given
        val data = com.intermarche.moninter.domain.product.search.Data()
        val filter1 = data.filter11.copy(
            type = FilterType.CATEGORY,
            id = "1",
            state = Query.FilterState.ENABLED,
        )
        val filter2 = data.filter11.copy(
            type = FilterType.CATEGORY,
            id = "2",
            state = Query.FilterState.ENABLED,
        )
        val filter3 = data.filter11.copy(
            type = FilterType.CATEGORY,
            id = "3",
            state = Query.FilterState.ENABLED,
        )

        useCase.filters = listOf(filter1, filter2, filter3)
        useCase.toggleFilter(filter1)
        useCase.toggleFilter(filter2)
        useCase.toggleFilter(filter3)
        useCase.resetFilterAndSort()
        Truth.assertThat(useCase.userSelectedFilters).isEmpty()
    }

    @Test
    fun should_update_state_of_user_selected_filter() {
        val data = com.intermarche.moninter.domain.product.search.Data()

        val filter1 = data.filter11.copy(
            type = FilterType.CATEGORY,
            id = "1",
            state = Query.FilterState.SELECTED,
        )
        val filter2 = data.filter11.copy(
            type = FilterType.CATEGORY,
            id = "2",
            state = Query.FilterState.ENABLED,
        )
        useCase.userSelectedFilters.clear()
        useCase.userSelectedFilters.add(filter1)
        useCase.updateFiltersWithResponse(listOf(filter2))
        Truth.assertThat(useCase.userSelectedFilters[0].state).isEqualTo(Query.FilterState.DISABLED)
    }
}
