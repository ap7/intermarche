package com.intermarche.moninter.ui.home

import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account.LoyaltyCard
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.INELIGIBLE
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.NOT_CONNECTED
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.NO_LOYALTY
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.OK
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import com.intermarche.moninter.domain.store.StoreNextTimeSlotInteractor
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.domain.store.shop.GetHomeShopsUseCase
import com.intermarche.moninter.domain.store.shop.HomeShops
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.account.Data
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import com.intermarche.moninter.ui.order.Data as orderData
import com.intermarche.moninter.ui.product.Data as productData
import com.intermarche.moninter.ui.store.Data as storeData

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class HomeViewModelTest {

    private lateinit var shoppingCart: ShoppingCart
    private lateinit var viewModel: HomeViewModel
    private lateinit var productData: productData
    private lateinit var storeData: storeData
    private lateinit var orderData: orderData
    @Mock private lateinit var syncInteractor: SyncAccountInteractor
    @Mock private lateinit var sotreNextTimeSlotInteractor: StoreNextTimeSlotInteractor
    @Mock private lateinit var userProfile: UserProfile
    @Mock private lateinit var userSession: UserSession
    @Mock private lateinit var prospectusRepository: ProspectusRepository
    @Mock private lateinit var orderPlacedRepository: OrdersPlacedRepository
    @Mock private lateinit var loyaltyRepository: LoyaltyRepository
    @Mock private lateinit var getHomeShopsUseCase: GetHomeShopsUseCase
    @Mock private lateinit var storesManager: UserStoresManager
    @Mock private lateinit var accountService: AccountService

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        productData = productData()
        storeData = storeData()
        orderData = orderData()
        shoppingCart = MemoryShoppingCart(listOf())
        viewModel = HomeViewModel(shoppingCart,
                                  userProfile,
                                  accountService,
                                  storesManager,
                                  prospectusRepository,
                                  orderPlacedRepository,
                                  loyaltyRepository,
                                  sotreNextTimeSlotInteractor,
                                  getHomeShopsUseCase,
                                  userSession,
                                  syncInteractor,
                                  AndroidResources(RuntimeEnvironment.application))
    }

    @Test
    fun should_observe_shopping_cart_change_when_add_product() {
        // Given
        val product = productData.domain.product
        val store = storeData.domain.store
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store.copy(eCommerceServices = listOf(mock())))))
        val observer = viewModel.observeShoppingCart().test()
        // When
        shoppingCart.add(product)
        shoppingCart.add(product)
        // Then
        observer.assertValueCount(3)
                .assertValueAt(1) { infos -> infos is ToolbarShoppingCartSummary.Model.FilledCart }
                .assertValueAt(2) { infos -> infos is ToolbarShoppingCartSummary.Model.FilledCart }
    }

    @Test
    fun should_observe_shopping_cart_change_when_remove_product() {
        // Given
        val product = productData.domain.product
        val store = storeData.domain.store
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store.copy(eCommerceServices = listOf(mock())))))
        val observer = viewModel.observeShoppingCart().test()
        // When
        shoppingCart.add(product)
        shoppingCart.delete(product)
        // Then
        observer.assertValueCount(3)
                .assertValueAt(1) { infos -> infos is ToolbarShoppingCartSummary.Model.FilledCart }
                .assertValueAt(2) { infos -> infos is ToolbarShoppingCartSummary.Model.EmptyCart }
    }

    @Test
    fun should_observe_prospectuses_with_error() {
        // Given
        val storeStatusSubject = BehaviorSubject.create<StoreStatus>()
        storeStatusSubject.onNext(StorePresent(store))
        given(storesManager.observeStoreStatus()).willReturn(storeStatusSubject)
        given(prospectusRepository.getProspectuses(any(), any())).willReturn(Single.create { emitter -> emitter.onError(mock()) })
        // Then
        viewModel.observeProspectuses()
                .test()
                .assertNoErrors()
                .assertNotComplete()
                .assertValueCount(2)
                .assertValueAt(0) { value -> value.loading == true }
                .assertValueAt(1) { value -> value.error == true }
    }

    @Test
    fun should_observe_prospectuses() {
        // Given
        val storeStatusSubject = BehaviorSubject.create<StoreStatus>()
        storeStatusSubject.onNext(StorePresent(store))
        given(storesManager.observeStoreStatus()).willReturn(storeStatusSubject)
        given(prospectusRepository.getProspectuses(any(), any())).willReturn(Single.just(emptyList()))

        // Then
        viewModel.observeProspectuses()
                .test()
                .assertNoErrors()
                .assertValueCount(2)
                .assertValueAt(0) { value -> value.loading == true }
                .assertValueAt(1) { value -> value.success == true }
    }

    @Test
    fun should_retry_automatically_when_a_new_store_is_found() {
        // Given
        val storeStatusSubject = BehaviorSubject.create<StoreStatus>()
        storeStatusSubject.onNext(UserShouldChoose)
        given(storesManager.observeStoreStatus()).willReturn(storeStatusSubject)
        given(prospectusRepository.getProspectuses(any(), any())).willReturn(Single.just(emptyList()))

        val test = viewModel.observeProspectuses()
                .test()

        test
                .assertNoErrors()
                .assertNotComplete()
                .assertValueCount(1)
                .assertValueAt(0) { it.error }

        // When
        storeStatusSubject.onNext(StorePresent(store))

        // Then
        test.assertNoErrors()
                .assertValueCount(3)
                .assertValueAt(1) { it.loading }
                .assertValueAt(2) { it.success }

    }

    @Test
    fun should_retry_prospectuses() {
        // Given
        `when`(prospectusRepository.getProspectuses(any(), any()))
                .thenReturn(Single.create { emitter -> emitter.onError(Exception()) })
                .thenReturn(Single.create { emitter -> emitter.onSuccess(listOf()) })
        val storeStatusSubject = BehaviorSubject.create<StoreStatus>()
        storeStatusSubject.onNext(StorePresent(store))
        given(storesManager.observeStoreStatus()).willReturn(storeStatusSubject)

        val observable = viewModel.observeProspectuses().test()
        // When
        viewModel.retryProspectusesLoad()
        // Then
        observable.assertNoErrors()
                .assertValueCount(4)
                .assertValueAt(0) { value -> value.loading == true }
                .assertValueAt(1) { value -> value.error == true }
                .assertValueAt(2) { value -> value.loading == true }
                .assertValueAt(3) { value -> value.success == true }

    }

    @Test
    fun should_observe_true_when_store_is_ecommerce() {
        // Given
        val store = storeData.domain.store
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store.copy(eCommerceServices = listOf(mock())))))
        // Then
        viewModel.observeSearchAvailability()
                .test()
                .assertValueCount(1)
                .assertValue(true)
    }

    @Test
    fun should_observe_false_when_store_is_not_ecommerce() {
        // Given
        val store = storeData.domain.store
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store.copy(eCommerceServices = emptyList()))))
        // Then
        viewModel.observeSearchAvailability()
                .test()
                .assertValueCount(1)
                .assertValue(false)
    }

    @Test
    fun should_observe_pending_orders() {
        // Given
        given(userSession.isSignedIn()).willReturn(true)
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("token", "accountId"))
        given(orderPlacedRepository.placedOrders(any(), any(), any(), any(), any(), any(), any()))
                .willReturn(Single.just(orderData.domain.orders))
        // Then
        viewModel.observePendingOrders()
                .test()
                .assertNoErrors()
                .assertValueCount(1)
    }

    @Test
    fun should_complete_observe_pending_orders_when_not_signed() {
        // Given
        given(userSession.isSignedIn()).willReturn(false)
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("token", "accountId"))
        given(orderPlacedRepository.placedOrders(any(), any(), any(), any(), any(), any(), any())).willReturn(Single.create<List<OrderPlaced>> { it.onSuccess(orderData.domain.orders) })
        // When
        viewModel.observePendingOrders()
                .test()
                // Then
                .assertValue(Optional())
    }

    @Test
    fun should_complete_observe_pending_orders_when_none() {
        // Given
        given(userSession.isSignedIn()).willReturn(true)
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("token", "accountId"))
        given(orderPlacedRepository.placedOrders(any(), any(), any(), any(), any(), any(), any())).willReturn(Single.create<List<OrderPlaced>> { it.onSuccess(listOf()) })
        // When
        viewModel.observePendingOrders()
                .test()
                // Then
                .assertValue(Optional())
    }

    @Test
    fun should_retry_pending_orders() {
        // Given
        given(userSession.isSignedIn()).willReturn(true)
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("token", "accountId"))
        given(orderPlacedRepository.placedOrders(any(), any(), any(), any(), any(), any(), any()))
                .willReturn(Single.just(orderData.domain.orders))

        // When
        val testObserver = viewModel.observePendingOrders().test()
        viewModel.retryPendingOrders()

        // Then

        testObserver.assertNoErrors()
                .assertValueCount(2)
                .assertNoErrors()

    }

    @Test
    fun should_trigger_sync_when_requestAccountSync() {
        // Given
        given(syncInteractor.doSync()).willReturn(Completable.complete())

        // When
        viewModel.requestAccountSync().test()

        // Then
        verify(syncInteractor).doSync()

    }


    @Test
    fun should_observe_shops() {
        // Given
        given(getHomeShopsUseCase.execute()).willReturn(Observable.create { emitter -> emitter.onNext(HomeShops(listOf())) })
        // Then
        viewModel.observeShops()
                .test()
                .assertNotComplete()
                .assertNoErrors()
                .assertValueCount(2)
                .assertValueAt(0) { value -> value.loading }
                .assertValueAt(1) { value -> value.success }
    }

    @Test
    fun should_observe_shops_with_error() {
        // Given
        given(getHomeShopsUseCase.execute()).willReturn(Observable.create { emitter -> emitter.onError(mock()) })
        // Then
        viewModel.observeShops()
                .test()
                .assertNoErrors()
                .assertNotComplete()
                .assertValueCount(2)
                .assertValueAt(0) { value -> value.loading }
                .assertValueAt(1) { value -> value.error }
    }

    @Test
    fun should_retry_shops() {
        // Given
        `when`(getHomeShopsUseCase.execute(any()))
                .thenReturn(Observable.error(Exception()))
                .thenReturn(Observable.just(HomeShops(listOf())))
        val observable = viewModel.observeShops().test()
        // When
        viewModel.retryShopsLoad()
        // Then
        observable.assertNoErrors()
                .assertValueCount(4)
                .assertValueAt(0) { value -> value.loading }
                .assertValueAt(1) { value -> value.error }
                .assertValueAt(2) { value -> value.loading }
                .assertValueAt(3) { value -> value.success }
        verify(getHomeShopsUseCase).execute(eq(true))
    }

    @Test
    fun should_observe_loyalty_status_ok() {
        // Given
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("token", "accountId"))
        given(userProfile.containsAuthProfile()).willReturn(true)
        given(userProfile.hasLoyaltyCard()).willReturn(true)

        given(accountService.getAccount("accountId")).willReturn(Single.just(Data.baseAccount.copy(loyaltyCard = LoyaltyCard("123", "012345"))))
        given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any(), any())).willReturn(Single.just(LoyaltyState(null, OK)))

        // When
        viewModel.observeLoyalty()
                .test()
                // Then
                .assertValue { loyaltyState -> loyaltyState.status == OK }
                .assertNoErrors()
    }

    @Test
    fun should_observe_loyalty_status_no_loyalty_without_loyalty_card() {
        // Given
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("token", "accountId"))
        given(userProfile.containsAuthProfile()).willReturn(true)
        given(accountService.getAccount("accountId")).willReturn(Single.just(Data.baseAccount))

        // When
        viewModel.observeLoyalty()
                .test()
                // Then
                .assertValue { loyaltyState -> loyaltyState.status == NO_LOYALTY }
                .assertNoErrors()
    }

    @Test
    fun should_observe_loyalty_status_not_connected() {
        given(userProfile.containsAuthProfile()).willReturn(false)

        viewModel.observeLoyalty()
                .test()
                // Then
                .assertValue { loyaltyState -> loyaltyState.status == NOT_CONNECTED }
                .assertNoErrors()
    }

    @Test
    fun should_observe_loyalty_status_ineligible_for_pro() {
        // Given
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("token", "accountId"))
        given(userProfile.containsAuthProfile()).willReturn(true)

        given(accountService.getAccount("accountId")).willReturn(Single.just(Data.baseAccount.copy(isPro = true)))

        // When
        viewModel.observeLoyalty()
                .test()
                // Then
                .assertValue { loyaltyState -> loyaltyState.status == INELIGIBLE }
    }

    @Test
    fun should_retry_loyalty_status() {
        // Given
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("token", "accountId"))
        given(userProfile.containsAuthProfile()).willReturn(true)
        given(userProfile.hasLoyaltyCard()).willReturn(true)

        given(accountService.getAccount("accountId")).willReturn(Single.just(Data.baseAccount.copy(loyaltyCard = LoyaltyCard("123", "012345"))))
        given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any(), any())).willReturn(Single.just(LoyaltyState(null, OK)))

        // When
        val testObserver = viewModel.observeLoyalty().test()
        viewModel.retryLoyalty()

        // Then
        testObserver.assertNoErrors()
                    .assertValueCount(2)
    }
}
