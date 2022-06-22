package com.intermarche.moninter.domain.store

import com.intermarche.moninter.domain.store.StoreRepository.Query
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class StoresFromSearchOrFavoritesInteractorTest {

    @Mock
    lateinit var storeRepository: StoreRepository

    lateinit var interactor: StoresFromSearchOrFavoritesInteractor

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        interactor = StoresFromSearchOrFavoritesInteractor(storeRepository)
    }

    @Test
    fun should_return_search_store_when_is_search_store_is_true_and_query_not_null() {
        // Given
        val query = Query(LatLon(2.23, 45.54), 20, LatLonBounds.create(LatLon(2.23, 45.54), 1000))
        given(storeRepository.searchStores(any())).willReturn(
            Single.just(StoreRepository.StoresSearchResult((listOf(Data.store))))
        )

        // When
        val test = interactor.execute(true, query).test()

        // Then
        test.assertNoErrors()
            .assertValueAt(0) {
                it.size == 1 && it[0] == Data.store
            }
    }

    @Test
    fun should_return_favorite_stores_when_is_search_store_false() {
        // Given
        given(storeRepository.getStoresHistoryForUser()).willReturn(Single.just(listOf(Data.store)))

        // When
        val test = interactor.execute(isStoreSearch = false, searchQuery = null).test()

        // Then
        test.assertNoErrors()
            .assertValueAt(0) {
                it.size == 1 && it[0] == Data.store
            }
    }

    @Test
    fun should_return_error_when_is_search_store_true_and_query_null() {
        // Given
        // When
        val test = interactor.execute(true, null).test()

        // Then
        test.assertError { it is Throwable }
    }
}
