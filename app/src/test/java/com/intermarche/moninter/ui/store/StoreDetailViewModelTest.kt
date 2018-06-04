package com.intermarche.moninter.ui.store

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account.LoyaltyCard
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.SaveUserDriveStoreInteractor
import com.intermarche.moninter.domain.store.SaveUserLoyaltyStoreInteractor
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE24
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.domain.store.Store.Contact
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.account.Data
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType
import com.intermarche.moninter.ui.store.UIStoreType.BOTH
import com.intermarche.moninter.ui.store.UIStoreType.PHYSICAL
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.inOrder
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.some
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class StoreDetailViewModelTest {

    @Mock lateinit var listener: StoreDetailViewModel.Listener
    @Mock lateinit var locationSource: LocationSource
    @Mock lateinit var userProfile: UserProfile
    @Mock lateinit var saveUserDrive: SaveUserDriveStoreInteractor
    @Mock lateinit var saveUserLoyalty: SaveUserLoyaltyStoreInteractor
    @Mock
    lateinit var syncAccountInteractor: SyncAccountInteractor


    val store = Store(
            id = "id",
            tradeNameLabel = "tradeName",
            modelLabel = "model",
            contact = Contact("tel", "mail", "fax", "mobile"),
            address = Address("address", null, LatLon(1.0, 1.0), "postCode", "town", "region"),
            services = emptyList(),
            eCommerceServices = emptyList(),
            distance = 0,
            openingDays = emptyList())

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        given(userProfile.observeStore()).willReturn(Observable.just(some(store)))
        given(syncAccountInteractor.doSync()).willReturn(Completable.complete())
    }

    @Test
    fun should_store_not_be_chooseable_when_store_already_is_drive_store() {
        // Given
        given(userProfile.observeStore()).willReturn(Observable.just(some(store)))

        // When
        val viewModel = StoreDetailViewModel(locationSource, userProfile, saveUserDrive, saveUserLoyalty, syncAccountInteractor, store, StoreType.DRIVE)

        // Then
        Truth.assertThat(viewModel.canChoose.get()).isEqualTo(false)
    }

    @Test
    fun should_store_be_chooseable_when_no_store_already_choosen() {
        // Given
        given(userProfile.observeStore()).willReturn(Observable.never())

        // When
        val viewModel = StoreDetailViewModel(locationSource, userProfile, saveUserDrive, saveUserLoyalty, syncAccountInteractor, store, StoreType.DRIVE)

        // Then
        Truth.assertThat(viewModel.canChoose.get()).isEqualTo(true)
    }

    @Test
    fun should_store_not_be_chooseable_when_store_already_is_loyalty_store() {
        // Given
        val loyaltyCard = LoyaltyCard("cardNumber", "loyaltyStoreId")
        given(userProfile.getAccount()).willReturn(Data.baseAccount.copy(loyaltyCard = loyaltyCard))
        val store = store.copy(id = "loyaltyStoreId")

        // When
        val viewModel = StoreDetailViewModel(locationSource, userProfile, saveUserDrive, saveUserLoyalty, syncAccountInteractor, store, StoreType.LOYALTY)

        // Then
        Truth.assertThat(viewModel.canChoose.get()).isFalse()
    }

    @Test
    fun should_store_be_chooseable_when_current_user_store_is_different() {
        // Given
        val loyaltyCard = LoyaltyCard("cardNumber", "someOtherId")
        given(userProfile.getAccount()).willReturn(Data.baseAccount.copy(loyaltyCard = loyaltyCard))
        val store = store.copy(id = "loyaltyStoreId")

        // When
        val viewModel = StoreDetailViewModel(locationSource, userProfile, saveUserDrive, saveUserLoyalty, syncAccountInteractor, store, StoreType.LOYALTY)

        // Then
        Truth.assertThat(viewModel.canChoose.get()).isTrue()
    }

    @Test
    fun should_store_be_chooseable_when_current_user_drive_store_is_different() {
        // Given
        given(userProfile.observeStore()).willReturn(Observable.just(some(store.copy(id = "someOtherId"))))

        // When
        val viewModel = StoreDetailViewModel(locationSource, userProfile, saveUserDrive, saveUserLoyalty, syncAccountInteractor, store, StoreType.DRIVE)

        // Then
        Truth.assertThat(viewModel.canChoose.get()).isTrue()
    }

    @Test
    fun should_invoke_save_then_invoke_listener_when_user_requested_save() {
        // Given
        val viewModel = StoreDetailViewModel(locationSource, userProfile, saveUserDrive, saveUserLoyalty, syncAccountInteractor, store, StoreType.DRIVE)
        viewModel.listener = listener
        given(saveUserDrive.execute(any())).willReturn(Completable.complete())

        // When
        viewModel.onChoose(mock())

        // Then
        inOrder(saveUserDrive, listener) {
            verify(saveUserDrive).execute(eq(store))
            verify(listener).onStoreChosen(eq(store))
        }
    }

    @Test
    fun should_invoke_save_then_invoke_listener_when_user_requested_save_with_loyalty() {
        // Given
        val viewModel = StoreDetailViewModel(locationSource, userProfile, saveUserDrive, saveUserLoyalty, syncAccountInteractor, store, StoreType.LOYALTY)
        viewModel.listener = listener
        given(saveUserLoyalty.execute(any())).willReturn(Completable.complete())

        // When
        viewModel.onChoose(mock())

        // Then
        inOrder(saveUserLoyalty, listener) {
            verify(saveUserLoyalty).execute(eq(store))
            verify(listener).onStoreChosen(eq(store))
        }
    }

    @Test
    fun should_not_crash_when_user_requested_save_but_no_listener_present() {
        // Given
        val viewModel = StoreDetailViewModel(locationSource, userProfile, saveUserDrive, saveUserLoyalty, syncAccountInteractor, store, StoreType.DRIVE)
        viewModel.listener = listener
        given(saveUserDrive.execute(any())).willReturn(Completable.complete())

        // When
        viewModel.onChoose(mock())

        // Then
        inOrder(saveUserDrive, listener) {
            verify(saveUserDrive).execute(eq(store))
            verify(listener).onStoreChosen(eq(store))
        }
    }

    @Test
    fun should_be_my_fidelity_store_when_id_matches_my_fidelity_store() {
        // Given
        val account = Data.baseAccount.copy(
                loyaltyCard = LoyaltyCard("cardNumber", "loyaltyStoreId")
        )
        val store = store.copy(id = "loyaltyStoreId")
        given(userProfile.getAccount()).willReturn(account)
        val viewModel = StoreDetailViewModel(locationSource, userProfile, saveUserDrive, saveUserLoyalty, syncAccountInteractor, store, StoreType.DRIVE)

        // When
        val isFidStore = viewModel.isMyFidelityStore

        // Then
        Truth.assertThat(isFidStore).isTrue()
    }

    @Test
    fun should_get_type_BOTH_when_store_has_both_ecommerce_and_physical() {
        // Given
        val viewModel = StoreDetailViewModel(locationSource, userProfile, saveUserDrive, saveUserLoyalty, syncAccountInteractor, store.copy(eCommerceServices = listOf(ECommerceService(DRIVE24))), StoreType.DRIVE)

        // When
        val storeCategory = viewModel.storeCategory

        // Then
        Truth.assertThat(storeCategory).isEqualTo(BOTH)
    }

    @Test
    fun should_get_type_PHYSICAL_when_store_has_no_ecommerce() {
        // Given
        val viewModel = StoreDetailViewModel(locationSource, userProfile, saveUserDrive, saveUserLoyalty, syncAccountInteractor, store.copy(eCommerceServices = emptyList()), StoreType.DRIVE)

        // When
        val storeCategory = viewModel.storeCategory

        // Then
        Truth.assertThat(storeCategory).isEqualTo(PHYSICAL)
    }

    @Test
    fun should_obtain_an_error_when_save_store_failed() {
        // Given
        val viewModel = StoreDetailViewModel(locationSource, userProfile, saveUserDrive, saveUserLoyalty, syncAccountInteractor, store, StoreType.DRIVE)
        viewModel.listener = listener
        given(saveUserDrive.execute(eq(store))).willReturn(Completable.error(RuntimeException("Test error")))

        // When
        viewModel.onChoose(mock())

        // Then
        inOrder(saveUserDrive, listener) {
            verify(saveUserDrive).execute(eq(store))
            verify(listener).onSaveUserStoreError(any())
        }
    }

    @Test
    fun should_update_when_store_changed() {
        // Given
        val storeObservable = BehaviorSubject.createDefault(some(store))
        given(userProfile.observeStore()).willReturn(storeObservable)

        // When
        val viewModel = StoreDetailViewModel(locationSource, userProfile, saveUserDrive, saveUserLoyalty, syncAccountInteractor, store, StoreType.DRIVE)
        Truth.assertThat(viewModel.canChoose.get()).isFalse()

        storeObservable.onNext(some(store.copy(id = "ACompleteNewStore"))) // Switch user's store

        // Then
        Truth.assertThat(viewModel.canChoose.get()).isTrue()
    }

    @Test
    fun should_trigger_account_sync_when_init_account() {
        // Given
        val viewModel = StoreDetailViewModel(locationSource, userProfile, saveUserDrive, saveUserLoyalty, syncAccountInteractor, store, StoreType.DRIVE)

        // When
        viewModel.refreshAccountIfNeeded()

        // Then
        verify(syncAccountInteractor).doSync()

    }
}
