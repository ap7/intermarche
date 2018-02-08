package com.intermarche.moninter.app.data

import com.google.gson.Gson
import com.intermarche.moninter.data.local.IntermarcheLocalPreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.fullMock
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.then
import io.reactivex.Completable
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.`when`
import org.mockito.Mockito.times

class ProductCategoryRefreshStrategyTest {
    lateinit var repository: ProductCategoryRepository

    @Before
    fun before() {
        repository = mock()
        ItmSchedulers.initForTests()
    }

    @Test
    fun should_observe_store_and_update_catalog() {
        // Given
        val gson = Gson()
        val initValue = fullMock<Store>()
        val storage = mock<PreferencesStorage>().apply {
            given(get(any())).willReturn(gson.toJson(initValue))
        }
        `when`(repository.refresh(any()))
                .thenReturn(Completable.complete())
                .thenReturn(Completable.error(Exception()))
                .thenReturn(Completable.complete())
        val preferences = IntermarcheLocalPreferences(storage, gson)
        // When
        ProductCategoryRefreshStrategy(repository, preferences).refreshProductCategories()
        preferences.saveDriveStore(store)
        preferences.saveDriveStore(store)
        preferences.saveDriveStore(store)
        // Then
        then(repository).should(times(4)).refresh(any())
    }
}


private val storeAddress = Store.Address("", null, LatLon(1.0, 1.0), null, "", null)
private val store = Store("storeId", "", "", null, storeAddress, emptyList(), emptyList(), emptyList(), null)
