package com.intermarche.moninter.ui.home

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account.LoyaltyCard
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.dynamicui.GetDynamicUiUseCase
import com.intermarche.moninter.domain.home.TGTGRepository
import com.intermarche.moninter.domain.incidents.IncidentsUseCase
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.INELIGIBLE
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.NOT_CONNECTED
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.NO_LOYALTY
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.OK
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVouchers
import com.intermarche.moninter.domain.loyalty.voucher.GetUserVouchersInteractor
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.domain.remoteconfig.RemoteAssetsRepo
import com.intermarche.moninter.domain.remoteconfig.RemoteHomeRowRepo
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationAction
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType.URL
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImage
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImageType.BACKGROUND
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImageType.FOREGROUND
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationsRepository
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.domain.store.StoreNextTimeSlotInteractor
import com.intermarche.moninter.domain.store.prospectus.ProspectusProviderUseCase
import com.intermarche.moninter.domain.store.shop.GetHomeGalleriesInteractor
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.wording.WordingServiceImp
import com.intermarche.moninter.ui.account.Data
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.ui.order.Data as orderData
import com.intermarche.moninter.ui.product.Data as productData
import com.intermarche.moninter.ui.shared.logic.SearchType.NOT_AVAILABLE
import com.intermarche.moninter.ui.shared.logic.SearchType.SCAN_ONLY
import com.intermarche.moninter.ui.shared.logic.SearchType.TEXT_AND_SCAN
import com.intermarche.moninter.ui.store.Data as storeData
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import java.util.Calendar
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyZeroInteractions
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class HomeViewModelTest {

    private lateinit var shoppingCart: ShoppingCart
    private lateinit var viewModel: HomeViewModel
    private lateinit var productData: productData
    private lateinit var storeData: storeData
    private lateinit var orderData: orderData

    @Mock
    private lateinit var syncInteractor: SyncAccountInteractor

    @Mock
    private lateinit var sotreNextTimeSlotInteractor: StoreNextTimeSlotInteractor

    @Mock
    private lateinit var userProfile: UserProfile

    @Mock
    private lateinit var userSession: UserSession

    @Mock
    private lateinit var prospectusProviderUseCase: ProspectusProviderUseCase

    @Mock
    private lateinit var orderPlacedRepository: OrdersPlacedRepository

    @Mock
    private lateinit var loyaltyRepository: LoyaltyRepository

    @Mock
    private lateinit var storesManager: UserStoresManager

    @Mock
    private lateinit var getVouchersInteractor: GetUserVouchersInteractor

    @Mock
    private lateinit var shopAnimationsRepository: ShopAnimationsRepository

    @Mock
    private lateinit var homeGalleriesInteractor: GetHomeGalleriesInteractor

    @Mock
    private lateinit var userLocalStoreRepository: UserLocalStoreRepository

    @Mock
    private lateinit var context: Context

    @Mock
    private lateinit var currentTime: Calendar

    @Mock
    private lateinit var luckyCartUseCase: LuckyCartUseCase

    @Mock
    private lateinit var tgtgRepository: TGTGRepository

    @Mock
    private lateinit var tagContext: TagContext

    @Mock
    private lateinit var remoteHomeRowRepo: RemoteHomeRowRepo

    @Mock
    private lateinit var remoteAssetsRepo: RemoteAssetsRepo

    @Mock
    private lateinit var getDynamicUiUseCase: GetDynamicUiUseCase

    @Mock
    private lateinit var mockPrefs: SharedPreferences

    @Mock
    private lateinit var incidentsUseCase: IncidentsUseCase

    @Mock
    private lateinit var remoteParamsUseCase: RemoteParamsUseCase

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        FeatureFlippingLocal.init(mockPrefs)
        productData = productData()
        storeData = storeData()
        WordingServiceImp.wordingRepository = mock()
        orderData = orderData()
        shoppingCart = mock()
        luckyCartUseCase = mock()
        tgtgRepository = mock()
        given(getVouchersInteractor.getUserVouchers(any())).willReturn(
            Single.just(
                DownloadableVouchers(emptyList(), emptyList(), emptyList(), emptyList())
            )
        )

        given(getDynamicUiUseCase.getCategoryDynamicUi(any(), any())).willReturn(
            Single.just(
                Optional(null)
            )
        )
        given(remoteParamsUseCase.getRemoteNumberVisitToBonus()).willReturn(Single.just(3))
        viewModel = HomeViewModel(
            shoppingCart = shoppingCart,
            userProfile = userProfile,
            storesManager = storesManager,
            prospectusProviderUseCase = prospectusProviderUseCase,
            shopAnimationsRepository = shopAnimationsRepository,
            orderPlacedRepository = orderPlacedRepository,
            loyaltyRepository = loyaltyRepository,
            storeNextTimeSlotInteractor = sotreNextTimeSlotInteractor,
            getHomeGalleriesInteractor = homeGalleriesInteractor,
            getUserVoucherInteractor = getVouchersInteractor,
            userSession = userSession,
            syncAccountInteractor = syncInteractor,
            androidResources = AndroidResources(RuntimeEnvironment.application),
            userLocalStoreRepository = userLocalStoreRepository,
            tgtgRepository = tgtgRepository,
            luckyCartUseCase = luckyCartUseCase,
            tagContext = tagContext,
            remoteHomeRowRepo = remoteHomeRowRepo,
            remoteAssetsRepo = remoteAssetsRepo,
            onlinePreferences = mock(),
            remoteActionUseCase = mock(),
            remoteOrderStatusConfigUseCase = mock(),
            gasStationUseCase = mock(),
            getDynamicUiUseCase = getDynamicUiUseCase,
            remoteParamsUseCase = remoteParamsUseCase,
            incidentsUseCase = incidentsUseCase,
            tagManager = mock(),
            getUniversesUseCase = mock(),
            productSearchRepository = mock()
        )
    }

    @Test
    fun should_observe_prospectuses_with_error() {
        // Given
        val storeStatusSubject = BehaviorSubject.create<StoreStatus>()
        storeStatusSubject.onNext(StorePresent(store))
        given(storesManager.observeStoreStatus()).willReturn(storeStatusSubject)
        given(
            prospectusProviderUseCase.getHomeProspectuses(
                any(),
                any()
            )
        ).willReturn(Single.create { emitter -> emitter.onError(mock()) })
        // Then
        viewModel.observeProspectuses()
            .test()
            .assertNoErrors()
            .assertNotComplete()
            .assertValueCount(2)
            .assertValueAt(0) { value -> value.loading }
            .assertValueAt(1) { value -> value.error }
    }

    @Test
    fun should_observe_prospectuses() {
        // Given
        val storeStatusSubject = BehaviorSubject.create<StoreStatus>()
        storeStatusSubject.onNext(StorePresent(store))
        given(storesManager.observeStoreStatus()).willReturn(storeStatusSubject)
        given(prospectusProviderUseCase.getHomeProspectuses(any(), any())).willReturn(
            Single.just(
                emptyList()
            )
        )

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
        given(prospectusProviderUseCase.getHomeProspectuses(any(), any())).willReturn(
            Single.just(
                emptyList()
            )
        )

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
        `when`(prospectusProviderUseCase.getHomeProspectuses(any(), any()))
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
    fun should_observe_TEXT_SCAN_when_store_is_ecommerce_ff_scan_extend_on() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getScanExtendedId(),
                false
            )
        ).willAnswer { true }
        val store = storeData.domain.store
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    store.copy(
                        eCommerceServices = listOf(mock())
                    )
                )
            )
        )
        // Then
        viewModel.observeSearchType()
            .test()
            .assertValueCount(1)
            .assertValue(TEXT_AND_SCAN)
    }

    @Test
    fun should_observe_TEXT_SCAN_when_store_is_ecommerce_ff_scan_extend_off() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getScanExtendedId(),
                false
            )
        ).willAnswer { false }
        val store = storeData.domain.store
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    store.copy(
                        eCommerceServices = listOf(mock())
                    )
                )
            )
        )
        // Then
        viewModel.observeSearchType()
            .test()
            .assertValueCount(1)
            .assertValue(TEXT_AND_SCAN)
    }

    @Test
    fun should_observe_SCAN_ONLY_when_store_is_non_ecommerce_ff_scan_extend_on() {
        // Given
        given(
            mockPrefs.getBoolean(
                eq(FeatureFlippingConfig.getScanExtendedId()),
                any()
            )
        ).willAnswer { true }
        val store = storeData.domain.store
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    store.copy(
                        eCommerceServices = emptyList()
                    )
                )
            )
        )
        // Then
        viewModel.observeSearchType()
            .test()
            .assertValueCount(1)
            .assertValue(SCAN_ONLY)
    }

    @Test
    fun should_observe_NOT_AVAILBLE_when_store_is_non_ecommerce_ff_scan_extend_off() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getScanExtendedId(),
                false
            )
        ).willAnswer { false }
        val store = storeData.domain.store
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    store.copy(
                        eCommerceServices = emptyList()
                    )
                )
            )
        )
        // Then
        viewModel.observeSearchType()
            .test()
            .assertValueCount(1)
            .assertValue(NOT_AVAILABLE)
    }

    @Test
    fun should_observe_pending_orders() {
        // Given
        FeatureFlippingLocal.init(mockPrefs)
        given(userSession.isSignedIn()).willReturn(true)
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("token", "accountId"))
        given(
            orderPlacedRepository.placedOrders(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
            )
        )
            .willReturn(Single.just(orderData.domain.orders))
        // Then
        viewModel.observeLastOrder()
            .test()
            .assertNoErrors()
            .assertValueCount(1)
    }

    @Test
    fun should_complete_observe_pending_orders_when_not_signed() {
        // Given
        given(userSession.isSignedIn()).willReturn(false)
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("token", "accountId"))
        given(
            orderPlacedRepository.placedOrders(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
            )
        ).willReturn(Single.create<List<OrderPlaced>> { it.onSuccess(orderData.domain.orders) })
        // When
        viewModel.observeLastOrder()
            .test()
            // Then
            .assertValue(Optional())
    }

    @Test
    fun should_complete_observe_pending_orders_when_none() {
        // Given
        given(userSession.isSignedIn()).willReturn(true)
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("token", "accountId"))
        given(
            orderPlacedRepository.placedOrders(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
            )
        ).willReturn(Single.create<List<OrderPlaced>> { it.onSuccess(listOf()) })
        // When
        viewModel.observeLastOrder()
            .test()
            // Then
            .assertValue(Optional())
    }

    @Test
    fun should_retry_pending_orders() {
        // Given
        FeatureFlippingLocal.init(mockPrefs)
        given(userSession.isSignedIn()).willReturn(true)
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("token", "accountId"))
        given(
            orderPlacedRepository.placedOrders(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
            )
        )
            .willReturn(Single.just(orderData.domain.orders))

        // When
        val testObserver = viewModel.observeLastOrder().test()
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
    fun should_observe_loyalty_status_ok() {
        // Given
        given(userProfile.observeAccount()).willReturn(
            Observable.just(
                Optional(
                    Data.baseAccount.copy(
                        loyaltyCard = LoyaltyCard("123", "012345")
                    )
                )
            )
        )

        given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any(), any())).willReturn(
            Single.just(LoyaltyState(null, OK))
        )

        // When
        viewModel.observeLoyalty()
            .test()
            // Then
            .assertValue { loyaltyState -> loyaltyState.status == OK }
            .assertNoErrors()
        verify(getVouchersInteractor).getUserVouchers(any())
    }

    @Test
    fun should_observe_loyalty_status_no_loyalty_without_loyalty_card() {
        // Given
        given(userProfile.observeAccount()).willReturn(Observable.just(Optional(Data.baseAccount)))

        // When
        viewModel.observeLoyalty()
            .test()
            // Then
            .assertValue { loyaltyState -> loyaltyState.status == NO_LOYALTY }
            .assertNoErrors()
        verifyZeroInteractions(getVouchersInteractor)
    }

    @Test
    fun should_observe_loyalty_status_not_connected() {
        given(userProfile.observeAccount()).willReturn(Observable.just(Optional()))

        viewModel.observeLoyalty()
            .test()
            // Then
            .assertValue { loyaltyState -> loyaltyState.status == NOT_CONNECTED }
            .assertNoErrors()
        verifyZeroInteractions(getVouchersInteractor)
    }

    @Test
    fun should_observe_loyalty_status_ineligible_for_pro() {
        // Given
        given(userProfile.observeAccount()).willReturn(
            Observable.just(
                Optional(
                    Data.baseAccount.copy(
                        isPro = true
                    )
                )
            )
        )

        // When
        viewModel.observeLoyalty()
            .test()
            // Then
            .assertValue { loyaltyState -> loyaltyState.status == INELIGIBLE }
    }

    @Test
    fun should_retry_loyalty_status() {
        // Given
        given(userProfile.observeAccount()).willReturn(Observable.just(Optional(Data.baseAccount)))
        given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any(), any())).willReturn(
            Single.just(LoyaltyState(null, OK))
        )

        // When
        val testObserver = viewModel.observeLoyalty().test()
        viewModel.retryLoyalty()

        // Then
        testObserver.assertNoErrors()
            .assertValueCount(2)
    }

    /* *****************************************************
     * Home Shop Animations
     * *****************************************************/
    @Test
    fun should_observe_home_shop_animations_when_store_is_present() {
        // Given
        val storeStatusSubject = BehaviorSubject.create<StoreStatus>()
        storeStatusSubject.onNext(
            StorePresent(
                store.copy(
                    eCommerceServices = listOf(
                        ECommerceService(DRIVE, null)
                    )
                )
            )
        )
        given(storesManager.observeStoreStatus()).willReturn(storeStatusSubject)
        val shopAnimation = ShopAnimation(
            title = "title",
            text = "text",
            footerText = "footer",
            order = 1,
            images = listOf(
                ShopAnimationImage(url = "urlBackground", type = BACKGROUND),
                ShopAnimationImage(url = "urlForeground", type = FOREGROUND)
            ),
            actions = listOf(
                ShopAnimationAction(
                    type = URL,
                    text = "text du lien",
                    value = "URL CTA"
                )
            ),
            id = 13
        )
        val animations = listOf(shopAnimation)
        given(
            shopAnimationsRepository.getHomeShopAnimations(
                eq(store.id),
                any()
            )
        ).willReturn(Single.just(animations))

        // When
        val test = viewModel.observeHomeShopAnimations().test()

        // Then
        test.assertNoErrors()
            .assertValueCount(1)
            .assertValueAt(0) { it == animations }
    }

    @Test
    fun should_return_empty_list_home_shop_animations_when_error() {
        // Given
        val storeStatusSubject = BehaviorSubject.create<StoreStatus>()
        storeStatusSubject.onNext(StorePresent(store))
        given(storesManager.observeStoreStatus()).willReturn(storeStatusSubject)
        given(
            shopAnimationsRepository.getHomeShopAnimations(
                eq(store.id),
                any()
            )
        ).willReturn(Single.error(Throwable()))

        // When
        val test = viewModel.observeHomeShopAnimations().test()

        // Then
        test.assertNoErrors()
            .assertValueCount(1)
            .assertValueAt(0) { it == emptyList<ShopAnimation>() }
    }

    @Test
    fun should_retry_shop_animations_when_retry() {
        // Given
        val storeStatusSubject = BehaviorSubject.create<StoreStatus>()
        storeStatusSubject.onNext(StorePresent(store))
        given(storesManager.observeStoreStatus()).willReturn(storeStatusSubject)
        val shopAnimation = ShopAnimation(
            title = "title",
            text = "text",
            footerText = "footer",
            order = 1,
            images = listOf(
                ShopAnimationImage(url = "urlBackground", type = BACKGROUND),
                ShopAnimationImage(url = "urlForeground", type = FOREGROUND)
            ),
            actions = listOf(
                ShopAnimationAction(
                    type = URL,
                    text = "text du lien",
                    value = "URL CTA"
                )
            ),
            id = 2
        )
        val animations = listOf(shopAnimation)
        given(
            shopAnimationsRepository.getHomeShopAnimations(
                eq(store.id),
                any()
            )
        ).willReturn(Single.just(animations))

        // When
        val test = viewModel.observeHomeShopAnimations().test()

        viewModel.retryShopAnimationsLoad()
        // Then
        test.assertNoErrors()
            .assertValueCount(2)
    }

    @Test
    fun should_not_get_shop_animation_when_not_ecommerce() {
        // Given
        val storeStatusSubject = BehaviorSubject.create<StoreStatus>()
        storeStatusSubject.onNext(StorePresent(store.copy(eCommerceServices = emptyList())))
        given(storesManager.observeStoreStatus()).willReturn(storeStatusSubject)

        // When
        val test = viewModel.observeHomeShopAnimations().test()

        // Then
        test.assertNoErrors()
            .assertValueCount(1)
            .assertValueAt(0) { it == emptyList<ShopAnimation>() }
        verify(shopAnimationsRepository, never()).getHomeShopAnimations(any(), any())
    }

    @Test
    fun should_get_welcome_message() {
        // Given
        given(context.getString(eq(R.string.bonjour_home_screen))).willReturn("Bonjour")
        given(context.getString(eq(R.string.bonsoir_home_screen))).willReturn("Bonsoir")
        given(currentTime.get(Calendar.HOUR_OF_DAY)).willReturn(5)

        // when
        val result = viewModel.getWelcomeMsg("Atef", context, currentTime)

        // then
        Truth.assertThat(result).isEqualTo("Bonjour Atef")
    }

    @Test
    fun should_get_good_evening_message() {
        // Given
        given(context.getString(eq(R.string.bonsoir_home_screen))).willReturn("Bonsoir")
        given(currentTime.get(Calendar.HOUR_OF_DAY)).willReturn(20)

        // when
        val result = viewModel.getWelcomeMsg("Atef", context, currentTime)

        // then
        Truth.assertThat(result).isEqualTo("Bonsoir Atef")
    }
}
