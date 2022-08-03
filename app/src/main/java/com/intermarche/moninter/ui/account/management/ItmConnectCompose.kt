package com.intermarche.moninter.ui.account.management

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmOutlinedRadioButton
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialog
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialogCustomContent
import com.intermarche.moninter.ui.designsystem.organisms.Loader

@Composable
fun ItmConnectScreen(
    state: ItmConnectUiState,
    onSelectOption: (ItmConnectUiState.LocalCartOptions) -> Unit,
    onValidateLocalCartChoice: () -> Unit
) {
    state.apply {
        if (checkLocalCart) {
            ItmDialogCustomContent(
                onDismissRequest = {},
                titleRes = R.string.delete_local_cart_before_auth_dialog_title,
                primaryActionLabelRes = R.string.validate,
                primaryAction = onValidateLocalCartChoice,
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    TextContentMR(labelRes = R.string.delete_local_cart_before_auth_dialog_msg)
                    options.forEach { (option, label) ->
                        ItmOutlinedRadioButton(
                            isSelected = selectedLocalCartOption == option,
                            labelRes = label,
                            onSelected = { onSelectOption(option) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
        if (isLoading) {
            Loader()
        }
        error?.let { errorState ->
            ItmDialog(error = errorState)
        }
    }
}
