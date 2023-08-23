package com.intermarche.moninter.core

import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrderPlaced.Status
import com.intermarche.moninter.domain.order.OrderStatus
import com.intermarche.moninter.domain.order.OrderStatus.ABORTED
import com.intermarche.moninter.domain.order.OrderStatus.CANCELED
import com.intermarche.moninter.domain.order.OrderStatus.CLOSED
import com.intermarche.moninter.domain.order.OrderStatus.CONTACT_STORE
import com.intermarche.moninter.domain.order.OrderStatus.CREATION_IN_PROGRESS
import com.intermarche.moninter.domain.order.OrderStatus.DELIVERED
import com.intermarche.moninter.domain.order.OrderStatus.DELIVERY_IN_PROGRESS
import com.intermarche.moninter.domain.order.OrderStatus.INCIDENT_OPEN
import com.intermarche.moninter.domain.order.OrderStatus.PENDING
import com.intermarche.moninter.domain.order.OrderStatus.PENDING_DEBIT
import com.intermarche.moninter.domain.order.OrderStatus.PENDING_DEBIT_PAYMENT
import com.intermarche.moninter.domain.order.OrderStatus.PREPARATION_IN_PROGRESS
import com.intermarche.moninter.domain.order.OrderStatus.PREPARED
import com.intermarche.moninter.domain.order.OrderStatus.REFUNDED
import com.intermarche.moninter.domain.order.OrderStatus.REFUSED
import com.intermarche.moninter.domain.order.OrderStatus.UNKNOWN
import com.intermarche.moninter.domain.order.OrderStatus.VALIDATED
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.RemoteOrderStatusConfig
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.getRemoteItmOrderColor
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.getRemoteItmOrderLabel
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.getRemoteMkpOrderLabel
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.outline
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.positiveColor
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.primary
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.warningColor
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime

fun OrderPlaced.toStatusLabel(remoteOrderStatusConfig: RemoteOrderStatusConfig?) = when (status) {
    Status.PENDING_VALIDATION -> remoteOrderStatusConfig?.getRemoteItmOrderLabel(
        Status.PENDING_VALIDATION,
    )
        ?: getStringI18N(string.order_status_pending_validation)
    Status.CONFIRMED -> remoteOrderStatusConfig?.getRemoteItmOrderLabel(Status.CONFIRMED)
        ?: getStringI18N(string.order_status_confirmed)
    Status.IN_PREPARATION -> remoteOrderStatusConfig?.getRemoteItmOrderLabel(Status.IN_PREPARATION)
        ?: getStringI18N(string.order_status_in_preparation)
    Status.READY -> remoteOrderStatusConfig?.getRemoteItmOrderLabel(Status.READY) ?: getStringI18N(
        string.order_status_ready,
    )
    Status.IN_DELIVERY -> remoteOrderStatusConfig?.getRemoteItmOrderLabel(Status.IN_DELIVERY)
        ?: getStringI18N(string.order_status_in_delivery)
    Status.DELIVERED -> remoteOrderStatusConfig?.getRemoteItmOrderLabel(Status.DELIVERED)
        ?: getStringI18N(string.order_status_delivered)
    Status.DENIED -> remoteOrderStatusConfig?.getRemoteItmOrderLabel(Status.DENIED)
        ?: getStringI18N(string.order_status_denied)
    Status.CANCELED -> remoteOrderStatusConfig?.getRemoteItmOrderLabel(Status.CANCELED)
        ?: getStringI18N(string.order_status_canceled)
    Status.CONTACT_STORE -> remoteOrderStatusConfig?.getRemoteItmOrderLabel(Status.CONTACT_STORE)
        ?: getStringI18N(string.order_status_contact_store)
}

fun OrderPlaced.toStatusColorRes(
    androidResources: AndroidResources,
    remoteOrderStatusConfig: RemoteOrderStatusConfig?,
) = when (status) {
    Status.PENDING_VALIDATION -> remoteOrderStatusConfig?.getRemoteItmOrderColor(
        Status.PENDING_VALIDATION,
    )
        ?: androidResources.getColor(R.color.warning_color)
    Status.CONFIRMED -> remoteOrderStatusConfig?.getRemoteItmOrderColor(Status.CONFIRMED)
        ?: androidResources.getColor(R.color.warning_color)
    Status.IN_PREPARATION -> remoteOrderStatusConfig?.getRemoteItmOrderColor(Status.IN_PREPARATION)
        ?: androidResources.getColor(R.color.warning_color)
    Status.IN_DELIVERY -> remoteOrderStatusConfig?.getRemoteItmOrderColor(Status.IN_DELIVERY)
        ?: androidResources.getColor(R.color.warning_color)
    Status.READY -> remoteOrderStatusConfig?.getRemoteItmOrderColor(Status.READY)
        ?: androidResources.getColor(R.color.positive_color)
    Status.DELIVERED -> remoteOrderStatusConfig?.getRemoteItmOrderColor(Status.DELIVERED)
        ?: androidResources.getColor(R.color.positive_color)
    Status.DENIED -> remoteOrderStatusConfig?.getRemoteItmOrderColor(Status.DENIED)
        ?: androidResources.getColor(R.color.grey400)
    Status.CANCELED -> remoteOrderStatusConfig?.getRemoteItmOrderColor(Status.CANCELED)
        ?: androidResources.getColor(R.color.grey400)
    Status.CONTACT_STORE -> remoteOrderStatusConfig?.getRemoteItmOrderColor(Status.CONTACT_STORE)
        ?: androidResources.getColor(R.color.primary)
}

