package com.intermarche.moninter.ui.designsystem.molecuespreviews

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialog

@Composable
@Preview
fun PresentDialogs() {
    val dialog1Visible = remember { mutableStateOf(false) }
    val dialog2Visible = remember { mutableStateOf(false) }

    MonInterTheme {
        if (dialog1Visible.value) {
            ItmDialog(
                onDismissRequest = { dialog1Visible.value = false },
                titleString = "Alert dialog information",
                messageString = "Utilisée pour informer l'utilisateur " +
                    "(erreur impactante sur son parcours, ...)",
                supportErrorCode = "E123-25e2f0d2d1c5ca8a",
                primaryActionLabelRes = R.string.ok,
            )
        }

        if (dialog2Visible.value) {
            ItmDialog(
                onDismissRequest = { dialog2Visible.value = false },
                titleString = "Alert dialog deux boutons",
                iconRes = R.drawable.img_delete,
                messageString = "Utilisée pour vider le panier sur la vue panier, ...",
                supportErrorCode = "E123-25e2f0d2d1c5ca8a",
                primaryActionLabelString = "Primaire",
                secondaryActionLabelString = "Secondaire",
                secondaryAction = { dialog2Visible.value = false },
            )
        }

        Column(Modifier.padding(16.dp)) {
            ItmFilledButton(
                labelString = "Informer l'utilisateur",
                onClick = { dialog1Visible.value = true },
            )
            Spacer(modifier = Modifier.height(16.dp))
            ItmFilledButton(
                labelString = "Proposer 1 choix",
                onClick = { dialog2Visible.value = true },
            )
        }
    }
}
