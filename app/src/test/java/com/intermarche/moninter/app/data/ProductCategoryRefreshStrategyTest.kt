package com.intermarche.moninter.app.data

import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.then
import io.reactivex.Completable
import io.reactivex.Observable
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.times
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class ProductCategoryRefreshStrategyTest {

    @Mock private lateinit var storesManager: UserStoresManager

    lateinit var repository: ProductCategoryRepository

    @Before
    fun before() {
        repository = mock()
        ItmSchedulers.initForTests()
    }

    @Test
    fun should_observe_store_and_update_catalog() {
        // Given
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(
                StorePresent(store), StorePresent(store), StorePresent(store), StorePresent(store)
        ))
        given(repository.refresh(any()))
                .willReturn(Completable.complete(), Completable.error(Exception()), Completable.complete())

        // When
        ProductCategoryRefreshStrategy(repository, storesManager).refreshProductCategories()

        // Then
        then(repository).should(times(4)).refresh(any())
    }
}


private val storeAddress = Store.Address("", null, LatLon(1.0, 1.0), null, "", null)
private val store = Store("storeId", "", "", null, storeAddress, emptyList(), emptyList(), emptyList(), null)
