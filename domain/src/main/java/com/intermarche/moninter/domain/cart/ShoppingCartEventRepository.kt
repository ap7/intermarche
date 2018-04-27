package com.intermarche.moninter.domain.cart

import io.reactivex.Observable
import org.threeten.bp.LocalDateTime

interface ShoppingCartEventRepository {

    fun newEvent(event: Event)

    fun newEvents(events: List<Event>)

    fun observePendingEvents(): Observable<List<Event>>

    fun deleteEvents(events: Collection<Event>)

    fun deleteEvents()

    data class Event(val productId: String,
                     val productPrivateData: String?,
                     val quantityDiff: Int,
                     val needsValorization: Boolean,
                     val date: LocalDateTime = LocalDateTime.now())
}
