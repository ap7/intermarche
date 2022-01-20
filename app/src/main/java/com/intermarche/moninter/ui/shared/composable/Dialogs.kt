package com.intermarche.moninter.ui.shared.composable

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import com.intermarche.moninter.R

@Composable
fun ItmDialog(
    onDismissRequest: () -> Unit,
    title: Any? = null,
    message: Any,
    @DrawableRes iconRes: Int? = null,
    primaryActionLabel: Any = R.string.ok,
    primaryAction: (() -> Unit) = onDismissRequest,
    secondaryActionLabel: Any? = null,
    secondaryAction: (() -> Unit)? = null,
) {

    ItmDialogCustomContent(
        onDismissRequest = onDismissRequest,
        title = title,
        iconRes = iconRes,
        primaryActionLabel = primaryActionLabel,
        primaryAction = primaryAction,
        secondaryActionLabel = secondaryActionLabel,
        secondaryAction = secondaryAction
    ) {
        BodyText(label = message, modifier = Modifier.padding(horizontal = 24.dp))
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ItmDialogCustomContent(
    onDismissRequest: () -> Unit,
    title: Any? = null,
    @DrawableRes iconRes: Int? = null,
    primaryActionLabel: Any = R.string.ok,
    primaryAction: (() -> Unit) = onDismissRequest,
    secondaryActionLabel: Any? = null,
    secondaryAction: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    // AlertDialog doesn't work with the Icon above title, so create a custom Dialog.
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            securePolicy = SecureFlagPolicy.Inherit,
            // Default settings is buggy and may crop height of the content,
            // so deactivate it and fix width to 300dp.
            usePlatformDefaultWidth = false
        )
    ) {

        Surface(
            shape = MaterialTheme.shapes.medium
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .width(300.dp)
                    .padding(top = 24.dp, bottom = 8.dp)
            ) {
                iconRes?.let {
                    Image(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(horizontal = 24.dp)
                    )
                }
                title?.let {
                    H3(label = title, modifier = Modifier.padding(horizontal = 24.dp))
                }

                content()

                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)

                ) {
                    if (secondaryActionLabel != null && secondaryAction != null) {
                        SecondaryButton(label = secondaryActionLabel, onClick = secondaryAction)
                    }
                    SecondaryButton(label = primaryActionLabel, onClick = primaryAction)
                }
            }
        }
    }
}

@Composable
@Preview
fun PresentDialogs() {
    val dialog1Visible = remember { mutableStateOf(false) }
    val dialog2Visible = remember { mutableStateOf(false) }

    MonInterTheme {
        if (dialog1Visible.value) {
            ItmDialog(
                onDismissRequest = { dialog1Visible.value = false },
                title = "Alert dialog information",
                message = "Utilisée pour informer l'utilisateur " +
                    "(erreur impactante sur son parcours, ...)"
            )
        }

        if (dialog2Visible.value) {
            ItmDialog(
                onDismissRequest = { dialog2Visible.value = false },
                title = "Alert dialog deux boutons",
                iconRes = R.drawable.img_delete,
                message = "Utilisée pour vider le panier sur la vue panier, ...",
                primaryActionLabel = "Primaire",
                secondaryActionLabel = "Secondaire",
                secondaryAction = { dialog2Visible.value = false }
            )
        }

        Column(Modifier.padding(16.dp)) {
            PrimaryButton(
                label = "Informer l'utilisateur",
                onClick = { dialog1Visible.value = true }
            )
            Spacer(modifier = Modifier.height(16.dp))
            PrimaryButton(label = "Proposer 1 choix", onClick = { dialog2Visible.value = true })
        }
    }
}
