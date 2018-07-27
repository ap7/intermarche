package com.intermarche.moninter.domain.store.user

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.Data.partAccount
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
import com.intermarche.moninter.utils.inOrder
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.some
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyZeroInteractions
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class UserStoresManagerTest {

    private lateinit var userStoreManager: UserStoresManager

    @Mock private lateinit var onlinePreferences: OnlinePreferences
    @Mock private lateinit var userLocalStoreRepository: UserLocalStoreRepository
    @Mock private lateinit var storeRepository: StoreRepository
    @Mock private lateinit var accountService: AccountService

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()

        userStoreManager = UserStoresManager(userLocalStoreRepository, storeRepository, onlinePreferences, accountService)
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

        verifyZeroInteractions(storeRepository)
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

        verifyZeroInteractions(storeRepository)
    }

    @Test
    fun should_get_local_store_when_account_is_present_and_storeId_matches_local_store() {
        // Given
        given(onlinePreferences.observeAccount()).willReturn(Observable.just(some(partAccount.copy(storeId = "storeId", driveStoreId = null))))
        given(userLocalStoreRepository.getLocalStore()).willReturn(store.copy(id = "storeId"))

        // When
        val test = userStoreManager.observeStoreStatus().test()

        // Then
        test.assertNoErrors()
                .assertValueCount(1)
                .assertValueAt(0) { it is StorePresent && it.store == store }

        verifyZeroInteractions(storeRepository)
    }


    @Test
    fun should_fetch_online_store_and_save_it_to_storage_when_local_store_is_absent() {
        // Given
        val distantStore = store.copy(id = "storeId_1")
        given(onlinePreferences.observeAccount()).willReturn(Observable.just(some(partAccount.copy(storeId = "storeId_1", driveStoreId = null))))
        given(storeRepository.getStoreDetails("storeId_1")).willReturn(Single.just(distantStore))

        given(userLocalStoreRepository.getLocalStore()).willReturn(null)

        // When
        val test = userStoreManager.observeStoreStatus().test()

        // Then
        test.assertNoErrors()
                .assertValueCount(1)
                .assertValueAt(0) { it is StorePresent && it.store == distantStore }

        verify(userLocalStoreRepository).saveLocalStore(eq(distantStore))
    }

    @Test
    fun should_automatically_observe_new_store_when_it_changed_on_account() {
        // Given
        val distantStore = store.copy(id = "storeId_1")
        given(onlinePreferences.observeAccount()).willReturn(Observable.just(some(partAccount.copy(storeId = "storeId_1", driveStoreId = null))))
        given(storeRepository.getStoreDetails("storeId_1")).willReturn(Single.just(distantStore))

        given(userLocalStoreRepository.getLocalStore()).willReturn(null)

        // When
        val test = userStoreManager.observeStoreStatus().test()

        // Then
        test.assertNoErrors()
                .assertValueCount(1)
                .assertValueAt(0) { it is StorePresent && it.store == distantStore }

        verify(userLocalStoreRepository).saveLocalStore(eq(distantStore))
    }


    @Test
    fun should_never_fail_when_something_wrong_happened() {
        // Given
        val distantStore = store.copy(id = "storeId_1")
        given(onlinePreferences.observeAccount()).willReturn(Observable.just(some(partAccount.copy(storeId = "storeId_1", driveStoreId = null))))
        given(storeRepository.getStoreDetails("storeId_1")).willReturn(Single.error(RuntimeException("Test error")))

        given(userLocalStoreRepository.getLocalStore()).willReturn(null)

        // When
        val test = userStoreManager.observeStoreStatus().test()

        // Then
        test.assertNoErrors()
                .assertValueCount(1)
                .assertValueAt(0) { it is StoreStatusUnknown && it.throwable is RuntimeException }

        verify(userLocalStoreRepository, never()).saveLocalStore(eq(distantStore))
    }

    @Test
    fun should_write_driveStore_in_favStore_to_account_and_to_local_when_pdvDrive_exists_and_is_not_eCommerce() {
        // Given
        val noECommerceStore = store.copy(eCommerceServices = emptyList())
        given(onlinePreferences.observeAccount()).willReturn(Observable.just(some(partAccount.copy(storeId = null, driveStoreId = "driveStoreId"))))
        given(storeRepository.getStoreDetails("driveStoreId")).willReturn(Single.just(noECommerceStore))
        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("accessToken", "accountId"))
        given(accountService.updateAccount(any(), any())).willReturn(Completable.complete())

        // When
        val test = userStoreManager.observeStoreStatus().test()

        // Then
        test.assertValueCount(1)
                .assertNoErrors()
                .assertValueAt(0) { it is StorePresent && it.store == noECommerceStore }
        verify(accountService).updateAccount(eq("accountId"), argThat { it.storeId == "driveStoreId" })
        verify(userLocalStoreRepository).saveLocalStore(eq(noECommerceStore))
    }

    @Test
    fun should_save_favStore_to_local_when_favStore_driveStore_equal_and_ecommerce_and_exist() {
        //Given
        val commonStoreId = "storeID"
        val ecommerceStore = store.copy(id = commonStoreId, eCommerceServices = listOf(mock()))
        given(onlinePreferences.observeAccount()).willReturn(Observable.just(some(partAccount.copy(storeId = commonStoreId, driveStoreId = commonStoreId))))
        given(storeRepository.getStoreDetails(commonStoreId)).willReturn(Single.just(ecommerceStore))

        //When
        val test = userStoreManager.observeStoreStatus().test()

        //Then
        test.assertValueCount(1)
                .assertNoErrors()
                .assertValueAt(0) { it is StorePresent && it.store == ecommerceStore }

        verify(userLocalStoreRepository).saveLocalStore(eq(ecommerceStore))
        verifyZeroInteractions(accountService)
    }

    @Test
    fun should_save_favStore_to_local_when_favstore_driveStore_notEqual_and_favStore_is_not_ecommerce() {
        //Given
        val favStore = store.copy(id = "favStoreId", eCommerceServices = emptyList())
        val driveStore = store.copy(id = "driveStoreId", eCommerceServices = listOf(mock()))
        given(onlinePreferences.observeAccount()).willReturn((Observable.just(some(partAccount.copy(storeId = "favStoreId", driveStoreId = "driveStoreId")))))
        given(storeRepository.getStoreDetails("favStoreId")).willReturn(Single.just(favStore))
        given(storeRepository.getStoreDetails("driveStoreId")).willReturn(Single.just(driveStore))
        //When
        val test = userStoreManager.observeStoreStatus().test()

        //Then
        test.assertValueCount(1)
                .assertNoErrors()
                .assertValueAt(0) { it is StorePresent && it.store == favStore }
        verify(userLocalStoreRepository).saveLocalStore(eq(favStore))
        verifyZeroInteractions(accountService)
    }

    @Test
    fun should_ask_user_when_favStore_driveStore_notEqual_and_both_ecommerce() {
        //Given
        val favStore = store.copy(id = "favStoreId", eCommerceServices = listOf(mock()))
        val driveStore = store.copy(id = "driveStoreId", eCommerceServices = listOf(mock()))
        given(onlinePreferences.observeAccount()).willReturn((Observable.just(some(partAccount.copy(storeId = "favStoreId", driveStoreId = "driveStoreId")))))
        given(storeRepository.getStoreDetails("favStoreId")).willReturn(Single.just(favStore))
        given(storeRepository.getStoreDetails("driveStoreId")).willReturn(Single.just(driveStore))
        //When
        val test = userStoreManager.observeStoreStatus().test()

        //Then
        test.assertValueCount(1)
                .assertNoErrors()
                .assertValueAt(0) { it is UserShouldChooseBetween && it.stores.contains(favStore) && it.stores.contains(driveStore) }
        verify(userLocalStoreRepository, never()).saveLocalStore(any())
        verifyZeroInteractions(accountService)
    }

    @Test
    fun should_save_faveStore_in_local_when_driveStore_absent_and_favStore_exist_and_ecommerce() {
        //Given
        given(onlinePreferences.observeAccount()).willReturn(Observable.just(some(partAccount.copy(storeId = "favStore", driveStoreId = null))))
        val storeCopy = store.copy(id = "favStore", eCommerceServices = listOf(mock()))
        given(storeRepository.getStoreDetails("favStore")).willReturn(Single.just(storeCopy))
        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("accessToken", "accountId"))
        given(accountService.updateAccount(eq("accountId"), any())).willReturn(Completable.complete())


        //When
        val test = userStoreManager.observeStoreStatus().test()

        //Then
        test.assertValueCount(1)
                .assertNoErrors()
                .assertValueAt(0) { it is StorePresent && it.store == storeCopy }
        verify(userLocalStoreRepository).saveLocalStore(storeCopy)
        verify(accountService).updateAccount(eq("accountId"), argThat { it.driveStoreId == storeCopy.id })
    }

    @Test
    fun should_save_faveStore_in_local_when_driveStore_absent_and_favStore_exist_and_not_ecommerce() {
        //Given
        given(onlinePreferences.observeAccount()).willReturn(Observable.just(some(partAccount.copy(storeId = "favStore", driveStoreId = null))))
        val storeCopy = store.copy(id = "favStore", eCommerceServices = emptyList())
        given(storeRepository.getStoreDetails("favStore")).willReturn(Single.just(storeCopy))


        //When
        val test = userStoreManager.observeStoreStatus().test()

        //Then
        test.assertValueCount(1)
                .assertNoErrors()
                .assertValueAt(0) { it is StorePresent && it.store == storeCopy }
        verify(userLocalStoreRepository).saveLocalStore(storeCopy)
        verify(accountService, never()).updateAccount(eq("accountId"), any())
    }

    @Test
    fun should_write_driveStore_in_favStore_in_account_and_local_when_favStore_absent_and_driveStore_is_ecommerce() {
        //Given
        given(onlinePreferences.observeAccount()).willReturn(Observable.just(some(partAccount.copy(storeId = null, driveStoreId = "driveStore"))))
        val storeCopy = store.copy(id = "driveStore", eCommerceServices = listOf(mock()))
        given(storeRepository.getStoreDetails("driveStore")).willReturn(Single.just(storeCopy))
        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("accessToken", "accountId"))
        given(accountService.updateAccount(eq("accountId"), any())).willReturn(Completable.complete())


        //When
        val test = userStoreManager.observeStoreStatus().test()

        //Then
        test.assertValueCount(1)
                .assertNoErrors()
                .assertValueAt(0) { it is StorePresent && it.store == storeCopy }
        verify(userLocalStoreRepository).saveLocalStore(storeCopy)
        verify(accountService).updateAccount(eq("accountId"), argThat { it.storeId == storeCopy.id })
    }

    @Test
    fun should_get_UserShouldChoose_when_has_account_and_favStore_driveStore_absent() {
        //Given
        given(onlinePreferences.observeAccount()).willReturn(Observable.just(some(partAccount.copy(storeId = null, driveStoreId = null))))

        //When
        val test = userStoreManager.observeStoreStatus().test()

        //Then
        test.assertValueCount(1)
                .assertNoErrors()
                .assertValueAt(0) { it is UserShouldChoose }

    }

    @Test
    fun should_get_localStore_when_favStore_localStore_is_equal() {
        //Given
        given(userLocalStoreRepository.getLocalStore()).willReturn(store.copy(id = "favStoreId"))
        given(onlinePreferences.observeAccount()).willReturn(Observable.just(some(partAccount.copy(storeId = "favStoreId", driveStoreId = null))))

        //When
        val test = userStoreManager.observeStoreStatus().test()


        //Then
        test.assertValueCount(1)
                .assertNoErrors()
                .assertValueAt(0) { it is StorePresent && it.store.id == "favStoreId" }

    }

    @Test
    fun should_get_localStore_when_favStore_localStore_are_different() {

        //Given
        val localStore = store.copy(id = "localStore", eCommerceServices = listOf(mock()))
        val favStore = store.copy("favStoreId", eCommerceServices = listOf(mock()))
        given(userLocalStoreRepository.getLocalStore()).willReturn(localStore)
        given(storeRepository.getStoreDetails("favStoreId")).willReturn(Single.just(favStore))
        given(onlinePreferences.observeAccount()).willReturn(Observable.just(some(partAccount.copy(storeId = "favStoreId", driveStoreId = null))))
        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("accessToken", "accountId"))
        given(accountService.updateAccount(eq("accountId"), any())).willReturn(Completable.complete())


        //When
        val test = userStoreManager.observeStoreStatus().test()


        //Then
        test.assertValueCount(1)
                .assertNoErrors()
                .assertValueAt(0) { it is UserShouldChooseBetween && it.stores.contains(localStore) && it.stores.contains(favStore) }

    }


    @Test
    fun should_get_driveStore_when_favStore_driveStore_are_different() {

        //Given
        val localStore = store.copy(id = "localStore", eCommerceServices = listOf(mock()))
        val driveStore = store.copy("driveStoreId", eCommerceServices = listOf(mock()))
        given(userLocalStoreRepository.getLocalStore()).willReturn(localStore)
        given(storeRepository.getStoreDetails("driveStoreId")).willReturn(Single.just(driveStore))
        given(onlinePreferences.observeAccount()).willReturn(Observable.just(some(partAccount.copy(storeId = null, driveStoreId = "driveStoreId"))))
        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("accessToken", "accountId"))
        given(accountService.updateAccount(eq("accountId"), any())).willReturn(Completable.complete())


        //When
        val test = userStoreManager.observeStoreStatus().test()


        //Then
        test.assertValueCount(1)
                .assertNoErrors()
                .assertValueAt(0) { it is UserShouldChooseBetween && it.stores.contains(localStore) && it.stores.contains(driveStore) }

    }

    @Test
    fun should_get_userShouldChangeStore_with_localStore_favStore_driveStore_when_favStore_localStore_driveStore_are_different() {
        //Given
        val localStore = store.copy(id = "localStore", eCommerceServices = listOf(mock()))
        val favStore = store.copy("favStoreId", eCommerceServices = listOf(mock()))
        val driveStore = store.copy("driveStoreId", eCommerceServices = listOf(mock()))

        given(userLocalStoreRepository.getLocalStore()).willReturn(localStore)
        given(storeRepository.getStoreDetails("favStoreId")).willReturn(Single.just(favStore))
        given(storeRepository.getStoreDetails("driveStoreId")).willReturn(Single.just(driveStore))
        given(onlinePreferences.observeAccount()).willReturn(Observable.just(some(partAccount.copy(storeId = "favStoreId", driveStoreId = "driveStoreId"))))


        //When
        val test = userStoreManager.observeStoreStatus().test()


        //Then
        test.assertValueCount(1)
                .assertNoErrors()
                .assertValueAt(0) { it is UserShouldChooseBetween && it.stores.contains(localStore) && it.stores.contains(favStore) && it.stores.contains(driveStore) }

    }

    @Test
    fun should_gget_userShouldChangeStore_with_favStore_driveStore_when_favStore_driveStore_are_different_and_localStore_same_as_favStore() {
        //Given
        val favStore = store.copy("favStoreId", eCommerceServices = listOf(mock()))
        val driveStore = store.copy("driveStoreId", eCommerceServices = listOf(mock()))

        given(userLocalStoreRepository.getLocalStore()).willReturn(favStore)
        given(storeRepository.getStoreDetails("driveStoreId")).willReturn(Single.just(driveStore))
        given(onlinePreferences.observeAccount()).willReturn(Observable.just(some(partAccount.copy(storeId = "favStoreId", driveStoreId = "driveStoreId"))))


        //When
        val test = userStoreManager.observeStoreStatus().test()


        //Then
        test.assertValueCount(1)
                .assertNoErrors()
                .assertValueAt(0) { it is UserShouldChooseBetween && it.stores.contains(favStore) && it.stores.contains(driveStore) }

    }

    @Test
    fun should_publish_a_new_event_when_localStore_was_updated() {
        //Given
        given(userLocalStoreRepository.getLocalStore()).willReturn(store.copy(id = "anotherId"))
        given(storeRepository.getStoreDetails("driveStoreId")).willReturn(Single.just(store))
        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("abcd", "accountId"))
        given(onlinePreferences.getAccount()).willReturn(partAccount.copy(storeId = "driveStoreId", driveStoreId = "driveStoreId"))
        given(accountService.updateAccount(eq("accountId"), any())).willReturn(Completable.complete())

        val accountSubject = BehaviorSubject.create<Optional<Account>>()
        accountSubject.onNext(some(partAccount.copy(storeId = "driveStoreId", driveStoreId = "driveStoreId")))
        given(onlinePreferences.observeAccount()).willReturn(accountSubject)

        // When
        val test = userStoreManager.observeStoreStatus().test()
        test.assertValueCount(1)

        userStoreManager.saveStore(store).test()

        test.assertValueCount(2)
    }


    /* ****************************************
     * Save store
     * ****************************************/

    @Test
    fun should_write_store_to_storage_and_save_it_to_RCU_when_saveStore() {
        // Given
        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("accessToken", "accountId"))
        given(onlinePreferences.getAccount()).willReturn(partAccount)
        given(accountService.updateAccount(eq("accountId"), any())).willReturn(Completable.complete())

        // When
        val test = userStoreManager.saveStore(store).test()

        // Then
        test.assertComplete()

        inOrder(accountService, userLocalStoreRepository) {
            verify(accountService).updateAccount(eq("accountId"), argThat { it.storeId == store.id })
            verify(userLocalStoreRepository).saveLocalStore(eq(store))
        }
    }

    @Test
    fun should_not_write_store_to_local_storage_when_RCU_update_failed() {
        // Given
        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("accessToken", "accountId"))
        given(onlinePreferences.getAccount()).willReturn(partAccount)
        given(accountService.updateAccount(eq("accountId"), any())).willReturn(Completable.error(RuntimeException("Test error")))

        // When
        val test = userStoreManager.saveStore(store).test()

        // Then
        test.assertError(RuntimeException::class.java)

        verify(accountService).updateAccount(eq("accountId"), argThat { it.storeId == store.id })
        verify(userLocalStoreRepository, never()).saveLocalStore(any())
    }

    @Test
    fun should_not_write_store_to_RCU_nor_local_storage_when_it_is_already_user_store() {
        // Given
        val myStore = store.copy(id = "myStoreId")

        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile(accessToken = "accessToken", accountId = "accountId"))
        given(onlinePreferences.getAccount()).willReturn(partAccount.copy(storeId = "myStoreId"))
        given(userLocalStoreRepository.getLocalStore()).willReturn(myStore)

        // When
        val test = userStoreManager.saveStore(myStore).test()

        // Then
        test.assertComplete()

        verify(accountService, never()).updateAccount(any(), any())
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
        verifyZeroInteractions(accountService)
        verify(userLocalStoreRepository).saveLocalStore(eq(store))
        test.assertComplete()
    }

    @Test
    fun should_write_store_in_favStore_and_driveStore_in_account_and_driveStore_in_local_when_store_is_ecommerce() {
        //Given
        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("abcd", "accountId"))
        given(onlinePreferences.getAccount()).willReturn(partAccount.copy(storeId = "myStoreId", driveStoreId = "driveStore"))
        given(accountService.updateAccount(eq("accountId"), any())).willReturn(Completable.complete())
        //When
        val driveStore = store.copy(id = "driveStore", eCommerceServices = listOf(mock()))
        val test = userStoreManager.saveStore(driveStore).test()

        //Then
        verify(accountService).updateAccount(eq("accountId"), argThat { it.storeId == driveStore.id && it.driveStoreId == driveStore.id })
        verify(userLocalStoreRepository).saveLocalStore(driveStore)
        test.assertComplete()
    }

    @Test
    fun should_write_store_in_favStore_and_driveStore_in_account_and_favStore_in_local_when_store_is_ecommerce() {
        //Given
        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("abcd", "accountId"))
        given(onlinePreferences.getAccount()).willReturn(partAccount.copy(storeId = "myStoreId", driveStoreId = "driveStore"))
        given(accountService.updateAccount(eq("accountId"), any())).willReturn(Completable.complete())
        //When
        val driveStore = store.copy(id = "myStoreId", eCommerceServices = listOf(mock()))
        val test = userStoreManager.saveStore(driveStore).test()

        //Then
        verify(accountService).updateAccount(eq("accountId"), argThat { it.storeId == driveStore.id && it.driveStoreId == driveStore.id })
        verify(userLocalStoreRepository).saveLocalStore(driveStore)
        test.assertComplete()
    }


    @Test
    fun should_write_store_in_favStore_in_account_when_account_stores_are_absents_store_is_not_ecommerce() {
        //Given
        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("abcd", "accountId"))
        given(onlinePreferences.getAccount()).willReturn(partAccount.copy(storeId = null, driveStoreId = null))
        given(accountService.updateAccount(eq("accountId"), any())).willReturn(Completable.complete())

        //When
        val store = store.copy(id = "storeId", eCommerceServices = emptyList())
        val test = userStoreManager.saveStore(store).test()

        //Then
        verify(accountService).updateAccount(eq("accountId"), argThat { it.storeId == store.id && it.driveStoreId == null })
        verify(userLocalStoreRepository).saveLocalStore(store)
        test.assertComplete()
    }

    @Test
    fun should_write_store_in_favStore_driveStore_in_account_when_store_is_ecommerce_and_favStore_driveStore_are_absent_in_account() {
        //Given
        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("abcd", "accountId"))
        given(onlinePreferences.getAccount()).willReturn(partAccount.copy(storeId = null, driveStoreId = null))
        given(accountService.updateAccount(eq("accountId"), any())).willReturn(Completable.complete())

        //When
        val store = store.copy(id = "storeId", eCommerceServices = listOf(mock()))
        val test = userStoreManager.saveStore(store).test()

        //Then
        verify(accountService).updateAccount(eq("accountId"), argThat { it.storeId == store.id && it.driveStoreId == store.id })
        verify(userLocalStoreRepository).saveLocalStore(store)
        test.assertComplete()
    }

}
