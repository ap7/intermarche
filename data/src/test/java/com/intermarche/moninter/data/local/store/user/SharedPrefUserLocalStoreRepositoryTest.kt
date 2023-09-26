package com.intermarche.moninter.data.local.store.user

import android.app.Application
import android.content.Context
import android.os.Build
import com.google.common.truth.Truth.assertThat
import com.google.gson.Gson
import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.domain.store.StoreNewsMessageDisplayed
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.verify
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [Build.VERSION_CODES.P])
class SharedPrefUserLocalStoreRepositoryTest {

    val cache: Cache<StoreNewsMessageDisplayed> = mock()

    val store = Store(
        id = "storeId",
        storeCode = "storeCode",
        tradeNameLabel = "tradeNameLabel",
        modelLabel = "modelLabel",
        contact = null,
        address = Address(
            address = "address",
            latLon = LatLon(0.0, 0.0),
            townLabel = "townLabel",
            postCode = "12345",
        ),
        services = emptyList(),
        eCommerceServices = emptyList(),
        openingDays = emptyList(),
        distance = null,
        exceptionalDates = null,
    )

    @Test
    fun should_get_nothing_when_store_was_never_saved() {
        // Given
        val repository = SharedPrefUserLocalStoreRepository(
            RuntimeEnvironment.application,
            Gson(),
            cache,
        )

        // When
        val hasLocalStore = repository.hasLocalStore()
        val localStore = repository.getLocalStore()

        // Then
        assertThat(hasLocalStore).isFalse()
        assertThat(localStore).isEqualTo(null)
    }

    @Test
    fun should_get_nothing_when_data_is_corrupted() {
        // Given
        val repository =
            SharedPrefUserLocalStoreRepository(RuntimeEnvironment.application, Gson(), cache)

        // When
        RuntimeEnvironment.application.getSharedPreferences(
            "STORE_PREFERENCES",
            Context.MODE_PRIVATE,
        ).edit().putString("LOCAL_STORE", "CORRUPTED").apply()

        val hasLocalStore = repository.hasLocalStore()
        val localStore = repository.getLocalStore()

        // Then
        assertThat(hasLocalStore).isFalse()
        assertThat(localStore).isEqualTo(null)
    }

    @Test
    fun should_retrieve_store_when_it_was_saved() {
        // Given
        val repository =
            SharedPrefUserLocalStoreRepository(RuntimeEnvironment.application, Gson(), cache)

        // When
        repository.saveLocalStore(store)
        val hasLocalStore = repository.hasLocalStore()
        val localStore = repository.getLocalStore()

        // Then
        assertThat(hasLocalStore).isTrue()
        assertThat(localStore).isEqualTo(localStore)
    }

    @Test
    fun should_be_fast_when_multiple_accesses() {
        // Given
        val gson = mock<Gson>()
        val repository =
            SharedPrefUserLocalStoreRepository(RuntimeEnvironment.application, gson, cache)
        // When
        repository.saveLocalStore(store)
        for (i in 1..10) {
            repository.getLocalStore()
        }
        // Then
        verify(gson, never()).fromJson<Store>(any<String>(), any(Store::class.java))
    }
}
