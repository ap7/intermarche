package com.intermarche.moninter.core

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.order.ORDER_STATUS
import com.intermarche.moninter.domain.order.ORDER_STATUS.CANCELED
import com.intermarche.moninter.domain.order.ORDER_STATUS.CLOSED
import com.intermarche.moninter.domain.order.ORDER_STATUS.CREATION_IN_PROGRESS
import com.intermarche.moninter.domain.order.ORDER_STATUS.DELIVERED
import com.intermarche.moninter.domain.order.ORDER_STATUS.DELIVERY_IN_PROGRESS
import com.intermarche.moninter.domain.order.ORDER_STATUS.INCIDENT_OPEN
import com.intermarche.moninter.domain.order.ORDER_STATUS.PENDING
import com.intermarche.moninter.domain.order.ORDER_STATUS.PREPARATION_IN_PROGRESS
import com.intermarche.moninter.domain.order.ORDER_STATUS.PREPARED
import com.intermarche.moninter.domain.order.ORDER_STATUS.REFUNDED
import com.intermarche.moninter.domain.order.ORDER_STATUS.REFUSED
import com.intermarche.moninter.domain.order.ORDER_STATUS.UNKNOWN
import com.intermarche.moninter.domain.order.ORDER_STATUS.VALIDATED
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
    OrderPlaced.Status.CONFIRMED -> R.color.order_status_pending
    OrderPlaced.Status.IN_PREPARATION -> R.color.order_status_pending
    OrderPlaced.Status.IN_DELIVERY -> R.color.order_status_pending
    OrderPlaced.Status.READY -> R.color.order_status_confirmed
    OrderPlaced.Status.DELIVERED -> R.color.order_status_confirmed
    OrderPlaced.Status.DENIED -> R.color.order_status_canceled
    OrderPlaced.Status.CANCELED -> R.color.order_status_canceled
    OrderPlaced.Status.CONTACT_STORE -> R.color.order_status_contact_store
}

fun ORDER_STATUS.toStatusLabel() = when (this) {
    CREATION_IN_PROGRESS -> R.string.order_status_pending_2
    PENDING -> R.string.order_status_pending_2
    VALIDATED -> R.string.order_status_validated_2
    PREPARATION_IN_PROGRESS -> R.string.order_status_preparation_in_progress
    PREPARED -> R.string.order_status_prepared
    DELIVERY_IN_PROGRESS -> R.string.order_status_delivery_in_progress
    DELIVERED -> R.string.order_status_delivered
    REFUSED -> R.string.order_status_refused
    CANCELED -> R.string.order_status_canceled
    CLOSED -> R.string.order_status_closed
    REFUNDED -> R.string.order_status_refunded
    INCIDENT_OPEN -> R.string.order_status_incident_open
    UNKNOWN -> R.string.empty
}