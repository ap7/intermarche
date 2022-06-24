package com.intermarche.moninter.ui.shared.entities

import com.intermarche.moninter.R

data class DialogUIState(
    val title: Any?,
    val message: Any,
    val traceId: String?,
    val supportCode: String?,
    val primaryLabel: Any = R.string.ok,
    val primaryAction: () -> Unit,
    val secondaryLabel: Any? = null,
    val secondaryAction: (() -> Unit)? = null,
    val onDismissRequest: () -> Unit = {}
) {
    fun formatSupportErrorCode() = when {
        supportCode != null && traceId != null -> "$supportCode-$traceId"
        traceId != null -> traceId
        supportCode != null -> supportCode
        else -> null
    }
}
