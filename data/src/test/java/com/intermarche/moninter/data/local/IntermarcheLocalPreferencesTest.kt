package com.intermarche.moninter.data.local

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.network.IntermarcheOnlinePreferencesTest.MemoryPreferenceStorage
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import org.junit.Test

class IntermarcheLocalPreferencesTest {


    @Test
    fun should_keep_access_to_one_store_when_granted() {
        // Given
        val preferences = IntermarcheLocalPreferences(MemoryPreferenceStorage())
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
