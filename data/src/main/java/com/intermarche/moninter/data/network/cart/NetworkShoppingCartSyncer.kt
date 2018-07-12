package com.intermarche.moninter.data.network.cart

import android.support.annotation.VisibleForTesting
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer.Event.IdleEvent
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository.Event
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer.ShoppingCartEvent
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer.SynchronizedItems
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.rxkotlin.Observables
import io.reactivex.subjects.BehaviorSubject
import io.reactivex.subjects.PublishSubject
import java.util.concurrent.Executor

class NetworkShoppingCartSyncer(private val shoppingCartApi: ShoppingCartApi,
                                private val eventRepository: ShoppingCartEventRepository,
                                private val executor: Executor) : ShoppingCartSyncer, AppLifecycleSyncer {

    private val triggerSyncSubject = BehaviorSubject.create<AppLifecycleSyncer.Event>()
    private val triggeredSyncCompletionSubject = BehaviorSubject.create<AppLifecycleSyncer.Event>()

    @VisibleForTesting
    val synchronizedItemsSubject = BehaviorSubject.createDefault<SynchronizedItems>(SynchronizedItems.Empty)

    private val synchronizedItems: Observable<SynchronizedItems.FilledSynchronizedItems> = Observables
            .combineLatest(triggerSyncSubject.startWith(IdleEvent),
                           eventRepository.observePendingEvents())
            .observeOn(ItmSchedulers.io())
            .distinctUntilChanged { (_, _), (newTrigger, newEvents) ->
                //deleteEvents triggers an eventRepository event, so we need to filter those "polluting" elements
                isSame(newTrigger, newEvents)
            }
            .concatMap { (triggerEvent, items) -> synchronize(items, triggerEvent) }

    private val lastSynchronizedItems: Observable<SynchronizedItems.FilledSynchronizedItems> = synchronizedItems.replay(1).refCount()

    /**
     * Decides whether new element should trigger sync or not
     */
    private fun isSame(newTriggerEvent: AppLifecycleSyncer.Event,
                       newEvents: List<Event>): Boolean {
        return newEvents.isEmpty() && newTriggerEvent == IdleEvent
    }

    override fun observeSynchronizedItems(): Observable<SynchronizedItems.FilledSynchronizedItems> = lastSynchronizedItems

    private fun synchronize(events: Collection<Event>,
                            triggerSyncEvent: AppLifecycleSyncer.Event): Observable<SynchronizedItems.FilledSynchronizedItems> {

        if (triggerSyncEvent != IdleEvent) {
            //Reset trigger Event to Idle, at this point it is considered already consumed
            triggerSyncSubject.onNext(IdleEvent)
        }

        val valorize = false // (events.needsValorization || triggerSyncEvent is AppLifecycleSyncer.Event.ShoppingCartOpening)
        val items = synchronizedItemsSubject.value
        return shoppingCartApi.synchronize(ShoppingCartSynchronizeRequestJson(items.toJson(),
                                                                              events.map { it.toJson() },
                                                                              valorize = valorize))
                .map { response -> response.toSynchronizedItems() }
                .doOnSuccess {
                    eventRepository.deleteEvents(events)
                    synchronizedItemsSubject.onNext(it)
                }
                .doFinally {
                    notifySyncCompletionObservers(triggerSyncEvent)
                    if (triggerSyncEvent is AppLifecycleSyncer.Event.SignOut) resetLocalData()
                }
                .toObservable()
                .onErrorResumeNext(Observable.empty())
    }

    /**
     * Notify the observers that a trigger sync event has completed with a Done signal
     */
    private fun notifySyncCompletionObservers(triggerSyncEvent: AppLifecycleSyncer.Event) {
        if (triggerSyncEvent != IdleEvent) {
            triggerSyncEvent.consumeEvent()
            triggeredSyncCompletionSubject.onNext(triggerSyncEvent)
        }
    }

    private fun resetLocalData() {
        synchronizedItemsSubject.onNext(SynchronizedItems.Empty)
        flush()
    }

    private fun flush() {
        executor.execute { eventRepository.deleteEvents() }
    }

    override fun clearShoppingCart(accountId: String): Completable {
        return shoppingCartApi.clear(accountId)
    }

    override fun processLifecycleEvent(event: AppLifecycleSyncer.Event) {
        triggerSyncSubject.onNext(event)
    }

    override fun observeLifecycleEventResult(): Observable<AppLifecycleSyncer.Event> {
        return triggeredSyncCompletionSubject
    }

    override fun newShoppingCartEvent(event: ShoppingCartEvent) {
        executor.execute { eventRepository.newEvent(event.shoppingCartEvent) }
    }

    override fun newShoppingCartEvents(events: List<ShoppingCartEvent>) {
        executor.execute { eventRepository.newEvents(events.map { it.shoppingCartEvent }) }
    }
}

class MemoryShoppingCartEventRepository : ShoppingCartEventRepository {

    override fun deleteEvents() {
        this.events.clear()
    }

    private val events = arrayListOf<ShoppingCartEventRepository.Event>()
    private val eventsSubject = PublishSubject.create<List<Event>>()

    private val eventsObservable: Observable<List<Event>> = eventsSubject.startWith(events)

    override fun newEvent(event: Event) {
        events.add(event)
        eventsSubject.onNext(events)
    }

    override fun newEvents(events: List<Event>) {
        this.events.addAll(events)
        eventsSubject.onNext(this.events)
    }

    override fun observePendingEvents(): Observable<List<Event>> {
        return eventsObservable
    }

    override fun deleteEvents(events: Collection<Event>) {
        if (this.events.isEmpty()) return
        val remainingEvents = this.events.subtract(events)
        this.events.clear()
        this.events.addAll(remainingEvents)
        eventsSubject.onNext(this.events)
    }

}

private val Collection<Event>.needsValorization: Boolean
    get() = any { it.needsValorization }


