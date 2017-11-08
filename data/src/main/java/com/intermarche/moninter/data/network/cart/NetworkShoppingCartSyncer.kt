package com.intermarche.moninter.data.network.cart

import com.intermarche.moninter.domain.BusEvent
import com.intermarche.moninter.domain.BusEvent.SigninEvent
import com.intermarche.moninter.domain.BusEvent.SignoutEvent
import com.intermarche.moninter.domain.BusEvent.StartupEvent
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository.Event
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.jakewharton.rxrelay2.PublishRelay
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

    private val startupEvent: BusEvent = StartupEvent()

    private val triggerSyncRelay = PublishRelay.create<Any>()

    private val synchronizedItemsSubject = BehaviorSubject.createDefault<SynchronizedItems>(SynchronizedItems.Empty)

    private val synchronizedItems: Observable<Collection<Item>> = Observables
            .combineLatest(
                    triggerSyncRelay.startWith(startupEvent),
                    synchronizedItemsSubject.startWith(SynchronizedItems.Empty),
                    eventRepository.observePendingEvents())
            .observeOn(ItmSchedulers.io())
            .distinctUntilChanged { (oldLifecycleEvent, oldItems, oldEvents), (newLifecycleEvent, newItems, newEvents) ->
                (oldItems == newItems && newEvents.isEmpty() || oldEvents.isEmpty() && newEvents.isEmpty())
                        && (oldLifecycleEvent == newLifecycleEvent || newLifecycleEvent == startupEvent)
            }
            .concatMap { (lifecycleEvent, items, events) -> synchronize(items, events, lifecycleEvent) }
            .replay(1)
            .refCount()

    override fun observeSynchronizedItems(): Observable<Collection<Item>> = synchronizedItems

    override fun newEvent(event: Event) {
        executor.execute { eventRepository.newEvent(event) }
    }

    override fun newLifecycleEvent(event: Any) {
        triggerSyncRelay.accept(event)
    }

    private fun synchronize(items: SynchronizedItems,
                            events: Collection<Event>,
                            lifecycleEvent: Any): Observable<Collection<Item>> {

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
                    when (lifecycleEvent) {
                        is SignoutEvent -> {
                            eventRepository.deleteEvents(events)
                            triggerSyncRelay.accept(startupEvent)
                        }
                        is SigninEvent -> {
                            triggerSyncRelay.accept(startupEvent)
                        }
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

}

class MemoryShoppingCartEventRepository : ShoppingCartEventRepository {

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


