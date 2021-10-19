package com.intermarche.moninter.ui.cart

import android.content.SharedPreferences
import android.os.Build
import android.text.SpannableString
import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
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
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase.Deliveries
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.utils.*
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale
import kotlin.collections.toList

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ShoppingCartViewModelTest {

    private lateinit var shoppingCart: ShoppingCart
    private lateinit var viewModel: ShoppingCartViewModel
    private lateinit var userProfile: UserProfile
    private val locale = Locale.FRANCE

    @Mock private lateinit var sharedPreferencesStorage: PreferencesStorage
    @Mock private lateinit var userSession: UserSession
    @Mock private lateinit var appLifecycleSyncer: AppLifecycleSyncer
    @Mock private lateinit var universeRepository: ProductCategoryRepository
    @Mock private lateinit var storesManager: UserStoresManager
    @Mock private lateinit var getDeliveriesUseCase: GetDeliveriesUseCase
    @Mock private lateinit var sharedPreferences: SharedPreferences
    @Mock private lateinit var localPreferences: LocalPreferences
    private lateinit var resources: AndroidResources

    val productData = Data().domain

    private fun checkoutMethods(deliveryMethod: Map<AccessMode, DeliveryMethod>) = Deliveries(itmDeliveryMethods = DeliveryMethods(isDiscountActive = false,
                                                                                                                                   isLoyaltyActive = false,
                                                                                                                                   deliveryMethods = deliveryMethod))

    private fun product(price: Double) = Data().domain.product.copy(initialPrice = price)

    private val uiCartItem = UiCartItem(Item(product = Data().domain.product,
                                             quantityIncrementCount = 2,
                                             acceptsSubstitution = true,
                                             isSynced = true),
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
                                        importantPicto = null,
                                        productOrigin = null,
                                        marketPlaceSeller = null,
                                        marketPlaceDelivery = null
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
                              tradeNameLabel = "",
                              exceptionalDates = null)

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
                                                                   volumeExtraCost = 0,
                                                                   daysList = listOf(),
                                                                   paymentsList = listOf(),
                                                                   hasMobileParking = false,
                                                                   isMovingForThePlanet = false)

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        FeatureFlippingLocal.init(sharedPreferences)
        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getMkpV2Id()), any())).willReturn(true)
        shoppingCart = mock()
        userProfile = IntermarcheUserProfile(IntermarcheLocalPreferences(sharedPreferencesStorage),
                                             IntermarcheOnlinePreferences(sharedPreferencesStorage, Gson()))
        resources = AndroidResources(RuntimeEnvironment.application)
        //  given(shoppingCart.syncForCheckout()).willReturn(Single.just(PreOrderStatus(any(),any(),any())))

        viewModel = ShoppingCartViewModel(shoppingCart = shoppingCart,
                                          userProfile = userProfile,
                                          userSession = userSession,
                                          userStoresManager = storesManager,
                                          locale = locale,
                                          getDeliveriesUseCase = getDeliveriesUseCase,
                                          productCategoryRepository = universeRepository,
                                          androidResources = resources,
                                          onlinePreferences = mock(),
                                          tagContext = mock(),
                                          recommendationUseCase = mock(),
                                          localPreferences = localPreferences)

    }

    @Test
    fun should_clear_cart() {
        //when
        viewModel.clearShoppingCart(ITM)

        //then
        verify(shoppingCart).clearItm()
    }

    @Test
    fun should_update_shopping_cart() {
        //given
        val product = Data().domain.product.copy(idProduit = "newProductId", initialPrice = 5.0, type = Product.ProductType.PU)
        shoppingCart.setupWith(product)

        //when
        viewModel.updateItemQuantity(product, 2, offerId = null)

        //then
        verify(shoppingCart).addProductIntoCart(eq(product), eq(2), eq(true), ArgumentMatchers.isNull(), ArgumentMatchers.isNull())
    }

    @Test
    fun should_instantiating_not_trigger_shopping_cart_opening_event_when_user_signed_out() {
        //given
        given(userSession.isSignedIn()).willAnswer { false }
        //when
        ShoppingCartViewModel(shoppingCart = mock(),
                              userProfile = mock(),
                              userSession = userSession,
                              userStoresManager = storesManager,
                              locale = mock(),
                              getDeliveriesUseCase = getDeliveriesUseCase,
                              productCategoryRepository = universeRepository,
                              androidResources = resources,
                              onlinePreferences = mock(),
                              tagContext = mock(),
                              localPreferences=localPreferences,
                              recommendationUseCase = mock())
        //then
        then(appLifecycleSyncer).should(never()).processLifecycleEvent(any(AppLifecycleSyncer.Event.ShoppingCartOpening()))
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
                                              userProfile = userProfile,
                                              userSession = userSession,
                                              userStoresManager = storesManager,
                                              locale = locale,
                                              getDeliveriesUseCase = getDeliveriesUseCase,
                                              productCategoryRepository = universeRepository,
                                              androidResources = resources,
                                              onlinePreferences = mock(),
                                              tagContext = mock(),
                                              recommendationUseCase = mock(),
                localPreferences=localPreferences)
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

        val product1 = productData.product.copy(idProduit = "product1")
        val product2 = productData.product.copy(idProduit = "product2")
        val product3 = productData.product.copy(idProduit = "product3")

        val uiCart1 = uiCartItem.copy(id = "product1", cartItem = Item(product1,
                                                                       1,
                                                                       true,
                                                                       true))
        val uiCart2 = uiCartItem.copy(id = "product2", cartItem = Item(product2,
                                                                       1,
                                                                       true,
                                                                       true))
        val uiCart3 = uiCartItem.copy(id = "product3", cartItem = Item(product3,
                                                                       1,
                                                                       true,
                                                                       true))
        shoppingCart.setupWith(product1, product2, product3)
        given(shoppingCart.totalPriceItm).willReturn(22.29)
        given(shoppingCart.countUniqueItm).willReturn(3)
        given(shoppingCart.lastValorisationITM).willReturn(empty())
        given(shoppingCart.detailsPaniers).willReturn(null)
        given(shoppingCart.alcoholPresentObservable()).willReturn(Observable.just(true))

        val expectedUiCart = UiCart(price = "22,29 €",
                                    itemCount = "3 produits",
                                    items = listOf(uiCart1, uiCart2, uiCart3),
                                    uiSubstitution = UiSubstitution.UiSubstitutionLegacy(hasASubstitutableItem = true,2))

        // When
        viewModel.observeShoppingCart().test()

                // Then
                .check(0) { (uiCart, universes, acceptsSubstitution, benefits, detailsPaniers, isAlcoholPresent) ->
                    assertThat(uiCart.price).isEqualTo(expectedUiCart.price)
                    assertThat(uiCart.itemCount).isEqualTo(expectedUiCart.itemCount)
                    assertThat(universes).isEqualTo(emptyList<ProductCategory>())
                    assertThat(acceptsSubstitution).isEqualTo(true)
                    assertThat(isAlcoholPresent).isEqualTo(true)
                }
    }

    @Test
    fun should_ui_substitution_be_null_when_user_not_signed_in() {
        // Given
        given(storesManager.observeStoreStatus())
                .willReturn(BehaviorSubject.createDefault(StorePresent(store.copy(eCommerceServices = mock()))))
        given(universeRepository.observeUniverses())
                .willReturn(BehaviorSubject.createDefault<List<ProductCategory>>(listOf()))
        given(userSession.isSignedIn()).willReturn(false)

        val product1 = productData.product.copy(idProduit = "product1", isSubstitutable = true)
        val product2 = productData.product.copy(idProduit = "product2", isSubstitutable = true)
        val product3 = productData.product.copy(idProduit = "product3", isSubstitutable = true)

        shoppingCart.setupWith(product1, product2, product3)
        given(shoppingCart.lastValorisationITM).willReturn(empty())
        given(shoppingCart.detailsPaniers).willReturn(null)
        given(shoppingCart.alcoholPresentObservable()).willReturn(Observable.just(true))

        // When
        viewModel.observeShoppingCart().test()
                // Then
                .assertValue { (uiCart, universes, _, benefits, detailsPaniers, _) ->
                    uiCart.uiSubstitution == null
                }
    }


    @Test
    fun should_ui_substitution_not_be_null_when_user_signed_in() {
        // Given
        given(storesManager.observeStoreStatus())
                .willReturn(BehaviorSubject.createDefault(StorePresent(store.copy(eCommerceServices = mock()))))
        given(universeRepository.observeUniverses())
                .willReturn(BehaviorSubject.createDefault<List<ProductCategory>>(listOf()))
        given(userSession.isSignedIn()).willReturn(true)

        val product1 = productData.product.copy(idProduit = "product1", isSubstitutable = true)
        val product2 = productData.product.copy(idProduit = "product2", isSubstitutable = true)
        val product3 = productData.product.copy(idProduit = "product3", isSubstitutable = true)

        shoppingCart.setupWith(product1, product2, product3)
        given(shoppingCart.lastValorisationITM).willReturn(empty())
        given(shoppingCart.detailsPaniers).willReturn(null)
        given(shoppingCart.alcoholPresentObservable()).willReturn(Observable.just(true))

        // When
        viewModel.observeShoppingCart().test()
                // Then
                .assertValue { (uiCart, universes, acceptsSubstitution, benefits, detailsPaniers, _) ->
                    uiCart.uiSubstitution != null
                }
    }


    @Test
    fun should_accepts_substitution_be_true_if_one_item_already_accepts_it() {
        // Given
        given(storesManager.observeStoreStatus())
                .willReturn(BehaviorSubject.createDefault(StorePresent(store.copy(eCommerceServices = mock()))))
        given(universeRepository.observeUniverses())
                .willReturn(BehaviorSubject.createDefault<List<ProductCategory>>(listOf()))
        given(userSession.isSignedIn()).willReturn(true)

        val product1 = productData.product.copy(idProduit = "product1", isSubstitutable = true)
        val product2 = productData.product.copy(idProduit = "product2", isSubstitutable = false)
        val product3 = productData.product.copy(idProduit = "product3", isSubstitutable = false)

        shoppingCart.setupWith(product1, product2, product3)
        given(shoppingCart.lastValorisationITM).willReturn(empty())
        given(shoppingCart.detailsPaniers).willReturn(null)
        given(shoppingCart.alcoholPresentObservable()).willReturn(Observable.just(true))

        val uiCart = UiCart(price = "22,29 €",
                            itemCount = "3 produits",
                            items = listOf(),
                            uiSubstitution = UiSubstitution.UiSubstitutionLegacy(hasASubstitutableItem = true, numberOfChosenItems = 1, containsAvailableItems = true))

        val expected = Triple<UiCart, List<ProductCategory>, Boolean>(uiCart, listOf(), true)

        // When
        viewModel.observeShoppingCart().test()

                // Then
                .assertValue { (uiCart, universes, acceptsSubstitution, benefits, detailsPaniers, _) ->
                    uiCart.uiSubstitution == expected.first.uiSubstitution
                }
    }


    @Test
    fun should_accepts_substitution_be_false_if_no_item_accepts_it() {
        // Given
        given(storesManager.observeStoreStatus())
                .willReturn(BehaviorSubject.createDefault(StorePresent(store.copy(eCommerceServices = mock()))))
        given(universeRepository.observeUniverses())
                .willReturn(BehaviorSubject.createDefault<List<ProductCategory>>(listOf()))
        given(userSession.isSignedIn()).willReturn(true)


        val product1 = productData.product.copy(idProduit = "product1", isSubstitutable = false)
        val product2 = productData.product.copy(idProduit = "product2", isSubstitutable = false)
        val product3 = productData.product.copy(idProduit = "product3", isSubstitutable = false)

        shoppingCart.setupWith(product1, product2, product3)
        given(shoppingCart.lastValorisationITM).willReturn(empty())
        given(shoppingCart.detailsPaniers).willReturn(null)
        given(shoppingCart.alcoholPresentObservable()).willReturn(Observable.just(true))

        val uiCart = UiCart(price = "22,29 €",
                            itemCount = "3 produits",
                            items = listOf(),
                            uiSubstitution = UiSubstitution.UiSubstitutionLegacy(hasASubstitutableItem = false, numberOfChosenItems = 0, containsAvailableItems = true))

        val expected = Triple<UiCart, List<ProductCategory>, Boolean>(uiCart, listOf(), true)

        // When
        viewModel.observeShoppingCart().test()

                // Then
                .assertValue { (uiCart, universes, acceptsSubstitution, benefits, detailsPaniers, _) ->
                    uiCart.uiSubstitution == expected.first.uiSubstitution
                }
    }

    @Test
    fun should_update_comment() {
        //Given
        val product = Data().domain.product.copy(idProduit = "newProductId", initialPrice = 5.0, type = Product.ProductType.PU)
        shoppingCart.setupWith(product)
        //When
        viewModel.addOrUpdateComment(product, "test")
        //Then
        verify(shoppingCart).addOrUpdateComment(eq(product), comment = eq("test"))
    }

    @Test
    fun should_have_alcohol_present() {
        // Given
        given(shoppingCart.isPresentAlcoholProduct()).willReturn(true)

        //When
        val isPresentAlcoholProduct = viewModel.isPresentAlcoholProduct()
        //Then(
        assertTrue(isPresentAlcoholProduct)
    }

    @Test
    fun should_not_have_alcohol_present() {
        // Given
        given(shoppingCart.isPresentAlcoholProduct()).willReturn(false)
        //When
        val isPresentAlcoholProduct = viewModel.isPresentAlcoholProduct()
        //Then(
        assertFalse(isPresentAlcoholProduct)
    }

    @Test
    fun should_not_fire_sync_when_store_no_ecommerce() {
        //Given
        given(storesManager.getStoreOrError()).willAnswer { Single.just(store.copy(services = emptyList())) }
        //When
        val test = viewModel.syncCart().test()
        //Then
        verify(shoppingCart, never()).syncCart()
        test.assertError(NotECommerceStoreException)
    }


    @Test
    fun should_get_snack_bar_state_only_payment_online_when_2_condition_satisfied (){
        given(shoppingCart.observeItemsCarts())
                .willReturn(Observable.just(mutableMapOf(SynchronizedItems.CartSeller("12", "test") to listOf(Item(productData.product.copy(marketPlace = productData.marketPlace), quantityIncrementCount = 1, acceptsSubstitution = true, seller = SynchronizedItems.CartSeller("12", "test"), offerId = productData.offerId, isSynced = true)))))
        given(shoppingCart.cartAcceptsSubstitionObservable()).willReturn(Observable.just(Optional(true)))
        viewModel.snackBarInfoStat.observeForever {
            Truth.assertThat(it).isEqualTo(SNACK_BAR_INFO_CART.ONLINE_PAYMENT_ONLY)
        }
    }
    @Test
    fun should_get_snack_bar_state_cart_susbstition(){
        given(shoppingCart.observeItemsCarts())
                .willReturn(Observable.just(mutableMapOf(SynchronizedItems.CartSeller(ITM_SELLER_ID, "itm") to listOf(Item(productData.product, quantityIncrementCount = 1, acceptsSubstitution = true, seller = SynchronizedItems.CartSeller(ITM_SELLER_ID, "itm"), offerId = productData.offerId, isSynced = true)))))
        given(shoppingCart.cartAcceptsSubstitionObservable()).willReturn(Observable.just(Optional(true)))
        given(localPreferences.getNumberOfShowSubstutionAlertUser()).willReturn(0)
        viewModel.observeSnackBarState()
        viewModel.snackBarInfoStat.observeForever {
            Truth.assertThat(it).isEqualTo(SNACK_BAR_INFO_CART.SUBSTITUION_DEFAULT_ENABLED)
        }
    }

    @Test
    fun should_get_snack_bar_state_nothing(){
        given(shoppingCart.observeItemsCarts())
                .willReturn(Observable.just(mutableMapOf(SynchronizedItems.CartSeller(ITM_SELLER_ID, "itm") to listOf(Item(productData.product, quantityIncrementCount = 1, acceptsSubstitution = true, seller = SynchronizedItems.CartSeller(ITM_SELLER_ID, "itm"), offerId = productData.offerId, isSynced = true)))))
        given(shoppingCart.cartAcceptsSubstitionObservable()).willReturn(Observable.just(Optional(false)))
        given(localPreferences.getNumberOfShowSubstutionAlertUser()).willReturn(4)
        viewModel.observeSnackBarState()
        viewModel.snackBarInfoStat.observeForever {
            Truth.assertThat(it).isNull()
        }
    }
}

private fun ShoppingCart.setupWith(vararg products: Product) {
    given(this.getItems()).willReturn(products.toList().map { Item(it, 1, it.isSubstitutable, true) })
    given(this.observeItems(ITM)).willReturn(Observable.create { it.onNext(this.getItems()) })
}
