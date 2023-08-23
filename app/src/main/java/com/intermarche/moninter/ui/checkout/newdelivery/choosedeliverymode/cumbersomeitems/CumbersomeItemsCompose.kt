package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode.cumbersomeitems

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.organisms.DialogProductList

@Composable
fun CumbersomeItems(
    viewModel: CumbersomeProductsDialogViewModel,
) {
    val state = viewModel.state.collectAsStateWithLifecycle()

    with(state.value) {
        if (showDialog) {
            DialogProductList(
                onDismissRequest = viewModel::onClickCancel,
                titleResData = title,
                products = items,
                messageResData = message,
                primaryAction = viewModel::onClickDeleteItems,
                primaryActionLabelResData = ctaLabel,
                secondaryAction = viewModel::onClickCancel,
                secondaryActionLabelRes = R.string.cancel,
            )
        }
    }
}
