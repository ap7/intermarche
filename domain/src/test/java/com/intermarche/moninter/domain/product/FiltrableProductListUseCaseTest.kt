package com.intermarche.moninter.domain.product

import com.google.common.truth.Truth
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
        }
    }

    @Test
    fun should_return_selected_filters() {
        // Given
        val data = com.intermarche.moninter.domain.product.search.Data()

        val filters = listOf(
            data.filter11.copy(
                type = Query.Filter.Type.CATEGORY, id = "1",
                state = Query.FilterState.ENABLED
            ),
            data.filter11.copy(
                type = Query.Filter.Type.CATEGORY, id = "2",
                state = Query.FilterState.SELECTED
            ),
            data.filter11.copy(
                type = Query.Filter.Type.CATEGORY, id = "3",
                state = Query.FilterState.DISABLED
            ),
            data.filter11.copy(
                type = Query.Filter.Type.CATEGORY, id = "4",
                state = Query.FilterState.SELECTED
            ),
            data.filter11.copy(
                type = Query.Filter.Type.BRAND, id = "2",
                state = Query.FilterState.SELECTED
            )
        )

        useCase.filters = filters

        // When
        val res = useCase.getSelectedFilters()

        // Then
        assertEquals(res.toSet(), setOf(filters[1], filters[3], filters[4]))
    }

    @Test
    fun should_update_filters_state_and_productCount() {
        // Given
        val data = com.intermarche.moninter.domain.product.search.Data()
        useCase.filters = listOf(
            data.filter11.copy(
                type = Query.Filter.Type.CATEGORY, id = "1",
                state = Query.FilterState.ENABLED, productCount = 1
            ),
            data.filter11.copy(
                type = Query.Filter.Type.CATEGORY, id = "2",
                state = Query.FilterState.SELECTED, productCount = 2
            ),
            data.filter11.copy(
                type = Query.Filter.Type.CATEGORY, id = "3",
                state = Query.FilterState.DISABLED, productCount = null
            ),
            data.filter11.copy(
                type = Query.Filter.Type.BRAND, id = "2",
                state = Query.FilterState.SELECTED, productCount = 2
            )
        )

        val availableFilters = listOf(
            data.filter11.copy(
                type = Query.Filter.Type.CATEGORY, id = "1",
                state = Query.FilterState.ENABLED, productCount = 11
            ),
            data.filter11.copy(
                type = Query.Filter.Type.CATEGORY, id = "3",
                state = Query.FilterState.ENABLED, productCount = 13
            ),
            data.filter11.copy(
                type = Query.Filter.Type.BRAND, id = "2",
                state = Query.FilterState.ENABLED, productCount = 12
            )
        )

        // When
        val res = useCase.updateFiltersWithResponse(availableFilters)

        // Then
        assertEquals(
            res,
            listOf(
                data.filter11.copy(
                    type = Query.Filter.Type.CATEGORY, id = "1",
                    state = Query.FilterState.ENABLED, productCount = 11
                ),
                data.filter11.copy(
                    type = Query.Filter.Type.CATEGORY, id = "2",
                    state = Query.FilterState.DISABLED, productCount = null
                ),
                data.filter11.copy(
                    type = Query.Filter.Type.CATEGORY, id = "3",
                    state = Query.FilterState.ENABLED, productCount = 13
                ),
                data.filter11.copy(
                    type = Query.Filter.Type.BRAND, id = "2",
                    state = Query.FilterState.SELECTED, productCount = 12
                )
            )
        )
    }

    @Test
    fun should_toggle_filter_state_and_call_updateFilters() {
        // Given
        val data = com.intermarche.moninter.domain.product.search.Data()
        val filter1 = data.filter11.copy(
            type = Query.Filter.Type.CATEGORY, id = "1",
            state = Query.FilterState.ENABLED
        )
        val filter2 = data.filter11.copy(
            type = Query.Filter.Type.CATEGORY, id = "2",
            state = Query.FilterState.SELECTED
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
                filter2.copy(state = Query.FilterState.SELECTED)
            )
        )
    }

    @Test
    fun should_clear_filters_selections_and_call_update() {
        // Given
        val data = com.intermarche.moninter.domain.product.search.Data()
        val filter1 = data.filter11.copy(
            type = Query.Filter.Type.CATEGORY, id = "1",
            state = Query.FilterState.ENABLED
        )
        val filter2 = data.filter11.copy(
            type = Query.Filter.Type.CATEGORY, id = "2",
            state = Query.FilterState.SELECTED
        )
        val filter3 = data.filter11.copy(
            type = Query.Filter.Type.CATEGORY, id = "3",
            state = Query.FilterState.DISABLED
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
                filter3.copy(state = Query.FilterState.ENABLED)
            ),
            useCase.filters
        )
    }
}
