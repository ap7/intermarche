package com.intermarche.moninter.domain.store.prospectus

import com.intermarche.moninter.domain.product.ProductsFilters
import com.intermarche.moninter.domain.product.search.FilterType
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.utils.RequestState
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import io.reactivex.Single
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class ProspectusProductsUseCaseTest {

    @Mock
    lateinit var userLocalStoreRepository: UserLocalStoreRepository

    @Mock
    lateinit var prospectusRepository: ProspectusRepository

    lateinit var useCase: ProspectusProductsUseCase

    val storeId = "storeId"
    val prospectusId = 18L

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        given(userLocalStoreRepository.getLocalStore())
            .willReturn(
                com.intermarche.moninter.domain.store.Data.store.copy(
                    id = storeId,
                    storeCode = null,
                ),
            )

        useCase = ProspectusProductsUseCase(
            userLocalStoreRepository,
            prospectusRepository,
        )
    }

    @Test
    fun should_fetchProspectus_and_init_filters() {
        // Given
        given(prospectusRepository.getProspectus(prospectusId, false, storeId)).willReturn(
            Single.just(Data.prospectus),
        )

        given(
            prospectusRepository.getProspectusProductsAndFilters(
                prospectusId = prospectusId,
                storeId = storeId,
                universes = emptyList(),
                brands = emptyList(),
                forceLoad = false,
            ),
        )
            .willReturn(Single.just(Data.prospectusProducts))

        // When
        val res = useCase.getProspectusAndInitFilters(prospectusId).test()

        // Then
        res.assertValue(
            Data.prospectus.copy(
                hasFilter = true,
                prospectusProducts = Data.prospectusProducts,
            ),
        )
        assertEquals(Data.prospectusProducts.filters, useCase.filters)
        useCase.state.test().assertValue(RequestState.Success(Data.prospectusProducts))
        useCase.filtersState.test().assertValue(
            RequestState.Success(
                ProductsFilters(
                    filters = Data.prospectusProducts.filters,
                    totalProductCount = 2,
                ),
            ),
        )
    }

    @Suppress("LongMethod")
    @Test
    fun should_filter_update_products_and_filters() {
        // Given
        val searchData = com.intermarche.moninter.domain.product.search.Data()
        useCase.prospectusId = prospectusId
        val filter1 = searchData.filter11.copy(
            name = "Monique Ranou",
            type = FilterType.BRAND,
        )
        val filter2 = searchData.filter11.copy(
            id = "1",
            type = FilterType.UNIVERSE,
        )
        useCase.filters = listOf(filter1.copy(state = Query.FilterState.ENABLED), filter2)

        useCase.toggleFilter(filter = filter1)
        useCase.toggleFilter(filter = filter2)

        given(
            prospectusRepository.getProspectusProductsAndFilters(
                prospectusId = prospectusId,
                storeId = storeId,
                universes = emptyList(),
                brands = listOf("Monique Ranou"),
                forceLoad = true,
            ),
        ).willReturn(
            Single.just(
                ProspectusProducts(
                    products = Data.prospectusProducts.products,
                    filters = listOf(filter1, filter2),
                ),
            ),
        )

        given(
            prospectusRepository.getProspectusProductsAndFilters(
                prospectusId = prospectusId,
                storeId = storeId,
                universes = listOf(1),
                brands = listOf("Monique Ranou"),
                forceLoad = true,
            ),
        ).willReturn(
            Single.just(
                ProspectusProducts(
                    products = Data.prospectusProducts.products,
                    filters = listOf(filter1, filter2),
                ),
            ),
        )

        // When
        val res = useCase.updateFilters().test()

        // Then
        res.assertComplete()
        assertEquals(listOf(filter1, filter2), useCase.filters)
        useCase.filtersState.test().assertValue(
            RequestState.Success(
                ProductsFilters(
                    filters = listOf(filter1, filter2),
                    totalProductCount = 2,
                ),
            ),
        )
        assertEquals(listOf(filter1, filter2), useCase.filters)

        useCase.state.test().assertValue(
            RequestState.Success(
                ProspectusProducts(
                    products = Data.prospectusProducts.products,
                    filters = listOf(filter1, filter2),
                ),
            ),
        )
    }

    @Test
    fun `should get store id`() {
        // Given
        given(userLocalStoreRepository.getLocalStore())
            .willReturn(
                com.intermarche.moninter.domain.store.Data.store.copy(
                    id = storeId,
                    storeCode = null,
                ),
            )

        // Then
        useCase.getStoreIdProspectus().test().assertValue {
            it == storeId
        }
    }

    @Test
    fun `should get store code`() {
        // Given
        val fakeStoreCode = "fake store code"
        given(userLocalStoreRepository.getLocalStore())
            .willReturn(
                com.intermarche.moninter.domain.store.Data.store.copy(
                    id = "",
                    storeCode = fakeStoreCode,
                ),
            )

        // Then
        useCase.getStoreIdProspectus().test().assertValue {
            it == fakeStoreCode
        }
    }
}
