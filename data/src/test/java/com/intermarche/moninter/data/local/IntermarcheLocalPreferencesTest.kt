package com.intermarche.moninter.data.local

import com.google.common.truth.Truth.assertThat
import com.google.gson.Gson
import com.intermarche.moninter.data.network.IntermarcheOnlinePreferencesTest.MemoryPreferenceStorage
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.NoStoreSelectedException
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
                .assertValue { it.value == store }
                .assertNoErrors()
    }

    @Test
    fun should_get_last_store_when_subscribing() {
        // Given
        val storage = mock<PreferencesStorage>()
        val newStore = store.copy(id = "newStore")
        given(storage.get(any())).willReturn(Gson().toJson(store))
        val preferences = IntermarcheLocalPreferences(storage, Gson())
        val testObserver = preferences.observeStore().test()
        // When
        preferences.saveDriveStore(newStore)
        // Then
        testObserver.assertNotComplete()
                .assertValueCount(2)
                .assertValueAt(1) { it.value == newStore }
                .assertNoErrors()
    }

    @Test
    fun should_get_store_when_observing() {
        // Given
        val storage = mock<PreferencesStorage>()
        val persistedStore = store.copy(id = "oldStore")
        given(storage.get(any())).willReturn(Gson().toJson(persistedStore))
        val preferences = IntermarcheLocalPreferences(storage, Gson())
        // When
        preferences.observeStore().test()
                // Then
                .assertNotComplete()
                .assertValueCount(1)
                .assertValueAt(0) { it.value == persistedStore }
                .assertNoErrors()
    }

    @Test
    fun should_emit_empty_when_no_store_saved() {
        // Given
        val storage = mock<PreferencesStorage>()
        val preferences = IntermarcheLocalPreferences(storage, Gson())
        val testObserver = preferences.observeStore().test()
        // Then
        testObserver.assertValueCount(1)
                .assertValueAt(0) { !it.isPresent }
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
                .assertValueAt(0, { it.value == initValue })
                .assertValueAt(1, { it.value == store })
                .assertNoErrors()
    }


    @Test
    fun should_get_an_empty_then_a_result_when_store_did_not_exist_but_now_exists() {
        // Given
        val storage = mock<PreferencesStorage>()
        val preferences = IntermarcheLocalPreferences(storage, Gson())
        given(storage.get(any())).willReturn(null)

        // When
        val test = preferences.observeStore().test()

        // Then
        test.assertValueCount(1)
                .assertValueAt(0) { !it.isPresent }

        // When
        preferences.saveDriveStore(store)

        // Then
        test.assertValueCount(2)
                .assertValueAt(1) { it.isPresent && it.value == store }

    }

    @Test
    fun should_keep_access_to_one_store_when_granted() {
        // Given
        val preferences = IntermarcheLocalPreferences(MemoryPreferenceStorage(), Gson())
        val storeId = "myPrivateStore"

        // When
        val hadAccess = preferences.hasAccessToStore(storeId)
        preferences.grantAccessToStore(storeId)
        val hasAccess = preferences.hasAccessToStore(storeId)

        // Then
        assertThat(hadAccess).isFalse()
        assertThat(hasAccess).isTrue()

    }
}

private val storeAddress = Store.Address("", null, LatLon(1.0, 1.0), null, "", null)
private val store = Store("storeId", "", "", null, storeAddress, emptyList(), emptyList(), emptyList(), null)
