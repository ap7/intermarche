package com.intermarche.moninter

import com.google.common.truth.Expect
import com.intermarche.moninter.data.ItmUserSession
import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.network.account.signin.LegacySignInService
import com.intermarche.moninter.data.network.cart.MemoryShoppingCartEventRepository
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import io.reactivex.schedulers.Schedulers
import io.reactivex.subjects.BehaviorSubject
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

    @Mock private lateinit var signInService: LegacySignInService
    @Mock private lateinit var lifecycleSyncer: AppLifecycleSyncer
    private lateinit var authStateManager: AuthStateManager
    private lateinit var onlinePreferences: MemoryOnlinePreferences
    private lateinit var shoppingCart: ShoppingCart
    private lateinit var userSession: ItmUserSession
    private lateinit var eventRepository: ShoppingCartEventRepository
    private lateinit var synchronizedItems: ShoppingCartSyncer.SynchronizedItems

    @Rule
    @JvmField
    val expect: Expect = Expect.create()

    companion object {
        private val puProduct = Product(ean13 = "3571492480009",
                                        brand = "labeyrie",
                                        label = "Saumon fumé BIO",
                                        conditioning = "La barquette de 4 tranches ",
                                        volume = 130,
                                        initialPrice = 7.43,
                                        firstQuantityIncrement = 1,
                                        quantityIncrement = 1,
                                        maxQuantityIncrementCount = 99,
                                        stock = 500,
                                        type = PU,
                                        priceUnitLabel = "€/Kilo",
                                        unitRatio = 1000,
                                        imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                                        privateData = "private data",
                                        benefits = emptyList(),
                                        universeId = 12)

        private val pviProduct = Product(ean13 = "3571492480010",
                                         brand = null,
                                         label = "Pomme tentation",
                                         conditioning = "La portion à la demande à partir de 500g",
                                         volume = 1,
                                         initialPrice = 3.99,
                                         firstQuantityIncrement = 500,
                                         quantityIncrement = 200,
                                         maxQuantityIncrementCount = 5000,
                                         stock = 50000,
                                         type = PVI,
                                         priceUnitLabel = "€/Kilo",
                                         unitRatio = 1000,
                                         imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480010.jpg",
                                         privateData = "private data",
                                         benefits = emptyList(),
                                         universeId = 12)
    }


    private val preferencesStorage = MemoryPreferencesStorage()

    @Before
    fun before() {
        ItmSchedulers.init(Schedulers.trampoline(), Schedulers.trampoline(), Schedulers.trampoline(), Schedulers.trampoline())
        given(lifecycleSyncer.observeLifecycleEventResult()).willReturn(BehaviorSubject.create { emitter -> emitter.onNext(AppLifecycleSyncer.Event.SignOut(true)) })
        authStateManager = AuthStateManager(preferencesStorage)
        eventRepository = MemoryShoppingCartEventRepository()
        onlinePreferences = MemoryOnlinePreferences()
        shoppingCart = MemoryShoppingCart(listOf())
        userSession = ItmUserSession(signInService,
                                     onlinePreferences,
                                     authStateManager,
                                     lifecycleSyncer,
                                     shoppingCart)

        synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(lastSynchronizedDateTime = LocalDateTime.now(),
                                                                                         items = emptyList(),
                                                                                         totalLoyaltyCardBenefit = 1.01,
                                                                                         totalDiscount = 2.02)
    }

    @Test
    fun should_clear_shopping_cart_when_sign_out() {
        //given
        shoppingCart.add(puProduct)
        shoppingCart.add(pviProduct)

        expect.that(shoppingCart).isNotEmpty()

        //when
        userSession.signOut().test()

        //then
        expect.that(shoppingCart).isEmpty()
    }

    @Test
    fun should_clear_account_when_sign_out() {
        //given
        onlinePreferences.hasAccount = true

        //when
        userSession.signOut().test()

        //then
        expect.that(onlinePreferences.containsAccount()).isFalse()
        expect.that(userSession.isSignedIn()).isFalse()
    }

    @Test
    fun should_clear_auth_profile_when_sign_out() {
        //given
        onlinePreferences.hasAuthProfile = true

        //when
        userSession.signOut().test()

        //then
        expect.that(onlinePreferences.containsAuthProfile()).isFalse()
    }

    @Test
    fun should_clear_loyalty_store_when_sign_out() {
        //given
        onlinePreferences.hasLoyaltyStore = true

        //when
        userSession.signOut().test()

        //then
        expect.that(onlinePreferences.containsLoyaltyStore()).isFalse()
    }

    @Test
    fun should_clear_auth_state_when_sign_out() {
        //given
        val mockState = mock<AuthState>()
        given(mockState.jsonSerializeString()).willReturn("mockedJson")
        authStateManager.replace(mockState)

        //when
        userSession.signOut().test()

        //then
        expect.that(authStateManager.containsState()).isFalse()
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

        override fun observeAccount(): Observable<Account> {
            throw IllegalStateException("Not implemented !")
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