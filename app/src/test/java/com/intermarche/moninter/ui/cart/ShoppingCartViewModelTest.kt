package com.intermarche.moninter.ui.cart

import android.content.SharedPreferences
import android.os.Build
import app.cash.turbine.test
import com.google.common.truth.Truth
import com.google.gson.Gson
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.data.IntermarcheUserProfile
import com.intermarche.moninter.data.local.IntermarcheLocalPreferences
import com.intermarche.moninter.data.network.IntermarcheOnlinePreferences
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.advertisement.TensionCartUseCase
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.cart.FreeShippingConditionUseCase
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCartsUseCase
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.checkout.TotalCommand
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.domain.store.storeFixture
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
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
    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var viewModel: ShoppingCartViewModel
    private lateinit var userProfile: UserProfile

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Mock
    private lateinit var sharedPreferencesStorage: PreferencesStorage

    @Mock
    private lateinit var userSession: UserSession

    @Mock
    private lateinit var appLifecycleSyncer: AppLifecycleSyncer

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

    @Mock
    lateinit var advertisingUseCase: TensionCartUseCase

    private lateinit var resources: AndroidResources

    private val store = Store(
        id = "storeId",
        storeCode = "storeCode",
        address = Address(
            address = "",
            additionalAddress = null,
            latLon = LatLon(0.0, 0.0),
            postCode = null,
            region = null,
            townLabel = "",
        ),
        contact = null,
        distance = 1234,
        eCommerceServices = emptyList(),
        modelLabel = "",
        openingDays = emptyList(),
        services = emptyList(),
        tradeNameLabel = "",
        exceptionalDates = null,
    )

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        FeatureFlippingLocal.init(sharedPreferences)
        userProfile = IntermarcheUserProfile(
            IntermarcheLocalPreferences(sharedPreferencesStorage),
            IntermarcheOnlinePreferences(sharedPreferencesStorage, Gson(), mock()),
        )
        resources = AndroidResources(RuntimeEnvironment.application)
        //  given(shoppingCart.syncForCheckout()).willReturn(Single.just(PreOrderStatus(any(),any(),any())))

        viewModel = ShoppingCartViewModel(
            userProfile = userProfile,
            userSession = userSession,
            userStoresManager = storesManager,
            deliveriesUseCase = getDeliveriesUseCase,
            recommendationUseCase = mock(),
            freeShippingConditionUseCase = mock(),
            quantityUpdateUseCase = quantityUpdateUseCase,
            shoppingCartsUseCase = shoppingCartsUseCase,
            advertisingUseCase = advertisingUseCase,
            tagManager = mock(),
            tagContext = mock(),
            backgroundDispatcher = UnconfinedTestDispatcher(),
            consentManager = mock(),
            checkoutAuthenticationUseCase = mock(),
        )
        given(shoppingCartsUseCase.getTotalCommand(any())).willReturn(TotalCommand())
    }

    @Test
    fun should_update_shopping_cart() = runTest {
        // Given
        val product = Data.item.product.copy(
            idProduit = "newProductId",
            initialPrice = 5.0,
            type = Product.ProductType.PU,
        )
        given(shoppingCartsUseCase.syncCarts()).willReturn(Result.success(Data.filledSynchronizedItems to emptyList()))
        // when
        viewModel.addToCart(product, 2)

        // then
        verify(quantityUpdateUseCase).addToCartNoSync(
            eq(product),
            eq(2),
        )
    }

    @Test
    fun should_instantiating_not_trigger_shopping_cart_opening_event_when_user_signed_out() {
        // given
        given(userSession.isSignedIn()).willAnswer { false }
        // when
        ShoppingCartViewModel(
            userProfile = mock(),
            userSession = userSession,
            userStoresManager = storesManager,
            deliveriesUseCase = getDeliveriesUseCase,
            shoppingCartsUseCase = shoppingCartsUseCase,
            recommendationUseCase = mock(),
            freeShippingConditionUseCase = mock(),
            advertisingUseCase = advertisingUseCase,
            tagManager = mock(),
            tagContext = mock(),
            quantityUpdateUseCase = quantityUpdateUseCase,
            consentManager = mock(),
            checkoutAuthenticationUseCase = mock(),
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
    fun should_not_fire_sync_when_store_no_ecommerce() = runTest(testDispatcher) {
        // Given
        given(storesManager.getStoreOrError()).willAnswer {
            Single.just(storeFixture.copy(services = emptyList()))
        }
        // When
        viewModel.refreshCarts()

        // Then
        verify(shoppingCartsUseCase, never()).syncCarts()
        assertEquals(
            R.string.shopping_cart_no_ecommerce_title,
            viewModel.state.value.emptyState?.titleRes,
        )
    }

    @Test
    fun should_get_snack_bar_state_only_payment_online_when_2_condition_satisfied() =
        runTest(testDispatcher) {
            // Given
            given(storesManager.getStoreOrError()).willReturn(
                Single.just(
                    storeFixture.copy(
                        eCommerceServices = listOf(Store.ECommerceService(SHIPPING)),
                    ),
                ),
            )

            given(shoppingCartsUseCase.syncCarts()).willReturn(
                Result.success(
                    Data.filledSynchronizedItems.copy(carts = listOf(Data.mkpCart)) to emptyList(),
                ),
            )

            viewModel.singleEvent.test {
                viewModel.refreshCarts()

                (awaitItem() as ShoppingCartViewModel.SingleEvent.Toast).let {
                    assertEquals(
                        R.string.shopping_cart_payment_online_message,
                        (it.message as LabelHolder.StringResData).resId,
                    )
                }
            }
        }

    @Test
    fun should_get_snack_bar_state_cart_susbstition() = runTest(testDispatcher) {
        given(storesManager.getStoreOrError()).willReturn(
            Single.just(
                storeFixture.copy(
                    eCommerceServices = listOf(Store.ECommerceService(SHIPPING)),
                ),
            ),
        )

        given(shoppingCartsUseCase.syncCarts()).willReturn(
            Result.success(
                Data.filledSynchronizedItems.copy(carts = listOf(Data.itmCart)) to emptyList(),
            ),
        )
        given(freeShippingConditionUseCase.getAmountRemainingForFreeShipping())
            .willReturn(null)
        given(localPreferences.getNumberOfShowSubstutionAlertUser()).willReturn(0)

        // Then
        viewModel.singleEvent.test {
            // When
            viewModel.refreshCarts()

            (awaitItem() as ShoppingCartViewModel.SingleEvent.Toast).let {
                assertEquals(
                    R.string.shopping_cart_substion_enable_message,
                    (it.message as LabelHolder.StringResData).resId,
                )
            }
        }
    }

    @Test
    fun should_get_snack_bar_state_nothing() = runTest(testDispatcher) {
        given(storesManager.getStoreOrError()).willReturn(
            Single.just(
                storeFixture.copy(
                    eCommerceServices = listOf(Store.ECommerceService(SHIPPING)),
                ),
            ),
        )

        given(shoppingCartsUseCase.syncCarts()).willReturn(
            Result.success(
                Data.filledSynchronizedItems.copy(
                    carts = listOf(
                        Data.itmCart.copy(acceptsSubstitution = false),
                    ),
                ) to emptyList(),
            ),
        )
        given(freeShippingConditionUseCase.getAmountRemainingForFreeShipping())
            .willReturn(null)
        given(localPreferences.getNumberOfShowSubstutionAlertUser()).willReturn(4)

        viewModel.singleEvent.test {
            viewModel.refreshCarts()

            expectNoEvents()
        }
    }
}
