package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.NetworkInfo
import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.Clock
import org.threeten.bp.Instant
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZoneId
import com.intermarche.moninter.domain.product.Data as ProductData

@RunWith(MockitoJUnitRunner::class)
class SyncedShoppingCartTest {

    @Mock private lateinit var shoppingCart: ShoppingCart
    @Mock private lateinit var userProfile: UserProfile
    @Mock private lateinit var networkInfoStream: NetworkInfoStream
    @Mock private lateinit var syncer: ShoppingCartSyncer
    @Mock private lateinit var lifecycleSyncer: AppLifecycleSyncer
    @Mock private lateinit var mockedItems: List<ShoppingCart.Item>
    private lateinit var syncedShoppingCart: SyncedShoppingCart
    private lateinit var networkBehavior: BehaviorSubject<NetworkInfo>
    private val product = ProductData().puProduct
    private val clock = Clock.fixed(Instant.now(), ZoneId.of("Europe/Paris"))

    @Before
    fun before() {
        mockedItems = listOf(mock())
        ItmSchedulers.initForTests()
        val synchronizedItems = FilledSynchronizedItems(lastSynchronizedDateTime = LocalDateTime.now(),
                                                        items = mockedItems,
                                                        totalLoyaltyCardBenefit = 2.02,
                                                        totalDiscount = 1.01,
                                                        acceptsSubstitution = true)
        networkBehavior = BehaviorSubject.createDefault(NetworkInfo(isConnected = true))
        given(networkInfoStream.observeNetworkInfo()).willAnswer { networkBehavior }
        given(syncer.observeSynchronizedItems()).willAnswer { BehaviorSubject.createDefault(synchronizedItems) }
    }

    @Test
    fun should_instantiation_observe_network_status() {
        //when
        syncedShoppingCart = SyncedShoppingCart(shoppingCart = shoppingCart,
                                                networkInfoStream = networkInfoStream,
                                                syncer = syncer,
                                                userProfile = userProfile,
                                                lifecycleSyncer = lifecycleSyncer)
        //then
        then(networkInfoStream).should(once()).observeNetworkInfo()
    }

    @Test
    fun should_instantiation_when_network_online_trigger_lifecycle_network_is_back_event() {
        //when
        syncedShoppingCart = SyncedShoppingCart(shoppingCart = shoppingCart,
                                                networkInfoStream = networkInfoStream,
                                                syncer = syncer,
                                                userProfile = userProfile,
                                                lifecycleSyncer = lifecycleSyncer)
        //then
        then(lifecycleSyncer).should(once()).processLifecycleEvent(any(AppLifecycleSyncer.Event.NetworkIsBack()))
    }

    @Test
    fun should_instantiation_when_network_offline_not_trigger_a_lifecycle_event() {
        //given
        networkBehavior.onNext(NetworkInfo(false))
        //when
        syncedShoppingCart = SyncedShoppingCart(shoppingCart = shoppingCart,
                                                networkInfoStream = networkInfoStream,
                                                syncer = syncer,
                                                userProfile = userProfile,
                                                lifecycleSyncer = lifecycleSyncer)
        //then
        then(lifecycleSyncer).should(never()).processLifecycleEvent(any(AppLifecycleSyncer.Event.NetworkIsBack()))
    }

    @Test
    fun should_network_offline_event_not_trigger_a_lifecycle_event() {
        //given
        networkBehavior.onNext(NetworkInfo(false))
        syncedShoppingCart = SyncedShoppingCart(shoppingCart = shoppingCart,
                                                networkInfoStream = networkInfoStream,
                                                syncer = syncer,
                                                userProfile = userProfile,
                                                lifecycleSyncer = lifecycleSyncer)
        //when
        networkBehavior.onNext(NetworkInfo(false))
        //then
        then(lifecycleSyncer).should(never()).processLifecycleEvent(any(AppLifecycleSyncer.Event.NetworkIsBack()))
    }

