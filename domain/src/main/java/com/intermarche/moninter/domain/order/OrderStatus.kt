package com.intermarche.moninter.domain.order

import android.graphics.Color
import androidx.annotation.Keep

@Keep
enum class OrderStatus(
    val isPending: Boolean?,
    val color: Int,
    val minimumInfos: Boolean = false,
    val hasMoreDataToShow: Boolean = true,
) {
    CREATION_IN_PROGRESS(
        isPending = true,
        color = Color.parseColor("#F48A3A"),
        minimumInfos = true,
        hasMoreDataToShow = false,
    ),
    ABORTED(
        isPending = false,
        color = Color.parseColor("#E2001A"),
        minimumInfos = true,
        hasMoreDataToShow = false,
    ),
    PENDING(isPending = true, color = Color.parseColor("#F48A3A")),
    PENDING_DEBIT(isPending = true, color = Color.parseColor("#F48A3A")),
    PENDING_DEBIT_PAYMENT(isPending = true, color = Color.parseColor("#F48A3A")),
    CONTACT_STORE(isPending = true, color = Color.parseColor("#F48A3A")),
    VALIDATED(isPending = true, color = Color.parseColor("#26845F")),
    PREPARATION_IN_PROGRESS(isPending = true, color = Color.parseColor("#26845F")),
    PREPARED(isPending = true, color = Color.parseColor("#26845F")),
    DELIVERY_IN_PROGRESS(isPending = true, color = Color.parseColor("#26845F")),
    DELIVERED(isPending = false, color = Color.parseColor("#26845F")),
    REFUSED(isPending = false, color = Color.parseColor("#E2001A"), hasMoreDataToShow = false),
    CANCELED(false, color = Color.parseColor("#999999")),
    CLOSED(isPending = false, color = Color.parseColor("#26845F")),
    REFUNDED(isPending = false, color = Color.parseColor("#26845F")),
    INCIDENT_OPEN(isPending = true, color = Color.parseColor("#F48A3A")),
    UNKNOWN(isPending = null, color = Color.parseColor("#1D1D1D")),
}
