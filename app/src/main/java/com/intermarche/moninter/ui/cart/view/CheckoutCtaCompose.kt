package com.intermarche.moninter.ui.cart.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.PrimaryButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.utils.quantityStringResource
import com.intermarche.moninter.ui.designsystem.utils.toAnnotatedString
import com.intermarche.moninter.ui.widget.CartFooterViewModel
import com.intermarche.moninter.utils.PriceFormatter

@Composable
fun CheckoutFooter(
    cartFooterViewModel: CartFooterViewModel,
    actionLabelNew: Int,
    showNewLayout: Boolean,
    modifier: Modifier = Modifier
) {
    cartFooterViewModel.apply {
        val price = price.observeAsState(0.0)
        val productCount = count.observeAsState(0)
        val savings = savings.observeAsState()
        val actionLabelLegacy = nextTextId.observeAsState(R.string.next)
        val isLoading = isLoading.observeAsState(false)
        val enabled = isValid.observeAsState(true)

        CheckoutFooter(
            price = price.value,
            productCount = productCount.value,
            savings = savings.value,
            actionLabelLegacy = actionLabelLegacy.value,
            isLoading = isLoading.value,
            enabled = enabled.value,
            actionLabelNew = actionLabelNew,
            onClick = { onClickNext(null) },
            showNewLayout = showNewLayout,
            modifier = modifier
        )
    }
}

@Composable
fun CheckoutFooter(
    price: Double,
    productCount: Int,
    savings: Double?,
    actionLabelLegacy: Int,
    actionLabelNew: Int,
    isLoading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    showNewLayout: Boolean,
    modifier: Modifier = Modifier
) {
    if (showNewLayout) {
        CartFooterNew(
            label = toAnnotatedString(labelRes = actionLabelNew),
            onClick = onClick,
            isLoading = isLoading,
            enabled = enabled,
            modifier = modifier
        )
    } else {
        CartFooterLegacy(
            price = price,
            productCount = productCount,
            savings = savings,
            actionLabel = actionLabelLegacy,
            onClick = onClick,
            isLoading = isLoading,
            enabled = enabled,
            modifier = modifier
        )
    }
}

@Composable
fun CartFooter(
    price: Double,
    cartsCount: Int,
    productCount: Int,
    savings: Double?,
    actionLabel: Int,
    isLoading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    showNewLayout: Boolean,
    modifier: Modifier = Modifier
) {
    if (showNewLayout) {
        CartFooterNew(
            label = AnnotatedString(
                quantityStringResource(
                    R.plurals.shopping_cart_validate_cta, cartsCount,
                    PriceFormatter.itmPriceFormat(price = price)
                )
            ),
            isLoading = isLoading,
            enabled = enabled,
            onClick = onClick,
            modifier = modifier
        )
    } else {
        CartFooterLegacy(
            price = price,
            productCount = productCount,
            savings = savings,
            actionLabel = actionLabel,
            isLoading = isLoading,
            enabled = enabled,
            onClick = onClick,
            modifier = modifier
        )
    }
}

@Composable
fun CartFooterLegacy(
    price: Double,
    productCount: Int,
    savings: Double?,
    actionLabel: Int = R.string.common_continue,
    isLoading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .height(56.dp)
            .background(ItmColors.red500)
            .padding(8.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_cart_white),
            contentDescription = null
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        ) {
            Text(
                text = stringResource(
                    R.string.op_cart_footer_total_price,
                    PriceFormatter.itmPriceFormat(price = price)
                ),
                fontFamily = intermarcheFont,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = ItmColors.white
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = quantityStringResource(
                        R.plurals.op_cart_footer_total_products,
                        productCount,
                        productCount
                    ),
                    fontFamily = opensansFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    color = ItmColors.white,
                    modifier = Modifier.weight(1f)
                )
                if (savings != null && savings > 0.0) {
                    Text(
                        text = stringResource(
                            R.string.op_cart_footer_total_economies,
                            PriceFormatter.itmPriceFormat(price = savings)
                        ),
                        fontFamily = opensansFont,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        color = ItmColors.white
                    )
                }
            }
        }

        // Button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxHeight()
                .clickable { onClick.invoke() }
        ) {
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(color = ItmColors.white)
            )
            Box(
                modifier = Modifier.fillMaxHeight()

            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxHeight()
                        .alpha(if (isLoading) 0f else 1f)
                ) {
                    Text(
                        text = stringResource(actionLabel),
                        fontFamily = opensansFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = ItmColors.white,
                        modifier = Modifier
                            .padding(start = 12.dp, end = 8.dp)
                            .alpha(@Suppress("MagicNumber") if (enabled) 1F else 0.5F),
                    )
                    Image(
                        painter = painterResource(id = R.drawable.ic_next),
                        contentDescription = null
                    )
                }
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(20.dp)
                            .align(Alignment.Center),
                        color = ItmColors.white,
                        strokeWidth = 2.dp
                    )
                }
            }
        }
    }
}

@Composable
fun CartFooterNew(
    label: AnnotatedString,
    isLoading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(ItmColors.grey50)
            .height(64.dp)
            .padding(top = 8.dp, bottom = 16.dp)
            .padding(horizontal = 16.dp)
    ) {
        PrimaryButton(
            labelAnnotatedString = label,
            onClick = onClick,
            isLoading = isLoading,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
