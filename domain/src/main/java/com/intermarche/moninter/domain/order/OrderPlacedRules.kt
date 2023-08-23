package com.intermarche.moninter.domain.order

import org.threeten.bp.ZonedDateTime

val OrderPlaced.pickupDateTime: ZonedDateTime?
    get() = this.pickupTimeSlot?.start

val OrderPlaced.isActive: Boolean
    get() = when (status) {
        OrderPlaced.Status.CANCELED,
        OrderPlaced.Status.DENIED,
        OrderPlaced.Status.DELIVERED,
        -> false
        else -> true
    }
