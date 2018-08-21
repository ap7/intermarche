package com.intermarche.moninter.data.local.cart

import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository.Event
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.PublishSubject

class ReactivePersistedShoppingCartEventRepository(private val dao: ShoppingCartEventDao) : ShoppingCartEventRepository {

    private val eventsStream = PublishSubject.create<List<Event>>()

    override fun deleteEvents() {
        eventsStream.onNext(dao.deleteAllAndGet().map { it.toEvent() })
    }

    override fun deleteEvents(events: Collection<Event>) {
        eventsStream.onNext(dao.deleteAndGet(events.map { it.toEventEntity() }).map { it.toEvent() })
    }

    override fun newEvent(event: Event) {
        eventsStream.onNext(dao.insertAndGet(event.toEventEntity()).map { it.toEvent() })
    }

    override fun newEvents(events: List<Event>) {
        eventsStream.onNext(dao.insertAllAndGet(events.map { it.toEventEntity() }).map { it.toEvent() })
    }

    override fun observePendingEvents(): Observable<List<Event>> {
        return eventsStream.startWith(Single.create<List<Event>> {
            if (!it.isDisposed) it.onSuccess(dao.getEvents().map { it.toEvent() })
        }.toObservable().subscribeOn(ItmSchedulers.io()))
        //Rollback after bug detected in cart sync : https://tools.publicis.sapient.com/jira/browse/ITMRED-10577
        /*.debounce(1000, TimeUnit.MILLISECONDS)*/

    }
}
