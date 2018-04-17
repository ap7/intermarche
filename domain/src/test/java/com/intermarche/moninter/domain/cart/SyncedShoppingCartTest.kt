package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.NetworkInfo
import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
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
import org.threeten.bp.LocalDateTime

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

    @Before
    fun before() {
        mockedItems = listOf(mock())
        ItmSchedulers.initForTests()
        val synchronizedItems = FilledSynchronizedItems(lastSynchronizedDateTime = LocalDateTime.now(),
                                                        items = mockedItems,
                                                        totalLoyaltyCardBenefit = 2.02,
                                                        totalDiscount = 1.01)
        networkBehavior = BehaviorSubject.createDefault(NetworkInfo(isConnected = true))
        given(networkInfoStream.observeNetworkInfo()).willAnswer { networkBehavior }
        given(syncer.observeSynchronizedItems()).willAnswer { BehaviorSubject.createDefault(synchronizedItems) }
    }

    @Test
    fun should_instantiation_observe_network_status() {
        //when
        syncedShoppingCart = SyncedShoppingCart(shoppingCart,
                                                networkInfoStream,
                                                syncer,
                                                userProfile,
                                                lifecycleSyncer)
        //then
        then(networkInfoStream).should(once()).observeNetworkInfo()
    }

    @Test
    fun should_instantiation_when_network_online_trigger_lifecycle_network_is_back_event() {
        //when
        syncedShoppingCart = SyncedShoppingCart(shoppingCart,
                                                networkInfoStream,
                                                syncer,
                                                userProfile,
                                                lifecycleSyncer)
        //then
        then(lifecycleSyncer).should(once()).processLifecycleEvent(any(AppLifecycleSyncer.Event.NetworkIsBack()))
    }

    @Test
    fun should_instantiation_when_network_offline_not_trigger_a_lifecycle_event() {
        //given
        networkBehavior.onNext(NetworkInfo(false))
        //when
        syncedShoppingCart = SyncedShoppingCart(shoppingCart,
                                                networkInfoStream,
                                                syncer,
                                                userProfile,
                                                lifecycleSyncer)
        //then
        then(lifecycleSyncer).should(never()).processLifecycleEvent(any(AppLifecycleSyncer.Event.NetworkIsBack()))
    }

    @Test
    fun should_network_offline_event_not_trigger_a_lifecycle_event() {
        //given
        networkBehavior.onNext(NetworkInfo(false))
        syncedShoppingCart = SyncedShoppingCart(shoppingCart,
                                                networkInfoStream,
                                                syncer,
                                                userProfile,
                                                lifecycleSyncer)
        //when
        networkBehavior.onNext(NetworkInfo(false))
        //then
        then(lifecycleSyncer).should(never()).processLifecycleEvent(any(AppLifecycleSyncer.Event.NetworkIsBack()))
    }

    @Test
    fun should_network_online_event_trigger_a_lifecycle_event() {
        //given
        networkBehavior.onNext(NetworkInfo(false))
        syncedShoppingCart = SyncedShoppingCart(shoppingCart,
                                                networkInfoStream,
                                                syncer,
                                                userProfile,
                                                lifecycleSyncer)
        //when
        networkBehavior.onNext(NetworkInfo(true))
        //then
        then(lifecycleSyncer).should(once()).processLifecycleEvent(any(AppLifecycleSyncer.Event.NetworkIsBack()))
    }

    @Test
    fun should_instantiation_observe_synchronization() {
        //when
        syncedShoppingCart = SyncedShoppingCart(shoppingCart,
                                                networkInfoStream,
                                                syncer,
                                                userProfile,
                                                lifecycleSyncer)
        //then
        then(syncer).should(once()).observeSynchronizedItems()
    }

    @Test
    fun should_sync_items_event_set_items_into_shopping_cart() {
        //when
        syncedShoppingCart = SyncedShoppingCart(shoppingCart,
                                                networkInfoStream,
                                                syncer,
                                                userProfile,
                                                lifecycleSyncer)
        //then
        then(shoppingCart).should(once()).setItems(mockedItems, 2.02, 1.01)
    }

    @Test
    fun should_instantiation_observe_synchronized_items_and_wait_for_events() {
        //given
        given(syncer.observeSynchronizedItems()).willAnswer { Observable.empty<FilledSynchronizedItems>() }
        //when
        syncedShoppingCart = SyncedShoppingCart(shoppingCart,
                                                networkInfoStream,
                                                syncer,
                                                userProfile,
                                                lifecycleSyncer)
        //then
        then(shoppingCart).should(never()).setItems(any(), any(), any())
    }

    @Test
    fun should_clear_cart_if_user_signed() {
        //given
        given(syncer.clearShoppingCart("accountId")).willAnswer { Completable.complete() }
        given(userProfile.containsAccount()).willReturn(true)
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("accessToken", "accountId"))
        syncedShoppingCart = SyncedShoppingCart(shoppingCart,
                                                networkInfoStream,
                                                syncer,
                                                userProfile,
                                                lifecycleSyncer)
        //when
        syncedShoppingCart.onClear()
        //then
        then(syncer).should(once()).clearShoppingCart("accountId")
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
        then(syncer).should(never()).clearShoppingCart("accountId")
    }

}