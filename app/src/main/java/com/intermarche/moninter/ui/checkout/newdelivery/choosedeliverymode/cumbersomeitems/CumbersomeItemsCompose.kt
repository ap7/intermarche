package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode.cumbersomeitems

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.organisms.DialogProductList

@Composable
fun CumbersomeItems(
    viewModel: CumbersomeProductsDialogViewModel
) {
    val state = viewModel.state.collectAsState()

    with(state.value) {
        if (showDialog) {
            DialogProductList(
                onDismissRequest = viewModel::onClickCancel,
                titleResData = title,
                products = items,
                messageRes = R.string.delivery_card_drive24_error_cumbersome_dialog_message,
                primaryAction = viewModel::onClickDeleteItems,
                primaryActionLabelRes = R.string.delivery_card_drive24_error_cumbersome_dialog_cta,
                secondaryAction = viewModel::onClickCancel,
                secondaryActionLabelRes = R.string.cancel
            )
        }
    }
}
