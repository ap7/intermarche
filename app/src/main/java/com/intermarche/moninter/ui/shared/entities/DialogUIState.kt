package com.intermarche.moninter.ui.shared.entities

import com.intermarche.moninter.R

data class DialogUIState(
    val title: Any?,
    val message: Any,
    val traceId: String? = null,
    val supportCode: String? = null,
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
