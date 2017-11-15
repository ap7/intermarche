package com.intermarche.moninter

import com.google.common.truth.Expect
import com.intermarche.moninter.data.ItmUserSession
import com.intermarche.moninter.data.network.account.SignInService
import com.intermarche.moninter.data.network.cart.MemoryShoppingCartEventRepository
import com.intermarche.moninter.data.network.cart.NetworkShoppingCartSyncer
import com.intermarche.moninter.data.network.cart.NetworkShoppingCartSyncer.SynchronizedItems
import com.intermarche.moninter.data.network.cart.NetworkShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.data.network.cart.ShoppingCartApi
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponse
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponse.ShoppingCartJson
import com.intermarche.moninter.data.network.cart.toJson
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository.Event
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.MeasureUnitCalculated
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.network.CurrentThreadExecutor
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import io.reactivex.schedulers.Schedulers
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.LocalDateTime

@RunWith(MockitoJUnitRunner::class)
class ItmUserSessionTest {

    @Mock lateinit private var signInService: SignInService
    lateinit private var onlinePreferences: MemoryOnlinePreferences
    lateinit private var shoppingCart: ShoppingCart
    @Mock lateinit var api: ShoppingCartApi
    lateinit private var syncer: NetworkShoppingCartSyncer
    lateinit private var userSession: UserSession
    lateinit private var eventRepository: ShoppingCartEventRepository
    lateinit private var synchronizedItems: SynchronizedItems

    @Rule
    @JvmField
    val expect = Expect.create()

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


    @Before
    fun before() {
        ItmSchedulers.init(Schedulers.trampoline(), Schedulers.trampoline(), Schedulers.trampoline(), Schedulers.trampoline())
        eventRepository = MemoryShoppingCartEventRepository()
        syncer = NetworkShoppingCartSyncer(api, eventRepository, CurrentThreadExecutor())
        onlinePreferences = MemoryOnlinePreferences()
        shoppingCart = MemoryShoppingCart(listOf())
        userSession = ItmUserSession(signInService,
                                     onlinePreferences,
                                     syncer,
                                     shoppingCart)

        synchronizedItems = NetworkShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf())
        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartSynchronizeResponse.ShoppingCartJson> {
                it.onSuccess(ShoppingCartJson((synchronizedItems as FilledSynchronizedItems).lastSynchronizedDateTime.toJson(), listOf()))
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
        val observer = TestObserver<Unit>()
        userSession.signOut().subscribe(observer)
        observer.assertComplete()
        observer.assertNoErrors()

        //then
        expect.that(shoppingCart).isEmpty()
    }

    @Test
    fun should_clear_account_when_sign_out() {
        //given
        onlinePreferences.hasAccount = true

        //when
        val observer = TestObserver<Unit>()
        userSession.signOut().subscribe(observer)
        observer.assertComplete()
        observer.assertNoErrors()

        //then
        expect.that(onlinePreferences.containsAccount()).isFalse()
        expect.that(userSession.isLoggedIn()).isFalse()
    }

    @Test
    fun should_clear_auth_profile_when_sign_out() {
        //given
        onlinePreferences.hasAuthProfile = true

        //when
        val observer = TestObserver<Unit>()
        userSession.signOut().subscribe(observer)
        observer.assertComplete()
        observer.assertNoErrors()

        //then
        expect.that(onlinePreferences.containsAuthProfile()).isFalse()
    }

    @Test
    fun should_clear_loyalty_store_when_sign_out() {
        //given
        onlinePreferences.hasLoyaltyStore = true

        //when
        val observer = TestObserver<Unit>()
        userSession.signOut().subscribe(observer)
        observer.assertComplete()
        observer.assertNoErrors()

        //then
        expect.that(onlinePreferences.containsLoyaltyStore()).isFalse()
    }

    @Test
    fun should_clear_events_when_sign_out() {
        //given
        eventRepository.newEvent(event1)
        eventRepository.newEvent(event2)

        //when
        val observer = TestObserver<Unit>()
        userSession.signOut().subscribe(observer)
        observer.assertComplete()
        observer.assertNoErrors()

        //then
        val eventRepoObserver = TestObserver<List<Event>>()
        eventRepository.observePendingEvents().subscribe(eventRepoObserver)
        eventRepoObserver.assertValue { event -> event.isEmpty() }
    }

    @Test
    fun should_trigger_sync_event_on_sign_in() {

        //given
        val observer = TestObserver<Collection<Item>>()
        syncer.observeLastSynchronizedItems().subscribe(observer)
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
            TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
        }

        override fun getAuthProfile(): AuthProfile? {
            TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
        }

        override fun removeAuthProfile() {
            hasAuthProfile = false
        }

        override fun containsAuthProfile(): Boolean {
            return hasAuthProfile
        }

        override fun saveAccount(account: Account) {
            TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
        }

        override fun getAccount(): Account? {
            TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
        }

        override fun removeAccount() {
            hasAccount = false
        }

        override fun containsAccount(): Boolean {
            return hasAccount
        }

        override fun saveLoyaltyStore(store: Store) {
            TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
        }

        override fun getLoyaltyStore(): Store? {
            TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
        }

        override fun removeLoyaltyStore() {
            hasLoyaltyStore = false
        }

        override fun containsLoyaltyStore(): Boolean {
            return hasLoyaltyStore
        }

    }

}