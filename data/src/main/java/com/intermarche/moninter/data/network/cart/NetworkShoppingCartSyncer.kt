package com.intermarche.moninter.data.network.cart

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository.Event
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer.SyncerEvent
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer.SyncerEvent.ShoppingCartEvent
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer.SyncerEvent.TriggerSyncEvent
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Observable
import io.reactivex.rxkotlin.Observables
import io.reactivex.subjects.BehaviorSubject
import io.reactivex.subjects.PublishSubject
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZonedDateTime
import java.util.concurrent.Executor

class NetworkShoppingCartSyncer(private val shoppingCartApi: ShoppingCartApi,
                                private val eventRepository: ShoppingCartEventRepository,
                                private val executor: Executor) : ShoppingCartSyncer {

    private val triggerSyncSubject = PublishSubject.create<Any>()

    private val synchronizedItemsSubject = BehaviorSubject.createDefault<SynchronizedItems>(SynchronizedItems.Empty)

    private val synchronizedItems: Observable<Collection<Item>> = Observables
            .combineLatest(
                    triggerSyncSubject.startWith(IdleEvent),
                    synchronizedItemsSubject.startWith(SynchronizedItems.Empty),
                    eventRepository.observePendingEvents())
            .observeOn(ItmSchedulers.io())
            .distinctUntilChanged { (oldTriggerEvent, oldItems, oldEvents), (newTriggerEvent, newItems, newEvents) ->
                (oldItems == newItems && newEvents.isEmpty() || oldEvents.isEmpty() && newEvents.isEmpty())
                        && (oldTriggerEvent == newTriggerEvent || newTriggerEvent is IdleEvent)
            }
            .concatMap { (triggerEvent, items, events) -> synchronize(items, events, triggerEvent) }

    private val lastSynchronizedItems: Observable<Collection<Item>> = synchronizedItems.replay(1).refCount()

    internal fun flush() {
        eventRepository.deleteEvents()
    }

    override fun observeSynchronizedItems(): Observable<Collection<Item>> = synchronizedItems
    override fun observeLastSynchronizedItems(): Observable<Collection<Item>> = lastSynchronizedItems

    override fun newEvent(event: SyncerEvent) {
        when (event) {
            is TriggerSyncEvent -> triggerSyncSubject.onNext(event)
            is ShoppingCartEvent -> executor.execute { eventRepository.newEvent(event.shoppingCartEvent) }
        }
    }

    private fun synchronize(items: SynchronizedItems,
                            events: Collection<Event>,
                            triggerSyncEvent: Any): Observable<Collection<Item>> {

        return shoppingCartApi.synchronize(ShoppingCartSynchronizeRequest(items.toJson(), events.map { it.toJson() }))
                .map { response ->
                    SynchronizedItems.FilledSynchronizedItems(
                            ZonedDateTime.parse(response.lastSynchronizedDate).toLocalDateTime(),
                            response.products.map { Item.create(it.toProduct(), it.quantity) }
                    )
                }
                .doOnSuccess {
                    eventRepository.deleteEvents(events)
                    synchronizedItemsSubject.onNext(it)
                }
                .doFinally {
                    if (triggerSyncEvent is TriggerSyncEvent) {
                        triggerSyncSubject.onNext(IdleEvent)
                    }
                }
                .map { it.items }
                .toObservable()
                .onErrorResumeNext(Observable.empty())
    }

    sealed class SynchronizedItems {
        object Empty : SynchronizedItems()

        data class FilledSynchronizedItems(
                val lastSynchronizedDateTime: LocalDateTime,
                val items: Collection<ShoppingCart.Item>) : SynchronizedItems()
    }

    private object IdleEvent
}

class MemoryShoppingCartEventRepository : ShoppingCartEventRepository {

    override fun deleteEvents() {
        this.events.clear()
    }

    private val events = arrayListOf<Event>()
    private val eventsSubject = PublishSubject.create<List<Event>>()

    private val eventsObservable: Observable<List<Event>> = eventsSubject.startWith(events)

    override fun newEvent(event: Event) {
        events.add(event)
        eventsSubject.onNext(events)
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


