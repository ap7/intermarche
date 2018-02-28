package com.intermarche.moninter.core

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.system.AndroidResources


fun OrderPlaced.toStatusLabel(androidResources: AndroidResources) = when (status) {
    OrderPlaced.Status.PENDING_VALIDATION -> androidResources.getString(R.string.order_status_pending_validation)
    OrderPlaced.Status.CONFIRMED -> androidResources.getString(R.string.order_status_confirmed)
    OrderPlaced.Status.IN_PREPARATION -> androidResources.getString(R.string.order_status_in_preparation)
    OrderPlaced.Status.READY -> androidResources.getString(R.string.order_status_ready)
    OrderPlaced.Status.IN_DELIVERY -> androidResources.getString(R.string.order_status_in_delivery)
    OrderPlaced.Status.DELIVERED -> androidResources.getString(R.string.order_status_delivered)
    OrderPlaced.Status.DENIED -> androidResources.getString(R.string.order_status_denied)
    OrderPlaced.Status.CANCELED -> androidResources.getString(R.string.order_status_canceled)
    OrderPlaced.Status.CONTACT_STORE -> androidResources.getString(R.string.order_status_contact_store)
}

fun OrderPlaced.toStatusColorRes() = when (status) {
    OrderPlaced.Status.PENDING_VALIDATION -> R.color.order_status_pending
    OrderPlaced.Status.CONFIRMED -> R.color.order_status_confirmed
    OrderPlaced.Status.IN_PREPARATION -> R.color.order_status_confirmed
    OrderPlaced.Status.READY -> R.color.order_status_confirmed
    OrderPlaced.Status.IN_DELIVERY -> R.color.order_status_confirmed
    OrderPlaced.Status.DELIVERED -> R.color.order_status_confirmed
    OrderPlaced.Status.DENIED -> R.color.order_status_canceled
    OrderPlaced.Status.CANCELED -> R.color.order_status_canceled
    OrderPlaced.Status.CONTACT_STORE -> R.color.order_status_canceled
}