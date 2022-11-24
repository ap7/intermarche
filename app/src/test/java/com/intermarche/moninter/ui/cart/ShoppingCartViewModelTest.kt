package com.intermarche.moninter.ui.cart

import android.content.SharedPreferences
import android.os.Build
import app.cash.turbine.test
import com.google.common.truth.Truth
import com.google.gson.Gson
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.data.IntermarcheUserProfile
import com.intermarche.moninter.data.local.IntermarcheLocalPreferences
import com.intermarche.moninter.data.network.IntermarcheOnlinePreferences
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.advertisement.TensionCartUseCase
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.FreeShippingConditionUseCase
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCartsUseCase
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ShoppingCartViewModelTest {

    private lateinit var shoppingCart: ShoppingCart
    private lateinit var viewModel: ShoppingCartViewModel
    private lateinit var userProfile: UserProfile

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    @Mock
    private lateinit var sharedPreferencesStorage: PreferencesStorage

    @Mock
    private lateinit var userSession: UserSession

    @Mock
    private lateinit var appLifecycleSyncer: AppLifecycleSyncer

    @Mock
    private lateinit var universeRepository: ProductCategoryRepository

    @Mock
    private lateinit var storesManager: UserStoresManager

    @Mock
    private lateinit var getDeliveriesUseCase: GetDeliveriesUseCase

    @Mock
    private lateinit var sharedPreferences: SharedPreferences

    @Mock
    private lateinit var localPreferences: LocalPreferences

    @Mock
    private lateinit var freeShippingConditionUseCase: FreeShippingConditionUseCase

    @Mock
    private lateinit var quantityUpdateUseCase: QuantityUpdateUseCase

    @Mock
    private lateinit var shoppingCartsUseCase: ShoppingCartsUseCase

    @Mock lateinit var advertisingUseCase: TensionCartUseCase

    private lateinit var resources: AndroidResources

    val productData = Data().domain

    private val store = Store(
        id = "storeId",
        storeCode = "storeCode",
        address = Address(
            address = "",
            additionalAddress = null,
            latLon = LatLon(0.0, 0.0),
            postCode = null,
            region = null,
            townLabel = ""
        ),
        contact = null,
        distance = 1234,
        eCommerceServices = emptyList(),
        modelLabel = "",
        openingDays = emptyList(),
        services = emptyList(),
        tradeNameLabel = "",
        exceptionalDates = null
    )

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        FeatureFlippingLocal.init(sharedPreferences)
        shoppingCart = mock()
        userProfile = IntermarcheUserProfile(
            IntermarcheLocalPreferences(sharedPreferencesStorage),
            IntermarcheOnlinePreferences(sharedPreferencesStorage, Gson())
        )
        resources = AndroidResources(RuntimeEnvironment.application)
        //  given(shoppingCart.syncForCheckout()).willReturn(Single.just(PreOrderStatus(any(),any(),any())))

        viewModel = ShoppingCartViewModel(
            shoppingCart = shoppingCart,
            userProfile = userProfile,
            userSession = userSession,
            userStoresManager = storesManager,
            getDeliveriesUseCase = getDeliveriesUseCase,
            productCategoryRepository = universeRepository,
            onlinePreferences = mock(),
            recommendationUseCase = mock(),
            localPreferences = localPreferences,
            freeShippingConditionUseCase = mock(),
            quantityUpdateUseCase = quantityUpdateUseCase,
            shoppingCartsUseCase = shoppingCartsUseCase,
            advertisingUseCase = advertisingUseCase,
            tagManager = mock(),
            tagContext = mock(),
            backgroundDispatcher = UnconfinedTestDispatcher()
        )
    }

    @Test
    fun should_update_shopping_cart() = runTest {
        // given
        val product = Data().domain.product.copy(
            idProduit = "newProductId",
            initialPrice = 5.0,
            type = Product.ProductType.PU
        )
        shoppingCart.setupWith(product)
        given(storesManager.getStoreOrError()).willReturn(Single.just(store))
        given(shoppingCart.syncBlocking()).willReturn(Completable.complete())
        // when
        viewModel.addToCart(product, 2)

        // then
        verify(quantityUpdateUseCase).addToCartNoSync(
            eq(product),
            eq(2)
        )
    }

    @Test
    fun should_instantiating_not_trigger_shopping_cart_opening_event_when_user_signed_out() {
        // given
        given(userSession.isSignedIn()).willAnswer { false }
        // when
        ShoppingCartViewModel(
            shoppingCart = mock(),
            userProfile = mock(),
            userSession = userSession,
            userStoresManager = storesManager,
            getDeliveriesUseCase = getDeliveriesUseCase,
            productCategoryRepository = universeRepository,
            onlinePreferences = mock(),
            localPreferences = localPreferences,
            shoppingCartsUseCase = shoppingCartsUseCase,
            recommendationUseCase = mock(),
            freeShippingConditionUseCase = mock(),
            advertisingUseCase = advertisingUseCase,
            tagManager = mock(),
            tagContext = mock(),
            quantityUpdateUseCase = quantityUpdateUseCase
        )
        // then
        then(appLifecycleSyncer).should(never())
            .processLifecycleEvent(any(AppLifecycleSyncer.Event.ShoppingCartOpening()))
    }

    @Test
    fun should_user_not_be_signed_in() {
        // given
        given(userSession.isSignedIn()).willReturn(false)
        // when
        val isLoggedIn = viewModel.isUserSignedIn
        // then
        Truth.assertThat(isLoggedIn).isFalse()
    }

    @Test
    fun should_user_be_signed_in() {
        // given
        given(userSession.isSignedIn()).willReturn(true)
        // when
        val isLoggedIn = viewModel.isUserSignedIn
        // then
        Truth.assertThat(isLoggedIn).isTrue()
    }

    @Test
    fun should_sign_out() {
        // when
        viewModel.signOut()
        // then
        then(userSession).should(once()).signOut()
    }

    @Test
    fun should_observe_account() {
        // given
        val userProfile = mock<IntermarcheUserProfile>()
        val account = mock<Account>()
        given(userProfile.getAccount()).willReturn(account)

        val viewModel = ShoppingCartViewModel(
            shoppingCart = shoppingCart,
            userProfile = userProfile,
            userSession = userSession,
            userStoresManager = storesManager,
            getDeliveriesUseCase = getDeliveriesUseCase,
            productCategoryRepository = universeRepository,
            onlinePreferences = mock(),
            recommendationUseCase = mock(),
            shoppingCartsUseCase = shoppingCartsUseCase,
            localPreferences = localPreferences,
            freeShippingConditionUseCase = mock(),
            advertisingUseCase = advertisingUseCase,
            tagManager = mock(),
            tagContext = mock(),
            quantityUpdateUseCase = quantityUpdateUseCase
        )
        // when
        viewModel.observeAccount().test()
            // then
            .assertNotComplete()
            .assertValueCount(1)
            .assertValueAt(0) { it == account }
    }

    @Test
    fun should_update_comment() = runTest {
        // Given
        val product = Data().domain.product.copy(
            idProduit = "newProductId",
            initialPrice = 5.0,
            type = Product.ProductType.PU
        )
        shoppingCart.setupWith(product)
        // When
        viewModel.addOrUpdateComment(product, "test")
        // Then
        verify(shoppingCart).addOrUpdateComment(eq(product), comment = eq("test"))
    }

    @Test
    fun should_have_alcohol_present() {
        // Given
        given(shoppingCart.isPresentAlcoholProduct()).willReturn(true)

        // When
        val isPresentAlcoholProduct = viewModel.isPresentAlcoholProduct()
        // Then(
        assertTrue(isPresentAlcoholProduct)
    }

    @Test
    fun should_not_have_alcohol_present() {
        // Given
        given(shoppingCart.isPresentAlcoholProduct()).willReturn(false)
        // When
        val isPresentAlcoholProduct = viewModel.isPresentAlcoholProduct()
        // Then(
        assertFalse(isPresentAlcoholProduct)
    }

    @Test
    fun should_not_fire_sync_when_store_no_ecommerce() {
        // Given
        given(storesManager.getStoreOrError()).willAnswer {
            Single.just(store.copy(services = emptyList()))
        }
        // When
        val test = viewModel.syncCart().test()
        // Then
        verify(shoppingCart, never()).syncCart()
        test.assertError(NotECommerceStoreException)
    }

    @Test
    fun should_get_snack_bar_state_only_payment_online_when_2_condition_satisfied() =
        runTest {

            given(storesManager.getStoreOrError()).willReturn(
                Single.just(
                    store.copy(
                        eCommerceServices = listOf(Store.ECommerceService(SHIPPING))
                    )
                )
            )
            given(shoppingCart.syncBlocking()).willReturn(Completable.complete())
            given(shoppingCart.countUniqueMkp).willReturn(1)

            viewModel.singleEvent.test {
                val test = viewModel.syncCart().test()
                test.assertComplete()

                assertEquals(
                    ShoppingCartViewModel.SingleEvent.ToastOnlinePaymentOnly,
                    awaitItem()
                )
            }
        }

    @Test
    fun should_get_snack_bar_state_cart_susbstition() = runTest {
        given(storesManager.getStoreOrError()).willReturn(
            Single.just(
                store.copy(
                    eCommerceServices = listOf(Store.ECommerceService(SHIPPING))
                )
            )
        )
        given(shoppingCart.syncBlocking()).willReturn(Completable.complete())
        given(shoppingCart.countUniqueMkp).willReturn(0)
        given(freeShippingConditionUseCase.getAmountRemainingForFreeShipping())
            .willReturn(null)
        given(shoppingCart.isCartSubtitutionAccepted()).willReturn(true)
        given(localPreferences.getNumberOfShowSubstutionAlertUser()).willReturn(0)

        // Then
        viewModel.singleEvent.test {
            // When
            val test = viewModel.syncCart().test()
            test.assertComplete()

            assertEquals(
                ShoppingCartViewModel.SingleEvent.ToastSubstitutionEnabled,
                awaitItem()
            )
        }
    }

    @Test
    fun should_get_snack_bar_state_nothing() = runTest {
        given(storesManager.getStoreOrError()).willReturn(
            Single.just(
                store.copy(
                    eCommerceServices = listOf(Store.ECommerceService(SHIPPING))
                )
            )
        )
        given(shoppingCart.syncBlocking()).willReturn(Completable.complete())
        given(shoppingCart.countUniqueMkp).willReturn(0)
        given(freeShippingConditionUseCase.getAmountRemainingForFreeShipping())
            .willReturn(null)
        given(shoppingCart.isCartSubtitutionAccepted()).willReturn(false)
        given(localPreferences.getNumberOfShowSubstutionAlertUser()).willReturn(4)

        viewModel.singleEvent.test {
            viewModel.syncCart().test().assertComplete()

            expectNoEvents()
        }
    }
}

private fun ShoppingCart.setupWith(vararg products: Product) {
    given(this.getItems()).willReturn(
        products.toList().map { Item(it, 1, it.isSubstitutable, true) }
    )
    given(this.observeItems(ITM)).willReturn(Observable.create { it.onNext(this.getItems()) })
}