fun OrderStatus.toStatusLabel(
    remoteOrderStatusConfig: RemoteOrderStatusConfig?,
    resources: AndroidResources,
): String = when (this) {
    CREATION_IN_PROGRESS -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(CREATION_IN_PROGRESS)
        ?: resources.getString(
            string.order_status_pending_2,
        )
    PENDING -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(PENDING) ?: resources.getString(
        string.order_status_pending_2,
    )
    PENDING_DEBIT -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(PENDING_DEBIT)
        ?: resources.getString(
            string.order_status_pending_2,
        )
    PENDING_DEBIT_PAYMENT -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(PENDING_DEBIT_PAYMENT)
        ?: resources.getString(
            string.order_status_pending_2,
        )
    VALIDATED -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(VALIDATED) ?: resources.getString(
        string.order_status_validated_2,
    )
    PREPARATION_IN_PROGRESS -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(
        PREPARATION_IN_PROGRESS,
    ) ?: resources.getString(
        string.order_status_preparation_in_progress,
    )
    PREPARED -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(PREPARED) ?: resources.getString(
        string.order_status_prepared,
    )
    DELIVERY_IN_PROGRESS -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(DELIVERY_IN_PROGRESS)
        ?: resources.getString(
            string.order_status_delivery_in_progress,
        )
    DELIVERED -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(DELIVERED) ?: resources.getString(
        string.order_status_delivered,
    )
    REFUSED -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(REFUSED) ?: resources.getString(
        string.order_status_refused,
    )
    CANCELED -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(CANCELED) ?: resources.getString(
        string.order_status_canceled,
    )
    CLOSED -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(CLOSED)
        ?: resources.getString(string.order_status_closed)
    REFUNDED -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(REFUNDED) ?: resources.getString(
        string.order_status_refunded,
    )
    INCIDENT_OPEN -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(INCIDENT_OPEN)
        ?: resources.getString(
            string.order_status_incident_open,
        )
    UNKNOWN -> resources.getString(string.empty)
    ABORTED -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(ABORTED) ?: resources.getString(
        string.order_status_refused,
    )
    CONTACT_STORE -> remoteOrderStatusConfig?.getRemoteMkpOrderLabel(CONTACT_STORE)
        ?: resources.getString(
            string.order_mkp_status_contact_store,
        )
}

fun OrderStatus.shouldShowDateIndicative(): Boolean = when (this) {
    VALIDATED, PREPARATION_IN_PROGRESS, PREPARED, DELIVERY_IN_PROGRESS -> true
    else -> false
}

fun OrderStatus.extraWording(resources: AndroidResources): String {
    return when (this) {
        CREATION_IN_PROGRESS -> resources.getString(R.string.order_cretion_in_progress_info)
        ABORTED -> resources.getString(R.string.order_aborted_info)
        else -> ""
    }
}

fun OrderStatus.toStatusLabel(): Int = when (this) {
    CREATION_IN_PROGRESS, PENDING,
    PENDING_DEBIT, PENDING_DEBIT_PAYMENT,
    -> string.order_status_pending_2
    PREPARATION_IN_PROGRESS, PREPARED -> string.order_status_prepared
    REFUSED, UNKNOWN, ABORTED -> string.order_status_refused
    VALIDATED -> string.order_status_validated_2
    DELIVERY_IN_PROGRESS -> string.order_status_delivery_in_progress
    DELIVERED -> string.order_status_delivered
    CANCELED -> string.order_status_canceled
    CLOSED -> string.order_status_closed
    REFUNDED -> string.order_status_refunded
    INCIDENT_OPEN -> string.order_status_incident_open
    CONTACT_STORE -> string.order_mkp_status_contact_store
}

fun OrderPlaced.toStatusColorRes() = when (status) {
    Status.PENDING_VALIDATION, Status.CONFIRMED,
    Status.IN_PREPARATION, Status.IN_DELIVERY,
    -> warningColor
    Status.READY, Status.DELIVERED -> positiveColor
    Status.DENIED, Status.CANCELED -> outline
    Status.CONTACT_STORE -> primary
}

fun OrderPlaced.showOnHomePage(
    showDelayOnDays: Int,
    currentDate: LocalDate = LocalDate.now(),
): Boolean = when (status) {
    Status.PENDING_VALIDATION,
    Status.CONFIRMED,
    Status.IN_PREPARATION,
    Status.READY,
    Status.IN_DELIVERY,
    -> true
    Status.DELIVERED -> deliveryDateTime?.let {
        isCurrentDateInRange(
            numberOfDays = showDelayOnDays, dateOfReference = it, currentDate = currentDate,
        )
    } ?: true
    Status.DENIED -> cancellationDateTime?.let {
        isCurrentDateInRange(
            numberOfDays = showDelayOnDays, dateOfReference = it, currentDate = currentDate,
        )
    } ?: true
    Status.CANCELED, Status.CONTACT_STORE -> isCurrentDateInRange(
        numberOfDays = showDelayOnDays,
        dateOfReference = cancellationDateTime ?: creationDateTime,
        currentDate = currentDate,
    )
}

private fun isCurrentDateInRange(
    numberOfDays: Int,
    dateOfReference: ZonedDateTime,
    currentDate: LocalDate,
): Boolean {
    val referenceDate = dateOfReference.toLocalDate()
    val showingDeadline = referenceDate.plusDays(numberOfDays.toLong())
    return !currentDate.isAfter(showingDeadline)
}
