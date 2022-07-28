package com.intermarche.moninter.ui.shared.entities

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.text.AnnotatedString
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder

data class DialogUIState(
    val titleString: String? = null,
    @StringRes val titleRes: Int? = null,
    val titleAnnotatedString: AnnotatedString? = null,
    val titleResData: LabelHolder? = null,
    val messageString: String? = null,
    @StringRes val messageRes: Int? = null,
    val messageAnnotatedString: AnnotatedString? = null,
    val messageResData: LabelHolder? = null,
    @DrawableRes val iconRes: Int? = null,
    val traceId: String? = null,
    val supportCode: String? = null,
    val primaryActionLabelString: String? = null,
    @StringRes val primaryActionLabelRes: Int? = null,
    val primaryActionLabelAnnotatedString: AnnotatedString? = null,
    val primaryActionLabelResData: LabelHolder? = null,
    val primaryAction: () -> Unit,
    val secondaryActionLabelString: String? = null,
    @StringRes val secondaryActionLabelRes: Int? = null,
    val secondaryActionLabelAnnotatedString: AnnotatedString? = null,
    val secondaryActionLabelResData: LabelHolder? = null,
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
