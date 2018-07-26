package com.intermarche.moninter.domain.cart

import io.reactivex.Observable
import org.threeten.bp.LocalDateTime

interface ShoppingCartEventRepository {

    fun newEvent(event: Event)

    fun newEvents(events: List<Event>)

    fun observePendingEvents(): Observable<List<Event>>

    fun deleteEvents(events: Collection<Event>)

    fun deleteEvents()

    /*data class Event(val productId: String,
                     val productPrivateData: String?,
                     val quantityDiff: Int,
                     val needsValorization: Boolean,
                     val date: LocalDateTime = LocalDateTime.now())*/

    sealed class Event(open val productId: String,
                       open val productPrivateData: String?,
                       open val needsValorization: Boolean,
                       open val acceptsSubstitution: Boolean,
                       open val date: LocalDateTime = LocalDateTime.now()) {

        data class CartEvent(override val productId: String,
                             override val productPrivateData: String?,
                             val quantityDiff: Int,
                             override val needsValorization: Boolean,
                             override val acceptsSubstitution: Boolean,
                             override val date: LocalDateTime = LocalDateTime.now()) : Event(productId,
                                                                                             productPrivateData,
                                                                                             needsValorization,
                                                                                             acceptsSubstitution,
                                                                                             date)

        data class SubstitutionEvent(override val productId: String,
                                     override val productPrivateData: String?,
                                     override val needsValorization: Boolean,
                                     override val acceptsSubstitution: Boolean,
                                     override val date: LocalDateTime = LocalDateTime.now()) : Event(productId,
                                                                                                     productPrivateData,
                                                                                                     needsValorization,
                                                                                                     acceptsSubstitution,
                                                                                                     date)

        /*
            data class CartSubstitutionEvent(val acceptsSubstitution: Boolean,
                                             override val needsValorization: Boolean = false,
                                             val date: LocalDateTime = LocalDateTime.now()) : Event(needsValorization)
    */
    }
}
