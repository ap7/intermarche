package com.intermarche.moninter.domain.order

import android.graphics.Color

enum class ORDER_STATUS(val isPending: Boolean?, val color: Int, val minimumInfos: Boolean = false) {
    CREATION_IN_PROGRESS(isPending = true, color = Color.parseColor("#F48A3A"), minimumInfos = true),
    ABORTED(isPending = false, color = Color.parseColor("#E2001A"), minimumInfos = true),
    PENDING(isPending = true, color = Color.parseColor("#F48A3A")),
    VALIDATED(isPending = true, color = Color.parseColor("#F48A3A")),
    PREPARATION_IN_PROGRESS(isPending = true, color = Color.parseColor("#F48A3A")),
    PREPARED(isPending = true, color = Color.parseColor("#F48A3A")),
    DELIVERY_IN_PROGRESS(isPending = true, color = Color.parseColor("#F48A3A")),
    DELIVERED(isPending = false, color = Color.parseColor("#26845F")),
    REFUSED(isPending = false, color = Color.parseColor("#E2001A")),
    CANCELED(false, color = Color.parseColor("#999999")),
    CLOSED(isPending = false, color = Color.parseColor("#26845F")),
    REFUNDED(isPending = false, color = Color.parseColor("#26845F")),
    INCIDENT_OPEN(isPending = true, color = Color.parseColor("#F48A3A")),
    UNKNOWN(isPending = null, color = Color.parseColor("#1D1D1D"));

    fun canShowDetail():Boolean = when (this) {
        CREATION_IN_PROGRESS -> false
        PENDING  -> true
        VALIDATED -> true
        PREPARATION_IN_PROGRESS -> true
        PREPARED -> true
        DELIVERY_IN_PROGRESS -> true
        DELIVERED -> true
        REFUSED -> false
        CANCELED -> true
        CLOSED -> true
        REFUNDED -> true
        INCIDENT_OPEN -> true
        UNKNOWN -> true
        ABORTED -> false
    }

    fun toOriginalString():String = when (this){
        PENDING -> "ENREGISTREE"
        VALIDATED -> "CONFIRMEE"
        PREPARATION_IN_PROGRESS -> "EN_PREPARATION"
        PREPARED -> "PREPAREE"
        DELIVERY_IN_PROGRESS -> "EN_CHEMIN"
        DELIVERED -> "LIVREE"
        CANCELED -> "ANNULEE"
        CLOSED -> "TERMINE"
        REFUNDED -> "REMBOURSE"
        INCIDENT_OPEN -> "CONTACT_MAGASIN"
        else -> ""
    }
}
