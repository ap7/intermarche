package com.intermarche.moninter.ui.product.productcell

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.utils.ComposePackagePrivate

@OptIn(ComposePackagePrivate::class)
@Composable
fun Quantity(
    model: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    modifier: Modifier = Modifier,
) {
    model.apply {
        when (renderingMode) {
            CellProductCartRendering.SHELF,
            CellProductCartRendering.SLIDER,
            CellProductCartRendering.QUADRIPTIQUE_SLIDER,
            CellProductCartRendering.SCAN_HISTORY,
            CellProductCartRendering.ALTERNATIVES_PREVIEW,
            CellProductCartRendering.END_CAPS_SUMMARY,
            CellProductCartRendering.END_CAPS_LIST,
            ->
                ShelfQuantity(model = model, listener = listener, modifier = modifier)

            CellProductCartRendering.CART ->
                CartQuantity(model = model, listener = listener, modifier = modifier)

            CellProductCartRendering.ALTERNATIVES_HISTORY ->
                AlternativeHistoryOldBlocCompose(modifier, model, listener)

            CellProductCartRendering.HISTORY,
            CellProductCartRendering.CUMBERSOME,
            ->
                QuantityOrdered(quantityLabel = model.quantityLabel, modifier = modifier)

            CellProductCartRendering.NONE -> Unit
        }
    }
}

@Composable
private fun ShelfQuantity(
    model: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    modifier: Modifier = Modifier,
) {
    model.apply {
        when {
            !isAddToCartEnabled -> Unit
            isAvailable && quantity > 0 ->
                QuantityPicker(model = model, listener = listener, modifier = modifier)

            isAvailable ->
                AddToCart(model = model, listener = listener, modifier = modifier)

            else ->
                if (
                    !CellProductRenderChooser.isProductCellRedesignEnabled &&
                    isSimilarProductAllowed
                ) {
                    SimilarProductBtnCompose(
                        model = model,
                        listener = listener,
                        modifier = modifier,
                    )
                }
        }
    }
}

@Composable
private fun CartQuantity(
    model: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    modifier: Modifier = Modifier,
) {
    model.apply {
        when {
            isAvailable && quantity > 0 ->
                QuantityPicker(model = model, listener = listener, modifier = modifier)

            isAvailable ->
                AddToCart(model = model, listener = listener, modifier = modifier)

            else ->
                if (model.isSimilarProductAllowed) {
                    Row(modifier = modifier, horizontalArrangement = spacedBy(16.dp)) {
                        SimilarProductBtnCompose(model = model, listener = listener)
                        QuantityOrdered(quantityLabel = model.quantityLabel)
                        IconDeleteItem(model = model, listener = listener)
                    }
                } else {
                    Row(modifier = modifier, horizontalArrangement = spacedBy(8.dp)) {
                        QuantityOrdered(quantityLabel = model.quantityLabel)
                        IconDeleteItem(model = model, listener = listener)
                    }
                }
        }
    }
}

@Composable
fun QuantityOrdered(
    quantityLabel: String,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .size(40.dp)
            .background(ItmColors.grey50)
            .border(
                1.dp,
                color = ItmColors.outline,
                RoundedCornerShape(4.dp),
            ),
    ) {
        Text(
            text = quantityLabel,
            textAlign = TextAlign.Center,
            fontFamily = opensansFont,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun Modifier.cartQuantityModifier() =
    height(40.dp)
        .width(44.dp)
        .clip(RoundedCornerShape(4.dp))

@ComposePackagePrivate
@Composable
internal fun ItemQuantityIcon(
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .cartQuantityModifier()
            .clickable { onClick.invoke() }
            .background(ItmColors.primary),
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = "",
            modifier = Modifier
                .size(25.dp),
        )
    }
}

@OptIn(ComposePackagePrivate::class)
@Composable
fun SimilarProductBtnCompose(
    model: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    modifier: Modifier = Modifier,
) {
    ItemQuantityIcon(iconRes = R.drawable.ic_substitution, {
        listener.invoke(
            CellProductActions.ALTERNATIVES,
            model,
        )
    }, modifier = modifier)
}

@OptIn(ComposePackagePrivate::class)
@Composable
fun AddToCart(
    model: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    modifier: Modifier = Modifier,
) {
    ItemQuantityIcon(iconRes = R.drawable.ic_cart_add, {
        listener.invoke(
            CellProductActions.ADD_CART,
            model,
        )
    }, modifier = modifier)
}

@Composable
fun QuantityPicker(
    model: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Quantity picker case
    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .cartQuantityModifier()
            .background(ItmColors.white)
            .clickable {
                listener.invoke(
                    CellProductActions.ADD_CART_QUANTITY,
                    model,
                )
            }
            .border(
                2.dp,
                color = ItmColors.primary,
                RoundedCornerShape(4.dp),
            )
            .padding(4.dp),
    ) {
        Text(
            text = model.quantityLabel,
            color = ItmColors.primary,
            fontSize = 13.sp, // TODO variable from 10 -> 13
            textAlign = TextAlign.Center,
            fontFamily = opensansFont,
            fontWeight = FontWeight.Bold,
            lineHeight = 11.sp,
            modifier = Modifier.weight(1f),
        )
        Image(
            painter = painterResource(id = R.drawable.ic_up_down),
            contentDescription = null,
        )
    }
}

@Composable
fun IconDeleteItem(
    model: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(40.dp)
            .width(44.dp)
            .clickable { listener.invoke(CellProductActions.DELETE, model) },
    ) {
        Icon(
            painterResource(id = R.drawable.ic_poubelle),
            null,
            modifier = Modifier.size(24.dp),
        )
    }
}
