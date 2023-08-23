package com.intermarche.moninter.ui.store.details

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account.LoyaltyCard
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.gasstation.GasStationUseCase
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.SaveUserDriveStoreInteractor
import com.intermarche.moninter.domain.store.SaveUserLoyaltyStoreInteractor
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE24
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.domain.store.Store.Contact
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.domain.store.StoreNextTimeSlotInteractor
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.account.Data
import com.intermarche.moninter.ui.store.SaveStoreITMCartNotEmptyException
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.details.legacy.StoreDetailViewModelLegacy
import com.intermarche.moninter.ui.store.details.legacy.UIStoreType.BOTH
import com.intermarche.moninter.ui.store.details.legacy.UIStoreType.PHYSICAL
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.inOrder
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class StoreDetailViewModelLegacyTest {

    @Mock
    lateinit var listener: StoreDetailViewModelLegacy.Listener

    @Mock
    lateinit var locationSource: LocationSource

    @Mock
    lateinit var userProfile: UserProfile

    @Mock
    lateinit var saveUserDrive: SaveUserDriveStoreInteractor

    @Mock
    lateinit var saveUserLoyalty: SaveUserLoyaltyStoreInteractor

    @Mock
    lateinit var syncAccountInteractor: SyncAccountInteractor

    @Mock
    lateinit var storesManager: UserStoresManager

    @Mock
    lateinit var gasStationUseCase: GasStationUseCase

    @Mock
    lateinit var storeNextTimeSlotInteractor: StoreNextTimeSlotInteractor

    @Mock
    lateinit var mockPreferences: SharedPreferences

    @Mock
    lateinit var shoppingCart: ShoppingCart
    val store = Store(
        id = "id",
        storeCode = "storeCode",
        tradeNameLabel = "tradeName",
        modelLabel = "model",
        contact = Contact("tel", "mail", "fax", "mobile"),
        address = Address("address", null, LatLon(1.0, 1.0), "postCode", "town", "region"),
        services = emptyList(),
        eCommerceServices = emptyList(),
        distance = 0,
        openingDays = emptyList(),
        exceptionalDates = null,
    )

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(mockPreferences)
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store)))
        given(syncAccountInteractor.doSync()).willReturn(Completable.complete())
    }

    @Test
    fun should_store_not_be_chooseable_when_store_already_is_drive_store() {
        // Given
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store)))

        // When
        val viewModel = storeDetailViewModel()

        // Then
        Truth.assertThat(viewModel.canChoose.get()).isEqualTo(false)
    }

    @Test
    fun should_store_be_chooseable_when_no_store_already_choosen() {
        // Given
        given(storesManager.observeStoreStatus()).willReturn(Observable.never())

        // When
        val viewModel = storeDetailViewModel()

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
        val viewModel = storeDetailViewModel(store = store, storeType = StoreType.LOYALTY)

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
        val viewModel = storeDetailViewModel(store = store, storeType = StoreType.LOYALTY)

        // Then
        Truth.assertThat(viewModel.canChoose.get()).isTrue()
    }

    @Test
    fun should_store_be_chooseable_when_current_user_drive_store_is_different() {
        // Given
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    store.copy(
                        id = "someOtherId",
                    ),
                ),
            ),
        )

        // When
        val viewModel = storeDetailViewModel()

        // Then
        Truth.assertThat(viewModel.canChoose.get()).isTrue()
    }

    @Test
    fun should_invoke_save_then_invoke_listener_when_user_requested_save() {
        // Given
        given(shoppingCart.getItems(ITM)).willAnswer { emptyList<ShoppingCart.Item>() }
        val viewModel = storeDetailViewModel()
        viewModel.listener = listener
        given(
            saveUserDrive.execute(
                any<Store>(),
                ArgumentMatchers.isNotNull(),
                ArgumentMatchers.anyBoolean(),
            ),
        ).willReturn(
            Completable.complete(),
        )

        // When
        viewModel.onChoose(mock())

        // Then
        inOrder(saveUserDrive, listener) {
            verify(saveUserDrive).execute(
                eq(store),
                ArgumentMatchers.isNotNull(),
                ArgumentMatchers.anyBoolean(),
            )
            verify(listener).onStoreChosen(eq(store))
        }
    }

    @Test
    fun should_invoke_save_then_invoke_listener_when_user_requested_save_with_loyalty() {
        // Given
        val viewModel = storeDetailViewModel(storeType = StoreType.LOYALTY)
        viewModel.listener = listener
        given(saveUserLoyalty.execute(any<Store>())).willReturn(Completable.complete())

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
        val viewModel = storeDetailViewModel()
        viewModel.listener = listener
        given(
            saveUserDrive.execute(
                any<Store>(),
                ArgumentMatchers.isNotNull(),
                ArgumentMatchers.anyBoolean(),
            ),
        ).willReturn(
            Completable.complete(),
        )
        given(shoppingCart.getItems(ITM)).willAnswer { emptyList<ShoppingCart.Item>() }

        // When
        viewModel.onChoose(mock())

        // Then
        inOrder(saveUserDrive, listener) {
            verify(saveUserDrive).execute(
                eq(store),
                ArgumentMatchers.isNotNull(),
                ArgumentMatchers.anyBoolean(),
            )
            verify(listener).onStoreChosen(eq(store))
        }
    }

    @Test
    fun should_be_my_fidelity_store_when_id_matches_my_fidelity_store() {
        // Given
        val account = Data.baseAccount.copy(
            loyaltyCard = LoyaltyCard("cardNumber", "loyaltyStoreId"),
        )
        val store = store.copy(id = "loyaltyStoreId")
        given(userProfile.getAccount()).willReturn(account)
        val viewModel = storeDetailViewModel(store = store)

        // When
        val isFidStore = viewModel.isMyFidelityStore

        // Then
        Truth.assertThat(isFidStore).isTrue()
    }

    @Test
    fun should_get_type_BOTH_when_store_has_both_ecommerce_and_physical() {
        // Given
        val viewModel = storeDetailViewModel(
            store = store.copy(
                isPhysical = true,
                eCommerceServices = listOf(
                    ECommerceService(DRIVE24),
                ),
            ),
        )

        // When
        val storeCategory = viewModel.storeCategory

        // Then
        Truth.assertThat(storeCategory).isEqualTo(BOTH)
    }

    @Test
    fun should_get_type_PHYSICAL_when_store_has_no_ecommerce() {
        // Given
        val viewModel = storeDetailViewModel(store = store.copy(eCommerceServices = emptyList()))

        // When
        val storeCategory = viewModel.storeCategory

        // Then
        Truth.assertThat(storeCategory).isEqualTo(PHYSICAL)
    }

    @Test
    fun should_obtain_an_error_when_save_store_failed() {
        // Given
        val viewModel = storeDetailViewModel()
        viewModel.listener = listener
        given(
            saveUserDrive.execute(
                eq(store),
                ArgumentMatchers.isNotNull(),
                ArgumentMatchers.anyBoolean(),
            ),
        ).willReturn(Completable.error(RuntimeException("Test error")))
        given(shoppingCart.getItems(ITM)).willReturn(emptyList())

        // When
        viewModel.onChoose(mock())

        // Then
        inOrder(saveUserDrive, listener) {
            verify(saveUserDrive).execute(
                eq(store),
                ArgumentMatchers.isNotNull(),
                ArgumentMatchers.anyBoolean(),
            )
            verify(listener).onSaveUserStoreError(any())
        }
    }

    @Test
    fun should_update_when_store_changed() {
        // Given
        val storeObservable = BehaviorSubject.createDefault(store)
        given(storesManager.observeStoreStatus()).willReturn(
            storeObservable.map { StorePresent(it) },
        )

        // When
        val viewModel = storeDetailViewModel()
        Truth.assertThat(viewModel.canChoose.get()).isFalse()

        storeObservable.onNext(store.copy(id = "ACompleteNewStore")) // Switch user's store

        // Then
        Truth.assertThat(viewModel.canChoose.get()).isTrue()
    }

    @Test
    fun should_trigger_account_sync_when_init_account() {
        // Given
        val viewModel = storeDetailViewModel()

        // When
        viewModel.refreshAccountIfNeeded()

        // Then
        verify(syncAccountInteractor).doSync()
    }

    @Test
    fun should_notify_user_when_he_change_store_and_itm_cart_not_empty() {
        given(shoppingCart.getItems(ITM)).willAnswer { listOf(mock<ShoppingCart.Item>()) }
        storeDetailViewModel().saveStore(store, storeType = StoreType.DRIVE)
            .test()
            .assertError(SaveStoreITMCartNotEmptyException::class.java)
    }

    private fun storeDetailViewModel(
        locationSource: LocationSource = this.locationSource,
        userProfile: UserProfile = this.userProfile,
        storesManager: UserStoresManager = this.storesManager,
        saveUserDriveStoreInteractor: SaveUserDriveStoreInteractor = saveUserDrive,
        saveUserLoyaltyStoreInteractor: SaveUserLoyaltyStoreInteractor = saveUserLoyalty,
        syncAccountInteractor: SyncAccountInteractor = this.syncAccountInteractor,
        storeNextTimeSlotInteractor: StoreNextTimeSlotInteractor = this.storeNextTimeSlotInteractor,
        gasStationUseCase: GasStationUseCase = this.gasStationUseCase,
        store: Store = this.store,
        storeType: StoreType = StoreType.DRIVE,
    ) = StoreDetailViewModelLegacy(
        locationSource,
        storesManager,
        userProfile,
        saveUserDriveStoreInteractor,
        saveUserLoyaltyStoreInteractor,
        syncAccountInteractor,
        storeNextTimeSlotInteractor,
        gasStationUseCase,
        store,
        storeType,
        mock(),
        shoppingCart,
        mock(),
        tagManager = mock(),
    )
}
