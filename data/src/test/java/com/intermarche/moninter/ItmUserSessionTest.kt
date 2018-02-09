package com.intermarche.moninter

import com.google.common.truth.Expect
import com.intermarche.moninter.data.ItmUserSession
import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.network.account.signin.SignInService
import com.intermarche.moninter.data.network.cart.MemoryShoppingCartEventRepository
import com.intermarche.moninter.data.network.cart.NetworkShoppingCartSyncer
import com.intermarche.moninter.data.network.cart.ShoppingCartApi
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson
import com.intermarche.moninter.data.network.cart.toJson
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository.Event
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.MeasureUnitCalculated
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.network.CurrentThreadExecutor
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import io.reactivex.schedulers.Schedulers
import net.openid.appauth.AuthState
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.LocalDateTime

@RunWith(MockitoJUnitRunner::class)
class ItmUserSessionTest {

    @Mock private lateinit var signInService: SignInService
    @Mock private lateinit var api: ShoppingCartApi
    private lateinit var authStateManager: AuthStateManager
    private lateinit var onlinePreferences: MemoryOnlinePreferences
    private lateinit var shoppingCart: ShoppingCart
    private lateinit var syncer: NetworkShoppingCartSyncer
    private lateinit var userSession: ItmUserSession
    private lateinit var eventRepository: ShoppingCartEventRepository
    private lateinit var synchronizedItems: ShoppingCartSyncer.SynchronizedItems

    @Rule
    @JvmField
    val expect: Expect = Expect.create()

    companion object {
        private val event1 = Event("id1", "privateData1", 1)
        private val event2 = Event("id2", "privateData2", 2)

        private val puProduct = Product(ean13 = "3571492480009",
                                        volume = 130,
                                        brand = "labeyrie",
                                        label = "Saumon fumé BIO",
                                        conditioning = "La barquette de 4 tranches ",
                                        price = 7.43,
                                        priceOrigin = null,
                                        minQuantity = 1,
                                        maxQuantity = 99,
                                        stock = 500,
                                        quantityInterval = 1,
                                        measureUnit = "g",
                                        measureUnitCalculated = MeasureUnitCalculated(label = "€/Kilo", ratio = 1000, price = 57.15),
                                        type = PU,
                                        imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                                        stockFlag = false)

        private val pviProduct = Product(ean13 = "3571492480010",
                                         priceOrigin = null,
                                         price = 3.99,
                                         brand = null,
                                         type = PVI,
                                         stock = 50000,
                                         conditioning = "La portion à la demande à partir de 500g",
                                         imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480010.jpg",
                                         label = "Pomme tentation",
                                         maxQuantity = 5000,
                                         minQuantity = 500,
                                         quantityInterval = 200,
                                         measureUnit = "g",
                                         measureUnitCalculated = MeasureUnitCalculated(label = "€/Kilo", ratio = 1000, price = 7.98),
                                         volume = null,
                                         stockFlag = false)


    }


