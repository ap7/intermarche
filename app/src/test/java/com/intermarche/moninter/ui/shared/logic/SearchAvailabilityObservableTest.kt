package com.intermarche.moninter.ui.shared.logic

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.some
import io.reactivex.Observable
import org.junit.Before
import org.junit.Test
import com.intermarche.moninter.ui.product.Data as productData
import com.intermarche.moninter.ui.store.Data as storeData

class SearchAvailabilityObservableTest {

    private lateinit var localPreferences: LocalPreferences
    private lateinit var storeData: storeData

    @Before
    fun before() {
        localPreferences = mock()
        storeData = storeData()
    }

    @Test
    fun should_emit_true_when_store_has_ecommerce() {
        // Given
        val store = storeData.domain.store
        given(localPreferences.observeStore()).willReturn(Observable.just(some(store.copy(eCommerceServices = listOf(mock())))))
        // Then
        observeSearchAvailability(localPreferences).test()
                .assertNoErrors()
                .assertValueCount(1)
                .assertValue(true)
    }

    @Test
    fun should_emit_false_when_store_has_no_ecommerce() {
        // Given
        val store = storeData.domain.store
        given(localPreferences.observeStore()).willReturn(Observable.just(some(store.copy(eCommerceServices = emptyList()))))
        // Then
        observeSearchAvailability(localPreferences).test()
                .assertNoErrors()
                .assertValueCount(1)
                .assertValue(false)
    }

    @Test
    fun should_emit_false_when_exception() {
        // Given
        given(localPreferences.observeStore()).willReturn(Observable.just(empty()))
        // Then
        observeSearchAvailability(localPreferences).test()
                .assertNoErrors()
                .assertValueCount(1)
                .assertValue(false)
    }

    @Test
    fun should_emit_false_when_store_not_found() {
        // Given
        given(localPreferences.observeStore()).willReturn(Observable.just(empty()))
        // Then
        observeSearchAvailability(localPreferences).test()
                .assertNoErrors()
                .assertValueCount(1)
                .assertValue(false)
    }

}
