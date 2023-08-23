package com.intermarche.moninter.ui.designsystem

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialog
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder

@Composable
fun Modifier.showMoreInfosOnClick(
    activated: Boolean,
    title: LabelHolder?,
    message: LabelHolder?,
    bounded: Boolean = true,
): Modifier {
    return if (activated) {
        var displayDialog by remember { mutableStateOf(false) }
        if (displayDialog) {
            ItmDialog(
                onDismissRequest = { displayDialog = false },
                titleResData = title,
                messageResData = message,
                primaryActionLabelRes = R.string.delivery_card_infos_pricing_dialog_cta,
            )
        }

        clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = rememberRipple(bounded = bounded),
        ) { displayDialog = true }
    } else {
        this
    }
}
