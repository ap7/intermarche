package com.intermarche.moninter.ui.product.productcell

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement.Absolute
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.buttonShape
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.utils.ComposePackagePrivate

@Composable
fun SimilarProductCellBlocCompose(
    modifier: Modifier = Modifier,
    model: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    minButtonWidthShift: Dp = NEW_IMAGE_SIZE,
) {
    when (model.renderingMode) {
        CellProductCartRendering.SHELF,
        CellProductCartRendering.SLIDER,
        CellProductCartRendering.SCAN_HISTORY,
        -> {
            if (!model.isAvailable && !model.isMarketPlace) {
                SimilarProductButtonCompose(
                    modifier = modifier,
                    model = model,
                    listener = listener,
                    minButtonWidthShift = minButtonWidthShift,
                )
            }
        }
        CellProductCartRendering.ALTERNATIVES_PREVIEW -> Unit
        else -> Unit
    }
}

@Composable
private fun SimilarProductButtonCompose(
    modifier: Modifier = Modifier.fillMaxWidth(),
    model: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    minButtonWidthShift: Dp,
) {
    BoxWithConstraints(modifier = modifier) {
        val minButtonWidth = maxWidth - minButtonWidthShift
        ProductCellLargePrimaryBtn(
            modifier = Modifier
                .defaultMinSize(minWidth = minButtonWidth)
                .align(Alignment.CenterEnd),
            icon = R.drawable.ic_substitution_product,
            label = R.string.product_cell_similar_products,
        ) {
            listener.invoke(
                CellProductActions.ALTERNATIVES,
                model,
            )
        }
    }
}

@Composable
private fun ProductCellLargePrimaryBtn(
    modifier: Modifier = Modifier,
    @StringRes label: Int,
    @DrawableRes icon: Int,
    onClick: () -> Unit = { },
) {
    Button(
        modifier = modifier,
        onClick = onClick,
        shape = buttonShape,
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = null,
            tint = ItmColors.white,
            modifier = Modifier.size(ButtonDefaults.IconSize),
        )
        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        Text(
            stringResource(id = label),
            color = ItmColors.white,
            style = actionButtonL,
        )
    }
}

@Composable
@ComposePackagePrivate
internal fun AlternativeHistoryOldBlocCompose(
    modifier: Modifier,
    model: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
) {
    Row(modifier = modifier, horizontalArrangement = Absolute.spacedBy(8.dp)) {
        QuantityOrdered(quantityLabel = model.quantityLabel)
        AlternativeBtnOldCompose(model = model, listener = listener)
    }
}

@ComposePackagePrivate
@Composable
internal fun AlternativeBtnOldCompose(
    model: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    modifier: Modifier = Modifier,
) {
    ItemQuantityIcon(iconRes = R.drawable.ic_alternatives, {
        listener.invoke(
            CellProductActions.ALTERNATIVES,
            model,
        )
    }, modifier = modifier)
}

@Composable
@ComposePackagePrivate
internal fun AlternativeHistoryBlocCompose(
    modifier: Modifier = Modifier,
    model: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val minButtonWidth = maxWidth - NEW_IMAGE_SIZE
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Absolute.spacedBy(8.dp, Alignment.End),
        ) {
            QuantityOrdered(quantityLabel = model.quantityLabel)
            ProductCellLargePrimaryBtn(
                modifier = Modifier.defaultMinSize(minWidth = minButtonWidth),
                icon = R.drawable.ic_produits_alternatifs,
                label = R.string.product_cell_alternatifs_products,
            ) {
                listener.invoke(
                    CellProductActions.ALTERNATIVES,
                    model,
                )
            }
        }
    }
}
