package com.intermarche.moninter.data.local

import com.google.gson.Gson
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.fullMock
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Test

class IntermarcheLocalPreferencesTest {

    @Test
    fun should_observable_be_inited_with_persisted_store() {
        // Given
        val gson = Gson()
        val storage = mock<PreferencesStorage>().apply {
            given(get(any())).willReturn(gson.toJson(store))
        }
        // When
        val preferences = IntermarcheLocalPreferences(storage, gson)
        // Then
        preferences.observeStore()
                .test()
                .assertNotComplete()
                .assertValueCount(1)
                .assertValue(store)
                .assertNoErrors()
    }

    @Test
    fun should_get_last_store_when_subscribing() {
        // Given
        val storage = mock<PreferencesStorage>()
        val preferences = IntermarcheLocalPreferences(storage, Gson())
        preferences.saveDriveStore(store)
        // Then
        preferences.observeStore()
                .test()
                .assertNotComplete()
                .assertValueCount(1)
                .assertValue(store)
                .assertNoErrors()
    }

    @Test
    fun should_get_store_when_observing() {
        // Given
        val storage = mock<PreferencesStorage>()
        val preferences = IntermarcheLocalPreferences(storage, Gson())
        val testObserver = preferences.observeStore().test()
        // When
        preferences.saveDriveStore(store)
        // Then
        testObserver.assertNotComplete()
                .assertValueCount(1)
                .assertValue(store)
                .assertNoErrors()
    }

    @Test
    fun should_get_all_stores_when_observing() {
        // Given
        val gson = Gson()
        val initValue = fullMock<Store>()
        val storage = mock<PreferencesStorage>().apply {
            given(get(any())).willReturn(gson.toJson(initValue))
        }
        val preferences = IntermarcheLocalPreferences(storage, gson)
        val testObserver = preferences.observeStore().test()
        // When
        preferences.saveDriveStore(store)
        // Then
        testObserver.assertNotComplete()
                .assertValueCount(2)
                .assertValueAt(0, { it == initValue })
                .assertValueAt(1, { it == store })
                .assertNoErrors()
    }

    @Test
    fun should_get_nothing_when_observing() {
        // Given
        val storage = mock<PreferencesStorage>()
        val preferences = IntermarcheLocalPreferences(storage, Gson())
        val testObserver = preferences.observeStore().test()
        // Then
        testObserver.assertNotComplete()
                .assertValueCount(0)
                .assertNoErrors()
    }
}

private val storeAddress = Store.Address("", null, LatLon(1.0, 1.0), null, "", null)
private val store = Store("storeId", "", "", null, storeAddress, emptyList(), emptyList(), emptyList(), null)
