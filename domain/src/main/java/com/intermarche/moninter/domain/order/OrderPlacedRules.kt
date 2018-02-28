package com.intermarche.moninter.domain.order

import org.threeten.bp.ZonedDateTime

fun Collection<OrderPlaced>.nearestPickupTimeOrder(): OrderPlaced? {
    if (isEmpty()) return null
    val ordersDistinct: List<OrderPlaced> = fold(mutableListOf()) { acc, order ->
        acc.apply {
            find { it.pickupDateTime.isEqual(order.pickupDateTime) }?.let { accValue ->
                if (accValue.creationDateTime.isBefore(order.creationDateTime)) set(indexOf(accValue), order) //Keep the most recent created order
            } ?: add(order)
        }
    }
    return ordersDistinct.reduce { acc, order ->
        if (acc.pickupDateTime.isBefore(order.pickupDateTime)) acc else order //Keep the nearest pickup time order
    }
}

val OrderPlaced.pickupDateTime: ZonedDateTime
    get() = this.pickupTimeSlot.start

/**
 * Temporary rule, until store details/address are added in the ws response
 */
val OrderPlaced.storeLabel: String
    get() = "Intermarché $storeName"