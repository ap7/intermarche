package com.intermarche.moninter.ui.shared.logic

import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import org.junit.Before
import org.junit.Test
import com.intermarche.moninter.ui.store.Data as storeData

class SearchAvailabilityObservableTest {

    private lateinit var storesManager: UserStoresManager
    private lateinit var storeData: storeData

    @Before
    fun before() {
        storesManager = mock()
        storeData = storeData()
    }

    @Test
    fun should_emit_true_when_store_has_ecommerce() {
        // Given
        val store = storeData.domain.store
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    store.copy(
                        eCommerceServices = listOf(mock()),
                    ),
                ),
            ),
        )
        // Then
        observeSearchTextAvailability(storesManager).test()
            .assertNoErrors()
            .assertValueCount(1)
            .assertValue(true)
    }

    @Test
    fun should_emit_false_when_store_has_no_ecommerce() {
        // Given
        val store = storeData.domain.store
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    store.copy(
                        eCommerceServices = emptyList(),
                    ),
                ),
            ),
        )
        // Then
        observeSearchTextAvailability(storesManager).test()
            .assertNoErrors()
            .assertValueCount(1)
            .assertValue(false)
    }

    @Test
    fun should_emit_false_when_exception() {
        // Given
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(UserShouldChoose))
        // Then
        observeSearchTextAvailability(storesManager).test()
            .assertNoErrors()
            .assertValueCount(1)
            .assertValue(false)
    }

    @Test
    fun should_emit_false_when_store_not_found() {
        // Given
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(UserShouldChoose))

        // Then
        observeSearchTextAvailability(storesManager).test()
            .assertNoErrors()
            .assertValueCount(1)
            .assertValue(false)
    }
}
