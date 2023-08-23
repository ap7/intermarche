package com.intermarche.moninter.app.data

import android.os.Build
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.NotModifiedException
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode.PICKUP
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.times
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.atomic.AtomicInteger

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ProductCategoryRefreshStrategyTest {

    @Mock
    private lateinit var storesManager: UserStoresManager

    lateinit var repository: ProductCategoryRepository

    @Before
    fun before() {
        repository = mock()
        MockitoAnnotations.openMocks(this)
        ItmSchedulers.initForTests()
    }

    @Test
    fun should_observe_store_and_update_catalog() {
        // Given
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(store),
                StorePresent(store),
                StorePresent(store),
                StorePresent(store),
            ),
        )
        given(repository.refresh(any(), any()))
            .willReturn(
                Completable.complete(),
                Completable.error(Exception()),
                Completable.complete(),
            )

        // When
        ProductCategoryRefreshStrategy(repository, storesManager).startupWork()

        // Then
        then(repository).should(times(4)).refresh(any(), any())
    }

    @Test
    fun should_not_retry_when_error_is_NotModified() {
        // Given
        val calls = AtomicInteger(0)
        val storeStatus = BehaviorSubject.createDefault<StoreStatus>(StorePresent(store))
        given(storesManager.observeStoreStatus()).willReturn(storeStatus)
        given(repository.refresh(any(), any()))
            .willReturn(
                Completable.create { emitter ->
                    calls.incrementAndGet()
                    emitter.onError(NotModifiedException())
                },
            )

        // When
        ProductCategoryRefreshStrategy(repository, storesManager).startupWork()

        // Then
        then(repository).should(once()).refresh(any(), any())
        assertThat(calls.get()).isEqualTo(1)
    }

    @Test
    fun should_retry_when_error_is_something_else() {
        // Given
        val calls = AtomicInteger(0)
        val storeStatus = BehaviorSubject.createDefault<StoreStatus>(StorePresent(store))
        given(storesManager.observeStoreStatus()).willReturn(storeStatus)
        given(repository.refresh(any(), any()))
            .willReturn(
                Completable.create { emitter ->
                    calls.incrementAndGet()
                    emitter.onError(RuntimeException("Test error"))
                },
            )

        // When
        ProductCategoryRefreshStrategy(repository, storesManager).startupWork()

        // Then
        assertThat(calls.get()).isEqualTo(4)
    }

    @Test
    fun should_stop_retrying_when_call_succeeds_at_last() {
        // Given
        val calls = AtomicInteger(0)
        val storeStatus = BehaviorSubject.createDefault<StoreStatus>(StorePresent(store))
        given(storesManager.observeStoreStatus()).willReturn(storeStatus)
        given(repository.refresh(any(), any()))
            .willReturn(
                Completable.create { emitter ->
                    if (calls.incrementAndGet() > 1) {
                        emitter.onComplete()
                    } else {
                        emitter.onError(RuntimeException("Test error"))
                    }
                },
            )

        // When
        ProductCategoryRefreshStrategy(repository, storesManager).startupWork()

        // Then
        assertThat(calls.get()).isEqualTo(2)
    }
}

private val storeAddress = Store.Address("", null, LatLon(1.0, 1.0), null, "", null)
private val store = Store(
    "storeId",
    "",
    "",
    "",
    null,
    storeAddress,
    emptyList(),
    listOf(ECommerceService(PICKUP)),
    emptyList(),
    null,
    distance = 1,
    geoIdentity = mock(),
)
