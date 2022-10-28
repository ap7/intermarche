package com.intermarche.moninter.ui.product.productcell

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.R.string
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.product.productcell.CellProductActions.ALTERNATIVES
import com.intermarche.moninter.utils.ComposePackagePrivate

@ComposePackagePrivate
@Composable
internal fun SimilarBlocCompose(
    modifier: Modifier = Modifier,
    model: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit
) {
    when (model.renderingMode) {
        CellProductCartRendering.SHELF,
        CellProductCartRendering.SLIDER,
        CellProductCartRendering.SCAN_HISTORY -> {
            if (!model.isAvailable && !model.isMarketPlace) {
                SimilarProductButtonCompose(modifier, model, listener)
            }
        }
        else -> Unit
    }
}

@Composable
private fun SimilarProductButtonCompose(
    modifier: Modifier,
    model: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val minButtonWidth = maxWidth - NEW_IMAGE_SIZE
        Button(
            modifier = Modifier
                .defaultMinSize(minWidth = minButtonWidth)
                .align(Alignment.CenterEnd),
            onClick = {
                listener.invoke(
                    ALTERNATIVES,
                    model
                )
            }
        ) {
            Icon(
                painter = painterResource(id = drawable.ic_substitution_product),
                contentDescription = null,
                tint = ItmColors.white,
                modifier = Modifier.size(ButtonDefaults.IconSize)
            )
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(
                stringResource(id = string.product_cell_similar_products),
                color = ItmColors.white,
                style = actionButtonL
            )
        }
    }
}