    @Test
    fun should_network_online_event_trigger_a_lifecycle_event() {
        //given
        networkBehavior.onNext(NetworkInfo(false))
        syncedShoppingCart = SyncedShoppingCart(shoppingCart = shoppingCart,
                                                networkInfoStream = networkInfoStream,
                                                syncer = syncer,
                                                userProfile = userProfile,
                                                lifecycleSyncer = lifecycleSyncer)
        //when
        networkBehavior.onNext(NetworkInfo(true))
        //then
        then(lifecycleSyncer).should(once()).processLifecycleEvent(any(AppLifecycleSyncer.Event.NetworkIsBack()))
    }

    @Test
    fun should_instantiation_observe_synchronization() {
        //when
        syncedShoppingCart = SyncedShoppingCart(shoppingCart = shoppingCart,
                                                networkInfoStream = networkInfoStream,
                                                syncer = syncer,
                                                userProfile = userProfile,
                                                lifecycleSyncer = lifecycleSyncer)
        //then
        then(syncer).should(once()).observeSynchronizedItems()
    }

    @Test
    fun should_sync_items_event_set_items_into_shopping_cart() {
        //when
        syncedShoppingCart = SyncedShoppingCart(shoppingCart = shoppingCart,
                                                networkInfoStream = networkInfoStream,
                                                syncer = syncer,
                                                userProfile = userProfile,
                                                lifecycleSyncer = lifecycleSyncer)
        //then
        then(shoppingCart).should(once()).setItems(mockedItems, 2.02, 1.01)
    }

    @Test
    fun should_instantiation_observe_synchronized_items_and_wait_for_events() {
        //given
        given(syncer.observeSynchronizedItems()).willAnswer { Observable.empty<FilledSynchronizedItems>() }
        //when
        syncedShoppingCart = SyncedShoppingCart(shoppingCart = shoppingCart,
                                                networkInfoStream = networkInfoStream,
                                                syncer = syncer,
                                                userProfile = userProfile,
                                                lifecycleSyncer = lifecycleSyncer)
        //then
        then(shoppingCart).should(never()).setItems(any(), any(), any())
    }

