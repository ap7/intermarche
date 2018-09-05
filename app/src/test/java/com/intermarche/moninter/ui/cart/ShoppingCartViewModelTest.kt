package com.intermarche.moninter.ui.cart

import android.text.SpannableString
import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.google.gson.Gson
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.data.IntermarcheUserProfile
import com.intermarche.moninter.data.local.IntermarcheLocalPreferences
import com.intermarche.moninter.data.network.IntermarcheOnlinePreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.cart.isEqualTo
import com.intermarche.moninter.domain.checkout.CheckoutRepository
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel.MinimumOrderAmountNotReachedException
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel.NoDeliveryOptionsException
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class ShoppingCartViewModelTest {

    private lateinit var shoppingCart: ShoppingCart
    private lateinit var viewModel: ShoppingCartViewModel
    private lateinit var userProfile: UserProfile
    private val locale = Locale.FRANCE

    @Mock private lateinit var sharedPreferencesStorage: PreferencesStorage
    @Mock private lateinit var userSession: UserSession
    @Mock private lateinit var checkoutRepository: CheckoutRepository
    @Mock private lateinit var syncAccInteractor: SyncAccountInteractor
    @Mock private lateinit var appLifecycleSyncer: AppLifecycleSyncer
    @Mock private lateinit var universeRepository: ProductCategoryRepository
    @Mock private lateinit var storesManager: UserStoresManager
    private lateinit var resources: AndroidResources

    val productData = Data().domain

    private fun checkoutMethods(deliveryMethod: Map<AccessMode, DeliveryMethod>) = DeliveryMethods(isDiscountActive = false,
                                                                                                   isLoyaltyActive = false,
                                                                                                   deliveryMethods = deliveryMethod,
                                                                                                   cartItems = emptyList())

    private fun product(price: Double) = Data().domain.product.copy(initialPrice = price)

    private val uiCartItem = UiCartItem(ShoppingCart.Item.create(Data().domain.product,
                                                                 2,
                                                                 true),
                                        id = "id",
                                        conditioning = "La barquette de 4 tranches ",
                                        description = SpannableString("labeyrie - Saumon fumé BIO"),
                                        imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                                        quantity = "1",
                                        productPrice = "7,43 €/Kilo",
                                        totalPrice = SpannableString("7,43 €"),
                                        totalInitialPrice = null,
                                        volume = null,
                                        benefit = null,
                                        isAvailable = true,
                                        collector = null
    )

    private val store = Store(id = "storeId",
                              address = Address(address = "",
                                                additionalAddress = null,
                                                latLon = LatLon(0.0, 0.0),
                                                postCode = null,
                                                region = null,
                                                townLabel = ""),
                              contact = null,
                              distance = 1234,
                              eCommerceServices = emptyList(),
                              modelLabel = "",
                              openingDays = emptyList(),
                              services = emptyList(),
                              tradeNameLabel = "")

    private fun deliveryMethod(minAmount: Double) = DeliveryMethod(accessMode = SHIPPING,
                                                                   deliveryType = SHIPPING.value,
                                                                   serviceStatus = null,
                                                                   volumeFees = 0.0,
                                                                   locationFees = 0.0,
                                                                   minAmount = minAmount,
                                                                   firstDeliveryMsg = null,
                                                                   smallCartThreshold = 0,
                                                                   bigCartThreshold = 0,
                                                                   smallCartNormalPricing = 0.0,
                                                                   normalCartNormalPricing = 0.0,
                                                                   bigCartNormalPricing = 0.0,
                                                                   smallCartIncreasedPricing = 0.0,
                                                                   normalCartIncreasedPricing = 0.0,
                                                                   bigCartIncreasedPricing = 0.0,
                                                                   smallCartPromoPricing = 0.0,
                                                                   normalCartPromoPricing = 0.0,
                                                                   bigCartPromoPricing = 0.0,
                                                                   hasLocationExtraCost = false,
                                                                   locationExtraCostAmount = 0.0,
                                                                   floorType = 0,
                                                                   hasVolumeExtraCost = false,
                                                                   volumeExtraCostAmount = 0.0,
                                                                   daysList = listOf(),
                                                                   paymentsList = listOf(),
                                                                   hasMobileParking = false)

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        shoppingCart = MemoryShoppingCart(listOf())
        userProfile = IntermarcheUserProfile(IntermarcheLocalPreferences(sharedPreferencesStorage),
                                             IntermarcheOnlinePreferences(sharedPreferencesStorage, Gson()))
        resources = AndroidResources(RuntimeEnvironment.application)
        viewModel = ShoppingCartViewModel(shoppingCart = shoppingCart,
                                          locale = locale,
                                          userProfile = userProfile,
                                          userSession = userSession,
                                          checkoutRepository = checkoutRepository,
                                          appLifecycleSyncer = appLifecycleSyncer,
                                          syncAccountInteractor = syncAccInteractor,
                                          productCategoryRepository = universeRepository,
                                          userStoresManager = storesManager,
                                          androidResources = resources)
    }

    @Test
    fun should_clear_cart() {
        val product = Data().domain.product.copy(ean13 = "newProductId", initialPrice = 5.0, type = Product.ProductType.PU)
        shoppingCart.add(product)
        //when
        viewModel.clearShoppingCart()
        //then
        assertThat(shoppingCart.iterator().hasNext()).isEqualTo(false)
        assertThat(shoppingCart.countUnique).isEqualTo(0)
        assertThat(shoppingCart.countTotal).isEqualTo(0)
        assertThat(shoppingCart.totalPrice).isEqualTo(0.0)
    }

    @Test
    fun should_update_shopping_cart() {
        //given
        val product = Data().domain.product.copy(ean13 = "newProductId", initialPrice = 5.0, type = Product.ProductType.PU)
        //when
        viewModel.addOrUpdateToShoppingCart(product, 2)
        //then
        assertThat(shoppingCart.countTotal).isEqualTo(2)
        assertThat(shoppingCart.countUnique).isEqualTo(1)
        assertThat(shoppingCart["newProductId"]).isEqualTo(ShoppingCart.Item(product, 10.00, 2, product.isSubstitutable))
    }

    @Test
    fun should_instantiating_trigger_shopping_cart_opening_event_when_user_signed_in() {
        //given
        given(userSession.isSignedIn()).willAnswer { true }
        //when
        ShoppingCartViewModel(shoppingCart = mock(),
                              locale = mock(),
                              userProfile = mock(),
                              userSession = userSession,
                              checkoutRepository = mock(),
                              syncAccountInteractor = syncAccInteractor,
                              appLifecycleSyncer = appLifecycleSyncer,
                              productCategoryRepository = universeRepository,
                              userStoresManager = storesManager,
                              androidResources = resources)
        //then
        then(appLifecycleSyncer).should(once()).processLifecycleEvent(any(AppLifecycleSyncer.Event.ShoppingCartOpening()))
    }

    @Test
    fun should_instantiating_not_trigger_shopping_cart_opening_event_when_user_signed_out() {
        //given
        given(userSession.isSignedIn()).willAnswer { false }
        //when
        ShoppingCartViewModel(shoppingCart = mock(),
                              locale = mock(),
                              userProfile = mock(),
                              userSession = userSession,
                              checkoutRepository = mock(),
                              syncAccountInteractor = syncAccInteractor,
                              appLifecycleSyncer = appLifecycleSyncer,
                              productCategoryRepository = universeRepository,
                              userStoresManager = storesManager,
                              androidResources = resources)
        //then
        then(appLifecycleSyncer).should(never()).processLifecycleEvent(any(AppLifecycleSyncer.Event.ShoppingCartOpening()))
    }

    @Test
    fun should_succeed_in_cart_validation() {
        //given
        val minDeliveryAmount = 40.0
        val productPrice = 40.0
        val checkoutMethods = checkoutMethods(mutableMapOf(AccessMode.DRIVE to deliveryMethod(minDeliveryAmount)))
        given(storesManager.getStoreOrError()).willReturn(Single.just(store))
        given(checkoutRepository.getDeliveryMethods(any())).will {
            Single.create<DeliveryMethods> { emitter -> emitter.onSuccess(checkoutMethods) }
        }
        shoppingCart.add(product(productPrice))
        val observer = TestObserver<DeliveryMethods>()

        //when
        viewModel.observeDeliverySlots().subscribe(observer)

        //then
        observer.assertValueAt(0) {
            it.deliveryMethods[AccessMode.DRIVE]!!.minAmount == checkoutMethods.deliveryMethods[AccessMode.DRIVE]!!.minAmount
        }
        observer.assertValueCount(1)
        observer.assertNoErrors()
        observer.assertComplete()
    }


    @Test
    fun should_succeed_in_cart_validation_when_min_delivery_is_0() {
        //given
        val minDeliveryAmount = 0.0
        val productPrice = 25.0
        val checkoutMethods = checkoutMethods(mutableMapOf(AccessMode.DRIVE to deliveryMethod(minDeliveryAmount)))

        given(storesManager.getStoreOrError()).willReturn(Single.just(store))
        given(checkoutRepository.getDeliveryMethods(any())).will {
            Single.create<DeliveryMethods> { emitter -> emitter.onSuccess(checkoutMethods) }
        }
        shoppingCart.add(product(productPrice))
        val observer = TestObserver<DeliveryMethods>()

        //when
        viewModel.observeDeliverySlots().subscribe(observer)

        //then
        observer.assertValueCount(1)
        observer.assertNoErrors()
        observer.assertComplete()
    }

    @Test
    fun should_throw_minimum_amount_exception() {
        //given
        val minDeliveryAmount = 40.0
        val productPrice = 39.9
        val checkoutMethods = checkoutMethods(mutableMapOf(AccessMode.DRIVE to deliveryMethod(minDeliveryAmount)))
        given(storesManager.getStoreOrError()).willReturn(Single.just(store))
        given(checkoutRepository.getDeliveryMethods(any())).will {
            Single.create<DeliveryMethods> { emitter -> emitter.onSuccess(checkoutMethods) }
        }
        shoppingCart.add(product(productPrice))
        val observer = TestObserver<DeliveryMethods>()

        //when
        viewModel.observeDeliverySlots().subscribe(observer)

        //then
        observer.assertError(MinimumOrderAmountNotReachedException::class.java)
        observer.assertError {
            it is MinimumOrderAmountNotReachedException
                    && it.message == PriceFormatter.format(locale, currency, minDeliveryAmount)
        }
    }

    @Test
    fun should_throw_no_delivery_options_exception() {
        //given
        val productPrice = 25.0
        val checkoutMethods = checkoutMethods(mutableMapOf())
        given(storesManager.getStoreOrError()).willReturn(Single.just(store))
        given(checkoutRepository.getDeliveryMethods(any())).will {
            Single.create<DeliveryMethods> { emitter -> emitter.onSuccess(checkoutMethods) }
        }
        shoppingCart.add(product(productPrice))
        val observer = TestObserver<DeliveryMethods>()

        //when
        viewModel.observeDeliverySlots().subscribe(observer)

        //then
        observer.assertError(NoDeliveryOptionsException::class.java)
    }

    @Test
    fun should_user_not_be_signed_in() {
        //given
        given(userSession.isSignedIn()).willReturn(false)
        //when
        val isLoggedIn = viewModel.isUserSignedIn
        //then
        Truth.assertThat(isLoggedIn).isFalse()
    }

    @Test
    fun should_user_be_signed_in() {
        //given
        given(userSession.isSignedIn()).willReturn(true)
        //when
        val isLoggedIn = viewModel.isUserSignedIn
        //then
        Truth.assertThat(isLoggedIn).isTrue()
    }

    @Test
    fun should_sign_out() {
        //when
        viewModel.signOut()
        //then
        then(userSession).should(once()).signOut()
    }

    @Test
    fun should_observe_account() {
        //given
        val userProfile = mock<IntermarcheUserProfile>()
        val account = mock<Account>()
        given(userProfile.getAccount()).willReturn(account)

        val viewModel = ShoppingCartViewModel(shoppingCart = shoppingCart,
                                              locale = locale,
                                              userProfile = userProfile,
                                              userSession = userSession,
                                              syncAccountInteractor = syncAccInteractor,
                                              checkoutRepository = checkoutRepository,
                                              userStoresManager = storesManager,
                                              appLifecycleSyncer = appLifecycleSyncer,
                                              productCategoryRepository = universeRepository,
                                              androidResources = resources)
        //when
        viewModel.observeAccount().test()
                //then
                .assertNotComplete()
                .assertValueCount(1)
                .assertValueAt(0) { it == account }
    }

    @Test
    fun should_observe_shopping_cart() {
        // Given
        given(storesManager.observeStoreStatus())
                .willReturn(BehaviorSubject.createDefault(StorePresent(store.copy(eCommerceServices = mock()))))
        given(universeRepository.observeUniverses())
                .willReturn(BehaviorSubject.createDefault<List<ProductCategory>>(listOf()))

        val product1 = productData.product.copy(ean13 = "product1")
        val product2 = productData.product.copy(ean13 = "product2")
        val product3 = productData.product.copy(ean13 = "product3")

        val uiCart1 = uiCartItem.copy(id = "product1", cartItem = ShoppingCart.Item.create(product1,
                                                                                           1,
                                                                                           true))
        val uiCart2 = uiCartItem.copy(id = "product2", cartItem = ShoppingCart.Item.create(product2,
                                                                                           1,
                                                                                           true))
        val uiCart3 = uiCartItem.copy(id = "product3", cartItem = ShoppingCart.Item.create(product3,
                                                                                           1,
                                                                                           true))
        shoppingCart.add(product1)
        shoppingCart.add(product2)
        shoppingCart.add(product3)

        val uiCart = UiCart(price = "22,29 €",
                            itemCount = "3 articles",
                            benefits = null,
                            items = listOf(uiCart1, uiCart2, uiCart3),
                            uiSubstitution = UiSubstitution(isAccepted = true, substitutableCount = 2))

        val expected = Triple<UiCart, List<UiUniverse>, Boolean>(uiCart, listOf(), true)

        // When
        viewModel.observeShoppingCart().test()

                // Then
                .assertValue { it.first.price == expected.first.price }
                .assertValue { it.first.itemCount == expected.first.itemCount }
                .assertValue { it.first.benefits == expected.first.benefits }
                .assertValue {
                    val uiCartItem = (it.first.items as List<UiCartItem>)[2]
                    val uiCartItemExpected = (expected.first.items as List<UiCartItem>)[2]
                    uiCartItem.cartItem.isEqualTo(uiCartItemExpected.cartItem) &&
                            uiCartItem.id == uiCartItemExpected.id &&
                            uiCartItem.quantity == uiCartItemExpected.quantity &&
                            uiCartItem.productPrice == uiCartItemExpected.productPrice &&
                            uiCartItem.conditioning == uiCartItemExpected.conditioning &&
                            uiCartItem.description.toString() == uiCartItemExpected.description.toString()
                }
                .assertValue { it.second == expected.second }
                .assertValue { it.third == it.third }
    }

    @Test
    fun should_ui_substitution_be_null_when_user_not_signed_in() {
        // Given
        given(storesManager.observeStoreStatus())
                .willReturn(BehaviorSubject.createDefault(StorePresent(store.copy(eCommerceServices = mock()))))
        given(universeRepository.observeUniverses())
                .willReturn(BehaviorSubject.createDefault<List<ProductCategory>>(listOf()))
        given(userSession.isSignedIn()).willReturn(false)

        val product1 = productData.product.copy(ean13 = "product1", isSubstitutable = true)
        val product2 = productData.product.copy(ean13 = "product2", isSubstitutable = true)
        val product3 = productData.product.copy(ean13 = "product3", isSubstitutable = true)

        shoppingCart.add(product1)
        shoppingCart.add(product2)
        shoppingCart.add(product3)

        // When
        viewModel.observeShoppingCart().test()
                // Then
                .assertValue { it.first.uiSubstitution == null }
    }


    @Test
    fun should_ui_substitution_not_be_null_when_user_signed_in() {
        // Given
        given(storesManager.observeStoreStatus())
                .willReturn(BehaviorSubject.createDefault(StorePresent(store.copy(eCommerceServices = mock()))))
        given(universeRepository.observeUniverses())
                .willReturn(BehaviorSubject.createDefault<List<ProductCategory>>(listOf()))
        given(userSession.isSignedIn()).willReturn(true)

        val product1 = productData.product.copy(ean13 = "product1", isSubstitutable = true)
        val product2 = productData.product.copy(ean13 = "product2", isSubstitutable = true)
        val product3 = productData.product.copy(ean13 = "product3", isSubstitutable = true)

        shoppingCart.add(product1)
        shoppingCart.add(product2)
        shoppingCart.add(product3)

        // When
        viewModel.observeShoppingCart().test()
                // Then
                .assertValue { it.first.uiSubstitution != null }
    }


    @Test
    fun should_accepts_substitution_be_true_if_one_item_already_accepts_it() {
        // Given
        given(storesManager.observeStoreStatus())
                .willReturn(BehaviorSubject.createDefault(StorePresent(store.copy(eCommerceServices = mock()))))
        given(universeRepository.observeUniverses())
                .willReturn(BehaviorSubject.createDefault<List<ProductCategory>>(listOf()))
        given(userSession.isSignedIn()).willReturn(true)

        val product1 = productData.product.copy(ean13 = "product1", isSubstitutable = true)
        val product2 = productData.product.copy(ean13 = "product2", isSubstitutable = false)
        val product3 = productData.product.copy(ean13 = "product3", isSubstitutable = false)

        shoppingCart.add(product1)
        shoppingCart.add(product2)
        shoppingCart.add(product3)

        val uiCart = UiCart(price = "22,29 €",
                            itemCount = "3 articles",
                            benefits = null,
                            items = listOf(),
                            uiSubstitution = UiSubstitution(isAccepted = true, substitutableCount = 1))

        val expected = Triple<UiCart, List<UiUniverse>, Boolean>(uiCart, listOf(), true)

        // When
        viewModel.observeShoppingCart().test()

                // Then
                .assertValue { it.first.uiSubstitution == expected.first.uiSubstitution }
    }


    @Test
    fun should_accepts_substitution_be_false_if_no_item_accepts_it() {
        // Given
        given(storesManager.observeStoreStatus())
                .willReturn(BehaviorSubject.createDefault(StorePresent(store.copy(eCommerceServices = mock()))))
        given(universeRepository.observeUniverses())
                .willReturn(BehaviorSubject.createDefault<List<ProductCategory>>(listOf()))
        given(userSession.isSignedIn()).willReturn(true)

        val product1 = productData.product.copy(ean13 = "product1", isSubstitutable = false)
        val product2 = productData.product.copy(ean13 = "product2", isSubstitutable = false)
        val product3 = productData.product.copy(ean13 = "product3", isSubstitutable = false)

        shoppingCart.add(product1)
        shoppingCart.add(product2)
        shoppingCart.add(product3)

        val uiCart = UiCart(price = "22,29 €",
                            itemCount = "3 articles",
                            benefits = null,
                            items = listOf(),
                            uiSubstitution = UiSubstitution(isAccepted = false, substitutableCount = 0))

        val expected = Triple<UiCart, List<UiUniverse>, Boolean>(uiCart, listOf(), true)

        // When
        viewModel.observeShoppingCart().test()

                // Then
                .assertValue { it.first.uiSubstitution == expected.first.uiSubstitution }
    }

}