    private val preferencesStorage = MemoryPreferencesStorage()
    @Before
    fun before() {
        ItmSchedulers.init(Schedulers.trampoline(), Schedulers.trampoline(), Schedulers.trampoline(), Schedulers.trampoline())
        authStateManager = AuthStateManager(preferencesStorage)
        eventRepository = MemoryShoppingCartEventRepository()
        syncer = NetworkShoppingCartSyncer(api, eventRepository, CurrentThreadExecutor())
        onlinePreferences = MemoryOnlinePreferences()
        shoppingCart = MemoryShoppingCart(listOf())
        userSession = ItmUserSession(signInService,
                                     onlinePreferences,
                                     authStateManager,
                                     syncer,
                                     shoppingCart)

        synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf())
        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> {
                it.onSuccess(ShoppingCartJson((synchronizedItems as ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems).lastSynchronizedDateTime.toJson(), listOf()))
            }
        }
    }

    @Test
    fun should_clear_shopping_cart_when_sign_out() {
        //given
        shoppingCart.add(puProduct)
        shoppingCart.add(pviProduct)

        expect.that(shoppingCart).isNotEmpty()

        //when
        userSession.signOut()

        //then
        expect.that(shoppingCart).isEmpty()
    }

    @Test
    fun should_clear_account_when_sign_out() {
        //given
        onlinePreferences.hasAccount = true

        //when
        userSession.signOut()

        //then
        expect.that(onlinePreferences.containsAccount()).isFalse()
        expect.that(userSession.isSignedIn()).isFalse()
    }

    @Test
    fun should_clear_auth_profile_when_sign_out() {
        //given
        onlinePreferences.hasAuthProfile = true

        //when
        userSession.signOut()

        //then
        expect.that(onlinePreferences.containsAuthProfile()).isFalse()
    }

    @Test
    fun should_clear_loyalty_store_when_sign_out() {
        //given
        onlinePreferences.hasLoyaltyStore = true

        //when
        userSession.signOut()

        //then
        expect.that(onlinePreferences.containsLoyaltyStore()).isFalse()
    }

    @Test
    fun should_clear_events_when_sign_out() {
        //given
        eventRepository.newEvent(event1)
        eventRepository.newEvent(event2)

        //when
        userSession.signOut()

        //then
        val events = eventRepository.observePendingEvents().blockingFirst()
        expect.that(events).isEmpty()
    }

    @Test
    fun should_clear_auth_state_when_sign_out() {
        //given
        val mockState = mock<AuthState>()
        given(mockState.jsonSerializeString()).willReturn("mockedJson")
        authStateManager.replace(mockState)

        //when
        userSession.signOut()

        //then
        expect.that(authStateManager.containsState()).isFalse()
    }

    @Test
    fun should_trigger_sync_event_on_sign_in() {

        //given
        val observer = TestObserver<ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems>()
        syncer.observeSynchronizedItems().subscribe(observer)
        given(signInService.signIn(any(), any())).willReturn(Completable.complete())

        //when
        val observerSignIn = TestObserver<Unit>()
        userSession.signIn("user", "psw").subscribe(observerSignIn)
        observerSignIn.assertComplete()
        observerSignIn.assertNoErrors()

        //then
        observer.assertValueCount(2)
        observer.assertNotComplete()
        observer.assertNoErrors()
    }

    class MemoryOnlinePreferences : OnlinePreferences {
        var hasAccount: Boolean = false
        var hasAuthProfile: Boolean = false
        var hasLoyaltyStore: Boolean = false

        override fun saveAuthProfile(authProfile: AuthProfile) {
            TODO("not implemented saveAuthProfile") //To change body of created functions use File | Settings | File Templates.
        }

        override fun getAuthProfile(): AuthProfile? {
            TODO("not implemented getAuthProfile") //To change body of created functions use File | Settings | File Templates.
        }

        override fun removeAuthProfile() {
            hasAuthProfile = false
        }

        override fun containsAuthProfile(): Boolean {
            return hasAuthProfile
        }

        override fun saveAccount(account: Account) {
            TODO("not implemented saveAccount") //To change body of created functions use File | Settings | File Templates.
        }

        override fun getAccount(): Account? {
            TODO("not implemented getAccount") //To change body of created functions use File | Settings | File Templates.
        }

        override fun removeAccount() {
            hasAccount = false
        }

        override fun containsAccount(): Boolean {
            return hasAccount
        }

        override fun saveLoyaltyStore(store: Store) {
            TODO("not implemented saveLoyaltyStore") //To change body of created functions use File | Settings | File Templates.
        }

        override fun getLoyaltyStore(): Store? {
            TODO("not implemented getLoyaltyStore") //To change body of created functions use File | Settings | File Templates.
        }

        override fun removeLoyaltyStore() {
            hasLoyaltyStore = false
        }

        override fun containsLoyaltyStore(): Boolean {
            return hasLoyaltyStore
        }

    }

    open class MemoryPreferencesStorage : PreferencesStorage {

        private var memoryStorageMap: MutableMap<String, String> = mutableMapOf()

        override fun contains(key: String): Boolean {
            return memoryStorageMap.containsKey(key)
        }

        override fun get(key: String): String? {
            return memoryStorageMap.get(key)
        }

        override fun save(key: String, value: String) {
            memoryStorageMap.put(key, value)
        }

        override fun remove(key: String) {
            memoryStorageMap.remove(key)
        }
    }

}