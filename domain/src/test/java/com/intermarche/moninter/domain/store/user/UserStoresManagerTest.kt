package com.intermarche.moninter.domain.store.user

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.UpdateAccountInformationsUseCase
import com.intermarche.moninter.domain.account.accountFixture
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.store.Data.store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.some
import io.reactivex.Observable
import io.reactivex.observers.TestObserver
import io.reactivex.subjects.BehaviorSubject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.rx2.awaitFirstOrNull
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.junit.MockitoJUnitRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class UserStoresManagerTest {

    private lateinit var userStoreManager: UserStoresManager

    @Mock
    private lateinit var onlinePreferences: OnlinePreferences

    @Mock
    private lateinit var userLocalStoreRepository: UserLocalStoreRepository

    @Mock
    private lateinit var storeRepository: StoreRepository

    @Mock
    private lateinit var updateAccountInformationsUseCase: UpdateAccountInformationsUseCase

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()

        userStoreManager = UserStoresManager(
            userLocalStoreRepository,
            storeRepository,
            onlinePreferences,
            updateAccountInformationsUseCase,
        )
    }

    @Test
    fun should_get_UserShouldChoose_when_nothing_in_local_storage_and_no_account() {
        // Given
        given(userLocalStoreRepository.getLocalStore()).willReturn(null)
        given(onlinePreferences.observeAccount()).willReturn(Observable.just(empty()))

        // When
        val test = userStoreManager.observeStoreStatus().test()

        // Then
        test.assertNoErrors()
            .assertValueCount(1)
            .assertValueAt(0) { it === UserShouldChoose }

        verifyNoInteractions(storeRepository)
    }

    @Test
    fun should_get_local_store_when_it_is_present_and_user_is_not_online() {
        // Given
        given(userLocalStoreRepository.getLocalStore()).willReturn(store)
        given(onlinePreferences.observeAccount()).willReturn(Observable.just(empty()))

        // When
        val test = userStoreManager.observeStoreStatus().test()

        // Then
        test.assertNoErrors()
            .assertValueCount(1)
            .assertValueAt(0) { it is StorePresent && it.store == store }

        verifyNoInteractions(storeRepository)
    }

    @Test
    fun should_get_local_store_when_account_is_present_and_storeId_matches_local_store() {
        // Given
        given(onlinePreferences.observeAccount()).willReturn(
            Observable.just(
                some(
                    accountFixture.copy(
                        storeId = "storeId",
                    ),
                ),
            ),
        )
        given(userLocalStoreRepository.getLocalStore()).willReturn(store.copy(id = "storeId"))

        // When
        val test = userStoreManager.observeStoreStatus().test()

        // Then
        test.assertNoErrors()
            .assertValueCount(1)
            .assertValueAt(0) { it is StorePresent && it.store == store }

        verifyNoInteractions(storeRepository)
    }

    @Test
    fun should_fetch_online_store_and_save_it_to_storage_when_local_store_is_absent() = runTest {
        // Given
        val distantStore = store.copy(id = "storeId_1")
        given(onlinePreferences.observeAccount()).willReturn(
            Observable.just(
                some(
                    accountFixture.copy(
                        storeId = "storeId_1",
                    ),
                ),
            ),
        )
        given(storeRepository.getStoreDetails("storeId_1"))
            .willReturn(Result.success(distantStore))

        given(userLocalStoreRepository.getLocalStore()).willReturn(null)

        // When
        val value = userStoreManager.observeStoreStatus().awaitFirstOrNull()

        // Then
        assert(value is StorePresent && value.store == distantStore)
        verify(userLocalStoreRepository).saveLocalStore(eq(distantStore))
        verifyNoInteractions(updateAccountInformationsUseCase)
    }

    @Test
    fun should_automatically_observe_new_store_when_it_changed_on_account() = runTest {
        // Given
        val distantStore = store.copy(id = "storeId_1")
        given(onlinePreferences.observeAccount()).willReturn(
            Observable.just(
                some(
                    accountFixture.copy(
                        storeId = "storeId_1",
                    ),
                ),
            ),
        )
        given(storeRepository.getStoreDetails("storeId_1"))
            .willReturn(Result.success(distantStore))

        given(userLocalStoreRepository.getLocalStore()).willReturn(null)

        // When
        val value = userStoreManager.observeStoreStatus().awaitFirstOrNull()

        // Then
        assert(value is StorePresent && value.store == distantStore)

        verify(userLocalStoreRepository).saveLocalStore(eq(distantStore))
    }

    @Test
    fun should_never_fail_when_something_wrong_happened() = runTest {
        // Given
        val distantStore = store.copy(id = "storeId_1")
        given(onlinePreferences.observeAccount()).willReturn(
            Observable.just(
                some(
                    accountFixture.copy(
                        storeId = "storeId_1",
                    ),
                ),
            ),
        )
        given(storeRepository.getStoreDetails("storeId_1")).willReturn(
            Result.failure(
                RuntimeException(
                    "Test error",
                ),
            ),
        )

        given(userLocalStoreRepository.getLocalStore()).willReturn(null)

        // When
        val value = userStoreManager.observeStoreStatus().awaitFirstOrNull()

        // Then
        assert(value is StoreStatusUnknown && value.throwable is RuntimeException)

        verify(userLocalStoreRepository, never()).saveLocalStore(eq(distantStore))
    }

    @Test
    fun should_ask_user_when_localStore_driveStore_notEqual() = runTest {
        // Given
        val driveStore = store.copy(id = "driveStoreId", eCommerceServices = listOf(mock()))
        val localStore = store.copy(id = "localStoreId", eCommerceServices = listOf(mock()))
        given(onlinePreferences.observeAccount()).willReturn(
            (
                Observable.just(
                    some(
                        accountFixture.copy(
                            storeId = "driveStoreId",
                        ),
                    ),
                )
                ),
        )
        given(storeRepository.getStoreDetails("driveStoreId"))
            .willReturn(Result.success(driveStore))
        given(userLocalStoreRepository.getLocalStore()).willReturn(localStore)
        // When
        val value = userStoreManager.observeStoreStatus().awaitFirstOrNull()

        // Then
        assert(
            value is UserShouldChooseBetween && value.stores.contains(localStore) &&
                value.stores.contains(driveStore),
        )

        verify(userLocalStoreRepository, never()).saveLocalStore(any())
        verifyNoInteractions(updateAccountInformationsUseCase)
    }

    @Test
    fun should_save_local_as_pdv_account_when_no_store_id_in_account() = runTest {
        // Given
        val localStore = store.copy(id = "localStoreId", eCommerceServices = listOf(mock()))
        given(onlinePreferences.observeAccount()).willReturn(
            (
                Observable.just(
                    some(
                        accountFixture.copy(
                            storeId = null,
                        ),
                    ),
                )
                ),
        )
        given(userLocalStoreRepository.getLocalStore()).willReturn(localStore)
        given(
            updateAccountInformationsUseCase.execute(
                any(),
            ),
        ).willReturn(Result.success(Unit))

        // When
        val test = userStoreManager.observeStoreStatus().test()
        test.awaitCount(1)

        // Then
        test.assertValueCount(1)
            .assertNoErrors()
            .assertValueAt(0) { it is StorePresent && it.store == localStore }

        verify(updateAccountInformationsUseCase, once()).execute(any())
    }

    @Test
    fun should_publish_a_new_event_when_localStore_was_updated() = runTest {
        // Given
        given(userLocalStoreRepository.getLocalStore()).willReturn(store.copy(id = "anotherId"))
        given(storeRepository.getStoreDetails("driveStoreId")).willReturn(Result.success(store))
        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("accountId"))
        given(onlinePreferences.getAccount()).willReturn(
            accountFixture.copy(storeId = "driveStoreId"),
        )
        given(
            updateAccountInformationsUseCase.execute(
                any(),
            ),
        ).willReturn(Result.success(Unit))

        val accountSubject = BehaviorSubject.create<Optional<Account>>()
        accountSubject.onNext(some(accountFixture.copy(storeId = "driveStoreId")))
        given(onlinePreferences.observeAccount()).willReturn(accountSubject)

        // When
        val testObserver = TestObserver<StoreStatus>()
        userStoreManager.observeStoreStatus().subscribe(testObserver)
        testObserver.awaitCount(1)
        assert(testObserver.values().size == 1)

        val call = userStoreManager.saveStore(store).test()
        call.awaitTerminalEvent()
        testObserver.awaitCount(2)
        assert(testObserver.values().size == 2)
    }

    /* ****************************************
     * Save store
     * ****************************************/

    @Test
    fun should_write_store_to_storage_and_save_it_to_RCU_when_saveStore() = runTest {
        // Given
        given(onlinePreferences.getAuthProfile()).willReturn(
            AuthProfile("accountId"),
        )
        given(onlinePreferences.getAccount()).willReturn(accountFixture)
        given(
            updateAccountInformationsUseCase.execute(
                any(),
            ),
        ).willReturn(Result.success(Unit))

        // When
        val test = userStoreManager.saveStore(store).test()
        test.awaitTerminalEvent()

        // Then
        test.assertComplete()
        verify(updateAccountInformationsUseCase).execute(
            argThat { it.storeId == store.id },
        )
        verify(userLocalStoreRepository).saveLocalStore(eq(store))
    }

    @Test
    fun should_not_write_store_to_local_storage_when_RCU_update_failed() = runTest {
        // Given
        given(onlinePreferences.getAuthProfile()).willReturn(
            AuthProfile("accountId"),
        )
        given(onlinePreferences.getAccount()).willReturn(accountFixture)
        given(updateAccountInformationsUseCase.execute(any())).willReturn(
            Result.failure(
                RuntimeException("Test error"),
            ),
        )

        // When
        val test = userStoreManager.saveStore(store).test()
        test.awaitTerminalEvent()

        // Then
        test.assertError(RuntimeException::class.java)

        verify(updateAccountInformationsUseCase).execute(argThat { it.storeId == store.id })
        verify(userLocalStoreRepository, never()).saveLocalStore(any())
    }

    @Test
    fun should_not_write_store_to_RCU_nor_local_storage_when_it_is_already_user_store() = runTest {
        // Given
        val myStore = store.copy(id = "myStoreId")

        given(onlinePreferences.getAuthProfile()).willReturn(
            AuthProfile(accountId = "accountId"),
        )
        given(onlinePreferences.getAccount()).willReturn(accountFixture.copy(storeId = "myStoreId"))
        given(userLocalStoreRepository.getLocalStore()).willReturn(myStore)

        // When
        val test = userStoreManager.saveStore(myStore).test()

        // Then
        test.assertComplete()

        verify(updateAccountInformationsUseCase, never()).execute(any())
        verify(userLocalStoreRepository, never()).saveLocalStore(any())
    }

    @Test
    fun should_simply_write_to_storage_when_user_is_not_online() {
        // Given
        given(onlinePreferences.getAuthProfile()).willReturn(null)
        given(onlinePreferences.getAccount()).willReturn(null)

        // When
        val test = userStoreManager.saveStore(store).test()

        // Then
        verifyNoInteractions(updateAccountInformationsUseCase)
        verify(userLocalStoreRepository).saveLocalStore(eq(store))
        test.assertComplete()
    }

    @Test
    fun should_write_store_in_favStore_and_driveStore_in_account_and_driveStore_in_local_when_store_is_ecommerce() =
        runTest {
            // Given
            given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("accountId"))
            given(onlinePreferences.getAccount()).willReturn(
                accountFixture.copy(storeId = "myStoreId"),
            )
            given(
                updateAccountInformationsUseCase.execute(
                    any(),
                ),
            ).willReturn(Result.success(Unit))
            // When
            val driveStore = store.copy(id = "driveStore", eCommerceServices = listOf(mock()))
            val test = userStoreManager.saveStore(driveStore).test().await()

            // Then
            verify(updateAccountInformationsUseCase).execute(
                argThat { it.storeId == driveStore.id },
            )
            verify(userLocalStoreRepository).saveLocalStore(driveStore)
            test.assertComplete()
        }

    @Test
    fun should_write_store_in_favStore_and_driveStore_in_account_and_favStore_in_local_when_store_is_ecommerce() =
        runTest {
            // Given
            given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("accountId"))
            given(onlinePreferences.getAccount()).willReturn(
                accountFixture.copy(storeId = "myStoreId"),
            )
            given(
                updateAccountInformationsUseCase.execute(
                    any(),
                ),
            ).willReturn(Result.success(Unit))
            // When
            val driveStore = store.copy(id = "myStoreId", eCommerceServices = listOf(mock()))
            val test = userStoreManager.saveStore(driveStore).test()

            // Then
            verify(updateAccountInformationsUseCase).execute(
                argThat { it.storeId == driveStore.id },
            )
            verify(userLocalStoreRepository).saveLocalStore(driveStore)
            test.assertComplete()
        }

    @Test
    fun should_write_store_in_favStore_in_account_when_account_stores_are_absents_store_is_not_ecommerce() =
        runTest {
            // Given
            given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("accountId"))
            given(onlinePreferences.getAccount()).willReturn(accountFixture.copy(storeId = null))
            given(
                updateAccountInformationsUseCase.execute(
                    any(),
                ),
            ).willReturn(Result.success(Unit))

            // When
            val store = store.copy(id = "storeId", eCommerceServices = emptyList())
            val test = userStoreManager.saveStore(store).test()

            // Then
            verify(updateAccountInformationsUseCase).execute(argThat { it.storeId == store.id })
            verify(userLocalStoreRepository).saveLocalStore(store)
            test.assertComplete()
        }

    @Test
    fun should_write_store_in_favStore_driveStore_in_account_when_store_is_ecommerce_and_favStore_driveStore_are_absent_in_account() =
        runTest {
            // Given
            given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("accountId"))
            given(onlinePreferences.getAccount()).willReturn(accountFixture.copy(storeId = null))
            given(
                updateAccountInformationsUseCase.execute(
                    any(),
                ),
            ).willReturn(Result.success(Unit))

            // When
            val store = store.copy(id = "storeId", eCommerceServices = listOf(mock()))
            val test = userStoreManager.saveStore(store).test()

            // Then
            verify(updateAccountInformationsUseCase).execute(argThat { it.storeId == store.id })
            verify(userLocalStoreRepository).saveLocalStore(store)
            test.assertComplete()
        }
}