    @Test
    fun should_clear_cart_if_user_signed() {
        //given
        given(syncer.clearShoppingCart("accountId")).willAnswer { Completable.complete() }
        given(userProfile.containsAccount()).willReturn(true)
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("accessToken", "accountId"))
        syncedShoppingCart = SyncedShoppingCart(shoppingCart = shoppingCart,
                                                networkInfoStream = networkInfoStream,
                                                syncer = syncer,
                                                userProfile = userProfile,
                                                lifecycleSyncer = lifecycleSyncer)
        //when
        syncedShoppingCart.onClear()
        //then
        then(syncer).should(once()).clearShoppingCart(eq("accountId"))
    }

    @Test
    fun should_not_clear_cart_if_user_not_signed() {
        //given
        given(userProfile.containsAccount()).willReturn(false)
        syncedShoppingCart = SyncedShoppingCart(shoppingCart,
                                                networkInfoStream,
                                                syncer,
                                                userProfile,
                                                lifecycleSyncer)
        //when
        syncedShoppingCart.onClear()
        //then
        then(syncer).should(never()).clearShoppingCart(eq("accountId"))
    }

    @Test
    fun should_update_multiple_items_trigger_sync() {
        //given
        val product1 = product.copy(ean13 = "1")
        val product2 = product.copy(ean13 = "2")
        val product3 = product.copy(ean13 = "3")

        val oldToNewItems = listOf(ShoppingCart.Item(product1, 2.0, 1, product1.isSubstitutable)
                                           to ShoppingCart.Item(product1, 4.0, 2, product1.isSubstitutable),
                                   ShoppingCart.Item(product2, 3.0, 4, product2.isSubstitutable)
                                           to ShoppingCart.Item(product2, 0.75, 1, product2.isSubstitutable),
                                   ShoppingCart.Item(product3, 4.0, 3, product3.isSubstitutable)
                                           to ShoppingCart.Item(product3, 8.0, 6, product3.isSubstitutable))
        val date = LocalDateTime.now(clock)
        val expected = listOf(createRepositoryEvent(product1,
                                                    quantityDiff = +1,
                                                    date = date),
                              createRepositoryEvent(product2,
                                                    quantityDiff = -3,
                                                    date = date),
                              createRepositoryEvent(product3,
                                                    quantityDiff = +3,
                                                    date = date))
        syncedShoppingCart = SyncedShoppingCart(shoppingCart = shoppingCart,
                                                networkInfoStream = networkInfoStream,
                                                syncer = syncer,
                                                userProfile = userProfile,
                                                lifecycleSyncer = lifecycleSyncer,
                                                clock = clock)
        //when
        syncedShoppingCart.onProductsUpdated(oldToNewItems)
        //then
        then(syncer).should(once()).newShoppingCartEvents(eq(expected))
    }

    @Test
    fun should_add_item_trigger_sync() {
        //given
        val product = product.copy(ean13 = "1")
        val expected = createRepositoryEvent(product,
                                             quantityDiff = +1,
                                             date = LocalDateTime.now(clock))
        syncedShoppingCart = SyncedShoppingCart(shoppingCart = shoppingCart,
                                                networkInfoStream = networkInfoStream,
                                                syncer = syncer,
                                                userProfile = userProfile,
                                                lifecycleSyncer = lifecycleSyncer,
                                                clock = clock)
        //when
        syncedShoppingCart.onProductAdded(product, 1)
        //then
        then(syncer).should(once()).newShoppingCartEvent(eq(expected))
    }

    @Test
    fun should_update_one_item_trigger_sync() {
        //given
        val product = product.copy(ean13 = "1")
        val expected = createRepositoryEvent(product,
                                             quantityDiff = +4,
                                             date = LocalDateTime.now(clock))
        syncedShoppingCart = SyncedShoppingCart(shoppingCart,
                                                networkInfoStream,
                                                syncer,
                                                userProfile,
                                                lifecycleSyncer,
                                                clock)

        //when
        syncedShoppingCart.onProductUpdated(product, 1, 5)
        //then
        then(syncer).should(once()).newShoppingCartEvent(eq(expected))
    }

    @Test
    fun should_adding_item_set_its_substitution_flag_at_false_when_not_substitutable() {
        //given
        val product = product.copy(ean13 = "1", isSubstitutable = false)
        val expected = createRepositoryEvent(product,
                                             quantityDiff = +1,
                                             acceptsSubstitution = false,
                                             date = LocalDateTime.now(clock))
        syncedShoppingCart = SyncedShoppingCart(shoppingCart,
                                                networkInfoStream,
                                                syncer,
                                                userProfile,
                                                lifecycleSyncer,
                                                clock)

        //when
        syncedShoppingCart.onProductAdded(product, 1)
        //then
        then(syncer).should(once()).newShoppingCartEvent(eq(expected))
    }

    @Test
    fun should_adding_item_set_its_substitution_flag_to_true_when_substitutable() {
        //given
        val product = product.copy(ean13 = "1", isSubstitutable = true)
        val expected = createRepositoryEvent(product,
                                             quantityDiff = +1,
                                             acceptsSubstitution = true,
                                             date = LocalDateTime.now(clock))
        syncedShoppingCart = SyncedShoppingCart(shoppingCart,
                                                networkInfoStream,
                                                syncer,
                                                userProfile,
                                                lifecycleSyncer,
                                                clock)

        //when
        syncedShoppingCart.onProductAdded(product, 1)
        //then
        then(syncer).should(once()).newShoppingCartEvent(eq(expected))
    }

    @Test
    fun should_item_updates_set_its_substitution_flag_to_true_when_substitutable() {
        //given
        val product = product.copy(ean13 = "1", isSubstitutable = true)
        val expected = createRepositoryEvent(product,
                                             quantityDiff = +4,
                                             acceptsSubstitution = true,
                                             date = LocalDateTime.now(clock))
        syncedShoppingCart = SyncedShoppingCart(shoppingCart,
                                                networkInfoStream,
                                                syncer,
                                                userProfile,
                                                lifecycleSyncer,
                                                clock)

        //when
        syncedShoppingCart.onProductUpdated(product, 1, 5)
        //then
        then(syncer).should(once()).newShoppingCartEvent(eq(expected))
    }

    @Test
    fun should_item_updates_set_its_substitution_flag_at_false_when_not_substitutable() {
        //given
        val product = product.copy(ean13 = "1", isSubstitutable = false)
        val expected = createRepositoryEvent(product,
                                             quantityDiff = +4,
                                             acceptsSubstitution = false,
                                             date = LocalDateTime.now(clock))
        syncedShoppingCart = SyncedShoppingCart(shoppingCart,
                                                networkInfoStream,
                                                syncer,
                                                userProfile,
                                                lifecycleSyncer,
                                                clock)

        //when
        syncedShoppingCart.onProductUpdated(product, 1, 5)
        //then
        then(syncer).should(once()).newShoppingCartEvent(eq(expected))
    }

    @Test
    fun should_update_substitution_trigger_substitution_sync() {
        //given
        val product1 = product.copy(ean13 = "1")
        val product2 = product.copy(ean13 = "2")
        val product3 = product.copy(ean13 = "3")

        val cartItems = listOf(ShoppingCart.Item(product = product1,
                                                 price = 4.0,
                                                 quantityIncrementCount = 2,
                                                 acceptsSubstitution = true),
                               ShoppingCart.Item(product = product2,
                                                 price = 0.75,
                                                 quantityIncrementCount = 1,
                                                 acceptsSubstitution = false),
                               ShoppingCart.Item(product = product3,
                                                 price = 8.0,
                                                 quantityIncrementCount = 6,
                                                 acceptsSubstitution = true))
        val date = LocalDateTime.now(clock)
        val expected = listOf(ShoppingCartSyncer.ShoppingCartEvent(ShoppingCartEventRepository.Event.SubstitutionEvent(productId = product1.ean13,
                                                                                                                       productPrivateData = product1.privateData,
                                                                                                                       needsValorization = true,
                                                                                                                       date = date,
                                                                                                                       acceptsSubstitution = true)),
                              ShoppingCartSyncer.ShoppingCartEvent(ShoppingCartEventRepository.Event.SubstitutionEvent(productId = product2.ean13,
                                                                                                                       productPrivateData = product2.privateData,
                                                                                                                       needsValorization = true,
                                                                                                                       date = date,
                                                                                                                       acceptsSubstitution = false)),
                              ShoppingCartSyncer.ShoppingCartEvent(ShoppingCartEventRepository.Event.SubstitutionEvent(productId = product3.ean13,
                                                                                                                       productPrivateData = product3.privateData,
                                                                                                                       needsValorization = true,
                                                                                                                       date = date,
                                                                                                                       acceptsSubstitution = true)))
        syncedShoppingCart = SyncedShoppingCart(shoppingCart = shoppingCart,
                                                networkInfoStream = networkInfoStream,
                                                syncer = syncer,
                                                userProfile = userProfile,
                                                lifecycleSyncer = lifecycleSyncer,
                                                clock = clock)
        //when
        syncedShoppingCart.onSubstitutionStatusUpdate(cartItems)
        //then
        then(syncer).should(once()).newShoppingCartEvents(eq(expected))
    }

    private fun createRepositoryEvent(product: Product,
                                      quantityDiff: Int,
                                      needsValorization: Boolean = false,
                                      acceptsSubstitution: Boolean = true,
                                      date: LocalDateTime): ShoppingCartSyncer.ShoppingCartEvent {
        return ShoppingCartSyncer.ShoppingCartEvent(ShoppingCartEventRepository.Event.CartEvent(productId = product.ean13,
                                                                                                productPrivateData = product.privateData,
                                                                                                quantityDiff = quantityDiff,
                                                                                                needsValorization = needsValorization,
                                                                                                date = date,
                                                                                                acceptsSubstitution = acceptsSubstitution))
    }

}