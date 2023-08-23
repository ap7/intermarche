package com.intermarche.moninter.data

import com.intermarche.moninter.data.local.product.category.LocalProductCategoryRepository
import com.intermarche.moninter.data.network.product.category.NetworkProductCategoryRepository
import com.intermarche.moninter.data.network.product.category.RawProductCategories
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import io.reactivex.Observable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test

class DataProductCategoryRepositoryTest {

    private lateinit var networkRepository: NetworkProductCategoryRepository
    private lateinit var localRepository: LocalProductCategoryRepository
    private lateinit var repository: DataProductCategoryRepository

    @Before
    fun before() {
        networkRepository = mock()
        localRepository = mock()
        repository = DataProductCategoryRepository(networkRepository, localRepository)
    }

    @Test
    fun should_complete_when_refresh_ok() {
        // Given
        given(
            networkRepository.getCategories(
                any(),
                any(),
                any(),
            ),
        ).willReturn(
            Single.create { emitter ->
                emitter.onSuccess(
                    RawProductCategories(
                        "",
                        listOf(),
                    ),
                )
            },
        )
        given(localRepository.getLastHash()).willReturn("")
        // Then
        repository.refresh("")
            .test()
            .assertComplete()
            .assertNoErrors()
    }

    @Test
    fun should_error_when_refresh_fails_network() {
        // Given
        given(networkRepository.getCategories(any(), any(), any())).willReturn(
            Single.error(
                Exception(),
            ),
        )
        // Then
        repository.refresh("")
            .test()
            .assertNotComplete()
            .assertError { true }
    }

    @Test
    fun should_error_when_refresh_fails_database() {
        // Given
        given(
            networkRepository.getCategories(
                any(),
                any(),
                any(),
            ),
        ).willReturn(Single.create { emitter -> emitter.onSuccess(mock()) })
        given(localRepository.saveCategories(any(), any())).willThrow(Exception())
        // Then
        repository.refresh("")
            .test()
            .assertNotComplete()
            .assertError { true }
    }

    @Test
    fun should_clear() {
        // When
        repository.clear()
        // Then
        then(localRepository).should(once()).clear()
    }

    @Test
    fun should_observe_universes() {
        // Given
        val response = mock<List<ProductCategory>>()
        given(localRepository.observeRootCategories()).willReturn(Observable.just(response))
        // Then
        repository.observeUniverses()
            .test()
            .assertNoErrors()
            .assertValueCount(1)
            .assertValue(response)
    }

    @Test
    fun should_observe_categories() {
        // Given
        val response = mock<List<ProductCategory>>()
        given(localRepository.observeCategories(any())).willReturn(Observable.just(response))
        // Then
        repository.observeCategories(mock())
            .test()
            .assertNoErrors()
            .assertValueCount(1)
            .assertValue(response)
    }
}
