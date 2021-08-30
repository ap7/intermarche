package com.intermarche.moninter.core

import android.graphics.drawable.Drawable
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.order.ORDER_STATUS
import com.intermarche.moninter.domain.order.ORDER_STATUS.ABORTED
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
import com.intermarche.moninter.domain.order.OrderPlaced.Status
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.RemoteOrderStatusConfig
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.getRemoteItmOrderColor
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.getRemoteItmOrderLabel
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.getRemoteMkpOrderLabel
import com.intermarche.moninter.system.AndroidResources


fun OrderPlaced.toStatusLabel(androidResources: AndroidResources, remoteOrderStatusConfig: RemoteOrderStatusConfig?) = when (status) {
    Status.PENDING_VALIDATION -> remoteOrderStatusConfig?.getRemoteItmOrderLabel(Status.PENDING_VALIDATION) ?: androidResources.getString(R.string.order_status_pending_validation)
    Status.CONFIRMED -> remoteOrderStatusConfig?.getRemoteItmOrderLabel(Status.CONFIRMED) ?: androidResources.getString(R.string.order_status_confirmed)
    Status.IN_PREPARATION -> remoteOrderStatusConfig?.getRemoteItmOrderLabel(Status.IN_PREPARATION) ?: androidResources.getString(R.string.order_status_in_preparation)
    Status.READY -> remoteOrderStatusConfig?.getRemoteItmOrderLabel(Status.READY) ?: androidResources.getString(R.string.order_status_ready)
    Status.IN_DELIVERY -> remoteOrderStatusConfig?.getRemoteItmOrderLabel(Status.IN_DELIVERY) ?: androidResources.getString(R.string.order_status_in_delivery)
    Status.DELIVERED -> remoteOrderStatusConfig?.getRemoteItmOrderLabel(Status.DELIVERED) ?: androidResources.getString(R.string.order_status_delivered)
    Status.DENIED -> remoteOrderStatusConfig?.getRemoteItmOrderLabel(Status.DENIED) ?: androidResources.getString(R.string.order_status_denied)
    Status.CANCELED -> remoteOrderStatusConfig?.getRemoteItmOrderLabel(Status.CANCELED) ?: androidResources.getString(R.string.order_status_canceled)
    Status.CONTACT_STORE -> remoteOrderStatusConfig?.getRemoteItmOrderLabel(Status.CONTACT_STORE) ?: androidResources.getString(R.string.order_status_contact_store)
}

fun OrderPlaced.toStatusColorRes(androidResources: AndroidResources, remoteOrderStatusConfig: RemoteOrderStatusConfig?) = when (status) {
    Status.PENDING_VALIDATION -> remoteOrderStatusConfig?.getRemoteItmOrderColor(Status.PENDING_VALIDATION) ?: androidResources.getColor(R.color.order_status_pending)
    Status.CONFIRMED -> remoteOrderStatusConfig?.getRemoteItmOrderColor(Status.CONFIRMED) ?: androidResources.getColor(R.color.order_status_pending)
    Status.IN_PREPARATION -> remoteOrderStatusConfig?.getRemoteItmOrderColor(Status.IN_PREPARATION) ?: androidResources.getColor(R.color.order_status_pending)
    Status.IN_DELIVERY -> remoteOrderStatusConfig?.getRemoteItmOrderColor(Status.IN_DELIVERY) ?: androidResources.getColor(R.color.order_status_pending)
    Status.READY -> remoteOrderStatusConfig?.getRemoteItmOrderColor(Status.READY) ?: androidResources.getColor(R.color.order_status_confirmed)
    Status.DELIVERED -> remoteOrderStatusConfig?.getRemoteItmOrderColor(Status.DELIVERED) ?: androidResources.getColor(R.color.order_status_confirmed)
    Status.DENIED -> remoteOrderStatusConfig?.getRemoteItmOrderColor(Status.DENIED) ?: androidResources.getColor(R.color.order_status_canceled)
    Status.CANCELED -> remoteOrderStatusConfig?.getRemoteItmOrderColor(Status.CANCELED) ?: androidResources.getColor(R.color.order_status_canceled)
    Status.CONTACT_STORE -> remoteOrderStatusConfig?.getRemoteItmOrderColor(Status.CONTACT_STORE) ?: androidResources.getColor(R.color.order_status_contact_store)
}

fun ORDER_STATUS.toStatusLabel(remoteOrderStatusConfig: RemoteOrderStatusConfig?, resources: AndroidResources) : String = when (this) {
    CREATION_IN_PROGRESS -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(CREATION_IN_PROGRESS) ?: resources.getString(R.string.order_status_pending_2)
    PENDING -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(PENDING) ?: resources.getString(R.string.order_status_pending_2)
    VALIDATED -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(VALIDATED) ?: resources.getString(R.string.order_status_validated_2)
    PREPARATION_IN_PROGRESS -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(PREPARATION_IN_PROGRESS) ?: resources.getString(R.string.order_status_preparation_in_progress)
    PREPARED -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(PREPARED) ?: resources.getString(R.string.order_status_prepared)
    DELIVERY_IN_PROGRESS -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(DELIVERY_IN_PROGRESS) ?: resources.getString(R.string.order_status_delivery_in_progress)
    DELIVERED -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(DELIVERED) ?: resources.getString(R.string.order_status_delivered)
    REFUSED -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(REFUSED) ?: resources.getString(R.string.order_status_refused)
    CANCELED -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(CANCELED) ?: resources.getString(R.string.order_status_canceled)
    CLOSED -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(CLOSED) ?: resources.getString(R.string.order_status_closed)
    REFUNDED -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(REFUNDED) ?: resources.getString(R.string.order_status_refunded)
    INCIDENT_OPEN -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(INCIDENT_OPEN) ?: resources.getString(R.string.order_status_incident_open)
    UNKNOWN -> resources.getString(R.string.empty)
    ABORTED -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(ABORTED) ?: resources.getString(R.string.order_status_refused)
}

fun ORDER_STATUS.shouldShowDateIndicative() : Boolean = when (this) {
    CREATION_IN_PROGRESS -> false
    PENDING  -> false
    VALIDATED -> true
    PREPARATION_IN_PROGRESS -> true
    PREPARED -> true
    DELIVERY_IN_PROGRESS -> true
    DELIVERED -> false
    REFUSED -> false
    CANCELED -> false
    CLOSED -> false
    REFUNDED -> false
    INCIDENT_OPEN -> false
    UNKNOWN -> false
    ABORTED -> false
}

fun ORDER_STATUS.extraWording(resources: AndroidResources): String {
    return when (this) {
        CREATION_IN_PROGRESS -> resources.getString(R.string.order_cretion_in_progress_info)
        ABORTED -> resources.getString(R.string.order_aborted_info)
        else -> ""
    }
}


